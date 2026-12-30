package app.scamlens.android.data.cache

import app.scamlens.android.core.AnalysisResult

data class CachedCase(
    val id: String,
    val createdAtEpochMs: Long,
    val expiresAtEpochMs: Long,
    val result: AnalysisResult,
)
