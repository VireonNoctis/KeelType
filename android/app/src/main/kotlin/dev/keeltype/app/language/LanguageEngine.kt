package dev.keeltype.app.language

import java.io.BufferedReader
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

internal data class DictionaryEntry(val word: String, val rank: Int)

internal data class WordCandidate(
    val word: String,
    val score: Int,
    val personal: Boolean = false,
)

internal data class TrailingWord(val value: String, val codePointCount: Int)

internal object WordTokenizer {
    fun trailingWord(text: String): TrailingWord? {
        if (text.isEmpty()) return null
        val end = text.length
        var start = end
        var sawLetter = false

        while (start > 0) {
            val codePoint = text.codePointBefore(start)
            val type = Character.getType(codePoint)
            val isLetter = Character.isLetter(codePoint)
            val isMark = type == Character.NON_SPACING_MARK.toInt() ||
                type == Character.COMBINING_SPACING_MARK.toInt() ||
                type == Character.ENCLOSING_MARK.toInt()
            val isApostrophe = codePoint == '\''.code || codePoint == 0x2019
            val previousStart = start - Character.charCount(codePoint)

            when {
                isLetter || isMark -> {
                    sawLetter = true
                    start = previousStart
                }
                isApostrophe && sawLetter && previousStart > 0 &&
                    Character.isLetter(text.codePointBefore(previousStart)) -> {
                    start = previousStart
                }
                else -> break
            }
        }

        if (!sawLetter || start == end) return null
        val value = text.substring(start, end)
        return TrailingWord(value, value.codePointCount(0, value.length))
    }
}

internal class LanguageEngine private constructor(entries: Collection<DictionaryEntry>) {
    private val entries = entries.associateBy { it.word }
    private val byFirstLetter = this.entries.values.groupBy { it.word.first() }

    fun contains(word: String, personalWords: Set<String> = emptySet()): Boolean =
        word.lowercase(Locale.ROOT) in entries || word.lowercase(Locale.ROOT) in personalWords

    fun candidates(
        token: String,
        personalWords: Set<String> = emptySet(),
        limit: Int = 5,
    ): List<WordCandidate> {
        if (token.length < 2 || limit <= 0) return emptyList()
        val normalized = token.lowercase(Locale.ROOT)
        val pool = byFirstLetter[normalized.first()].orEmpty()
        val results = LinkedHashMap<String, WordCandidate>()

        pool.asSequence()
            .filter { it.word.startsWith(normalized) && it.word != normalized }
            .sortedByDescending { it.rank }
            .take(limit * 3)
            .forEach { entry ->
                results[entry.word] = WordCandidate(entry.word, score = 10_000 + entry.rank)
            }

        personalWords.asSequence()
            .map { it.lowercase(Locale.ROOT) }
            .filter { it.startsWith(normalized) && it != normalized }
            .distinct()
            .take(limit)
            .forEach { word ->
                results.putIfAbsent(word, WordCandidate(word, 20_000, personal = true))
            }

        if (results.isEmpty() && normalized.length >= 3) {
            val maxDistance = if (normalized.length >= 6) 2 else 1
            pool.asSequence()
                .map { entry -> entry to editDistanceWithin(normalized, entry.word, maxDistance) }
                .filter { it.second in 1..maxDistance }
                .sortedWith(
                    compareBy<Pair<DictionaryEntry, Int>> { it.second }
                        .thenByDescending { it.first.rank },
                )
                .take(limit)
                .forEach { (entry, distance) ->
                    results[entry.word] = WordCandidate(
                        entry.word,
                        score = 5_000 - (distance * 1_000) + entry.rank,
                    )
                }
        }

        return results.values.sortedByDescending { it.score }.take(limit)
    }

    fun swipeCandidate(path: String, personalWords: Set<String> = emptySet()): WordCandidate? {
        val normalizedPath = path.filter(Char::isLetter).lowercase(Locale.ROOT)
        if (normalizedPath.length < 3) return null
        val maxDistance = when (normalizedPath.length) {
            in 3..5 -> 1
            in 6..8 -> 2
            else -> 3
        }
        val scored = ArrayList<WordCandidate>()
        entries.values.forEach { entry ->
            if (abs(entry.word.length - normalizedPath.length) > 2) return@forEach
            val distance = editDistanceWithin(normalizedPath, entry.word, maxDistance)
            if (distance in 1..maxDistance) {
                scored += WordCandidate(
                    entry.word,
                    score = 5_000 - (distance * 1_000) + (entry.rank / 100),
                )
            }
        }
        personalWords.forEach { word ->
            val normalized = word.lowercase(Locale.ROOT)
            if (abs(normalized.length - normalizedPath.length) > 2) return@forEach
            val distance = editDistanceWithin(normalizedPath, normalized, maxDistance)
            if (distance in 1..maxDistance) {
                scored += WordCandidate(normalized, score = 6_000 - (distance * 1_000), personal = true)
            }
        }
        return scored.maxByOrNull { it.score }
    }

    private fun editDistanceWithin(source: String, target: String, maximum: Int): Int {
        if (abs(source.length - target.length) > maximum) return maximum + 1
        var previous = IntArray(target.length + 1) { it }
        var current = IntArray(target.length + 1)
        for (i in source.indices) {
            current[0] = i + 1
            var rowMinimum = current[0]
            for (j in target.indices) {
                val substitution = previous[j] + if (source[i] == target[j]) 0 else 1
                val insertion = current[j] + 1
                val deletion = previous[j + 1] + 1
                current[j + 1] = minOf(substitution, insertion, deletion)
                rowMinimum = minOf(rowMinimum, current[j + 1])
            }
            if (rowMinimum > maximum) return maximum + 1
            val swap = previous
            previous = current
            current = swap
        }
        return previous[target.length]
    }

    companion object {
        private const val MAX_ENTRIES = 8_000
        private val wordPattern = Regex("[\\p{L}][\\p{L}\\p{M}'’\\-]{0,47}")

        fun load(reader: BufferedReader): LanguageEngine {
            val entries = ArrayList<DictionaryEntry>()
            val seen = HashSet<String>()
            reader.useLines { lines ->
                lines.forEach { raw ->
                    if (raw.isBlank() || raw.startsWith("#")) return@forEach
                    require(entries.size < MAX_ENTRIES) { "Language pack contains too many entries" }
                    require(raw.length <= 64) { "Invalid language pack row size" }
                    val fields = raw.split('\t')
                    require(fields.size == 2) { "Invalid language pack row" }
                    val word = fields[0]
                    require(word == word.lowercase(Locale.ROOT) && wordPattern.matches(word)) {
                        "Invalid dictionary word"
                    }
                    val rank = fields[1].toIntOrNull()
                        ?: throw IllegalArgumentException("Invalid dictionary rank")
                    require(rank in 1..100_000) { "Dictionary rank is out of range" }
                    require(seen.add(word)) { "Duplicate dictionary word" }
                    entries += DictionaryEntry(word, rank)
                }
            }
            require(entries.isNotEmpty()) { "Language pack is empty" }
            return LanguageEngine(entries)
        }
    }
}
