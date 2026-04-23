package com.books.presentation.sell.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.domain.model.domain.SellBookDomain
import com.books.shared.rsc.assets.AssetsApp
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.utils.Formatters
import com.books.shared.widgets.button.AppPrimaryButton
import com.books.shared.widgets.card.AppSurfaceCard
import com.books.shared.widgets.media.AppIllustration
import com.books.shared.widgets.state.AppStateChip

@Composable
fun SellBookCard(
    book: SellBookDomain,
    onDelete: () -> Unit,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onSelectionToggle: (() -> Unit)? = null,
) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = if (selected) BooksColors.Sand else BooksColors.Card,
        onClick = if (selectionMode) onSelectionToggle else null,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            AppIllustration(
                drawableRes = AssetsApp.heroModel,
                modifier = Modifier.width(92.dp).height(120.dp),
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SellBookStatusRow(
                    book = book,
                    selectionMode = selectionMode,
                    selected = selected,
                    onSelectionToggle = onSelectionToggle,
                )
                SellBookDetails(book = book)
                SellBookActionSection(
                    selectionMode = selectionMode,
                    onDelete = onDelete,
                )
            }
        }
    }
}

@Composable
private fun SellBookStatusRow(
    book: SellBookDomain,
    selectionMode: Boolean,
    selected: Boolean,
    onSelectionToggle: (() -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        AppStateChip(
            text = if (book.pendingSync) StringsApp.pendingSync else StringsApp.synced,
            containerColor = if (book.pendingSync) BooksColors.ErrorContainer else BooksColors.SuccessContainer,
            contentColor = if (book.pendingSync) BooksColors.Error else BooksColors.Success,
        )
        if (selectionMode && onSelectionToggle != null) {
            Box {
                Checkbox(
                    checked = selected,
                    onCheckedChange = { onSelectionToggle() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = BooksColors.Ink,
                        uncheckedColor = BooksColors.MutedText,
                        checkmarkColor = BooksColors.Paper,
                    ),
                )
            }
        }
    }
}

@Composable
private fun SellBookDetails(book: SellBookDomain) {
    Text(book.title, style = MaterialTheme.typography.titleLarge)
    Text(
        text = StringsApp.detailSubtitle(book.author, book.condition),
        style = MaterialTheme.typography.bodyMedium,
        color = BooksColors.MutedText,
    )
    Text(
        text = Formatters.currency(book.price),
        style = MaterialTheme.typography.titleMedium,
    )
    Text(
        text = StringsApp.lastUpdated(Formatters.timestamp(book.updatedAt)),
        style = MaterialTheme.typography.bodySmall,
        color = BooksColors.MutedText,
    )
}

@Composable
private fun SellBookActionSection(
    selectionMode: Boolean,
    onDelete: () -> Unit,
) {
    if (selectionMode) {
        Text(
            text = StringsApp.selectionActive,
            style = MaterialTheme.typography.bodySmall,
            color = BooksColors.MutedText,
        )
    } else {
        AppPrimaryButton(
            text = StringsApp.delete,
            onClick = onDelete,
        )
    }
}
