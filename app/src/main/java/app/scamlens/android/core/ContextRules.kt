package app.scamlens.android.core

import java.net.IDN
import java.net.URI
import java.util.Locale

/** Supplied by a trusted lookup for this exact entity, identifier and channel.
 * EXCLUSIVE_CONFLICT requires current exclusive ownership and excluded delegation.
 * Never construct a binding from a sender's own assertions.
 */
enum class Binding { MATCH, EXCLUSIVE_CONFLICT, UNKNOWN, UNAVAILABLE }
enum class Inspection { ANDROID_PACKAGE, OTHER, PARTIAL, MISSING }

data class BoundIdentity(val entity: String, val channel: String, val key: String, val result: Binding)

data class LinkedContext(
    val channel: String = "",
    val sender: String = "",
    val senderBinding: BoundIdentity? = null,
    val url: String = "",
    val hostBinding: BoundIdentity? = null,
    val filename: String = "",
    val inspection: Inspection = Inspection.MISSING,
)

/** Exact host bindings only. No suffix inference, DNS or redirect following. */
fun canonicalHost(url: String): String? = runCatching {
    require(url.length in 1..4096)
    val uri = URI(url)
    require(uri.scheme?.lowercase() in setOf("https", "http"))
    val authority = requireNotNull(uri.rawAuthority)
    require(authority.count { it == '@' } <= 1)
    require('%' !in authority && '\\' !in authority)
    val address = authority.substringAfterLast('@')
    if (':' in address) require(address.substringAfter(':').toIntOrNull() in 1..65535)
    val host = IDN.toASCII(address.substringBefore(':'), IDN.USE_STD3_ASCII_RULES)
        .removeSuffix(".").lowercase(Locale.ROOT)
    require(host.length in 1..253 && '.' in host && host.split('.').none { it.isBlank() })
    host
}.getOrNull()

/** Combine with UPI evidence before applying the shared verdict precedence. */
object ContextRules {
    private val official = Regex("""\bofficial\b|आधिकारिक""")
    private val advice = Regex(
        """\b(never|don't|do not|beware|report|warning|scam|if someone|not required|mat karo|kabhi|said|asked)\b|""" +
            """सावधान|शिकायत|आगाह|कभी|मत | न |["“”]""",
    )
    private val arrest = Regex("""\b(digital|video) arrest\b|(?:डिजिटल|वीडियो) गिरफ्तारी""")
    private val payment = Regex("""\b(pay|send money|paise (do|bhejo))\b|भुगतान करें|पैसे भेजें""")
    private val escape = Regex("""\b(end|cancel|avoid|stop|hatane|rokne)\b|खत्म|रोकने""")
    private val secret = Regex("""\b(otp|pin)\b|ओटीपी|पिन""")
    private val privateEntry = Regex("""\b(enter|type|privately|yourself|khud)\b|खुद|स्वयं""")
    private val disclose = Regex(
        """\b(tell|send|share|give|read|forward)\b.{0,45}\b(me|us|agent|support|officer)\b|""" +
            """\b(mujhe|agent ko)\b.{0,40}\b(batao|bolo|bhejo)\b|(?:मुझे|एजेंट को).{0,40}(?:बताएं|भेजें)""",
    )
    private val pressure = Regex("""\b(immediately|right now|abhi)\b|तुरंत""")
    private val consequence = Regex("""\b(expires|blocked|suspended|band hoga)\b|बंद होगी""")
    private val document = Regex("""\b(pdf|document|receipt|invoice|statement)\b|पीडीएफ|दस्तावेज|रसीद|बिल""")
    private val packageLabel = Regex("""\b(apk|installer|android app)\b|एपीके""")

