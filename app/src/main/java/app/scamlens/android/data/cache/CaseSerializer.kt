package app.scamlens.android.data.cache

import app.scamlens.android.core.AnalysisResult
import app.scamlens.android.core.ArtifactType
import app.scamlens.android.core.Claim
import app.scamlens.android.core.Contradiction
import app.scamlens.android.core.EvaluationSignal
import app.scamlens.android.core.Evidence
import app.scamlens.android.core.PaymentDirection
import app.scamlens.android.core.RuleId
import app.scamlens.android.core.SignalKind
import app.scamlens.android.core.Verdict
import java.nio.charset.StandardCharsets
import java.util.Base64

/**
 * Deterministic, dependency-free serializer for [CachedCase] payloads.
 * All variable string fields are Base64-encoded so delimiters can never inject structure.
 */
object CaseSerializer {
    private const val HEADER = "SLCC|v1"

    fun encode(caseRecord: CachedCase): ByteArray {
        val lines = mutableListOf<String>()
        lines += HEADER
        lines += listOf(
            "META",
            enc(caseRecord.id),
            caseRecord.createdAtEpochMs.toString(),
            caseRecord.expiresAtEpochMs.toString(),
            caseRecord.result.verdict.name,
            enc(caseRecord.result.saferNextStep),
        ).joinToString("|")

        val claim = caseRecord.result.claim
        lines += listOf(
            "CLAIM",
            enc(claim.summary),
            encOpt(claim.claimedEntity),
            encOpt(claim.claimedAction),
            claim.claimedChannel?.name.orEmpty(),
        ).joinToString("|")

        caseRecord.result.evidence.forEach { ev ->
            val signalEncoded = ev.signals.joinToString(",") { "${it.kind.name}:${enc(it.reason)}" }
            lines += listOf(
                "EV",
                encOpt(ev.sender),
                encOpt(ev.domain),
                ev.paymentDirection?.name.orEmpty(),
                encOpt(ev.amountInr),
                encOpt(ev.recipient),
                encOpt(ev.mandate),
                ev.artifactType?.name.orEmpty(),
                signalEncoded,
            ).joinToString("|")
        }

        caseRecord.result.contradictions.forEach { c ->
            lines += listOf(
                "CT",
                c.ruleId.name,
                enc(c.claimSide),
                enc(c.evidenceSide),
                enc(c.explanation),
            ).joinToString("|")
        }

        return lines.joinToString("\n").toByteArray(StandardCharsets.UTF_8)
    }

    fun decode(bytes: ByteArray): CachedCase {
        val text = bytes.toString(StandardCharsets.UTF_8)
        val lines = text.split('\n').filter { it.isNotEmpty() }
        require(lines.size >= 3 && lines[0] == HEADER) { "Invalid cached case header." }

        val meta = lines[1].split('|')
        require(meta.size == 6 && meta[0] == "META") { "Invalid META record." }
        val id = dec(meta[1])
        val createdAt = meta[2].toLong()
        val expiresAt = meta[3].toLong()
        val verdict = Verdict.valueOf(meta[4])
        val saferNextStep = dec(meta[5])

        val claimParts = lines[2].split('|')
        require(claimParts.size == 5 && claimParts[0] == "CLAIM") { "Invalid CLAIM record." }
        val claim = Claim(
            summary = dec(claimParts[1]),
            claimedEntity = decOpt(claimParts[2]),
            claimedAction = decOpt(claimParts[3]),
            claimedChannel = claimParts[4].takeIf { it.isNotEmpty() }?.let { ArtifactType.valueOf(it) },
        )

        val evidenceList = mutableListOf<Evidence>()
        val contradictions = mutableListOf<Contradiction>()

        for (i in 3 until lines.size) {
            val parts = lines[i].split('|')
            when (parts[0]) {
                "EV" -> {
                    require(parts.size == 9) { "Invalid EV record." }
                    val signals = if (parts[8].isEmpty()) {
                        emptyList()
                    } else {
                        parts[8].split(',').map { token ->
                            val colon = token.indexOf(':')
                            require(colon > 0) { "Invalid signal token." }
                            EvaluationSignal(
                                kind = SignalKind.valueOf(token.substring(0, colon)),
                                reason = dec(token.substring(colon + 1)),
                            )
                        }
                    }
                    evidenceList += Evidence(
                        sender = decOpt(parts[1]),
                        domain = decOpt(parts[2]),
                        paymentDirection = parts[3].takeIf { it.isNotEmpty() }?.let { PaymentDirection.valueOf(it) },
                        amountInr = decOpt(parts[4]),
                        recipient = decOpt(parts[5]),
                        mandate = decOpt(parts[6]),
                        artifactType = parts[7].takeIf { it.isNotEmpty() }?.let { ArtifactType.valueOf(it) },
                        signals = signals,
                    )
                }
                "CT" -> {
                    require(parts.size == 5) { "Invalid CT record." }
                    contradictions += Contradiction(
                        ruleId = RuleId.valueOf(parts[1]),
                        claimSide = dec(parts[2]),
                        evidenceSide = dec(parts[3]),
                        explanation = dec(parts[4]),
                    )
                }
                else -> throw IllegalArgumentException("Unknown cached case record tag: ${parts[0]}")
            }
        }

        return CachedCase(
            id = id,
            createdAtEpochMs = createdAt,
            expiresAtEpochMs = expiresAt,
            result = AnalysisResult(
                verdict = verdict,
                claim = claim,
                evidence = evidenceList,
                contradictions = contradictions,
                saferNextStep = saferNextStep,
            ),
        )
    }

    private fun enc(value: String): String =
        Base64.getUrlEncoder().withoutPadding().encodeToString(value.toByteArray(StandardCharsets.UTF_8))

    private fun encOpt(value: String?): String = value?.let(::enc).orEmpty()

    private fun dec(encoded: String): String =
        String(Base64.getUrlDecoder().decode(encoded), StandardCharsets.UTF_8)

    private fun decOpt(encoded: String): String? = encoded.takeIf { it.isNotEmpty() }?.let(::dec)
}
