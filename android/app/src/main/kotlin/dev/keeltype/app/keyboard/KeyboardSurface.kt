package dev.keeltype.app.keyboard

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.text.TextWatcher
import android.text.Editable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import dev.keeltype.app.R
import dev.keeltype.app.features.EmojiCatalog
import dev.keeltype.app.input.FieldKind
import dev.keeltype.app.input.FieldPolicy
import dev.keeltype.app.storage.KeyboardPreferences
import java.util.Locale
import kotlin.math.abs

internal class KeyboardSurface(
    context: Context,
    private val onText: (String) -> Unit,
    private val onBackspace: () -> Unit,
    private val onEnter: () -> Unit,
    private val onCandidate: (String) -> Unit,
    private val onClipboard: () -> Unit,
    private val onEmoji: (String) -> Unit,
    private val onVoice: () -> Unit,
    private val onSwipePath: (String) -> Unit,
    private val onLayoutChange: (String) -> Unit,
) : LinearLayout(context) {
    private enum class Action {
        CHARACTER, SHIFT, SYMBOLS, BACKSPACE, SPACE, ENTER,
    }

    private enum class Panel {
        KEYBOARD, EMOJI,
    }

    private data class KeySpec(
        val label: String,
        val description: String,
        val action: Action = Action.CHARACTER,
        val value: String = label,
        val weight: Float = 1f,
        val muted: Boolean = false,
    )

    private var fieldPolicy = FieldPolicy.from(null)
    private var inputType = InputType.TYPE_NULL
    private var enterLabel = "Enter"
    private var preferences = KeyboardPreferences()
    private var shifted = false
    private var symbols = false
    private var panel = Panel.KEYBOARD
    private var voiceAvailable = false
    private var candidates: List<String> = emptyList()
    private var candidateRow: LinearLayout? = null
    private var emojiGrid: LinearLayout? = null
    private val letterKeys = HashMap<Button, Char>()
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var firstSwipeLetter: Char? = null
    private var lastSwipeLetter: Char? = null
    private val swipePath = StringBuilder()
    private var swipeTracking = false
    private var downX = 0f
    private var downY = 0f

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        setPadding(6.dp(), 8.dp(), 6.dp(), 8.dp())
        setBackgroundColor(context.getColor(R.color.kt_canvas))
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    fun configure(
        policy: FieldPolicy,
        editorInfo: EditorInfo?,
        keyboardPreferences: KeyboardPreferences,
        voiceInputAvailable: Boolean,
    ) {
        fieldPolicy = policy
        inputType = editorInfo?.inputType ?: InputType.TYPE_NULL
        preferences = keyboardPreferences
        voiceAvailable = voiceInputAvailable && policy.allowsVoiceInput
        shifted = false
        symbols = false
        panel = Panel.KEYBOARD
        enterLabel = actionLabel(editorInfo?.imeOptions ?: EditorInfo.IME_ACTION_NONE)
        render()
    }

    fun setCandidates(items: List<String>) {
        val safeItems = items.distinct().take(5)
        if (safeItems == candidates) return
        candidates = safeItems
        updateCandidateRow()
    }

    fun setVoiceAvailable(available: Boolean) {
        val next = available && fieldPolicy.allowsVoiceInput
        if (voiceAvailable == next) return
        voiceAvailable = next
        render()
    }

    private fun render() {
        removeAllViews()
        candidateRow = null
        emojiGrid = null
        letterKeys.clear()

        if (panel == Panel.EMOJI) {
            renderEmojiPanel()
            return
        }

        renderToolbar()
        renderCandidates()

        if (fieldPolicy.kind == FieldKind.PASSWORD) {
            addView(TextView(context).apply {
                text = "SECURE INPUT"
                textSize = 10f
                letterSpacing = 0.12f
                setTextColor(context.getColor(R.color.kt_ink_muted))
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, 7.dp())
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        }

        when (fieldPolicy.kind) {
            FieldKind.NUMBER, FieldKind.DATE_TIME -> renderNumeric()
            FieldKind.PHONE -> renderPhone()
            else -> if (symbols) renderSymbols() else renderLetters()
        }
    }

    private fun renderToolbar() {
        val toolbar = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
        }
        if (fieldPolicy.allowsEmoji) {
            toolbar.addView(toolButton("🙂", "Open emoji search") {
                panel = Panel.EMOJI
                render()
            })
        }
        if (fieldPolicy.allowsClipboardPaste) {
            toolbar.addView(toolButton("Paste", "Paste current clipboard text", onClipboard))
        }
        toolbar.addView(toolButton(preferences.layout, "Change keyboard layout") {
            cycleLayout()
        })
        if (voiceAvailable) {
            toolbar.addView(toolButton("Mic", "Start on-device voice typing") {
                onVoice()
            })
        }
        addView(toolbar, LayoutParams(LayoutParams.MATCH_PARENT, 48.dp()).apply {
            bottomMargin = 2.dp()
        })
    }

    private fun renderCandidates() {
        candidateRow = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            contentDescription = "Word suggestions"
        }
        addView(candidateRow, LayoutParams(LayoutParams.MATCH_PARENT, 48.dp()).apply {
            bottomMargin = 2.dp()
        })
        updateCandidateRow()
    }

    private fun updateCandidateRow() {
        val row = candidateRow ?: return
        row.removeAllViews()
        if (candidates.isEmpty()) {
            row.addView(TextView(context).apply {
                text = "EN · " + preferences.layout
                textSize = 10f
                letterSpacing = 0.08f
                setTextColor(context.getColor(R.color.kt_ink_muted))
                gravity = Gravity.CENTER
            }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
            return
        }

        candidates.forEach { word ->
            val button = Button(context).apply {
                text = word
                textSize = 13f
                isAllCaps = false
                minHeight = 0
                minimumHeight = 0
                minWidth = 0
                minimumWidth = 0
                setPadding(8.dp(), 0, 8.dp(), 0)
                setTextColor(context.getColor(R.color.kt_ink))
                background = GradientDrawable().apply {
                    setColor(context.getColor(R.color.kt_surface_raised))
                    cornerRadius = 8.dp().toFloat()
                }
                contentDescription = "Insert suggestion: $word"
                setOnClickListener { onCandidate(word) }
            }
            row.addView(button, LayoutParams(0, LayoutParams.MATCH_PARENT, 1f).apply {
                marginStart = 2.dp()
                marginEnd = 2.dp()
            })
        }
    }

    private fun renderLetters() {
        if (preferences.numberRow) {
            addRow("1234567890".map { character(it.toString()) })
        }
        val rows = when (preferences.layout) {
            "QWERTZ" -> listOf("qwertzuiop", "asdfghjkl", "yxcvbnm")
            "AZERTY" -> listOf("azertyuiop", "qsdfghjklm", "wxcvbn")
            else -> listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
        }
        addRow(rows[0].map { character(it.toString()) })
        addRow(rows[1].map { character(it.toString()) }, inset = 10)
        addRow(
            listOf(KeySpec("⇧", "Shift", Action.SHIFT, weight = 1.4f, muted = true)) +
                rows[2].map { character(it.toString()) } +
                KeySpec("⌫", "Backspace", Action.BACKSPACE, weight = 1.4f, muted = true),
        )

        val bottom = mutableListOf(
            KeySpec("?123", "Switch to symbols", Action.SYMBOLS, weight = 1.35f, muted = true),
        )
        when (fieldPolicy.kind) {
            FieldKind.EMAIL -> bottom += character("@")
            FieldKind.URI -> bottom += character("/")
            else -> bottom += character(",")
        }
        bottom += KeySpec("Space", "Space", Action.SPACE, weight = 4f)
        bottom += character(".")
        bottom += KeySpec(enterLabel, enterLabel, Action.ENTER, weight = 1.55f, muted = true)
        addRow(bottom)
    }

    private fun renderSymbols() {
        addRow("1234567890".map { character(it.toString()) })
        addRow("@#$%&-+()".map { character(it.toString()) }, inset = 8)
        addRow(
            listOf(KeySpec("ABC", "Switch to letters", Action.SYMBOLS, weight = 1.4f, muted = true)) +
                "*/:;!?".map { character(it.toString()) } +
                KeySpec("⌫", "Backspace", Action.BACKSPACE, weight = 1.4f, muted = true),
        )
        addRow(listOf(
            character(","),
            KeySpec("Space", "Space", Action.SPACE, weight = 4f),
            character("."),
            KeySpec(enterLabel, enterLabel, Action.ENTER, weight = 1.55f, muted = true),
        ))
    }

    private fun renderNumeric() {
        addRow(listOf("1", "2", "3").map { character(it) })
        addRow(listOf("4", "5", "6").map { character(it) })
        addRow(listOf("7", "8", "9").map { character(it) })

        val bottom = mutableListOf<KeySpec>()
        if (inputType and InputType.TYPE_NUMBER_FLAG_SIGNED != 0) bottom += character("-")
        bottom += character("0")
        if (inputType and InputType.TYPE_NUMBER_FLAG_DECIMAL != 0 ||
            fieldPolicy.kind == FieldKind.DATE_TIME
        ) {
            bottom += character(if (fieldPolicy.kind == FieldKind.DATE_TIME) ":" else ".")
        }
        bottom += KeySpec("⌫", "Backspace", Action.BACKSPACE, weight = 1.25f, muted = true)
        bottom += KeySpec(enterLabel, enterLabel, Action.ENTER, weight = 1.5f, muted = true)
        addRow(bottom)
    }

    private fun renderPhone() {
        addRow(listOf("1", "2", "3").map { character(it) })
        addRow(listOf("4", "5", "6").map { character(it) })
        addRow(listOf("7", "8", "9").map { character(it) })
        addRow(listOf("+", "0", "*", "#").map { character(it) } + KeySpec(
            "⌫", "Backspace", Action.BACKSPACE, weight = 1.25f, muted = true,
        ))
        addRow(listOf(KeySpec(
            enterLabel, enterLabel, Action.ENTER, weight = 1f, muted = true,
        )))
    }

    private fun renderEmojiPanel() {
        val top = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(toolButton("ABC", "Return to keyboard") {
            panel = Panel.KEYBOARD
            render()
        }, LayoutParams(54.dp(), 48.dp()))

        val search = EditText(context).apply {
            hint = "Search emoji"
            maxLines = 1
            textSize = 14f
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            inputType = InputType.TYPE_CLASS_TEXT
            contentDescription = "Search local emoji"
        }
        top.addView(search, LayoutParams(0, 48.dp(), 1f))
        addView(top, LayoutParams(LayoutParams.MATCH_PARENT, 48.dp()))

        val scroll = ScrollView(context)
        val grid = LinearLayout(context).apply { orientation = VERTICAL }
        emojiGrid = grid
        scroll.addView(grid)
        addView(scroll, LayoutParams(LayoutParams.MATCH_PARENT, 210.dp()))
        renderEmojiResults("")

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderEmojiResults(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun renderEmojiResults(query: String) {
        val grid = emojiGrid ?: return
        grid.removeAllViews()
        val matches = EmojiCatalog.search(query)
        if (matches.isEmpty()) {
            grid.addView(TextView(context).apply {
                text = "No matching emoji"
                textSize = 13f
                setTextColor(context.getColor(R.color.kt_ink_muted))
                gravity = Gravity.CENTER
                setPadding(0, 20.dp(), 0, 20.dp())
            })
            return
        }

        matches.chunked(6).forEach { group ->
            val row = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER
            }
            group.forEach { item ->
                val button = Button(context).apply {
                    text = item.emoji
                    textSize = 22f
                    isAllCaps = false
                    minWidth = 0
                    minimumWidth = 0
                    minHeight = 0
                    minimumHeight = 0
                    setPadding(0, 0, 0, 0)
                    contentDescription = item.name
                    setOnClickListener {
                        panel = Panel.KEYBOARD
                        onEmoji(item.emoji)
                        render()
                    }
                }
                row.addView(button, LayoutParams(0, 48.dp(), 1f).apply {
                    marginStart = 1.dp()
                    marginEnd = 1.dp()
                    bottomMargin = 2.dp()
                })
            }
            grid.addView(row, LayoutParams(LayoutParams.MATCH_PARENT, 50.dp()))
        }
    }

    private fun addRow(keys: List<KeySpec>, inset: Int = 0) {
        val row = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(inset.dp(), 0, inset.dp(), 0)
        }

        keys.forEachIndexed { index, spec ->
            val button = createButton(spec)
            val params = LayoutParams(0, resources.getDimensionPixelSize(R.dimen.kt_key_height), spec.weight)
            params.marginStart = if (index == 0) 0 else 3.dp()
            params.marginEnd = 3.dp()
            row.addView(button, params)
        }

        addView(row, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = 5.dp()
        })
    }

    private fun createButton(spec: KeySpec): Button {
        val displayed = if (shifted &&
            spec.action == Action.CHARACTER &&
            spec.value.length == 1 &&
            spec.value[0].isLetter()
        ) spec.value.uppercase(Locale.getDefault()) else spec.label

        return Button(context).apply {
            text = displayed
            textSize = if (spec.action == Action.ENTER) 12f else 16f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            isAllCaps = false
            contentDescription = spec.description
            minHeight = 0
            minWidth = 0
            minimumHeight = 0
            minimumWidth = 0
            stateListAnimator = null
            setPadding(0, 0, 0, 0)
            setTextColor(context.getColor(R.color.kt_ink))
            background = GradientDrawable().apply {
                setColor(context.getColor(
                    if (spec.muted) R.color.kt_surface_raised else R.color.kt_key,
                ))
                cornerRadius = 9.dp().toFloat()
                setStroke(1.dp(), context.getColor(R.color.kt_line))
            }
            if (spec.action == Action.CHARACTER &&
                spec.value.length == 1 &&
                spec.value[0].isLetter()
            ) {
                letterKeys[this] = spec.value[0].lowercaseChar()
            }
            setOnClickListener {
                when (spec.action) {
                    Action.CHARACTER -> {
                        val value = if (displayed.length == 1 && shifted && spec.value[0].isLetter()) displayed else spec.value
                        onText(value)
                        if (shifted) {
                            shifted = false
                            render()
                        }
                    }
                    Action.SHIFT -> {
                        shifted = !shifted
                        render()
                    }
                    Action.SYMBOLS -> {
                        symbols = !symbols
                        render()
                    }
                    Action.BACKSPACE -> onBackspace()
                    Action.SPACE -> onText(" ")
                    Action.ENTER -> onEnter()
                }
            }
        }
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (panel != Panel.KEYBOARD || !fieldPolicy.allowsSuggestions || symbols) {
            return super.dispatchTouchEvent(event)
        }

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                resetSwipe()
                downX = event.x
                downY = event.y
                firstSwipeLetter = letterAt(event.x, event.y)
                appendSwipeLetter(firstSwipeLetter)
                return super.dispatchTouchEvent(event)
            }
            MotionEvent.ACTION_MOVE -> {
                val letter = letterAt(event.x, event.y)
                if (!swipeTracking &&
                    firstSwipeLetter != null &&
                    letter != null &&
                    letter != firstSwipeLetter &&
                    (abs(event.x - downX) > touchSlop || abs(event.y - downY) > touchSlop)
                ) {
                    swipeTracking = true
                    val cancel = MotionEvent.obtain(event)
                    cancel.action = MotionEvent.ACTION_CANCEL
                    super.dispatchTouchEvent(cancel)
                    cancel.recycle()
                }
                if (swipeTracking) {
                    appendSwipeLetter(letter)
                    return true
                }
                return super.dispatchTouchEvent(event)
            }
            MotionEvent.ACTION_UP -> {
                if (swipeTracking) {
                    appendSwipeLetter(letterAt(event.x, event.y))
                    val path = swipePath.toString()
                    resetSwipe()
                    if (path.length >= 3) onSwipePath(path)
                    return true
                }
                resetSwipe()
                return super.dispatchTouchEvent(event)
            }
            MotionEvent.ACTION_CANCEL -> {
                val consumed = swipeTracking
                resetSwipe()
                return if (consumed) true else super.dispatchTouchEvent(event)
            }
            else -> return if (swipeTracking) true else super.dispatchTouchEvent(event)
        }
    }

    private fun letterAt(x: Float, y: Float): Char? {
        for (rowIndex in 0 until childCount) {
            val row = getChildAt(rowIndex) as? LinearLayout ?: continue
            if (y < row.top || y > row.bottom) continue
            for (keyIndex in 0 until row.childCount) {
                val button = row.getChildAt(keyIndex) as? Button ?: continue
                val letter = letterKeys[button] ?: continue
                val left = row.left + button.left
                val right = row.left + button.right
                val top = row.top + button.top
                val bottom = row.top + button.bottom
                if (x >= left && x <= right && y >= top && y <= bottom) return letter
            }
        }
        return null
    }

    private fun appendSwipeLetter(letter: Char?) {
        if (letter == null || letter == lastSwipeLetter) return
        swipePath.append(letter)
        lastSwipeLetter = letter
    }

    private fun resetSwipe() {
        swipePath.setLength(0)
        firstSwipeLetter = null
        lastSwipeLetter = null
        swipeTracking = false
    }

    private fun cycleLayout() {
        val layouts = listOf("QWERTY", "QWERTZ", "AZERTY")
        val next = layouts[(layouts.indexOf(preferences.layout) + 1) % layouts.size]
        preferences = preferences.copy(layout = next)
        onLayoutChange(next)
        render()
    }

    private fun character(value: String) = KeySpec(
        label = value,
        description = value,
        value = value,
    )

    private fun toolButton(title: String, description: String, action: () -> Unit) =
        Button(context).apply {
            text = title
            textSize = 11f
            isAllCaps = false
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            contentDescription = description
            minHeight = 0
            minimumHeight = 0
            minWidth = 0
            minimumWidth = 0
            setPadding(6.dp(), 0, 6.dp(), 0)
            setTextColor(context.getColor(R.color.kt_ink))
            background = GradientDrawable().apply {
                setColor(context.getColor(R.color.kt_surface_raised))
                cornerRadius = 8.dp().toFloat()
                setStroke(1.dp(), context.getColor(R.color.kt_line))
            }
            setOnClickListener { action() }
        }

    private fun actionLabel(options: Int): String {
        if (options and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0) return "Enter"
        return when (options and EditorInfo.IME_MASK_ACTION) {
            EditorInfo.IME_ACTION_GO -> "Go"
            EditorInfo.IME_ACTION_SEARCH -> "Search"
            EditorInfo.IME_ACTION_SEND -> "Send"
            EditorInfo.IME_ACTION_NEXT -> "Next"
            EditorInfo.IME_ACTION_PREVIOUS -> "Previous"
            EditorInfo.IME_ACTION_DONE -> "Done"
            else -> "Enter"
        }
    }

    private fun Int.dp(): Int = (this * resources.displayMetrics.density).toInt()
}
