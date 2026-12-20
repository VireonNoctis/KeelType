package dev.keeltype.app.storage

import java.io.ByteArrayOutputStream
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal object EncryptedRecordCodec {
    private val magic = byteArrayOf(0x4b, 0x54, 0x50, 0x31)
    private const val VERSION: Byte = 1
    private const val NONCE_BYTES = 12
    private const val TAG_BITS = 128
    private const val TAG_BYTES = TAG_BITS / 8
    private const val HEADER_BYTES = 4 + 1 + NONCE_BYTES
    private const val MAX_PLAINTEXT_BYTES = PersonalDataCodec.MAX_BYTES

    fun seal(
        plaintext: ByteArray,
        key: SecretKey,
        recordName: String,
    ): ByteArray {
        require(plaintext.size <= MAX_PLAINTEXT_BYTES) { "Record exceeds the storage limit" }
        validateRecordName(recordName)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val nonce = requireNotNull(cipher.iv) { "The crypto provider did not generate a nonce" }
        require(nonce.size == NONCE_BYTES) { "The crypto provider returned an unsupported nonce size" }
        cipher.updateAAD(associatedData(recordName))
        val encrypted = cipher.doFinal(plaintext)

        return ByteArrayOutputStream(HEADER_BYTES + encrypted.size).apply {
            write(magic)
            write(VERSION.toInt())
            write(nonce)
            write(encrypted)
        }.toByteArray()
    }

    fun open(envelope: ByteArray, key: SecretKey, recordName: String): ByteArray {
        validateRecordName(recordName)
        require(envelope.size in (HEADER_BYTES + TAG_BYTES)..(HEADER_BYTES + MAX_PLAINTEXT_BYTES + TAG_BYTES)) {
            "Invalid encrypted record size"
        }
        require(envelope.copyOfRange(0, magic.size).contentEquals(magic)) {
            "Unknown encrypted record format"
        }
        require(envelope[4] == VERSION) { "Unsupported encrypted record version" }

        val nonce = envelope.copyOfRange(5, HEADER_BYTES)
        val ciphertext = envelope.copyOfRange(HEADER_BYTES, envelope.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, nonce))
        cipher.updateAAD(associatedData(recordName))
        return cipher.doFinal(ciphertext)
    }

    private fun associatedData(recordName: String): ByteArray =
        "dev.keeltype.app|personal-store|$VERSION|$recordName".toByteArray(Charsets.UTF_8)

    private fun validateRecordName(recordName: String) {
        require(recordName.matches(Regex("[a-z][a-z0-9.-]{0,47}"))) {
            "Invalid encrypted record identifier"
        }
    }
}
