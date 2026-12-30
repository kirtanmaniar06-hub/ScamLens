package app.scamlens.android.data.cache

import app.scamlens.android.core.AnalysisResult
import java.io.File
import java.util.UUID

/**
 * App-private encrypted file-backed cache storing each [CachedCase] as an AES-256-GCM blob.
 * Expired and corrupted entries are deleted without crashing.
 */
class EncryptedFileCaseCacheRepository(
    private val cacheDir: File,
    private val cipher: CaseCipher = AndroidKeystoreAesGcmCipher(),
    private val nowEpochMs: () -> Long = System::currentTimeMillis,
) : CaseCacheRepository {

    init {
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
    }

    override fun save(result: AnalysisResult, ttlMs: Long): CachedCase {
        require(ttlMs > 0) { "TTL must be positive." }
        val now = nowEpochMs()
        val id = UUID.randomUUID().toString()
        val record = CachedCase(
            id = id,
            createdAtEpochMs = now,
            expiresAtEpochMs = now + ttlMs,
            result = result,
        )
        val plaintext = CaseSerializer.encode(record)
        val encrypted = cipher.encrypt(plaintext)
        val target = fileForId(id)
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
        target.writeBytes(encrypted)
        return record
    }

    override fun listActive(): List<CachedCase> {
        val now = nowEpochMs()
        val files = cacheDir.listFiles { file -> file.isFile && file.name.endsWith(FILE_EXT) } ?: return emptyList()
        val active = mutableListOf<CachedCase>()
        for (file in files) {
            val decoded = readOrDeleteCorrupted(file) ?: continue
            if (decoded.expiresAtEpochMs <= now) {
                file.delete()
            } else {
                active += decoded
            }
        }
        return active.sortedByDescending { it.createdAtEpochMs }
    }

    override fun getById(id: String): CachedCase? {
        val file = fileForId(id)
        if (!file.exists()) return null
        val decoded = readOrDeleteCorrupted(file) ?: return null
        if (decoded.expiresAtEpochMs <= nowEpochMs()) {
            file.delete()
            return null
        }
        return decoded
    }

    override fun deleteAll() {
        cacheDir.listFiles()?.forEach { file ->
            if (file.isFile) file.delete()
        }
    }

    override fun purgeExpired() {
        listActive()
    }

    private fun fileForId(id: String): File {
        val sanitized = id.filter { it.isLetterOrDigit() || it == '-' || it == '_' }
        require(sanitized.isNotEmpty() && sanitized == id) { "Invalid cache entry id." }
        return File(cacheDir, "$sanitized$FILE_EXT")
    }

    private fun readOrDeleteCorrupted(file: File): CachedCase? {
        return try {
            val decrypted = cipher.decrypt(file.readBytes())
            CaseSerializer.decode(decrypted)
        } catch (_: Exception) {
            file.delete()
            null
        }
    }

    companion object {
        const val DEFAULT_DIR_NAME = "case_cache"
        private const val FILE_EXT = ".bin"
    }
}
