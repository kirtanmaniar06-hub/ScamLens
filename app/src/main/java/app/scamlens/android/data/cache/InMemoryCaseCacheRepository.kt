package app.scamlens.android.data.cache

import app.scamlens.android.core.AnalysisResult
import java.util.UUID

/**
 * In-memory fake implementation of [CaseCacheRepository] for tests and previews.
 */
class InMemoryCaseCacheRepository(
    private val nowEpochMs: () -> Long = System::currentTimeMillis,
) : CaseCacheRepository {

    private val entries = linkedMapOf<String, CachedCase>()

    override fun save(result: AnalysisResult, ttlMs: Long): CachedCase {
        require(ttlMs > 0) { "TTL must be positive." }
        val now = nowEpochMs()
        val record = CachedCase(
            id = UUID.randomUUID().toString(),
            createdAtEpochMs = now,
            expiresAtEpochMs = now + ttlMs,
            result = result,
        )
        entries[record.id] = record
        return record
    }

    override fun listActive(): List<CachedCase> {
        purgeExpired()
        return entries.values.sortedByDescending { it.createdAtEpochMs }
    }

    override fun getById(id: String): CachedCase? {
        purgeExpired()
        return entries[id]
    }

    override fun deleteAll() {
        entries.clear()
    }

    override fun purgeExpired() {
        val now = nowEpochMs()
        entries.entries.removeIf { it.value.expiresAtEpochMs <= now }
    }
}
