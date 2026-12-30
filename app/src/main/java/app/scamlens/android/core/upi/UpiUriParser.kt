package app.scamlens.android.core.upi

import app.scamlens.android.core.ArtifactType
import app.scamlens.android.core.Evidence
import app.scamlens.android.core.PaymentDirection
import java.io.ByteArrayOutputStream
import java.math.BigDecimal
import java.nio.charset.StandardCharsets

/**
 * Isolated pure-Kotlin parser for UPI URIs (`upi://pay`, `upi://collect`, `upi://mandate`).
 * Rejects malformed, oversized, or ambiguous inputs with typed [UpiParseError] values.
 * Never throws on untrusted input and never guesses missing fields.
 */
object UpiUriParser {
    const val MAX_URI_LENGTH = 2048

    private const val SCHEME = "upi"
    private val VPA_REGEX = Regex("^[A-Za-z0-9._-]{2,256}@[A-Za-z0-9.-]{2,64}$")
    private val AMOUNT_REGEX = Regex("^\\d{1,10}(\\.\\d{1,2})?$")
    private val CURRENCY_REGEX = Regex("^[A-Z]{3}$")
    private val DATE_DDMMYYYY_REGEX = Regex("^\\d{8}$")
    private val VALID_RECURRENCE = setOf(
        "ONETIME",
        "DAILY",
        "WEEKLY",
        "FORTNIGHTLY",
        "MONTHLY",
        "BIMONTHLY",
        "QUARTERLY",
        "HALFYEARLY",
        "YEARLY",
        "ASPRESENTED",
    )
    private val VALID_AMOUNT_RULES = setOf("EXACT", "MAX")

    fun parse(rawInput: String): UpiParseResult {
        if (rawInput.isBlank()) {
            return UpiParseResult.Failure(UpiParseError.EMPTY_OR_BLANK, "UPI URI is empty or blank.")
        }
        val trimmed = rawInput.trim()
        if (trimmed.length > MAX_URI_LENGTH) {
            return UpiParseResult.Failure(
                UpiParseError.OVERSIZED_INPUT,
                "UPI URI exceeds maximum length of $MAX_URI_LENGTH characters.",
            )
        }

        val schemeSep = trimmed.indexOf("://")
        if (schemeSep <= 0) {
            return UpiParseResult.Failure(UpiParseError.MALFORMED_URI, "Missing URI scheme separator '://'.")
        }

        val scheme = trimmed.substring(0, schemeSep).lowercase()
        if (scheme != SCHEME) {
            return UpiParseResult.Failure(
                UpiParseError.UNSUPPORTED_SCHEME_OR_HOST,
                "Unsupported URI scheme '$scheme'; expected 'upi'.",
            )
        }

        val remainder = trimmed.substring(schemeSep + 3)
        // Reject fragment identifiers to prevent ambiguous hidden payloads.
        if (remainder.contains('#')) {
            return UpiParseResult.Failure(
                UpiParseError.MALFORMED_URI,
                "URI fragments ('#') are not permitted in UPI payloads.",
            )
        }

        val querySep = remainder.indexOf('?')
        val host = if (querySep >= 0) remainder.substring(0, querySep) else remainder
        val normalizedHost = host.lowercase()

        val direction = when (normalizedHost) {
            "pay" -> PaymentDirection.OUTGOING_DEBIT
            "collect" -> PaymentDirection.COLLECT_REQUEST
            "mandate" -> PaymentDirection.MANDATE_AUTOPAY
            else -> return UpiParseResult.Failure(
                UpiParseError.UNSUPPORTED_SCHEME_OR_HOST,
                "Unsupported UPI action '$host'; expected 'pay', 'collect', or 'mandate'.",
            )
        }

        if (querySep < 0 || querySep == remainder.length - 1) {
            return UpiParseResult.Failure(
                UpiParseError.MISSING_PAYEE_VPA,
                "Missing query parameters and payee VPA ('pa').",
            )
        }

        val query = remainder.substring(querySep + 1)
        val params = parseQueryParams(query) ?: return UpiParseResult.Failure(
            UpiParseError.MALFORMED_URI,
            "Malformed query string in UPI URI.",
        )

        return when (params) {
            is QueryParseResult.Error -> UpiParseResult.Failure(params.error, params.detail)
            is QueryParseResult.Ok -> buildPayload(direction, params.values)
        }
    }

