package app.scamlens.android.ui.shell

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import app.scamlens.android.data.cache.CachedCase
import app.scamlens.android.data.cache.CaseCacheRepository
import app.scamlens.android.ui.theme.Spacing
import app.scamlens.android.ui.verdict.DeepViewScreen
import app.scamlens.android.ui.verdict.SampleAnalysisProvider
import app.scamlens.android.ui.verdict.VerdictCard

@Composable
fun CheckPlaceholderScreen(
    onCaseEvaluated: (AnalysisResult) -> Unit = {},
    modifier: Modifier = Modifier,
) {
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
                    onClick = {
                        val result = SampleAnalysisProvider.sampleRefundQrResult()
                        onCaseEvaluated(result)
                        sampleResult = result
                    },
                    modifier = Modifier.heightIn(min = Spacing.minTouchTarget),
                ) {
                    Text(text = stringResource(R.string.sample_demo_button))
                }
            }
        }
    }
}

@Composable
fun HistoryPlaceholderScreen(
    caseCacheRepository: CaseCacheRepository,
    refreshTick: Int,
    modifier: Modifier = Modifier,
) {
    var selectedCase by remember { mutableStateOf<CachedCase?>(null) }
    val activeCases = remember(refreshTick, selectedCase) { caseCacheRepository.listActive() }

    val openCase = selectedCase
    if (openCase != null) {
        DeepViewScreen(
            result = openCase.result,
            onBack = { selectedCase = null },
            modifier = modifier,
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            text = stringResource(R.string.history_placeholder_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        if (activeCases.isEmpty()) {
            Text(
                text = stringResource(R.string.history_empty_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            activeCases.forEach { cached ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedCase = cached },
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    VerdictCard(verdict = cached.result.verdict)
                    Text(
                        text = cached.result.claim.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = Spacing.xs),
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsPlaceholderScreen(
    onDeleteAllCache: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var clearedMessageShown by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Text(
            text = stringResource(R.string.settings_placeholder_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.settings_placeholder_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Text(
                    text = stringResource(R.string.settings_cache_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.settings_cache_body),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedButton(
                    onClick = {
                        onDeleteAllCache()
                        clearedMessageShown = true
                    },
                    modifier = Modifier.heightIn(min = Spacing.minTouchTarget),
                ) {
                    Text(text = stringResource(R.string.settings_delete_all_cache))
                }
                if (clearedMessageShown) {
                    Text(
                        text = stringResource(R.string.settings_cache_cleared),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