    /** Turn bound observations into evidence. Conflict codes never come from message text. */
    fun evidenceFor(claim: Claim, context: LinkedContext): Evidence {
        val text = claim.summary.lowercase()
        val signals = mutableListOf<EvaluationSignal>()
        fun caution(reason: String) { signals += EvaluationSignal(SignalKind.CAUTION, reason) }
        fun check(binding: BoundIdentity?, channel: String, key: String, ambiguous: Boolean) {
            if (key.isBlank() || claim.claimedEntity.isNullOrBlank()) return
            if (binding == null || binding.key != key || binding.entity != claim.claimedEntity ||
                binding.channel != channel || ambiguous) {
                caution("The identity could not be bound to the exact sender or destination.")
                return
            }
            when (binding.result) {
                Binding.MATCH -> if (!advice.containsMatchIn(text)) signals += EvaluationSignal(SignalKind.OFFICIAL_MATCH,
                    "Only the checked identifier matches a current assignment.")
                Binding.UNKNOWN -> caution("Verify the sender or destination independently.")
                Binding.EXCLUSIVE_CONFLICT -> if (!official.containsMatchIn(text) || advice.containsMatchIn(text))
                    caution("The claimed relationship is unclear.")
                Binding.UNAVAILABLE -> Unit
            }
        }
        with(context) {
            check(senderBinding, channel, sender, channel !in setOf("sms", "email"))
            if (url.isNotBlank()) {
                val host = canonicalHost(url)
                if (host == null || claim.claimedEntity.isNullOrBlank()) caution("Could not verify the destination.")
                else check(hostBinding, "host", host, !url.startsWith("https://", true) ||
                    URI(url).rawUserInfo != null || URI(url).port !in setOf(-1, 443) ||
                    URI(url).rawAuthority.any { it.code > 127 })
            }
            if (inspection == Inspection.PARTIAL || filename.endsWith(".pdf.apk", true))
                caution("The attachment needs independent verification.")
        }
        if (!advice.containsMatchIn(text) && pressure.containsMatchIn(text) && consequence.containsMatchIn(text))
            caution("The message pressures you to act immediately.")
        return Evidence(signals = signals)
    }

    fun rulesFor(context: LinkedContext): List<ContradictionRule> =
        listOf(RuleId.C1, RuleId.C2, RuleId.C5, RuleId.C6).map { family ->
            object : ContradictionRule {
                override val id = family
                override fun evaluate(claim: Claim, evidence: List<Evidence>) =
                    conflicts(family, claim, context)
            }
        }

    private fun conflicts(family: RuleId, claim: Claim, context: LinkedContext): List<Contradiction> = buildList {
        val text = claim.summary.lowercase()
        if (advice.containsMatchIn(text)) return@buildList
        fun conflict(rule: RuleId, fact: String, reason: String) {
            add(Contradiction(rule, claim.summary, fact, reason))
        }
        fun incompatible(binding: BoundIdentity?, channel: String, key: String?): Boolean =
            !key.isNullOrBlank() && !claim.claimedEntity.isNullOrBlank() &&
                binding == BoundIdentity(claim.claimedEntity, channel, key, Binding.EXCLUSIVE_CONFLICT)
        with(context) {
            if (official.containsMatchIn(text)) {
                if (family == RuleId.C1 && channel in setOf("sms", "email") && incompatible(senderBinding, channel, sender))
                    conflict(RuleId.C1, "Incompatible sender assignment", "The official sender claim conflicts with the registry.")
                if (family == RuleId.C2 && incompatible(hostBinding, "host", canonicalHost(url)))
                    conflict(RuleId.C2, "Unrelated destination owner", "The destination is controlled by an unrelated party.")
            }
            if (family == RuleId.C5 && arrest.containsMatchIn(text) && payment.containsMatchIn(text) && escape.containsMatchIn(text))
                conflict(RuleId.C5, "Payment demanded to end a remote arrest", "Verify any legal notice independently.")
            if (family == RuleId.C5 && secret.containsMatchIn(text) &&
                disclose.containsMatchIn(text) && !privateEntry.containsMatchIn(text))
                conflict(RuleId.C5, "Disclosure requested", "Do not dictate or send a PIN or OTP to another person.")
            if (family == RuleId.C6 && inspection == Inspection.ANDROID_PACKAGE && document.containsMatchIn(text) &&
                !packageLabel.containsMatchIn(text))
                conflict(RuleId.C6, "Static inspection found an Android package", "A document should not install an app.")
        }
    }
}