    private sealed interface QueryParseResult {
        data class Ok(val values: Map<String, String>) : QueryParseResult
        data class Error(val error: UpiParseError, val detail: String) : QueryParseResult
    }

    private fun parseQueryParams(query: String): QueryParseResult? {
        val result = linkedMapOf<String, String>()
        val pairs = query.split('&')
        for (pair in pairs) {
            if (pair.isEmpty()) {
                return QueryParseResult.Error(UpiParseError.MALFORMED_URI, "Empty query parameter segment.")
            }
            val eqIdx = pair.indexOf('=')
            if (eqIdx <= 0) {
                return QueryParseResult.Error(UpiParseError.MALFORMED_URI, "Query parameter missing '=' separator.")
            }
            val rawKey = pair.substring(0, eqIdx)
            val rawValue = pair.substring(eqIdx + 1)

            val decodedKey = percentDecodeUtf8(rawKey)
                ?: return QueryParseResult.Error(
                    UpiParseError.INVALID_PERCENT_ENCODING,
                    "Invalid percent-encoding in parameter name.",
                )
            val decodedValue = percentDecodeUtf8(rawValue)
                ?: return QueryParseResult.Error(
                    UpiParseError.INVALID_PERCENT_ENCODING,
                    "Invalid percent-encoding in parameter '$decodedKey'.",
                )

            val key = decodedKey.trim().lowercase()
            if (key.isEmpty()) {
                return QueryParseResult.Error(UpiParseError.MALFORMED_URI, "Empty parameter key.")
            }
            if (result.containsKey(key)) {
                return QueryParseResult.Error(
                    UpiParseError.DUPLICATE_PARAMETER,
                    "Duplicate UPI parameter '$key' is rejected as ambiguous.",
                )
            }
            result[key] = decodedValue
        }
        return QueryParseResult.Ok(result)
    }

    private fun buildPayload(
        direction: PaymentDirection,
        params: Map<String, String>,
    ): UpiParseResult {
        val rawPa = params["pa"]?.trim()
        if (rawPa.isNullOrEmpty()) {
            return UpiParseResult.Failure(UpiParseError.MISSING_PAYEE_VPA, "Missing required 'pa' (payee VPA).")
        }
        if (!VPA_REGEX.matches(rawPa)) {
            return UpiParseResult.Failure(UpiParseError.INVALID_PAYEE_VPA, "Invalid payee VPA format.")
        }

        val amount = params["am"]?.trim()?.takeIf { it.isNotEmpty() }
        if (amount != null) {
            if (!AMOUNT_REGEX.matches(amount)) {
                return UpiParseResult.Failure(UpiParseError.INVALID_AMOUNT, "Invalid amount format '$amount'.")
            }
            val parsedAmount = amount.toBigDecimalOrNull()
            if (parsedAmount == null || parsedAmount <= BigDecimal.ZERO) {
                return UpiParseResult.Failure(UpiParseError.INVALID_AMOUNT, "Amount must be greater than zero.")
            }
        }

        val currency = params["cu"]?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
        if (currency != null && !CURRENCY_REGEX.matches(currency)) {
            return UpiParseResult.Failure(UpiParseError.INVALID_CURRENCY, "Invalid currency code '$currency'.")
        }
        if (currency != null && currency != "INR") {
            return UpiParseResult.Failure(
                UpiParseError.INVALID_CURRENCY,
                "Unsupported currency '$currency'; expected 'INR'.",
            )
        }

        val hasMandateFields = listOf(
            "mn", "amrule", "recur", "recurvalue", "recurtype", "validitystart", "validityend", "purpose", "rev",
        ).any { params.containsKey(it) }

        val mandateParams = if (direction == PaymentDirection.MANDATE_AUTOPAY || hasMandateFields) {
            val amRule = params["amrule"]?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
            if (amRule != null && amRule !in VALID_AMOUNT_RULES) {
                return UpiParseResult.Failure(
                    UpiParseError.INVALID_MANDATE_PARAMS,
                    "Invalid mandate amount rule '$amRule'; expected EXACT or MAX.",
                )
            }

            val recur = params["recur"]?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
            if (recur != null && recur !in VALID_RECURRENCE) {
                return UpiParseResult.Failure(
                    UpiParseError.INVALID_MANDATE_PARAMS,
                    "Invalid mandate recurrence '$recur'.",
                )
            }

            val validityStart = params["validitystart"]?.trim()?.takeIf { it.isNotEmpty() }
            if (validityStart != null && !DATE_DDMMYYYY_REGEX.matches(validityStart)) {
                return UpiParseResult.Failure(
                    UpiParseError.INVALID_MANDATE_PARAMS,
                    "Invalid mandate validitystart '$validityStart'; expected DDMMYYYY.",
                )
            }

            val validityEnd = params["validityend"]?.trim()?.takeIf { it.isNotEmpty() }
            if (validityEnd != null && !DATE_DDMMYYYY_REGEX.matches(validityEnd)) {
                return UpiParseResult.Failure(
                    UpiParseError.INVALID_MANDATE_PARAMS,
                    "Invalid mandate validityend '$validityEnd'; expected DDMMYYYY.",
                )
            }

            val revocable = params["rev"]?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }?.let {
                when (it) {
                    "Y", "YES", "TRUE" -> true
                    "N", "NO", "FALSE" -> false
                    else -> return UpiParseResult.Failure(
                        UpiParseError.INVALID_MANDATE_PARAMS,
                        "Invalid mandate revocable flag '$it'; expected Y or N.",
                    )
                }
            }

            UpiMandateParams(
                mandateName = params["mn"]?.trim()?.takeIf { it.isNotEmpty() },
                amountRule = amRule,
                recurrence = recur,
                recurrenceValue = params["recurvalue"]?.trim()?.takeIf { it.isNotEmpty() },
                recurrenceType = params["recurtype"]?.trim()?.uppercase()?.takeIf { it.isNotEmpty() },
                validityStart = validityStart,
                validityEnd = validityEnd,
                purpose = params["purpose"]?.trim()?.takeIf { it.isNotEmpty() },
                revocable = revocable,
            )
        } else {
            null
        }

