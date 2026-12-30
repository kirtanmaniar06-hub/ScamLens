package app.scamlens.android.data.cache

import app.scamlens.android.core.AnalysisResult

/**
 * Local-only ephemeral cache for [AnalysisResult] records.
 * Default TTL is 24 hours per docs/FEATURE-SPECS.md.
 */
interface CaseCacheRepository {
    fun save(result: AnalysisResult, ttlMs: Long = DEFAULT_TTL_MS): CachedCase
    fun listActive(): List<CachedCase>
    fun getById(id: String): CachedCase?
    fun deleteAll()
    fun purgeExpired()

    companion object {
        const val DEFAULT_TTL_MS: Long = 24L * 60L * 60L * 1000L
    }
}
