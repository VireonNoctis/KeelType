package dev.keeltype.app.storage

import java.security.GeneralSecurityException
import javax.crypto.KeyGenerator
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class EncryptedRecordCodecTest {
    private val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()

    @Test
    fun encryptsAndAuthenticatesPayload() {
        val plaintext = "private personal dictionary".toByteArray()
        val encrypted = EncryptedRecordCodec.seal(plaintext, key, "personal-v1")

        assertNotEquals(String(encrypted), String(plaintext))
        assertArrayEquals(plaintext, EncryptedRecordCodec.open(encrypted, key, "personal-v1"))
    }

    @Test(expected = GeneralSecurityException::class)
    fun associatedDataPreventsRecordSubstitution() {
        val encrypted = EncryptedRecordCodec.seal(byteArrayOf(1, 2, 3), key, "personal-v1")
        EncryptedRecordCodec.open(encrypted, key, "preferences-v1")
    }

    @Test(expected = GeneralSecurityException::class)
    fun detectsCiphertextTampering() {
        val encrypted = EncryptedRecordCodec.seal(byteArrayOf(1, 2, 3, 4), key, "personal-v1")
        encrypted[encrypted.lastIndex] = (encrypted.last() + 1).toByte()
        EncryptedRecordCodec.open(encrypted, key, "personal-v1")
    }

    @Test
    fun generatesFreshNonceForEachWrite() {
        val first = EncryptedRecordCodec.seal(byteArrayOf(1), key, "personal-v1")
        val second = EncryptedRecordCodec.seal(byteArrayOf(1), key, "personal-v1")
        assertNotEquals(first.copyOfRange(5, 17).toList(), second.copyOfRange(5, 17).toList())
    }
}