        val effectiveDirection = if (mandateParams != null && direction == PaymentDirection.OUTGOING_DEBIT) {
            PaymentDirection.MANDATE_AUTOPAY
        } else {
            direction
        }

        val payload = UpiPayload(
            direction = effectiveDirection,
            payeeVpa = rawPa,
            payeeName = params["pn"]?.trim()?.takeIf { it.isNotEmpty() },
            amount = amount,
            currency = currency,
            note = params["tn"]?.trim()?.takeIf { it.isNotEmpty() },
            transactionRef = params["tr"]?.trim()?.takeIf { it.isNotEmpty() },
            merchantCode = params["mc"]?.trim()?.takeIf { it.isNotEmpty() },
            orgId = params["orgid"]?.trim()?.takeIf { it.isNotEmpty() },
            signature = params["sign"]?.trim()?.takeIf { it.isNotEmpty() },
            mandate = mandateParams,
        )

        val evidence = Evidence(
            paymentDirection = effectiveDirection,
            amountInr = amount,
            recipient = rawPa,
            mandate = mandateParams?.toSummary(),
            artifactType = ArtifactType.QR_UPI,
        )

        return UpiParseResult.Success(payload = payload, evidence = evidence)
    }

    /**
     * Strict UTF-8 percent decoder. Unlike `URLDecoder`, '+' is preserved literally
     * and malformed '%XX' sequences return null instead of silently substituting or throwing.
     */
    internal fun percentDecodeUtf8(input: String): String? {
        if (!input.contains('%')) return input
        val out = ByteArrayOutputStream(input.length)
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            if (ch == '%') {
                if (i + 2 >= input.length) return null
                val hi = hexDigit(input[i + 1]) ?: return null
                val lo = hexDigit(input[i + 2]) ?: return null
                out.write((hi shl 4) or lo)
                i += 3
            } else {
                val bytes = ch.toString().toByteArray(StandardCharsets.UTF_8)
                out.write(bytes, 0, bytes.size)
                i += 1
            }
        }
        return out.toString(StandardCharsets.UTF_8.name())
    }

    private fun hexDigit(c: Char): Int? = when (c) {
        in '0'..'9' -> c - '0'
        in 'a'..'f' -> c - 'a' + 10
        in 'A'..'F' -> c - 'A' + 10
        else -> null
    }
}
