package com.books.presentation.call.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.domain.model.domain.CallBookContactDomain
import com.books.presentation.call.state.CallUiState
import com.books.presentation.call.ui.component.CallActiveDialog
import com.books.presentation.call.ui.component.CallContactCard
import com.books.presentation.call.ui.component.CallFilterSheet
import com.books.presentation.call.viewmodel.CallViewModel
import com.books.shared.utils.rememberNetworkStatus
import com.books.shared.utils.Resource
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.utils.Formatters
import com.books.shared.utils.toFilterSummaryLabel
import com.books.shared.widgets.appBar.AppTopBar
import com.books.shared.widgets.button.AppButton
import com.books.shared.widgets.card.AppHeroCard
import com.books.shared.widgets.card.AppSurfaceCard
import com.books.shared.widgets.state.DisplayLazyColumn
import com.books.shared.widgets.state.AppErrorState
import com.books.shared.widgets.state.AppOfflineAlert
import org.koin.compose.viewmodel.koinViewModel

/**
 * Call screen that shows contact pages, filter controls, infinite paging, and the call dialog.
 */
@Composable
fun CallScreen(
    onBack: () -> Unit,
    viewModel: CallViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    var showFilters by remember { mutableStateOf(false) }
    var draftFilter by remember { mutableStateOf(state.filter) }
    var draftSort by remember { mutableStateOf(state.sort) }
    var activeCall by remember { mutableStateOf<CallBookContactDomain?>(null) }

    LaunchedEffect(state.filter, state.sort) {
        draftFilter = state.filter
        draftSort = state.sort
    }

    CallScaffold(
        state = state,
        onBack = onBack,
        onShowFilters = { showFilters = true },
        onRetry = viewModel::refresh,
        onLoadMore = viewModel::loadNextPage,
        onCall = { activeCall = it },
    )

    if (showFilters) {
        CallFilterSheet(
            draftFilter = draftFilter,
            draftSort = draftSort,
            onFilterChange = { draftFilter = it },
            onSortChange = { draftSort = it },
            onDismiss = { showFilters = false },
            onApply = {
                viewModel.onFilterChange(draftFilter)
                viewModel.onSortChange(draftSort)
                showFilters = false
            },
        )
    }

    activeCall?.let { contact ->
        CallActiveDialog(
            contact = contact,
            onDismiss = { activeCall = null },
        )
    }
}

@Composable
private fun CallScaffold(
    state: CallUiState,
    onBack: () -> Unit,
    onShowFilters: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onCall: (CallBookContactDomain) -> Unit,
) {
    val listState = rememberLazyListState()
    val isOnline = rememberNetworkStatus()

    LaunchedEffect(listState, state.data, state.isLoadingMore, state.currentPage, state.totalPages) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItemCount = layoutInfo.totalItemsCount
            val hasUserScrolled = listState.firstVisibleItemIndex > 0 ||
                listState.firstVisibleItemScrollOffset > 0
            val canLoadMore = hasUserScrolled &&
                !state.isLoadingMore &&
                state.currentPage < state.totalPages &&
                state.data is Resource.Success

            canLoadMore && totalItemCount > 0 && lastVisibleIndex >= totalItemCount - 2
        }.collect { shouldLoadMore ->
            if (shouldLoadMore) {
                onLoadMore()
            }
        }
    }

    Scaffold(
        topBar = { CallHeader(onBack = onBack, onShowFilters = onShowFilters) },
    ) { innerPadding ->
        state.data.DisplayLazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            headerContent = {
                CallStaticHeaderItems(isOnline = isOnline)
            },
            onIdle = { CallContactsIdleView() },
            onLoading = { CallContactsLoadingView() },
            onError = { message ->
                CallContactsErrorView(
                    message = message,
                    onRetry = onRetry,
                )
            },
            onSuccess = { contacts ->
                CallContactsSuccessView(
                    contacts = contacts,
                    state = state,
                    onCall = onCall,
                )
            },
        )
    }
}

private fun LazyListScope.CallStaticHeaderItems(isOnline: Boolean) {
    item { CallHeroSection() }
    if (!isOnline) {
        item { AppOfflineAlert(message = StringsApp.callOfflineMessage) }
    }
}

@Composable
private fun CallContactsIdleView() {
    Text(
        text = StringsApp.loadingContacts,
        color = BooksColors.MutedText,
    )
}

@Composable
private fun CallContactsLoadingView() {
    Text(
        text = StringsApp.loadingContacts,
        color = BooksColors.MutedText,
    )
}

@Composable
private fun CallContactsErrorView(
    message: String,
    onRetry: () -> Unit,
) {
    AppErrorState(
        message = message,
        drawableRes = 0,
        onRetry = onRetry,
    )
}

private fun LazyListScope.CallContactsSuccessView(
    contacts: List<CallBookContactDomain>,
    state: CallUiState,
    onCall: (CallBookContactDomain) -> Unit,
) {
    item {
        CallFilterSummary(
            pageLabel = StringsApp.pageSummary(state.currentPage, state.totalPages),
            lastSyncLabel = StringsApp.lastSync(Formatters.timestamp(state.lastSyncAt)),
            sortLabel = state.sort.displayName(),
            filterLabel = state.filter.toFilterSummaryLabel(),
        )
    }
    items(contacts, key = { it.id }) { contact ->
        CallContactCard(
            contact = contact,
            onCall = { onCall(contact) },
        )
    }
    item {
        CallPagination(isLoadingMore = state.isLoadingMore)
    }
}

@Composable
private fun CallHeader(
    onBack: () -> Unit,
    onShowFilters: () -> Unit,
) {
    AppTopBar(
        title = StringsApp.callTitle,
        onBack = onBack,
        action = {
            AppButton(
                text = StringsApp.filter,
                onClick = onShowFilters,
                compact = true,
                tonal = true,
            )
        },
    )
}

@Composable
private fun CallHeroSection() {
    AppHeroCard(
        eyebrow = StringsApp.callHeroEyebrow,
        title = StringsApp.callHeroTitle,
        description = StringsApp.callHeroDescription,
        emoji = "\uD83D\uDC64",
        compact = true,
    )
}

@Composable
private fun CallFilterSummary(
    pageLabel: String,
    lastSyncLabel: String,
    sortLabel: String,
    filterLabel: String,
) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = BooksColors.Sand.copy(alpha = 0.45f),
        contentPadding = 14,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = pageLabel,
                color = BooksColors.Ink,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = lastSyncLabel,
                color = BooksColors.MutedText,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = StringsApp.callFilterSummaryTitle,
                color = BooksColors.Ink,
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                text = StringsApp.sortLabel(sortLabel),
                color = BooksColors.Ink,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = filterLabel,
                color = BooksColors.MutedText,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun CallPagination(
    isLoadingMore: Boolean,
) {
    if (!isLoadingMore) return

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        androidx.compose.foundation.layout.Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = BooksColors.AccentBlue,
                strokeWidth = 2.dp,
            )
            Text(
                text = StringsApp.loadingMoreContacts,
                color = BooksColors.MutedText,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
