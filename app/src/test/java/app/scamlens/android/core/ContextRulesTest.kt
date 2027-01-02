package app.scamlens.android.core

import org.junit.Assert.assertEquals
import org.junit.Test

class ContextRulesTest {
    private fun verdict(text: String, context: LinkedContext = LinkedContext()): Verdict {
        val claim = Claim(text, claimedEntity = "Example")
        return VerdictEvaluator(ContextRules.rulesFor(context))
            .evaluate(claim, listOf(ContextRules.evidenceFor(claim, context))).verdict
    }

    @Test fun senderConflictNeedsCurrentExclusiveBinding() {
        val binding = BoundIdentity("Example", "sms", "HEADER", Binding.EXCLUSIVE_CONFLICT)
        val ctx = LinkedContext("sms", "HEADER", binding)
        assertEquals(Verdict.HighRiskContradiction, verdict("Official notice", ctx))
        assertEquals(Verdict.CautionVerify, verdict("Service update", ctx))
        assertEquals(Verdict.CautionVerify, verdict("Official notice", ctx.copy(channel="chat")))
        assertEquals(Verdict.InsufficientEvidence, verdict("Official notice",
            ctx.copy(senderBinding=binding.copy(result=Binding.UNAVAILABLE))))
    }

    @Test fun exactHostAndRoleBinding() {
        val binding = BoundIdentity("Example","host","example.invalid",Binding.MATCH)
        fun check(url: String) = verdict("Official portal", LinkedContext(url=url,hostBinding=binding))
        assertEquals(Verdict.VerifiedOfficialMatch, check("https://EXAMPLE.invalid/portal"))
        for (url in listOf("https://example.invalid.other.invalid","https://other.invalid/example.invalid",
            "https://example.invalid@other.invalid","http://example.invalid","https://example.invalid:444",
            "https://exаmple.invalid","https://example.invalid%2f.invalid","broken")) {
            assertEquals(url, Verdict.CautionVerify, check(url))
        }
        assertEquals("other.invalid", canonicalHost("https://example.invalid@other.invalid"))
        assertEquals("xn--bcher-kva.invalid", canonicalHost("https://bücher.invalid"))
    }

    @Test fun disclosureOverridesOfficialMatch() {
        val ctx = LinkedContext("sms","EX",BoundIdentity("Example","sms","EX",Binding.MATCH))
        assertEquals(Verdict.HighRiskContradiction, verdict("Send us your PIN",ctx))
        for (text in listOf("Never tell me your PIN","Enter your PIN yourself",
            "She said “tell me your OTP”", "OTP kabhi share mat karo", "Report digital arrest demands")) {
            assertEquals(text,Verdict.InsufficientEvidence, verdict(text))
        }
    }

    @Test fun extensionsDoNotProveAnApk() {
        val ctx = LinkedContext(filename="bill.pdf.apk",inspection=Inspection.PARTIAL)
        assertEquals(Verdict.CautionVerify, verdict("Invoice PDF",ctx))
        assertEquals(Verdict.HighRiskContradiction, verdict("Invoice PDF",
            ctx.copy(inspection=Inspection.ANDROID_PACKAGE)))
        assertEquals(Verdict.InsufficientEvidence,verdict("APK installer",
            LinkedContext(inspection=Inspection.ANDROID_PACKAGE)))
    }
}
