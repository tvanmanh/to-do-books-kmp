package com.books.presentation.buy.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.widgets.card.AppSurfaceCard

@Composable
fun BuyTabs(
    wishlistCount: Int,
    wishlistOnly: Boolean,
    onSelectFull: () -> Unit,
    onSelectWishlist: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val tabWidth = (maxWidth - 10.dp) / 2

        BuyTabsRow(
            tabWidth = tabWidth,
            wishlistCount = wishlistCount,
            wishlistOnly = wishlistOnly,
            onSelectFull = onSelectFull,
            onSelectWishlist = onSelectWishlist,
        )
    }
}

@Composable
private fun BuyTabsRow(
    tabWidth: androidx.compose.ui.unit.Dp,
    wishlistCount: Int,
    wishlistOnly: Boolean,
    onSelectFull: () -> Unit,
    onSelectWishlist: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BuyTabButton(
            text = StringsApp.buyFullTab,
            selected = !wishlistOnly,
            onClick = onSelectFull,
            modifier = Modifier.width(tabWidth),
        )
        BuyTabButton(
            text = StringsApp.wishlistTab(wishlistCount),
            selected = wishlistOnly,
            onClick = onSelectWishlist,
            modifier = Modifier.width(tabWidth),
        )
    }
}

@Composable
private fun BuyTabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppSurfaceCard(
        modifier = modifier,
        containerColor = BooksColors.AccentBlue.copy(alpha = if (selected) 0.92f else 0.18f),
        onClick = onClick,
        contentPadding = 14,
    ) {
        Text(
            text = text,
            color = if (selected) BooksColors.Paper else BooksColors.AccentBlue,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
