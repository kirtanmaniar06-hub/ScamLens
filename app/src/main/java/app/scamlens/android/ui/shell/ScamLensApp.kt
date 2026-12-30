package app.scamlens.android.ui.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.scamlens.android.data.cache.CaseCacheRepository
import app.scamlens.android.data.cache.InMemoryCaseCacheRepository
import app.scamlens.android.ui.theme.Spacing

/**
 * State-based four-tab navigation shell. Navigation Compose is intentionally deferred
 * until Phase 2 introduces multi-screen deep links and back-stack graphs.
 */
@Composable
fun ScamLensApp(
    caseCacheRepository: CaseCacheRepository = remember { InMemoryCaseCacheRepository() },
    modifier: Modifier = Modifier,
) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.Home) }
    var cacheRefreshTick by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                AppDestination.entries.forEach { destination ->
                    val label = stringResource(destination.labelRes)
                    val cd = stringResource(destination.contentDescriptionRes)
                    NavigationBarItem(
                        selected = currentDestination == destination,
                        onClick = { currentDestination = destination },
                        icon = { Text(text = destination.badgeLetter) },
                        label = { Text(text = label) },
                        modifier = Modifier
                            .heightIn(min = Spacing.minTouchTarget)
                            .semantics { contentDescription = cd },
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (currentDestination) {
                AppDestination.Home -> HomeScreen()
                AppDestination.Check -> CheckPlaceholderScreen(
                    onCaseEvaluated = { result ->
                        caseCacheRepository.save(result)
                        cacheRefreshTick += 1
                    },
                )
                AppDestination.History -> HistoryPlaceholderScreen(
                    caseCacheRepository = caseCacheRepository,
                    refreshTick = cacheRefreshTick,
                )
                AppDestination.Settings -> SettingsPlaceholderScreen(
                    onDeleteAllCache = {
                        caseCacheRepository.deleteAll()
                        cacheRefreshTick += 1
                    },
                )
            }
        }
    }
}
