package dev.keeltype.app

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.SpeechRecognizer
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.view.inputmethod.InputMethodInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import dev.keeltype.app.ime.KeelTypeImeService
import dev.keeltype.app.storage.EncryptedPersonalStore
import java.util.Locale

class MainActivity : Activity() {
    private val horizontalInset = 24
    private lateinit var keyboardStatus: TextView
    private lateinit var personalStatus: TextView
    private lateinit var voiceStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = getColor(R.color.kt_canvas)
        window.navigationBarColor = getColor(R.color.kt_canvas)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(horizontalInset.dp(), 28.dp(), horizontalInset.dp(), 28.dp())
            setBackgroundColor(getColor(R.color.kt_canvas))
        }

        content.addView(label("KEELTYPE / KEYBOARD", 11, R.color.kt_ink_muted, true))
        content.addView(label("Your keyboard.\nYour control.", 30, R.color.kt_ink, true).apply {
            setPadding(0, 18.dp(), 0, 12.dp())
        })
        content.addView(label(
            "A native, offline-first keyboard. Core English suggestions and personal shortcuts stay on-device.",
            14, R.color.kt_ink_muted,
        ).apply { setPadding(0, 0, 0, 22.dp()) })

        section(content, "SETUP / 01", "Enable KeelType", "Android controls which keyboards are enabled. Open system settings and enable KeelType.")
        content.addView(actionButton("Open keyboard settings", ::openKeyboardSettings))
        section(content, "SETUP / 02", "Choose KeelType", "After enabling it, select KeelType in Android's keyboard picker.")
        content.addView(actionButton("Choose active keyboard", ::showKeyboardPicker))

        section(content, "STATUS", "Android keyboard state", "Status is read from Android each time this screen resumes.")
        keyboardStatus = label("Checking keyboard status…", 14, R.color.kt_ink, true).apply {
            setPadding(0, 0, 0, 18.dp())
            setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE)
        }
        content.addView(keyboardStatus)

        section(content, "LANGUAGE", "English / offline", "A bundled English starter lexicon provides local completions and conservative correction candidates. It does not change text automatically.")
        section(content, "PERSONAL DATA", "Encrypted on this device", "Personal words, snippets and keyboard preferences are encrypted with an Android Keystore key. They are never uploaded or backed up by KeelType.")
        personalStatus = label("Checking encrypted personal data…", 13, R.color.kt_ink_muted).apply {
            setPadding(0, 8.dp(), 0, 14.dp())
            setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE)
        }
        content.addView(personalStatus)
        content.addView(actionButton("Add personal word", ::addPersonalWord))
        content.addView(actionButton("Manage personal words", ::managePersonalWords))
        content.addView(actionButton("Add text snippet", ::addSnippet))
        content.addView(actionButton("Manage text snippets", ::manageSnippets))
        content.addView(actionButton("Change keyboard layout", ::cycleLayout))
        content.addView(actionButton("Toggle number row", ::toggleNumberRow))
        content.addView(actionButton("Clear encrypted personal data", ::confirmClearPersonalData))

        section(content, "VOICE", "On-device recognition only", "Voice requires Android 12 or later and an installed on-device speech recogniser. No cloud speech service is used.")
        voiceStatus = label("Microphone permission has not been requested.", 13, R.color.kt_ink_muted).apply {
            setPadding(0, 8.dp(), 0, 12.dp())
        }
        content.addView(voiceStatus)
        content.addView(actionButton("Enable on-device voice", ::enableOnDeviceVoice))

        section(content, "IN THIS BUILD", "Native keyboard tools", "QWERTY, QWERTZ and AZERTY layouts, symbols, candidates, glide typing, emoji search, explicit clipboard paste and editor actions.")
        section(content, "PRIVACY", "No typing history", "KeelType does not save sentences, retain clipboard history or transmit typed content. Password and unknown fields do not expose surrounding editor text.")
        section(content, "LIMITATIONS", "Other optional systems", "Handwriting, translation models, external media providers and device sync are not enabled in this build. Sync remains gated on independent protocol review.")
        section(content, "ABOUT", "Always free", "No advertisements, subscriptions or paid features.")

        val scroll = ScrollView(this).apply { isFillViewport = true }
        scroll.addView(content)
        setContentView(scroll)
        updateKeyboardStatus()
        reloadPersonalData()
        updateVoiceStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::keyboardStatus.isInitialized) updateKeyboardStatus()
        if (::personalStatus.isInitialized) reloadPersonalData()
        if (::voiceStatus.isInitialized) updateVoiceStatus()
    }

    private fun openKeyboardSettings() {
        try {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            keyboardStatus.text = "Android did not expose keyboard settings. Open device Settings and search for “On-screen keyboard” or “Manage keyboards”."
        } catch (_: SecurityException) {
            keyboardStatus.text = "Android blocked the keyboard settings handoff. Open device Settings and search for “Manage keyboards”."
        }
    }

    private fun showKeyboardPicker() {
        if (!isKeyboardEnabled()) {
            keyboardStatus.text = "Enable KeelType in Android keyboard settings before selecting it."
            return
        }
        getSystemService(InputMethodManager::class.java).showInputMethodPicker()
    }

    private fun updateKeyboardStatus() {
        keyboardStatus.text = when {
            isKeyboardSelected() -> "KeelType is active. Open a text field in another app to start typing."
            isKeyboardEnabled() -> "KeelType is enabled. Choose it in Android's keyboard picker to make it active."
            else -> "KeelType is not enabled yet. Use Open keyboard settings, then return here."
        }
    }

    private fun isKeyboardEnabled(): Boolean {
        val serviceName = ComponentName(this, KeelTypeImeService::class.java).className
        return getSystemService(InputMethodManager::class.java)
            .enabledInputMethodList
            .any { info: InputMethodInfo ->
                info.packageName == packageName && info.serviceName == serviceName
            }
    }

    private fun isKeyboardSelected(): Boolean {
        val selected = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD,
        ) ?: return false
        return ComponentName.unflattenFromString(selected) ==
            ComponentName(this, KeelTypeImeService::class.java)
    }

    private fun personalStore() = EncryptedPersonalStore(applicationContext)

    private fun reloadPersonalData() {
        try {
            val data = personalStore().load()
            personalStatus.text = data.dictionaryWords.size.toString() + " personal words · " +
                data.snippets.size.toString() + " snippets · " + data.keyboardPreferences.layout +
                " · " + if (data.keyboardPreferences.numberRow) "number row on" else "number row off"
        } catch (_: Exception) {
            personalStatus.text = "Encrypted data is unavailable. Personal features are disabled until you clear or recover the protected data."
        }
    }

    private fun addPersonalWord() {
        val input = EditText(this).apply {
            hint = "For example, KeelType"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            maxLines = 1
        }
        AlertDialog.Builder(this)
            .setTitle("Add personal word")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                val word = input.text.toString().trim().lowercase(Locale.ROOT)
                try {
                    personalStore().update { current ->
                        current.copy(dictionaryWords = current.dictionaryWords + word)
                    }
                    reloadPersonalData()
                } catch (_: Exception) {
                    Toast.makeText(this, "The encrypted word could not be saved. No unencrypted copy was kept.", Toast.LENGTH_LONG).show()
                }
            }
            .show()
    }

    private fun addSnippet() {
        val fields = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20.dp(), 8.dp(), 20.dp(), 0)
        }
        val shortcut = EditText(this).apply {
            hint = "Shortcut (e.g. addr)"
            maxLines = 1
        }
        val expansion = EditText(this).apply {
            hint = "Text inserted when the shortcut is followed by a space"
            minLines = 2
            maxLines = 4
        }
        fields.addView(shortcut)
        fields.addView(expansion)
        val dialog = AlertDialog.Builder(this)
            .setTitle("Add text snippet")
            .setView(fields)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val key = shortcut.text.toString().trim().lowercase(Locale.ROOT)
                val value = expansion.text.toString()
                try {
                    personalStore().update { current ->
                        current.copy(snippets = current.snippets + (key to value))
                    }
                    reloadPersonalData()
                    dialog.dismiss()
                } catch (_: Exception) {
                    expansion.error = "Use a short shortcut and non-empty text (up to 512 characters)."
                }
            }
        }
        dialog.show()
    }

    private fun managePersonalWords() {
        val words = try {
            personalStore().load().dictionaryWords.sorted()
        } catch (_: Exception) {
            Toast.makeText(this, "Encrypted personal data is unavailable.", Toast.LENGTH_LONG).show()
            return
        }
        if (words.isEmpty()) {
            Toast.makeText(this, "No personal words have been added.", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Personal words")
            .setItems(words.toTypedArray()) { _, index ->
                val word = words[index]
                AlertDialog.Builder(this)
                    .setTitle("Remove personal word?")
                    .setMessage("Remove “$word” from the encrypted dictionary?")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Remove") { _, _ ->
                        runCatching {
                            personalStore().update { current ->
                                current.copy(dictionaryWords = current.dictionaryWords - word)
                            }
                            reloadPersonalData()
                        }.onFailure {
                            Toast.makeText(this, "The encrypted word could not be removed.", Toast.LENGTH_LONG).show()
                        }
                    }
                    .show()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun manageSnippets() {
        val snippets = try {
            personalStore().load().snippets.toSortedMap()
        } catch (_: Exception) {
            Toast.makeText(this, "Encrypted personal data is unavailable.", Toast.LENGTH_LONG).show()
            return
        }
        val shortcuts = snippets.keys.toList()
        if (shortcuts.isEmpty()) {
            Toast.makeText(this, "No text snippets have been added.", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Text snippets")
            .setItems(shortcuts.toTypedArray()) { _, index ->
                val shortcut = shortcuts[index]
                val expansion = snippets.getValue(shortcut)
                AlertDialog.Builder(this)
                    .setTitle("Remove snippet “$shortcut”?")
                    .setMessage(expansion.take(240))
                    .setNegativeButton("Keep", null)
                    .setPositiveButton("Remove") { _, _ ->
                        runCatching {
                            personalStore().update { current ->
                                current.copy(snippets = current.snippets - shortcut)
                            }
                            reloadPersonalData()
                        }.onFailure {
                            Toast.makeText(this, "The encrypted snippet could not be removed.", Toast.LENGTH_LONG).show()
                        }
                    }
                    .show()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun cycleLayout() {
        try {
            personalStore().update { current ->
                val layouts = listOf("QWERTY", "QWERTZ", "AZERTY")
                val next = layouts[(layouts.indexOf(current.keyboardPreferences.layout) + 1) % layouts.size]
                current.copy(
                    keyboardPreferences = current.keyboardPreferences.copy(layout = next),
                )
            }
            reloadPersonalData()
        } catch (_: Exception) {
            Toast.makeText(this, "The encrypted keyboard preference could not be saved.", Toast.LENGTH_LONG).show()
        }
    }

    private fun toggleNumberRow() {
        try {
            personalStore().update { current ->
                current.copy(
                    keyboardPreferences = current.keyboardPreferences.copy(
                        numberRow = !current.keyboardPreferences.numberRow,
                    ),
                )
            }
            reloadPersonalData()
        } catch (_: Exception) {
            Toast.makeText(this, "The encrypted keyboard preference could not be saved.", Toast.LENGTH_LONG).show()
        }
    }

    private fun confirmClearPersonalData() {
        AlertDialog.Builder(this)
            .setTitle("Clear encrypted personal data?")
            .setMessage("This permanently removes personal words, snippets and keyboard preferences stored by KeelType. This cannot be undone.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Clear") { _, _ ->
                try {
                    personalStore().clear()
                    reloadPersonalData()
                } catch (_: Exception) {
                    Toast.makeText(this, "Protected data could not be cleared.", Toast.LENGTH_LONG).show()
                }
            }
            .show()
    }

    private fun enableOnDeviceVoice() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            voiceStatus.text = "On-device speech input requires Android 12 or later. Voice remains unavailable on this device."
            return
        }
        if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(this)) {
            voiceStatus.text = "No on-device speech recogniser is installed for this device. KeelType will not use a cloud recogniser."
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            voiceStatus.text = "Microphone permission is enabled. Voice starts only when you tap the microphone key."
        } else {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQUEST_AUDIO)
        }
    }

    @Deprecated("Use the activity result API when this screen adopts an AndroidX activity")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_AUDIO) updateVoiceStatus()
    }

    private fun updateVoiceStatus() {
        voiceStatus.text = when {
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ->
                "On-device voice requires Android 12 or later."
            !SpeechRecognizer.isOnDeviceRecognitionAvailable(this) ->
                "No on-device speech recogniser is installed. No cloud fallback is available."
            checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED ->
                "Microphone access is enabled. Recognition starts only when you tap the microphone key."
            else -> "Microphone permission has not been requested."
        }
    }

    private fun section(parent: LinearLayout, eyebrow: String, title: String, description: String) {
        parent.addView(label(eyebrow, 10, R.color.kt_ink_muted, true).apply {
            setPadding(0, 18.dp(), 0, 8.dp())
        })
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16.dp(), 15.dp(), 16.dp(), 15.dp())
            background = getDrawable(R.drawable.kt_settings_card)
        }
        card.addView(label(title, 16, R.color.kt_ink, true))
        card.addView(label(description, 13, R.color.kt_ink_muted).apply {
            setPadding(0, 6.dp(), 0, 0)
        })
        parent.addView(card, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply { bottomMargin = 4.dp() })
    }

    private fun actionButton(title: String, action: () -> Unit) = Button(this).apply {
        text = title
        textSize = 14f
        isAllCaps = false
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(getColor(R.color.kt_inverse_ink))
        background = GradientDrawable().apply {
            setColor(getColor(R.color.kt_inverse))
            cornerRadius = 12.dp().toFloat()
        }
        minHeight = 48.dp()
        setPadding(16.dp(), 0, 16.dp(), 0)
        gravity = Gravity.CENTER
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            52.dp(),
        ).apply {
            topMargin = 4.dp()
            bottomMargin = 6.dp()
        }
    }

    private fun label(text: String, size: Int, color: Int, medium: Boolean = false) =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(getColor(color))
            typeface = if (medium) Typeface.create("sans-serif-medium", Typeface.NORMAL)
                else Typeface.create("sans-serif", Typeface.NORMAL)
            gravity = Gravity.START
            includeFontPadding = false
        }

    private fun Int.dp(): Int = (this * resources.displayMetrics.density).toInt()

    private companion object {
        const val REQUEST_AUDIO = 4201
    }
}
