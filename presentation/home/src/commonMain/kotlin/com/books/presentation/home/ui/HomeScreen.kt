package com.books.presentation.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.books.domain.model.domain.HomeSummaryDomain
import com.books.presentation.home.viewmodel.HomeViewModel
import com.books.shared.utils.rememberNetworkStatus
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.widgets.appBar.AppTopBar
import com.books.shared.widgets.card.AppHeroCard
import com.books.shared.widgets.card.AppSurfaceCard
import com.books.shared.widgets.state.AppOfflineAlert
import com.books.shared.widgets.state.AppStateChip
import org.koin.compose.viewmodel.koinViewModel

/**
 * Home entry screen that shows feature counters, sync status, and navigation tiles.
 */
@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val summary by viewModel.summary.collectAsState()
    val isOnline = rememberNetworkStatus()

    HomeScaffold(
        summary = summary,
        isOnline = isOnline,
        onNavigate = onNavigate,
    )
}

@Composable
private fun HomeScaffold(
    summary: HomeSummaryDomain,
    isOnline: Boolean,
    onNavigate: (String) -> Unit,
) {
    Scaffold(
        topBar = { HomeHeader() },
    ) { innerPadding ->
        HomeStateColumn(
            summary = summary,
            isOnline = isOnline,
            onNavigate = onNavigate,
            modifier = Modifier
                .fillMaxSize()
                .fillMaxWidth()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        )
    }
}

@Composable
private fun HomeStateColumn(
    summary: HomeSummaryDomain,
    isOnline: Boolean,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HomeNetworkAlert(isOnline = isOnline)
        HomeHeroCard()
        HomeNavigationSection(
            summary = summary,
            isOnline = isOnline,
            onNavigate = onNavigate,
        )
    }
}

@Composable
private fun HomeNetworkAlert(isOnline: Boolean) {
    if (!isOnline) {
        AppOfflineAlert(message = StringsApp.homeSyncDescriptionOffline)
    }
}

@Composable
private fun HomeHeader() {
    AppTopBar(title = StringsApp.homeTitle)
}

@Composable
private fun HomeHeroCard() {
    AppHeroCard(
        eyebrow = StringsApp.homeHeroEyebrow,
        title = StringsApp.homeHeroTitle,
        description = StringsApp.homeHeroDescription,
        emoji = "\uD83D\uDCDA",
        compact = true,
    )
}

@Composable
private fun HomeNavigationSection(
    summary: HomeSummaryDomain,
    isOnline: Boolean,
    onNavigate: (String) -> Unit,
) {
    HomePrimaryNavigationTiles(
        summary = summary,
        onNavigate = onNavigate,
    )
    HomeSyncNavigationTile(
        summary = summary,
        isOnline = isOnline,
        onNavigate = onNavigate,
    )
}

@Composable
private fun HomePrimaryNavigationTiles(
    summary: HomeSummaryDomain,
    onNavigate: (String) -> Unit,
) {
    HomeNavigationTile(
        title = StringsApp.callTitle,
        description = StringsApp.homeCallDescription,
        badge = StringsApp.callBadge(summary.toCallCount),
        icon = "\u260E",
        accentColor = BooksColors.AccentBlue,
        onClick = { onNavigate("call") },
    )
    HomeNavigationTile(
        title = StringsApp.buyTitle,
        description = StringsApp.homeBuyDescription,
        badge = StringsApp.buyBadge(summary.wishlistCount),
        icon = "\u2605",
        accentColor = BooksColors.Gold,
        onClick = { onNavigate("buy") },
    )
    HomeNavigationTile(
        title = StringsApp.sellTitle,
        description = StringsApp.homeSellDescription,
        badge = StringsApp.sellBadge(summary.sellCount),
        icon = "\u270E",
        accentColor = BooksColors.Coral,
        onClick = { onNavigate("sell") },
    )
}

@Composable
private fun HomeSyncNavigationTile(
    summary: HomeSummaryDomain,
    isOnline: Boolean,
    onNavigate: (String) -> Unit,
) {
    HomeNavigationTile(
        title = StringsApp.syncTitle,
        description = when {
            summary.syncFailed -> StringsApp.homeSyncDescriptionFailed
            else -> StringsApp.syncDescription(isOnline)
        },
        badge = when {
            summary.syncFailed -> StringsApp.syncNeedsAttention
            else -> StringsApp.syncBadge(isOnline)
        },
        icon = "\u21BB",
        accentColor = when {
            summary.syncFailed -> BooksColors.Berry
            isOnline -> BooksColors.Forest
            else -> BooksColors.Berry
        },
        onClick = { onNavigate("sync") },
    )
}

@Composable
private fun HomeNavigationTile(
    title: String,
    description: String,
    badge: String,
    icon: String,
    accentColor: Color,
    onClick: () -> Unit,
) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = BooksColors.CardElevated,
        onClick = onClick,
        contentPadding = 14,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HomeNavigationHeader(
                title = title,
                badge = badge,
                icon = icon,
                accentColor = accentColor,
            )
            Text(
                text = description,
                color = BooksColors.MutedText,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun HomeNavigationHeader(
    title: String,
    badge: String,
    icon: String,
    accentColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomeNavigationIcon(
                icon = icon,
                accentColor = accentColor,
            )
            Text(
                text = title,
                color = BooksColors.Ink,
                style = MaterialTheme.typography.titleMedium,
            )
            AppStateChip(
                text = badge,
                containerColor = BooksColors.Sand,
                contentColor = BooksColors.Ink,
            )
        }
    }
}

@Composable
private fun HomeNavigationIcon(
    icon: String,
    accentColor: Color,
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .border(1.dp, accentColor.copy(alpha = 0.22f), CircleShape)
            .background(accentColor.copy(alpha = 0.12f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = icon,
            color = accentColor,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}
