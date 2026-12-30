package app.scamlens.android.ui.verdict

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import app.scamlens.android.R
import app.scamlens.android.core.AnalysisResult
import app.scamlens.android.core.Contradiction
import app.scamlens.android.core.Evidence
import app.scamlens.android.ui.theme.Spacing

@Composable
fun DeepViewScreen(
    result: AnalysisResult,
    onBack: (() -> Unit)? = null,
    isSampleDemo: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        if (onBack != null) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.heightIn(min = Spacing.minTouchTarget),
            ) {
                Text(text = stringResource(R.string.deep_view_back))
            }
        }

        Text(
            text = stringResource(R.string.deep_view_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )

        if (isSampleDemo) {
            Text(
                text = stringResource(R.string.deep_view_sample_banner),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        VerdictCard(verdict = result.verdict)

        SectionCard(title = stringResource(R.string.deep_view_claim_heading)) {
            Text(text = result.claim.summary, style = MaterialTheme.typography.bodyLarge)
            result.claim.claimedEntity?.let {
                Text(
                    text = stringResource(R.string.deep_view_claimed_entity, it),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            result.claim.claimedAction?.let {
                Text(
                    text = stringResource(R.string.deep_view_claimed_action, it),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        SectionCard(title = stringResource(R.string.deep_view_evidence_heading)) {
            if (result.evidence.isEmpty()) {
                Text(
                    text = stringResource(R.string.deep_view_no_evidence),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                result.evidence.forEach { item ->
                    EvidenceItem(item)
                }
            }
        }

        SectionCard(title = stringResource(R.string.deep_view_contradictions_heading)) {
            if (result.contradictions.isEmpty()) {
                Text(
                    text = stringResource(R.string.deep_view_no_contradictions),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                result.contradictions.forEach { contradiction ->
                    ContradictionItem(contradiction)
                }
            }
        }

        SectionCard(title = stringResource(R.string.deep_view_next_step_heading)) {
            Text(text = result.saferNextStep, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            content()
        }
    }
}

@Composable
private fun EvidenceItem(item: Evidence) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        item.artifactType?.let {
            Text(
                text = stringResource(R.string.deep_view_evidence_artifact, it.name),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item.sender?.let {
            Text(
                text = stringResource(R.string.deep_view_evidence_sender, it),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item.domain?.let {
            Text(
                text = stringResource(R.string.deep_view_evidence_domain, it),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item.paymentDirection?.let {
            Text(
                text = stringResource(R.string.deep_view_evidence_direction, it.name),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item.amountInr?.let {
            Text(
                text = stringResource(R.string.deep_view_evidence_amount, it),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item.recipient?.let {
            Text(
                text = stringResource(R.string.deep_view_evidence_recipient, it),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        item.mandate?.let {
            Text(
                text = stringResource(R.string.deep_view_evidence_mandate, it),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun ContradictionItem(contradiction: Contradiction) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(
            text = stringResource(R.string.deep_view_rule_id, contradiction.ruleId.name),
            style = MaterialTheme.typography.labelLarge,
        )
        Text(
            text = stringResource(R.string.deep_view_claim_side, contradiction.claimSide),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stringResource(R.string.deep_view_evidence_side, contradiction.evidenceSide),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = contradiction.explanation,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
