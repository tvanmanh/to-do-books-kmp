package com.books.presentation.buy.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.domain.model.domain.BuyBookDomain
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.utils.Formatters
import com.books.shared.widgets.button.AppButton
import com.books.shared.widgets.card.AppSurfaceCard
import com.books.shared.widgets.state.AppStateChip

@Composable
fun BuyBookCard(
    book: BuyBookDomain,
    onToggleWishlist: () -> Unit,
    onOpenDetail: () -> Unit,
) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpenDetail,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BuyBookHeader(book = book)
            BuyBookSupportingInfo(book = book)
            BuyBookWishlistButton(
                isWishlisted = book.isWishlisted,
                onToggleWishlist = onToggleWishlist,
            )
        }
    }
}

@Composable
private fun BuyBookHeader(book: BuyBookDomain) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = book.title,
            color = BooksColors.Ink,
            style = MaterialTheme.typography.titleMedium,
        )
        if (book.isWishlisted) {
            AppStateChip(
                text = StringsApp.wishlist,
                containerColor = BooksColors.Sand,
                contentColor = BooksColors.Ink,
            )
        }
    }
}

@Composable
private fun BuyBookSupportingInfo(book: BuyBookDomain) {
    Text(
        text = StringsApp.detailSubtitle(book.author, book.genre),
        color = BooksColors.MutedText,
    )
    Text(
        text = StringsApp.bookMeta(
            Formatters.currency(book.price),
            Formatters.rating(book.rating),
        ),
        color = BooksColors.Ink,
    )
}

@Composable
private fun BuyBookWishlistButton(
    isWishlisted: Boolean,
    onToggleWishlist: () -> Unit,
) {
    AppButton(
        text = if (isWishlisted) {
            StringsApp.removeFromWishlist
        } else {
            StringsApp.saveToWishlist
        },
        onClick = onToggleWishlist,
        expand = true,
    )
}
