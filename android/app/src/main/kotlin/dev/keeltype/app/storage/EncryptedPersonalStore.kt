package dev.keeltype.app.storage

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

internal class EncryptedPersonalStore(context: Context) {
    private val applicationContext = context.applicationContext
    private val file = File(applicationContext.noBackupFilesDir, FILE_NAME)
    private val atomicFile = AtomicFile(file)

    fun load(): PersonalData = synchronized(PROCESS_LOCK) {
        loadUnlocked()
    }

    fun save(data: PersonalData) = synchronized(PROCESS_LOCK) {
        saveUnlocked(data)
    }

    fun update(transform: (PersonalData) -> PersonalData): PersonalData =
        synchronized(PROCESS_LOCK) {
            val updated = transform(loadUnlocked())
            saveUnlocked(updated)
            updated
        }

    fun clear() = synchronized(PROCESS_LOCK) {
        atomicFile.delete()
        val keyStore = androidKeyStore()
        if (keyStore.containsAlias(KEY_ALIAS)) {
            keyStore.deleteEntry(KEY_ALIAS)
        }
    }

    private fun loadUnlocked(): PersonalData {
        if (!file.exists()) return PersonalData()
        val key = existingKey()
            ?: throw GeneralSecurityException("The encryption key for personal data is unavailable")
        val encrypted = atomicFile.openRead().use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(4096)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                require(output.size() + read <= MAX_ENVELOPE_BYTES) {
                    "Encrypted personal data exceeds the storage limit"
                }
                output.write(buffer, 0, read)
            }
            output.toByteArray()
        }
        val plaintext = EncryptedRecordCodec.open(encrypted, key, RECORD_NAME)
        return PersonalDataCodec.decode(plaintext)
    }

    private fun saveUnlocked(data: PersonalData) {
        val plaintext = PersonalDataCodec.encode(data)
        val encrypted = EncryptedRecordCodec.seal(plaintext, getOrCreateKey(), RECORD_NAME)
        require(encrypted.size <= MAX_ENVELOPE_BYTES) {
            "Encrypted personal data exceeds the storage limit"
        }

        var stream: java.io.FileOutputStream? = null
        try {
            stream = atomicFile.startWrite()
            stream.write(encrypted)
            atomicFile.finishWrite(stream)
            stream = null
        } catch (error: Exception) {
            stream?.let(atomicFile::failWrite)
            throw error
        }
    }

    private fun existingKey(): SecretKey? {
        val keyStore = androidKeyStore()
        return keyStore.getKey(KEY_ALIAS, null) as? SecretKey
    }

    private fun getOrCreateKey(): SecretKey {
        existingKey()?.let { return it }
        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEY_STORE,
        )
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    private fun androidKeyStore(): KeyStore =
        KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }

    private companion object {
        val PROCESS_LOCK = Any()
        const val FILE_NAME = "keeltype-personal-v1.enc"
        const val KEY_ALIAS = "dev.keeltype.app.personal.v1"
        const val RECORD_NAME = "personal-v1"
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val MAX_ENVELOPE_BYTES = PersonalDataCodec.MAX_BYTES + 128
    }
}
