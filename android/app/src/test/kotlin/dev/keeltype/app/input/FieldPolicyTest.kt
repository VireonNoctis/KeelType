package dev.keeltype.app.input

import android.text.InputType
import android.view.inputmethod.EditorInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FieldPolicyTest {
    @Test
    fun ordinaryTextAllowsTransientSuggestionsAndExplicitVoice() {
        val policy = policy(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_NORMAL)
        assertEquals(FieldKind.TEXT, policy.kind)
        assertTrue(policy.allowsEditorContext)
        assertTrue(policy.allowsPersonalisation)
        assertTrue(policy.allowsSuggestions)
        assertTrue(policy.allowsVoiceInput)
        assertTrue(policy.allowsClipboardPaste)
    }

    @Test
    fun passwordVariationsFailClosed() {
        val variations = listOf(
            InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
        )
        variations.forEach { variation ->
            val policy = policy(InputType.TYPE_CLASS_TEXT or variation)
            assertEquals(FieldKind.PASSWORD, policy.kind)
            assertFalse(policy.allowsEditorContext)
            assertFalse(policy.allowsPersonalisation)
            assertFalse(policy.allowsSuggestions)
            assertFalse(policy.allowsVoiceInput)
            assertFalse(policy.allowsClipboardPaste)
        }
        val numericPassword = policy(
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD,
        )
        assertEquals(FieldKind.PASSWORD, numericPassword.kind)
        assertFalse(numericPassword.allowsEditorContext)
        assertFalse(numericPassword.allowsPersonalisation)
        assertFalse(numericPassword.allowsClipboardPaste)
    }

    @Test
    fun noPersonalisedLearningFlagDisablesContextAndLearningFeatures() {
        val policy = policy(
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_NORMAL,
            EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING,
        )
        assertEquals(FieldKind.TEXT, policy.kind)
        assertFalse(policy.allowsEditorContext)
        assertFalse(policy.allowsPersonalisation)
        assertFalse(policy.allowsSuggestions)
        assertFalse(policy.allowsVoiceInput)
    }

    @Test
    fun specialisedFieldsDoNotExposeEditorContextOrLearningFeatures() {
        val cases = listOf(
            (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS) to FieldKind.EMAIL,
            (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI) to FieldKind.URI,
            InputType.TYPE_CLASS_NUMBER to FieldKind.NUMBER,
            InputType.TYPE_CLASS_PHONE to FieldKind.PHONE,
            InputType.TYPE_CLASS_DATETIME to FieldKind.DATE_TIME,
        )
        cases.forEach { (inputType, expectedKind) ->
            val policy = policy(inputType)
            assertEquals(expectedKind, policy.kind)
            assertFalse(policy.allowsEditorContext)
            assertFalse(policy.allowsPersonalisation)
            assertFalse(policy.allowsSuggestions)
            assertFalse(policy.allowsVoiceInput)
        }
    }

    @Test
    fun unknownAndNullEditorsFailClosed() {
        val unknown = policy(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_FILTER)
        assertEquals(FieldKind.UNKNOWN, unknown.kind)
        assertFalse(unknown.allowsEditorContext)
        assertFalse(unknown.allowsPersonalisation)
        assertFalse(unknown.allowsSuggestions)
        assertFalse(unknown.allowsClipboardPaste)
        assertFalse(unknown.allowsEmoji)

        val nullPolicy = FieldPolicy.from(null)
        assertEquals(FieldKind.UNKNOWN, nullPolicy.kind)
        assertFalse(nullPolicy.allowsEditorContext)
        assertFalse(nullPolicy.allowsPersonalisation)
    }

    private fun policy(inputType: Int, imeOptions: Int = 0): FieldPolicy =
        FieldPolicy.from(EditorInfo().apply {
            this.inputType = inputType
            this.imeOptions = imeOptions
        })
}
