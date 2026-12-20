package dev.keeltype.app.input

import android.text.InputType
import android.view.inputmethod.EditorInfo

internal enum class FieldKind {
    TEXT, EMAIL, URI, NUMBER, PHONE, DATE_TIME, PASSWORD, UNKNOWN,
}

internal data class FieldPolicy(
    val kind: FieldKind,
    val allowsEditorContext: Boolean,
    val allowsPersonalisation: Boolean,
) {
    val allowsSuggestions get() = kind == FieldKind.TEXT && allowsEditorContext
    val allowsVoiceInput get() = kind == FieldKind.TEXT && allowsEditorContext
    val allowsClipboardPaste get() = kind != FieldKind.PASSWORD && kind != FieldKind.UNKNOWN
    val allowsEmoji get() = kind != FieldKind.PASSWORD && kind != FieldKind.UNKNOWN

    companion object {
        fun from(editorInfo: EditorInfo?): FieldPolicy {
            if (editorInfo == null) return restricted(FieldKind.UNKNOWN)
            val inputType = editorInfo.inputType
            val fieldClass = inputType and InputType.TYPE_MASK_CLASS
            val variation = inputType and InputType.TYPE_MASK_VARIATION
            val disablesLearning =
                editorInfo.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING != 0

            val kind = when (fieldClass) {
                InputType.TYPE_CLASS_TEXT -> when (variation) {
                    InputType.TYPE_TEXT_VARIATION_PASSWORD,
                    InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
                    InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD -> FieldKind.PASSWORD
                    InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                    InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS -> FieldKind.EMAIL
                    InputType.TYPE_TEXT_VARIATION_URI -> FieldKind.URI
                    InputType.TYPE_TEXT_VARIATION_NORMAL,
                    InputType.TYPE_TEXT_VARIATION_SHORT_MESSAGE,
                    InputType.TYPE_TEXT_VARIATION_LONG_MESSAGE,
                    InputType.TYPE_TEXT_VARIATION_PERSON_NAME,
                    InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS -> FieldKind.TEXT
                    else -> FieldKind.UNKNOWN
                }
                InputType.TYPE_CLASS_NUMBER -> {
                    if (variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD) FieldKind.PASSWORD
                    else FieldKind.NUMBER
                }
                InputType.TYPE_CLASS_PHONE -> FieldKind.PHONE
                InputType.TYPE_CLASS_DATETIME -> FieldKind.DATE_TIME
                else -> FieldKind.UNKNOWN
            }

            val contextAllowed = kind == FieldKind.TEXT && !disablesLearning
            return FieldPolicy(kind, contextAllowed, contextAllowed)
        }

        private fun restricted(kind: FieldKind) = FieldPolicy(kind, false, false)
    }
}
