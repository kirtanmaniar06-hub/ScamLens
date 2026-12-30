package app.scamlens.android.ui.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import app.scamlens.android.R
import app.scamlens.android.ui.theme.Spacing

@Composable
fun CheckPlaceholderScreen(modifier: Modifier = Modifier) {
    PlaceholderSection(
        title = stringResource(R.string.check_placeholder_title),
        body = stringResource(R.string.check_placeholder_body),
        modifier = modifier,
    )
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
