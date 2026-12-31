package app.scamlens.benchmark

import app.scamlens.android.core.*
import app.scamlens.android.core.upi.*
import java.util.Base64

/** No labels, expected rules or reviewer annotations are passed to the engine. */
fun main() {
    val engine = VerdictEvaluator(listOf(C3PaymentDirectionRule(),C4HiddenMandateRule()))
    fun decode(s: String) = String(Base64.getDecoder().decode(s),Charsets.UTF_8)
    System.`in`.bufferedReader().forEachLine { line ->
        val (id, text, raw) = line.split('\t')
        require(id.matches(Regex("[A-Za-z0-9_-]{1,80}")))
        val uri = decode(raw)
        val claim = Claim(decode(text))
        val start = System.nanoTime()
        val parsed = if (uri.isEmpty()) null else UpiUriParser.parse(uri)
        val evidence = listOfNotNull((parsed as? UpiParseResult.Success)?.evidence)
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
