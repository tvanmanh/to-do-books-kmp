package com.books.presentation.sync.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.domain.model.domain.SyncStatusDomain
import com.books.presentation.sync.viewmodel.SyncViewModel
import com.books.shared.utils.rememberNetworkStatus
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.utils.Formatters
import com.books.shared.utils.manualSyncButtonText
import com.books.shared.widgets.appBar.AppTopBar
import com.books.shared.widgets.button.AppButton
import com.books.shared.widgets.card.AppHeroCard
import com.books.shared.widgets.card.AppSurfaceCard
import com.books.shared.widgets.state.AppOfflineAlert
import com.books.shared.widgets.state.AppStateChip
import org.koin.compose.viewmodel.koinViewModel

/**
 * Sync screen that displays pending work, network-aware sync status, and manual sync controls.
 */
@Composable
fun SyncScreen(
    onBack: () -> Unit,
    viewModel: SyncViewModel = koinViewModel(),
) {
    val status by viewModel.status.collectAsState()
    SyncScaffold(
        onBack = onBack,
        status = status,
        onManualSync = viewModel::manualSync,
    )
}

@Composable
private fun SyncScaffold(
    onBack: () -> Unit,
    status: SyncStatusDomain,
    onManualSync: () -> Unit,
) {
    val isOnline = rememberNetworkStatus()
    val canRunManualSync = isOnline && status.pendingItems > 0

    Scaffold(
        topBar = {
            AppTopBar(
                title = StringsApp.syncTitle,
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        SyncStateColumn(
            status = status,
            isOnline = isOnline,
            canRunManualSync = canRunManualSync,
            onManualSync = onManualSync,
            modifier = Modifier
                .fillMaxSize()
                .fillMaxWidth()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        )
    }
}

@Composable
private fun SyncStateColumn(
    status: SyncStatusDomain,
    isOnline: Boolean,
    canRunManualSync: Boolean,
    onManualSync: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SyncHeroSection()
        SyncNetworkAlert(isOnline = isOnline)
        SyncStatusCard(
            status = status,
            isOnline = isOnline,
        )
        SyncManualButton(
            status = status,
            isOnline = isOnline,
            canRunManualSync = canRunManualSync,
            onManualSync = onManualSync,
        )
    }
}

@Composable
private fun SyncNetworkAlert(isOnline: Boolean) {
    if (!isOnline) {
        AppOfflineAlert(message = StringsApp.syncOfflineMessage)
    }
}

@Composable
private fun SyncManualButton(
    status: SyncStatusDomain,
    isOnline: Boolean,
    canRunManualSync: Boolean,
    onManualSync: () -> Unit,
) {
    AppButton(
        text = manualSyncButtonText(
            isOnline = isOnline,
            pendingItems = status.pendingItems,
        ),
        onClick = onManualSync,
        expand = true,
        enabled = canRunManualSync,
    )
}

@Composable
private fun SyncHeroSection() {
    AppHeroCard(
        eyebrow = StringsApp.syncHeroEyebrow,
        title = StringsApp.syncHeroTitle,
        description = StringsApp.syncHeroDescription,
        emoji = "\uD83D\uDD04",
        compact = true,
    )
}

@Composable
private fun SyncStatusCard(
    status: SyncStatusDomain,
    isOnline: Boolean,
) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = 14,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppStateChip(
                text = status.autoSyncLabel(isOnline = isOnline),
                containerColor = BooksColors.Sand,
                contentColor = BooksColors.Ink,
            )
            Text(
                text = StringsApp.pendingItems(status.pendingItems),
                color = BooksColors.Ink,
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = StringsApp.lastSync(Formatters.timestamp(status.lastSyncAt)),
                color = BooksColors.MutedText,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = status.bodyMessage(isOnline = isOnline),
                color = if (status.shouldHighlightError(isOnline = isOnline)) BooksColors.Error else BooksColors.Ink,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
