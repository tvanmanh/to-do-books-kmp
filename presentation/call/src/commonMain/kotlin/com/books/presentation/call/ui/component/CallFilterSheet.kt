package com.books.presentation.call.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.presentation.call.state.CallSortOption
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.widgets.card.AppSurfaceCard
import com.books.shared.widgets.sheet.AppBottomSheet
import com.books.shared.widgets.text.AppTextField

@Composable
fun CallFilterSheet(
    draftFilter: String,
    draftSort: CallSortOption,
    onFilterChange: (String) -> Unit,
    onSortChange: (CallSortOption) -> Unit,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
) {
    AppBottomSheet(
        title = StringsApp.callControlsTitle,
        description = StringsApp.callControlsDescription,
        onDismiss = onDismiss,
        onApply = onApply,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CallFilterField(
                filter = draftFilter,
                onFilterChange = onFilterChange,
            )
            CallSortSection(
                selectedSort = draftSort,
                onSortChange = onSortChange,
            )
        }
    }
}

@Composable
private fun CallFilterField(
    filter: String,
    onFilterChange: (String) -> Unit,
) {
    AppTextField(
        value = filter,
        onValueChange = onFilterChange,
        label = StringsApp.callFilterLabel,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun CallSortSection(
    selectedSort: CallSortOption,
    onSortChange: (CallSortOption) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = StringsApp.sortBy, color = BooksColors.Ink)
        CallSortOption.entries.forEach { option ->
            CallSortOptionCard(
                option = option,
                selected = option == selectedSort,
                onClick = { onSortChange(option) },
            )
        }
    }
}

@Composable
private fun CallSortOptionCard(
    option: CallSortOption,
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
