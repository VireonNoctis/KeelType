package dev.keeltype.app.features

import java.util.Locale

internal data class EmojiEntry(
    val emoji: String,
    val name: String,
    val keywords: Set<String>,
    val group: String,
)

internal object EmojiCatalog {
    private val entries = listOf(
        entry("😀", "grinning face", "smile happy", "Faces"),
        entry("😃", "grinning face with big eyes", "smile happy", "Faces"),
        entry("😄", "grinning face smiling eyes", "smile happy", "Faces"),
        entry("😁", "beaming face", "smile happy", "Faces"),
        entry("😆", "grinning squinting face", "laugh happy", "Faces"),
        entry("😅", "grinning face sweat", "nervous", "Faces"),
        entry("😂", "face tears of joy", "laugh funny", "Faces"),
        entry("🙂", "slightly smiling face", "smile", "Faces"),
        entry("🙃", "upside down face", "silly", "Faces"),
        entry("😉", "winking face", "wink", "Faces"),
        entry("😊", "smiling face with smiling eyes", "blush happy", "Faces"),
        entry("😍", "smiling face with heart eyes", "love", "Faces"),
        entry("🥰", "smiling face with hearts", "love", "Faces"),
        entry("😘", "face blowing a kiss", "love", "Faces"),
        entry("😋", "face savoring food", "yum", "Faces"),
        entry("😎", "smiling face with sunglasses", "cool", "Faces"),
        entry("🤔", "thinking face", "think question", "Faces"),
        entry("🤗", "hugging face", "hug", "Faces"),
        entry("😭", "loudly crying face", "sad tears", "Faces"),
        entry("😢", "crying face", "sad tears", "Faces"),
        entry("😴", "sleeping face", "sleep tired", "Faces"),
        entry("🥳", "partying face", "celebrate", "Faces"),
        entry("🤯", "exploding head", "shocked", "Faces"),
        entry("🙏", "folded hands", "please thanks", "Hands"),
        entry("👏", "clapping hands", "applause", "Hands"),
        entry("👍", "thumbs up", "yes good like", "Hands"),
        entry("👎", "thumbs down", "no dislike", "Hands"),
        entry("👋", "waving hand", "hello goodbye", "Hands"),
        entry("🤝", "handshake", "deal agreement", "Hands"),
        entry("👌", "ok hand", "okay", "Hands"),
        entry("✌️", "victory hand", "peace", "Hands"),
        entry("🤞", "crossed fingers", "luck", "Hands"),
        entry("💪", "flexed biceps", "strong", "Hands"),
        entry("❤️", "red heart", "love", "Hearts"),
        entry("🧡", "orange heart", "love", "Hearts"),
        entry("💛", "yellow heart", "love", "Hearts"),
        entry("💚", "green heart", "love", "Hearts"),
        entry("💙", "blue heart", "love", "Hearts"),
        entry("💜", "purple heart", "love", "Hearts"),
        entry("🖤", "black heart", "love", "Hearts"),
        entry("🤍", "white heart", "love", "Hearts"),
        entry("💔", "broken heart", "sad", "Hearts"),
        entry("💕", "two hearts", "love", "Hearts"),
        entry("💯", "hundred points", "perfect", "Objects"),
        entry("🔥", "fire", "hot", "Nature"),
        entry("⭐", "star", "favorite", "Nature"),
        entry("✨", "sparkles", "shine", "Nature"),
        entry("🌙", "crescent moon", "night", "Nature"),
        entry("☀️", "sun", "day", "Nature"),
        entry("🌈", "rainbow", "color", "Nature"),
        entry("🌸", "cherry blossom", "flower", "Nature"),
        entry("🌻", "sunflower", "flower", "Nature"),
        entry("🌹", "rose", "flower love", "Nature"),
        entry("🍀", "four leaf clover", "luck", "Nature"),
        entry("🐱", "cat face", "pet", "Animals"),
        entry("🐶", "dog face", "pet", "Animals"),
        entry("🐼", "panda", "animal", "Animals"),
        entry("🦊", "fox", "animal", "Animals"),
        entry("🐸", "frog", "animal", "Animals"),
        entry("🦋", "butterfly", "insect", "Animals"),
        entry("🐧", "penguin", "animal", "Animals"),
        entry("🦉", "owl", "bird", "Animals"),
        entry("🍎", "red apple", "fruit", "Food"),
        entry("🍓", "strawberry", "fruit", "Food"),
        entry("🍉", "watermelon", "fruit", "Food"),
        entry("🍕", "pizza", "food", "Food"),
        entry("🍔", "hamburger", "food", "Food"),
        entry("🍟", "fries", "food", "Food"),
        entry("🍩", "doughnut", "dessert", "Food"),
        entry("☕", "hot beverage", "coffee tea", "Food"),
        entry("🎂", "birthday cake", "celebrate", "Food"),
        entry("🚀", "rocket", "space", "Travel"),
        entry("✈️", "airplane", "travel", "Travel"),
        entry("🚗", "car", "travel", "Travel"),
        entry("🚲", "bicycle", "travel", "Travel"),
        entry("🏠", "house", "home", "Travel"),
        entry("📱", "mobile phone", "technology", "Objects"),
        entry("💻", "laptop", "technology", "Objects"),
        entry("🎧", "headphones", "music", "Objects"),
        entry("📚", "books", "reading", "Objects"),
        entry("✏️", "pencil", "writing", "Objects"),
        entry("🎵", "musical note", "music", "Objects"),
        entry("🎮", "video game", "gaming", "Objects"),
        entry("⚽", "soccer ball", "sport", "Activities"),
        entry("🏀", "basketball", "sport", "Activities"),
        entry("🎾", "tennis", "sport", "Activities"),
    )

    fun search(query: String, limit: Int = 48): List<EmojiEntry> {
        if (limit <= 0) return emptyList()
        val normalized = query.trim().lowercase(Locale.ROOT)
        if (normalized.isEmpty()) return entries.take(limit)
        val terms = normalized.split(Regex("\\s+")).filter(String::isNotBlank)
        return entries.asSequence()
            .filter { item ->
                val searchable = buildString {
                    append(item.name.lowercase(Locale.ROOT))
                    append(' ')
                    append(item.group.lowercase(Locale.ROOT))
                    append(' ')
                    append(item.keywords.joinToString(" ").lowercase(Locale.ROOT))
                }
                terms.all(searchable::contains)
            }
            .take(limit)
            .toList()
    }

    private fun entry(emoji: String, name: String, keywords: String, group: String) =
        EmojiEntry(emoji, name, keywords.split(' ').toSet(), group)
}
