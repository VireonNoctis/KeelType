package dev.keeltype.app.ime

import android.Manifest
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.InputType
import android.view.InputDevice
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.content.pm.PackageManager
import android.widget.Toast
import dev.keeltype.app.MainActivity
import dev.keeltype.app.input.FieldPolicy
import dev.keeltype.app.keyboard.KeyboardSurface
import dev.keeltype.app.language.LanguageEngine
import dev.keeltype.app.language.TrailingWord
import dev.keeltype.app.language.WordTokenizer
import dev.keeltype.app.storage.EncryptedPersonalStore
import dev.keeltype.app.storage.KeyboardPreferences
import dev.keeltype.app.storage.PersonalData
import java.util.Locale
import java.util.concurrent.Executors

class KeelTypeImeService : InputMethodService() {
    private var fieldPolicy = FieldPolicy.from(null)
    private var inputActive = false
    private var keyboardSurface: KeyboardSurface? = null
    private var personalData = PersonalData()
    private var personalDataAvailable = true
    private var languageEngine: LanguageEngine? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var voiceListening = false

    private val ioExecutor = Executors.newSingleThreadExecutor()
    private val candidateExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var inputSessionVersion = 0L
    private var inputRevision = 0L
    private var candidateRequestGeneration = 0L
    private var inputViewVisible = false
    private var activeCandidateToken: String? = null
    private var activeCandidateWords: Set<String> = emptySet()
    private var personalLoadGeneration = 0L

    override fun onCreate() {
        super.onCreate()
        loadPersonalData()
        ioExecutor.execute {
            val languageResult = runCatching {
                assets.open("language/en-US.tsv").bufferedReader(Charsets.UTF_8).use(LanguageEngine::load)
            }
            mainHandler.post {
                languageEngine = languageResult.getOrNull()
                configureKeyboard()
                refreshCandidates()
            }
        }
    }

    override fun onCreateInputView(): View {
        return KeyboardSurface(
            context = this,
            onText = ::commitText,
            onBackspace = ::deleteBackward,
            onEnter = ::performEnter,
            onCandidate = ::commitCandidate,
            onClipboard = ::pasteFromClipboard,
            onEmoji = ::commitText,
            onVoice = ::startOnDeviceVoice,
            onSwipePath = ::commitSwipe,
            onLayoutChange = ::saveLayoutPreference,
        ).also {
            keyboardSurface = it
            it.configure(
                fieldPolicy,
                currentInputEditorInfo,
                activePreferences(),
                voiceInputAvailable = onDeviceVoiceAvailable(),
            )
        }
    }

