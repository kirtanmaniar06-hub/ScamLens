package app.scamlens.android.ui.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import app.scamlens.android.R
import app.scamlens.android.core.AnalysisResult
import app.scamlens.android.ui.theme.Spacing
import app.scamlens.android.ui.verdict.DeepViewScreen
import app.scamlens.android.ui.verdict.SampleAnalysisProvider

@Composable
fun CheckPlaceholderScreen(modifier: Modifier = Modifier) {
    var sampleResult by remember { mutableStateOf<AnalysisResult?>(null) }

    val activeResult = sampleResult
    if (activeResult != null) {
        DeepViewScreen(
            result = activeResult,
            onBack = { sampleResult = null },
            isSampleDemo = true,
            modifier = modifier,
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            text = stringResource(R.string.check_placeholder_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.check_placeholder_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Text(
                    text = stringResource(R.string.sample_demo_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.sample_demo_body),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(
                    onClick = { sampleResult = SampleAnalysisProvider.sampleRefundQrResult() },
                    modifier = Modifier.heightIn(min = Spacing.minTouchTarget),
                ) {
                    Text(text = stringResource(R.string.sample_demo_button))
                }
            }
        }
    }
}

@Composable
fun HistoryPlaceholderScreen(modifier: Modifier = Modifier) {
    PlaceholderSection(
        title = stringResource(R.string.history_placeholder_title),
        body = stringResource(R.string.history_placeholder_body),
        modifier = modifier,
    )
}

@Composable
fun SettingsPlaceholderScreen(modifier: Modifier = Modifier) {
    PlaceholderSection(
        title = stringResource(R.string.settings_placeholder_title),
        body = stringResource(R.string.settings_placeholder_body),
        modifier = modifier,
    )
}

@Composable
private fun PlaceholderSection(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
