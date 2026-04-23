package com.books.presentation.buy.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.domain.model.domain.BuySortOptionDomain
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.widgets.card.AppSurfaceCard
import com.books.shared.widgets.sheet.AppBottomSheet
import com.books.shared.widgets.text.AppTextField

@Composable
fun BuyFilterSheet(
    draftQuery: String,
    draftSort: BuySortOptionDomain,
    onQueryChange: (String) -> Unit,
    onSortChange: (BuySortOptionDomain) -> Unit,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
) {
    AppBottomSheet(
        title = StringsApp.buyControlsTitle,
        description = StringsApp.buyControlsDescription,
        onDismiss = onDismiss,
        onApply = onApply,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BuySearchField(
                query = draftQuery,
                onQueryChange = onQueryChange,
            )
            BuySortSection(
                selectedSort = draftSort,
                onSortChange = onSortChange,
            )
        }
    }
}

@Composable
private fun BuySearchField(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    AppTextField(
        value = query,
        onValueChange = onQueryChange,
        label = StringsApp.buySearchLabel,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun BuySortSection(
    selectedSort: BuySortOptionDomain,
    onSortChange: (BuySortOptionDomain) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = StringsApp.sortBy, color = BooksColors.Ink)
        BuySortOptionDomain.entries.forEach { option ->
            BuySortOptionCard(
                option = option,
                selected = option == selectedSort,
                onClick = { onSortChange(option) },
            )
        }
    }
}

@Composable
private fun BuySortOptionCard(
    option: BuySortOptionDomain,
    selected: Boolean,
    onClick: () -> Unit,
) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = if (selected) BooksColors.Sand else BooksColors.Paper,
        onClick = onClick,
    ) {
        Text(
            text = option.displayName(),
            color = BooksColors.Ink,
        )
    }
}
