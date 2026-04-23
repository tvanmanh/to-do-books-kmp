package com.books.presentation.buy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.domain.model.domain.BuyBookDetailDomain
import com.books.presentation.buy.viewmodel.BuyDetailViewModel
import com.books.shared.utils.rememberNetworkStatus
import com.books.shared.utils.Resource
import com.books.shared.rsc.assets.AssetsApp
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.widgets.appBar.AppTopBar
import com.books.shared.widgets.card.AppHeroCard
import com.books.shared.widgets.card.AppSurfaceCard
import com.books.shared.widgets.state.DisplayView
import com.books.shared.widgets.state.AppErrorState
import com.books.shared.widgets.state.AppOfflineAlert
import com.books.shared.widgets.state.AppStateChip
import com.books.shared.utils.Formatters
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import androidx.compose.material3.MaterialTheme

/**
 * Buy detail screen that displays one selected book profile and offline status messaging.
 */
@Composable
fun BuyDetailScreen(
    bookId: String,
    onBack: () -> Unit,
    viewModel: BuyDetailViewModel = koinViewModel(parameters = { parametersOf(bookId) }),
) {
    val detail by viewModel.detail.collectAsState(initial = Resource.Loading)
    val isOnline = rememberNetworkStatus()

    BuyDetailScaffold(
        detail = detail,
        isOnline = isOnline,
        onBack = onBack,
    )
}

@Composable
private fun BuyDetailScaffold(
    detail: Resource<BuyBookDetailDomain>,
    isOnline: Boolean,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = StringsApp.buyDetailTitle,
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        BuyDetailStateColumn(
            detail = detail,
            isOnline = isOnline,
            modifier = Modifier
                .fillMaxSize()
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(16.dp),
        )
    }
}

@Composable
private fun BuyDetailStateColumn(
    detail: Resource<BuyBookDetailDomain>,
    isOnline: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!isOnline) {
            AppOfflineAlert(message = StringsApp.buyDetailOfflineMessage)
        }

        detail.DisplayView(
            onIdle = { BuyDetailIdleView() },
            onLoading = { BuyDetailLoadingView() },
            onError = { message -> BuyDetailErrorView(message = message) },
            onSuccess = { data -> BuyDetailSuccessView(detail = data) },
        )
    }
}

@Composable
private fun BuyDetailIdleView() {
    Text(
        text = StringsApp.loadingDetail,
        color = BooksColors.MutedText,
    )
}

@Composable
private fun BuyDetailLoadingView() {
    Text(
        text = StringsApp.loadingDetail,
        color = BooksColors.MutedText,
    )
}

@Composable
private fun BuyDetailErrorView(message: String) {
    AppErrorState(
        message = message,
        drawableRes = AssetsApp.heroError,
    )
}

@Composable
private fun BuyDetailSuccessView(detail: BuyBookDetailDomain) {
    BuyDetailHeroSection(detail = detail)
    BuyDetailInfoSection(detail = detail)
}

@Composable
private fun BuyDetailHeroSection(detail: BuyBookDetailDomain) {
    AppHeroCard(
        eyebrow = StringsApp.bookProfile,
        title = detail.book.title,
        description = StringsApp.detailSubtitle(detail.book.author, detail.book.genre),
        drawableRes = AssetsApp.heroBook,
    )
}

@Composable
private fun BuyDetailInfoSection(detail: BuyBookDetailDomain) {
    AppSurfaceCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppStateChip(
                text = detail.book.genre,
                containerColor = BooksColors.Sand,
                contentColor = BooksColors.Ink,
            )
            Text(
                text = Formatters.currency(detail.book.price),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(text = StringsApp.rating(Formatters.rating(detail.book.rating)))
            Text(text = StringsApp.stock(detail.stock))
            Text(
                text = StringsApp.lastUpdated(Formatters.timestamp(detail.remoteUpdatedAt)),
                color = BooksColors.MutedText,
            )
            Text(
                text = detail.description,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
