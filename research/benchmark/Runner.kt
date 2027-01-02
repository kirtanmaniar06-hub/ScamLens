package app.scamlens.benchmark

import app.scamlens.android.core.*
import app.scamlens.android.core.upi.*
import java.util.Base64

/** No labels, expected rules or reviewer annotations are passed to the engine. */
// Synthetic adapters stay outside the app. Bind supplied lookups to exact fixture identifiers.
private fun simulated(message: String, fields: List<String>): Pair<Claim, LinkedContext> {
    val (channel, sender, registry, url, host) = fields
    val (authority, filename, inspected) = fields.drop(5)
    val entity = when {
        Regex("""\bbank a\b|बैंक ए""").containsMatchIn(message.lowercase()) -> "Bank A"
        Regex("""\b(government|sarkari) office a\b|सरकारी कार्यालय ए""").containsMatchIn(message.lowercase()) -> "Office A"
        else -> null
    }
    val senderStatus = when (registry) {
        "current_match", "current_promo_match", "authorised_delegate" -> Binding.MATCH
        "exclusive_other", "exclusive_incompatible_use" -> Binding.EXCLUSIVE_CONFLICT
        "expired", "unavailable", "" -> Binding.UNAVAILABLE
        else -> Binding.UNKNOWN
    }
    val hostStatus = when (authority) {
        "current_match", "verified_delegate", "approved_subdomain" -> Binding.MATCH
        "exclusive_unrelated" -> Binding.EXCLUSIVE_CONFLICT
        else -> Binding.UNKNOWN
    }
    val inspection = when (inspected) {
        "APK" -> Inspection.ANDROID_PACKAGE
        "preview_only", "truncated" -> Inspection.PARTIAL
        "PDF", "ZIP" -> Inspection.OTHER
        else -> Inspection.MISSING
    }
    return Claim(message, claimedEntity = entity) to LinkedContext(
        channel, sender, entity?.let { BoundIdentity(it, channel, sender, senderStatus) },
        url, entity?.let { BoundIdentity(it, "host", host, hostStatus) }, filename, inspection,
    )
}

fun main() {
    val payments = listOf(C3PaymentDirectionRule(), C4HiddenMandateRule())
    fun decode(s: String) = String(Base64.getDecoder().decode(s),Charsets.UTF_8)
    System.`in`.bufferedReader().forEachLine { line ->
        val columns = line.split('\t')
        require(columns.size == 12)
        val (id, mode, text, raw) = columns
        require(id.matches(Regex("[A-Za-z0-9_-]{1,80}")))
        val uri = decode(raw)
        require(mode == "simulation" || mode == "upi")
        val start = System.nanoTime()
        val (claim, context) = if (mode == "simulation") simulated(decode(text), columns.drop(4).map(::decode))
            else Claim(decode(text)) to null
        val extra = context?.let(ContextRules::rulesFor).orEmpty()
        val engine = VerdictEvaluator(payments + extra)
        val parsed = if (uri.isEmpty()) null else UpiUriParser.parse(uri)
        val evidence = listOfNotNull(parsed?.evaluationEvidence(), context?.let { ContextRules.evidenceFor(claim, it) })
        val result = engine.evaluate(claim,evidence)
        val elapsed = System.nanoTime() - start
        val status = when(parsed) {
            null -> "missing"
            is UpiParseResult.Success -> "parsed"
            is UpiParseResult.Failure -> "rejected"
        }
        val rules = result.contradictions.map { it.ruleId.name }.distinct().sorted().joinToString(",")
        println(listOf(id,result.verdict.name,status,elapsed,rules).joinToString("\t"))
    }
}
