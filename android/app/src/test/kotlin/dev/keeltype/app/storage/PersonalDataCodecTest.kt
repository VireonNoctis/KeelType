package dev.keeltype.app.storage

import org.junit.Assert.assertEquals
import org.junit.Test

class PersonalDataCodecTest {
    @Test
    fun roundTripsPersonalWordsSnippetsAndPreferences() {
        val expected = PersonalData(
            dictionaryWords = setOf("keeltype", "café", "don't"),
            snippets = mapOf("addr" to "Line one\nLine two", "sig" to "Regards"),
            keyboardPreferences = KeyboardPreferences("AZERTY", true),
        )

        assertEquals(expected, PersonalDataCodec.decode(PersonalDataCodec.encode(expected)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnsupportedLayout() {
        PersonalDataCodec.encode(
            PersonalData(keyboardPreferences = KeyboardPreferences("DVORAK", false)),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidSnippetShortcut() {
        PersonalDataCodec.encode(PersonalData(snippets = mapOf("bad key" to "Expansion")))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsTrailingBytes() {
        val encoded = PersonalDataCodec.encode(PersonalData()).plus(0)
        PersonalDataCodec.decode(encoded)
    }
}
