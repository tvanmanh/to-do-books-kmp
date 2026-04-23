package com.books.presentation.buy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.domain.model.domain.BuyBookDomain
import com.books.domain.model.domain.BuySortOptionDomain
import com.books.presentation.buy.state.BuyUiState
import com.books.presentation.buy.ui.component.BuyBookCard
import com.books.presentation.buy.ui.component.BuyFilterSheet
import com.books.presentation.buy.ui.component.BuyTabs
import com.books.presentation.buy.viewmodel.BuyViewModel
import com.books.shared.utils.rememberNetworkStatus
import com.books.shared.utils.Resource
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.utils.toSearchSummaryLabel
import com.books.shared.widgets.appBar.AppTopBar
import com.books.shared.widgets.button.AppButton
import com.books.shared.widgets.card.AppHeroCard
import com.books.shared.widgets.card.AppSurfaceCard
import androidx.compose.foundation.lazy.rememberLazyListState
import com.books.shared.widgets.state.DisplayLazyColumn
import com.books.shared.widgets.state.AppErrorState
import com.books.shared.widgets.state.AppOfflineAlert
import org.koin.compose.viewmodel.koinViewModel

/**
 * Buy catalog screen that supports search, sorting, wishlist filtering, and detail navigation.
 */
@Composable
fun BuyScreen(
    onBack: () -> Unit,
    onOpenDetail: (String) -> Unit,
    viewModel: BuyViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val catalog by viewModel.catalog.collectAsState(initial = Resource.Loading)

    BuyScaffold(
        controls = uiState,
        catalog = catalog,
        onBack = onBack,
        onQueryChange = viewModel::updateQuery,
        onSortChange = viewModel::updateSort,
        onWishlistFilterChange = viewModel::updateWishlistOnly,
        onToggleWishlist = viewModel::toggleWishlist,
        onOpenDetail = onOpenDetail,
    )
}

@Composable
private fun BuyScaffold(
    controls: BuyUiState,
    catalog: Resource<List<BuyBookDomain>>,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSortChange: (BuySortOptionDomain) -> Unit,
    onWishlistFilterChange: (Boolean) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    val isOnline = rememberNetworkStatus()
    var isFilterSheetVisible by remember { mutableStateOf(false) }
    var draftQuery by remember { mutableStateOf(controls.query) }
    var draftSort by remember { mutableStateOf(controls.sort) }

    LaunchedEffect(controls.query, controls.sort) {
        draftQuery = controls.query
        draftSort = controls.sort
    }

    Scaffold(
        topBar = { BuyScreenTopBar(onBack = onBack, onShowFilters = { isFilterSheetVisible = true }) },
    ) { innerPadding ->
        catalog.DisplayLazyColumn(
            state = rememberLazyListState(),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            headerContent = {
                BuyStaticHeaderItems(isOnline = isOnline)
            },
            onIdle = { BuyCatalogIdleView() },
            onLoading = { BuyCatalogLoadingView() },
            onError = { message -> BuyCatalogErrorView(message = message) },
            onSuccess = { books ->
                BuyCatalogSuccessView(
                    books = books,
                    controls = controls,
                    onWishlistFilterChange = onWishlistFilterChange,
                    onToggleWishlist = onToggleWishlist,
                    onOpenDetail = onOpenDetail,
                )
            },
        )
    }

    if (isFilterSheetVisible) {
        BuyFilterSheet(
            draftQuery = draftQuery,
            draftSort = draftSort,
            onQueryChange = { draftQuery = it },
            onSortChange = { draftSort = it },
            onDismiss = { isFilterSheetVisible = false },
            onApply = {
                onQueryChange(draftQuery)
                onSortChange(draftSort)
                isFilterSheetVisible = false
            },
        )
    }
}

private fun LazyListScope.BuyStaticHeaderItems(isOnline: Boolean) {
    item { BuyHeroSection() }
    if (!isOnline) {
        item { AppOfflineAlert(message = StringsApp.buyOfflineMessage) }
    }
}

@Composable
private fun BuyCatalogIdleView() {
    Text(
        text = StringsApp.loadingCatalog,
        color = BooksColors.MutedText,
    )
}

@Composable
private fun BuyCatalogLoadingView() {
    Text(
        text = StringsApp.loadingCatalog,
        color = BooksColors.MutedText,
    )
}

@Composable
private fun BuyCatalogErrorView(message: String) {
    AppErrorState(message = message, drawableRes = 0)
}

private fun LazyListScope.BuyCatalogSuccessView(
    books: List<BuyBookDomain>,
    controls: BuyUiState,
    onWishlistFilterChange: (Boolean) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    val wishlistCount = books.count { it.isWishlisted }
    val visibleBooks = books.filter { !controls.showWishlistOnly || it.isWishlisted }

    item {
        BuyCatalogControls(
            controls = controls,
            wishlistCount = wishlistCount,
            onWishlistFilterChange = onWishlistFilterChange,
        )
    }

    if (visibleBooks.isEmpty()) {
        item {
            BuyEmptyStateSection(
                message = if (controls.showWishlistOnly) {
                    StringsApp.emptyWishlistMessage
                } else {
                    StringsApp.emptySearchMessage
                },
            )
        }
    } else {
        items(visibleBooks, key = { it.id }) { book ->
            BuyBookCard(
                book = book,
                onToggleWishlist = { onToggleWishlist(book.id) },
                onOpenDetail = { onOpenDetail(book.id) },
            )
        }
    }
}

@Composable
private fun BuyCatalogControls(
    controls: BuyUiState,
    wishlistCount: Int,
    onWishlistFilterChange: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BuySummaryCard(
            sortLabel = controls.sort.displayName(),
            searchLabel = controls.query.toSearchSummaryLabel(),
        )
        BuyTabs(
            wishlistCount = wishlistCount,
            wishlistOnly = controls.showWishlistOnly,
            onSelectFull = { onWishlistFilterChange(false) },
            onSelectWishlist = { onWishlistFilterChange(true) },
        )
    }
}

@Composable
private fun BuyScreenTopBar(
    onBack: () -> Unit,
    onShowFilters: () -> Unit,
) {
    AppTopBar(
        title = StringsApp.buyTitle,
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
private fun BuyHeroSection() {
    AppHeroCard(
        eyebrow = StringsApp.buyHeroEyebrow,
        title = StringsApp.buyHeroTitle,
        description = StringsApp.buyHeroDescription,
        emoji = "\uD83D\uDED2",
        compact = true,
    )
}

@Composable
private fun BuySummaryCard(
    sortLabel: String,
    searchLabel: String,
) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = BooksColors.Sand.copy(alpha = 0.45f),
        contentPadding = 14,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = StringsApp.sortLabel(sortLabel), color = BooksColors.Ink)
            Text(text = searchLabel, color = BooksColors.MutedText)
        }
    }
}

@Composable
private fun BuyEmptyStateSection(message: String) {
    AppSurfaceCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = message,
            color = BooksColors.MutedText,
        )
    }
}
