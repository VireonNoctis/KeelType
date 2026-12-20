package dev.keeltype.app.language

import java.io.BufferedReader
import java.io.StringReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageEngineTest {
    private val engine = LanguageEngine.load(
        BufferedReader(
            StringReader(
                "hello\t100\nhelp\t90\nheld\t80\nworld\t95\nword\t85\nthere\t70\n",
            ),
        ),
    )

    @Test
    fun prefixCandidatesAreFrequencyRanked() {
        assertEquals(listOf("hello", "help", "held"), engine.candidates("hel").map { it.word })
    }

    @Test
    fun personalWordsAreIncludedWithoutPersistingEditorText() {
        val candidates = engine.candidates("he", setOf("heya", "hello"))
        assertTrue(candidates.any { it.word == "heya" && it.personal })
    }

    @Test
    fun boundedEditDistanceFindsConservativeCorrections() {
        assertTrue(engine.candidates("hellp").any { it.word == "hello" })
    }

    @Test
    fun tokenizerPreservesUnicodeAndApostrophes() {
        val token = WordTokenizer.trailingWord("Meet at café, don't stop")!!
        assertEquals("stop", token.value)
        val apostrophe = WordTokenizer.trailingWord("don't")!!
        assertEquals("don't", apostrophe.value)
        val combining = WordTokenizer.trailingWord("cafe\u0301")!!
        assertEquals("cafe\u0301", combining.value)
    }

    @Test
    fun swipeCandidateRequiresARecognisedLocalWord() {
        assertEquals("hello", engine.swipeCandidate("helo")?.word)
        assertNull(engine.swipeCandidate("zzzzzz"))
    }
}
