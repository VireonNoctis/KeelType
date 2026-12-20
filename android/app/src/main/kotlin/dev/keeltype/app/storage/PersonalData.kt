package dev.keeltype.app.storage

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.nio.charset.StandardCharsets
import java.util.Locale

internal data class KeyboardPreferences(
    val layout: String = "QWERTY",
    val numberRow: Boolean = false,
)

internal data class PersonalData(
    val dictionaryWords: Set<String> = emptySet(),
    val snippets: Map<String, String> = emptyMap(),
    val keyboardPreferences: KeyboardPreferences = KeyboardPreferences(),
)

internal object PersonalDataCodec {
    const val VERSION = 1
    const val MAX_BYTES = 256 * 1024
    private const val MAX_WORDS = 2_000
    private const val MAX_SNIPPETS = 128
    private const val MAX_WORD_LENGTH = 48
    private const val MAX_SHORTCUT_LENGTH = 24
    private const val MAX_SNIPPET_LENGTH = 512
    private val layouts = setOf("QWERTY", "QWERTZ", "AZERTY")

    fun encode(data: PersonalData): ByteArray {
        require(data.dictionaryWords.size <= MAX_WORDS) { "Too many personal words" }
        require(data.snippets.size <= MAX_SNIPPETS) { "Too many snippets" }
        require(data.keyboardPreferences.layout in layouts) { "Unsupported keyboard layout" }

        val output = ByteArrayOutputStream()
        DataOutputStream(output).use { stream ->
            stream.writeInt(VERSION)
            stream.writeInt(data.dictionaryWords.size)
            data.dictionaryWords.sorted().forEach { word ->
                validateWord(word)
                writeString(stream, word, MAX_WORD_LENGTH)
            }
            stream.writeInt(data.snippets.size)
            data.snippets.toSortedMap().forEach { (shortcut, expansion) ->
                validateShortcut(shortcut)
                require(expansion.isNotBlank() && expansion.length <= MAX_SNIPPET_LENGTH) {
                    "Invalid snippet expansion"
                }
                writeString(stream, shortcut, MAX_SHORTCUT_LENGTH)
                writeString(stream, expansion, MAX_SNIPPET_LENGTH)
            }
            writeString(stream, data.keyboardPreferences.layout, 8)
            stream.writeBoolean(data.keyboardPreferences.numberRow)
        }

        return output.toByteArray().also {
            require(it.size <= MAX_BYTES) { "Personal data exceeds the storage limit" }
        }
    }

    fun decode(encoded: ByteArray): PersonalData {
        require(encoded.size <= MAX_BYTES) { "Personal data exceeds the storage limit" }
        DataInputStream(ByteArrayInputStream(encoded)).use { stream ->
            require(stream.readInt() == VERSION) { "Unsupported personal data version" }

            val wordCount = stream.readInt()
            require(wordCount in 0..MAX_WORDS) { "Invalid personal word count" }
            val words = LinkedHashSet<String>(wordCount)
            repeat(wordCount) {
                val word = readString(stream, MAX_WORD_LENGTH)
                validateWord(word)
                require(words.add(word)) { "Duplicate personal word" }
            }

            val snippetCount = stream.readInt()
            require(snippetCount in 0..MAX_SNIPPETS) { "Invalid snippet count" }
            val snippets = LinkedHashMap<String, String>(snippetCount)
            repeat(snippetCount) {
                val shortcut = readString(stream, MAX_SHORTCUT_LENGTH)
                val expansion = readString(stream, MAX_SNIPPET_LENGTH)
                validateShortcut(shortcut)
                require(expansion.isNotBlank() && expansion.length <= MAX_SNIPPET_LENGTH) {
                    "Invalid snippet expansion"
                }
                require(snippets.put(shortcut, expansion) == null) { "Duplicate snippet shortcut" }
            }

            val layout = readString(stream, 8)
            require(layout in layouts) { "Unsupported keyboard layout" }
            val numberRow = stream.readBoolean()
            require(stream.available() == 0) { "Unexpected trailing personal data" }

            return PersonalData(
                dictionaryWords = words,
                snippets = snippets,
                keyboardPreferences = KeyboardPreferences(layout, numberRow),
            )
        }
    }

    private fun validateWord(word: String) {
        require(word.isNotBlank() && word.length <= MAX_WORD_LENGTH)
        require(word == word.lowercase(Locale.ROOT))
        var previousWasLetter = false
        var offset = 0
        while (offset < word.length) {
            val codePoint = word.codePointAt(offset)
            val type = Character.getType(codePoint)
            val isLetter = Character.isLetter(codePoint)
            val isMark = type == Character.NON_SPACING_MARK.toInt() ||
                type == Character.COMBINING_SPACING_MARK.toInt() ||
                type == Character.ENCLOSING_MARK.toInt()
            val isJoiner = (codePoint == '\''.code || codePoint == '-'.code) && previousWasLetter
            require(isLetter || isMark || isJoiner) { "Invalid personal dictionary word" }
            previousWasLetter = isLetter || isMark
            offset += Character.charCount(codePoint)
        }
        require(previousWasLetter && Character.isLetter(word.codePointAt(0))) {
            "A word must start and end with a letter"
        }
    }

    private fun validateShortcut(shortcut: String) {
        require(shortcut.length in 1..MAX_SHORTCUT_LENGTH)
        require(shortcut == shortcut.lowercase(Locale.ROOT))
        require(shortcut.all { it.isLetterOrDigit() || it == '.' || it == '_' || it == '-' }) {
            "Invalid snippet shortcut"
        }
    }

    private fun writeString(stream: DataOutputStream, value: String, maxLength: Int) {
        val bytes = value.toByteArray(StandardCharsets.UTF_8)
        require(bytes.isNotEmpty() && bytes.size <= maxLength * 4)
        stream.writeInt(bytes.size)
        stream.write(bytes)
    }

    private fun readString(stream: DataInputStream, maxLength: Int): String {
        val byteCount = stream.readInt()
        require(byteCount in 1..(maxLength * 4)) { "Invalid personal data string length" }
        val bytes = ByteArray(byteCount)
        stream.readFully(bytes)
        val decoded = String(bytes, StandardCharsets.UTF_8)
        require(decoded.toByteArray(StandardCharsets.UTF_8).contentEquals(bytes)) {
            "Invalid UTF-8 in personal data"
        }
        require(decoded.length <= maxLength)
        return decoded
    }
}