    override fun onStartInput(attribute: EditorInfo, restarting: Boolean) {
        stopVoiceRecognizer()
        super.onStartInput(attribute, restarting)
        fieldPolicy = FieldPolicy.from(attribute)
        inputActive = true
        inputViewVisible = false
        inputSessionVersion++
        inputRevision++
        candidateRequestGeneration++
        activeCandidateToken = null
        activeCandidateWords = emptySet()
        keyboardSurface?.setCandidates(emptyList())
        personalData = PersonalData()
        personalDataAvailable = false
        loadPersonalData(inputSessionVersion)
        configureKeyboard(attribute)
    }

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        fieldPolicy = FieldPolicy.from(info)
        inputViewVisible = true
        configureKeyboard(info)
        refreshCandidates()
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int,
    ) {
        super.onUpdateSelection(
            oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd,
        )
        inputRevision++
        if (inputActive && inputViewVisible) refreshCandidates()
    }

    override fun onFinishInput() {
        stopVoiceRecognizer()
        inputActive = false
        inputViewVisible = false
        inputSessionVersion++
        inputRevision++
        candidateRequestGeneration++
        activeCandidateToken = null
        activeCandidateWords = emptySet()
        fieldPolicy = FieldPolicy.from(null)
        keyboardSurface?.setCandidates(emptyList())
        super.onFinishInput()
    }

    override fun onWindowShown() {
        super.onWindowShown()
        inputViewVisible = true
        refreshCandidates()
    }

    override fun onWindowHidden() {
        inputViewVisible = false
        candidateRequestGeneration++
        activeCandidateToken = null
        activeCandidateWords = emptySet()
        stopVoiceRecognizer()
        super.onWindowHidden()
    }

    override fun onDestroy() {
        stopVoiceRecognizer()
        ioExecutor.shutdownNow()
        candidateExecutor.shutdownNow()
        keyboardSurface = null
        super.onDestroy()
    }

    private fun configureKeyboard(editorInfo: EditorInfo? = currentInputEditorInfo) {
        keyboardSurface?.configure(
            fieldPolicy,
            editorInfo,
            activePreferences(),
            voiceInputAvailable = onDeviceVoiceAvailable() && fieldPolicy.allowsVoiceInput,
        )
    }

    private fun activePreferences(): KeyboardPreferences =
        if (personalDataAvailable) personalData.keyboardPreferences else KeyboardPreferences()

    private fun loadPersonalData(session: Long? = null) {
        val generation = ++personalLoadGeneration
        ioExecutor.execute {
            val result = runCatching { EncryptedPersonalStore(applicationContext).load() }
            mainHandler.post {
                if (generation != personalLoadGeneration ||
                    (session != null && session != inputSessionVersion)
                ) return@post
                result.onSuccess {
                    personalData = it
                    personalDataAvailable = true
                }.onFailure {
                    personalDataAvailable = false
                }
                configureKeyboard()
                refreshCandidates()
            }
        }
    }

    private fun commitText(value: String) {
        if (!inputActive || !inputViewVisible) return
        val connection = currentInputConnection ?: return
        stopVoiceRecognizer()
        inputRevision++

        if (value == " " && expandSnippet(connection)) {
            refreshCandidates()
            return
        }

        if (currentInputEditorInfo?.inputType == InputType.TYPE_NULL) {
            sendRawCharacters(connection, value)
        } else {
            connection.commitText(value, 1)
        }
        refreshCandidates()
    }

    private fun expandSnippet(connection: InputConnection): Boolean {
        if (!fieldPolicy.allowsPersonalisation || !personalDataAvailable ||
            personalData.snippets.isEmpty()
        ) return false

        val before = runCatching {
            connection.getTextBeforeCursor(MAX_CONTEXT_CHARS, 0)?.toString()
        }.getOrNull() ?: return false
        val token = WordTokenizer.trailingWord(before) ?: return false
        val expansion = personalData.snippets[token.value.lowercase(Locale.ROOT)] ?: return false
        connection.deleteSurroundingTextInCodePoints(token.codePointCount, 0)
        connection.commitText("$expansion ", 1)
        return true
    }

    private fun refreshCandidates() {
        val surface = keyboardSurface ?: return
        val request = ++candidateRequestGeneration
        val session = inputSessionVersion
        if (!inputActive || !inputViewVisible || !fieldPolicy.allowsSuggestions) {
            activeCandidateToken = null
            activeCandidateWords = emptySet()
            surface.setCandidates(emptyList())
            return
        }
        val engine = languageEngine ?: run {
            activeCandidateToken = null
            activeCandidateWords = emptySet()
            surface.setCandidates(emptyList())
            return
        }
        val connection = currentInputConnection
        if (connection == null) {
            activeCandidateToken = null
            activeCandidateWords = emptySet()
            surface.setCandidates(emptyList())
            return
        }
        val token = runCatching {
            connection.getTextBeforeCursor(MAX_CONTEXT_CHARS, 0)
                ?.toString()
                ?.let(WordTokenizer::trailingWord)
        }.getOrNull()
        if (token == null) {
            activeCandidateToken = null
            activeCandidateWords = emptySet()
            surface.setCandidates(emptyList())
            return
        }
        val personalWords = if (personalDataAvailable) personalData.dictionaryWords.toSet() else emptySet()
        candidateExecutor.execute {
            val words = runCatching {
                engine.candidates(token.value, personalWords).map { it.word }
            }.getOrDefault(emptyList())
            mainHandler.post {
                if (request != candidateRequestGeneration ||
                    session != inputSessionVersion ||
                    !inputActive ||
                    !inputViewVisible ||
                    !fieldPolicy.allowsSuggestions
                ) return@post
                activeCandidateToken = token.value
                activeCandidateWords = words.toSet()
                keyboardSurface?.setCandidates(words)
            }
        }
    }

    private fun commitCandidate(word: String) {
        if (!inputActive || !inputViewVisible || !fieldPolicy.allowsSuggestions ||
            word !in activeCandidateWords
        ) return
        val connection = currentInputConnection ?: return
        val expectedToken = activeCandidateToken ?: return
        val before = runCatching {
            connection.getTextBeforeCursor(MAX_CONTEXT_CHARS, 0)?.toString()
        }.getOrNull() ?: return
        val token = WordTokenizer.trailingWord(before) ?: return
        if (token.value != expectedToken) {
            refreshCandidates()
            return
        }
        stopVoiceRecognizer()
        inputRevision++
        activeCandidateToken = null
        activeCandidateWords = emptySet()
        candidateRequestGeneration++
        connection.deleteSurroundingTextInCodePoints(token.codePointCount, 0)
        connection.commitText(word, 1)
        refreshCandidates()
    }

    private fun commitSwipe(path: String) {
        if (!inputActive || !inputViewVisible || !fieldPolicy.allowsSuggestions) return
        val engine = languageEngine ?: return
        val session = inputSessionVersion
        val revision = inputRevision
        val personalWords = if (personalDataAvailable) personalData.dictionaryWords.toSet() else emptySet()
        candidateExecutor.execute {
            val word = engine.swipeCandidate(path, personalWords)?.word ?: return@execute
            mainHandler.post {
                if (!inputActive || !inputViewVisible ||
                    session != inputSessionVersion ||
                    revision != inputRevision ||
                    !fieldPolicy.allowsSuggestions
                ) return@post
                stopVoiceRecognizer()
                currentInputConnection?.commitText(word, 1)
                inputRevision++
                refreshCandidates()
            }
        }
    }

    private fun saveLayoutPreference(layout: String) {
        if (!personalDataAvailable || layout !in setOf("QWERTY", "QWERTZ", "AZERTY")) return
        updatePersonalData { current ->
            current.copy(
                keyboardPreferences = current.keyboardPreferences.copy(layout = layout),
            )
        }
    }

    private fun updatePersonalData(transform: (PersonalData) -> PersonalData) {
        if (!personalDataAvailable) return
        personalLoadGeneration++
        ioExecutor.execute {
            val result = runCatching {
                EncryptedPersonalStore(applicationContext).update(transform)
            }
            mainHandler.post {
                result.onSuccess {
                    personalData = it
                    personalDataAvailable = true
                    configureKeyboard()
                    refreshCandidates()
                }.onFailure {
                    personalDataAvailable = false
                    configureKeyboard()
                    keyboardSurface?.setCandidates(emptyList())
                    Toast.makeText(
                        applicationContext,
                        "Protected preferences could not be saved. Personal features are paused.",
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
    }

    private fun pasteFromClipboard() {
        if (!inputActive || !inputViewVisible || !fieldPolicy.allowsClipboardPaste) return
        val clipboard = getSystemService(ClipboardManager::class.java)
        val clip = clipboard.primaryClip ?: return
        val description = clip.description
        val sensitive = description.extras
            ?.getBoolean("android.content.extra.IS_SENSITIVE", false) == true
        if (sensitive) {
            Toast.makeText(this, "Android marked this clipboard item as sensitive.", Toast.LENGTH_SHORT).show()
            return
        }
        if (!description.hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN) &&
            !description.hasMimeType(ClipDescription.MIMETYPE_TEXT_HTML)
        ) return
        val text = clip.getItemAt(0).text?.toString()?.take(MAX_CLIPBOARD_CHARS) ?: return
        stopVoiceRecognizer()
        currentInputConnection?.commitText(text, 1)
        inputRevision++
        refreshCandidates()
    }

    private fun startOnDeviceVoice() {
        if (!inputActive || !fieldPolicy.allowsVoiceInput) return
        if (!onDeviceVoiceAvailable()) {
            Toast.makeText(
                this,
                "Enable an on-device recogniser and microphone permission in KeelType settings.",
                Toast.LENGTH_LONG,
            ).show()
            startActivity(
                Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            return
        }

        stopVoiceRecognizer()
        val startedAtRevision = inputRevision
        val recognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(this)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: android.os.Bundle?) {
                voiceListening = true
            }

            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit
            override fun onPartialResults(partialResults: android.os.Bundle?) = Unit
            override fun onEvent(eventType: Int, params: android.os.Bundle?) = Unit

            override fun onError(error: Int) {
                if (speechRecognizer !== recognizer) return
                destroyVoiceRecognizer()
                Toast.makeText(
                    this@KeelTypeImeService,
                    "On-device voice input ended. Try again when ready.",
                    Toast.LENGTH_SHORT,
                ).show()
            }

            override fun onResults(results: android.os.Bundle?) {
                if (speechRecognizer !== recognizer) return
                val transcript = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.take(MAX_VOICE_CHARS)
                destroyVoiceRecognizer()
                if (inputActive && inputViewVisible && fieldPolicy.allowsVoiceInput &&
                    inputRevision == startedAtRevision && !transcript.isNullOrBlank()
                ) {
                    currentInputConnection?.commitText(transcript, 1)
                    inputRevision++
                    refreshCandidates()
                }
            }
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            recognizer.startListening(intent)
            voiceListening = true
        } catch (_: RuntimeException) {
            destroyVoiceRecognizer()
            Toast.makeText(this, "On-device voice input could not start.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun onDeviceVoiceAvailable(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(this)

    private fun stopVoiceRecognizer() {
        speechRecognizer?.let { recognizer ->
            if (voiceListening) runCatching { recognizer.cancel() }
            runCatching { recognizer.destroy() }
        }
        speechRecognizer = null
        voiceListening = false
    }

    private fun destroyVoiceRecognizer() {
        speechRecognizer?.let { runCatching { it.destroy() } }
        speechRecognizer = null
        voiceListening = false
    }

    private fun sendRawCharacters(connection: InputConnection, value: String) {
        value.forEach { character ->
            val mapping = rawKeyFor(character) ?: return@forEach
            val (keyCode, shifted) = mapping
            val downTime = SystemClock.uptimeMillis()
            val flags = KeyEvent.FLAG_SOFT_KEYBOARD or KeyEvent.FLAG_KEEP_TOUCH_MODE
            val metaState = if (shifted) KeyEvent.META_SHIFT_ON else 0
            val down = KeyEvent(
                downTime, downTime, KeyEvent.ACTION_DOWN, keyCode, 0, metaState,
                KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags, InputDevice.SOURCE_KEYBOARD,
            )
            val up = KeyEvent(
                downTime, SystemClock.uptimeMillis(), KeyEvent.ACTION_UP, keyCode, 0, metaState,
                KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags, InputDevice.SOURCE_KEYBOARD,
            )
            connection.sendKeyEvent(down)
            connection.sendKeyEvent(up)
        }
    }

    private fun rawKeyFor(character: Char): Pair<Int, Boolean>? = when {
        character in 'a'..'z' -> (KeyEvent.KEYCODE_A + (character - 'a')) to false
        character in 'A'..'Z' -> (KeyEvent.KEYCODE_A + (character - 'A')) to true
        character in '0'..'9' -> (KeyEvent.KEYCODE_0 + (character - '0')) to false
        else -> when (character) {
            ' ' -> KeyEvent.KEYCODE_SPACE to false
            ',' -> KeyEvent.KEYCODE_COMMA to false
            '<' -> KeyEvent.KEYCODE_COMMA to true
            '.' -> KeyEvent.KEYCODE_PERIOD to false
            '>' -> KeyEvent.KEYCODE_PERIOD to true
            '/' -> KeyEvent.KEYCODE_SLASH to false
            '?' -> KeyEvent.KEYCODE_SLASH to true
            ';' -> KeyEvent.KEYCODE_SEMICOLON to false
            ':' -> KeyEvent.KEYCODE_SEMICOLON to true
            '-' -> KeyEvent.KEYCODE_MINUS to false
            '_' -> KeyEvent.KEYCODE_MINUS to true
            '=' -> KeyEvent.KEYCODE_EQUALS to false
            '+' -> KeyEvent.KEYCODE_EQUALS to true
            '\'' -> KeyEvent.KEYCODE_APOSTROPHE to false
            '"' -> KeyEvent.KEYCODE_APOSTROPHE to true
            '[' -> KeyEvent.KEYCODE_LEFT_BRACKET to false
            '{' -> KeyEvent.KEYCODE_LEFT_BRACKET to true
            ']' -> KeyEvent.KEYCODE_RIGHT_BRACKET to false
            '}' -> KeyEvent.KEYCODE_RIGHT_BRACKET to true
            '\\' -> KeyEvent.KEYCODE_BACKSLASH to false
            '|' -> KeyEvent.KEYCODE_BACKSLASH to true
            '\u0060' -> KeyEvent.KEYCODE_GRAVE to false
            '~' -> KeyEvent.KEYCODE_GRAVE to true
            '!' -> KeyEvent.KEYCODE_1 to true
            '@' -> KeyEvent.KEYCODE_2 to true
            '#' -> KeyEvent.KEYCODE_3 to true
            '$' -> KeyEvent.KEYCODE_4 to true
            '%' -> KeyEvent.KEYCODE_5 to true
            '^' -> KeyEvent.KEYCODE_6 to true
            '&' -> KeyEvent.KEYCODE_7 to true
            '*' -> KeyEvent.KEYCODE_8 to true
            '(' -> KeyEvent.KEYCODE_9 to true
            ')' -> KeyEvent.KEYCODE_0 to true
            else -> null
        }
    }

    private fun deleteBackward() {
        if (!inputActive || !inputViewVisible) return
        val connection = currentInputConnection ?: return
        stopVoiceRecognizer()
        inputRevision++

        if (!fieldPolicy.allowsEditorContext) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            return
        }

        val selected = runCatching { connection.getSelectedText(0)?.toString() }.getOrNull()
        if (!selected.isNullOrEmpty()) {
            connection.commitText("", 1)
            refreshCandidates()
            return
        }

        val beforeCursor = runCatching {
            connection.getTextBeforeCursor(MAX_CONTEXT_CHARS, 0)?.toString()
        }.getOrNull()
        if (beforeCursor.isNullOrEmpty()) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            refreshCandidates()
            return
        }

        val boundaries = android.icu.text.BreakIterator.getCharacterInstance(Locale.getDefault())
        boundaries.setText(beforeCursor)
        val previousBoundary = boundaries.preceding(beforeCursor.length)
        if (previousBoundary == android.icu.text.BreakIterator.DONE) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            refreshCandidates()
            return
        }

        val deleteLength = beforeCursor.length - previousBoundary
        if (deleteLength > 0) connection.deleteSurroundingText(deleteLength, 0)
        else sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        refreshCandidates()
    }

    private fun performEnter() {
        if (!inputActive || !inputViewVisible) return
        val connection = currentInputConnection ?: return
        stopVoiceRecognizer()
        inputRevision++
        val editor = currentInputEditorInfo
        val options = editor?.imeOptions ?: EditorInfo.IME_ACTION_NONE
        val action = options and EditorInfo.IME_MASK_ACTION
        val suppressAction = options and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0

        if (!suppressAction &&
            action != EditorInfo.IME_ACTION_NONE &&
            action != EditorInfo.IME_ACTION_UNSPECIFIED
        ) {
            if (!connection.performEditorAction(action)) {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            }
        } else if (editor?.inputType == InputType.TYPE_NULL) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        } else {
            connection.commitText("\n", 1)
        }
        keyboardSurface?.setCandidates(emptyList())
    }

    private companion object {
        const val MAX_CLIPBOARD_CHARS = 8_192
        const val MAX_CONTEXT_CHARS = 64
        const val MAX_VOICE_CHARS = 4_096
    }
}
