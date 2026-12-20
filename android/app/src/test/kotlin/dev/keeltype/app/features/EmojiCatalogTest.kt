package dev.keeltype.app.features

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmojiCatalogTest {
    @Test
    fun searchesOnlyLocalEmojiMetadata() {
        assertEquals("❤️", EmojiCatalog.search("red heart").first().emoji)
        assertTrue(EmojiCatalog.search("animal fox").any { it.emoji == "🦊" })
    }

    @Test
    fun emptySearchHasBoundedResults() {
        assertEquals(48, EmojiCatalog.search("").size)
    }
}
