package app.scamlens.android.ui.verdict

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import app.scamlens.android.R
import app.scamlens.android.core.Verdict
import app.scamlens.android.ui.theme.Spacing
import app.scamlens.android.ui.theme.VerdictCautionContainer
import app.scamlens.android.ui.theme.VerdictCautionContent
import app.scamlens.android.ui.theme.VerdictHighRiskContainer
import app.scamlens.android.ui.theme.VerdictHighRiskContent
import app.scamlens.android.ui.theme.VerdictInsufficientContainer
import app.scamlens.android.ui.theme.VerdictInsufficientContent
import app.scamlens.android.ui.theme.VerdictVerifiedContainer
import app.scamlens.android.ui.theme.VerdictVerifiedContent

private data class VerdictVisuals(
    val containerColor: Color,
    val contentColor: Color,
    val symbol: String,
    @StringRes val labelRes: Int,
    @StringRes val meaningRes: Int,
)

private fun visualsFor(verdict: Verdict): VerdictVisuals = when (verdict) {
    Verdict.HighRiskContradiction -> VerdictVisuals(
        containerColor = VerdictHighRiskContainer,
        contentColor = VerdictHighRiskContent,
        symbol = "!",
        labelRes = R.string.verdict_high_risk_label,
        meaningRes = R.string.verdict_high_risk_meaning,
    )
    Verdict.CautionVerify -> VerdictVisuals(
        containerColor = VerdictCautionContainer,
        contentColor = VerdictCautionContent,
        symbol = "?",
        labelRes = R.string.verdict_caution_label,
        meaningRes = R.string.verdict_caution_meaning,
    )
    Verdict.VerifiedOfficialMatch -> VerdictVisuals(
        containerColor = VerdictVerifiedContainer,
        contentColor = VerdictVerifiedContent,
        symbol = "✓",
        labelRes = R.string.verdict_verified_label,
        meaningRes = R.string.verdict_verified_meaning,
    )
    Verdict.InsufficientEvidence -> VerdictVisuals(
        containerColor = VerdictInsufficientContainer,
        contentColor = VerdictInsufficientContent,
        symbol = "—",
        labelRes = R.string.verdict_insufficient_label,
        meaningRes = R.string.verdict_insufficient_meaning,
    )
}

/**
 * Reusable verdict card displaying color + non-color symbol badge + label + plain-language meaning.
 * Never displays a "Safe" verdict label.
 */
@Composable
fun VerdictCard(
    verdict: Verdict,
    modifier: Modifier = Modifier,
) {
    val visuals = visualsFor(verdict)
    val label = stringResource(visuals.labelRes)
    val meaning = stringResource(visuals.meaningRes)
    val cardCd = stringResource(R.string.verdict_card_cd, label, meaning)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = cardCd },
        colors = CardDefaults.cardColors(
            containerColor = visuals.containerColor,
            contentColor = visuals.contentColor,
        ),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Surface(
                    color = visuals.contentColor,
                    contentColor = visuals.containerColor,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = visuals.symbol,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = meaning,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
