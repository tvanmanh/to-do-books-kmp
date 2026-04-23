package com.books.presentation.sell.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.books.presentation.sell.state.SellFormState
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.widgets.sheet.AppBottomSheet
import com.books.shared.widgets.text.AppTextField

@Composable
fun SellCreateListingSheet(
    form: SellFormState,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
    onFormChange: ((SellFormState) -> SellFormState) -> Unit,
) {
    AppBottomSheet(
        title = StringsApp.createListingTitle,
        description = StringsApp.createListingDescription,
        onDismiss = onDismiss,
        onApply = onApply,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SellDraftFields(
                form = form,
                onFormChange = onFormChange,
            )
            SellDraftFeedback(message = form.message)
        }
    }
}

@Composable
private fun SellDraftFields(
    form: SellFormState,
    onFormChange: ((SellFormState) -> SellFormState) -> Unit,
) {
    AppTextField(
        value = form.title,
        onValueChange = { onFormChange { current -> current.copy(title = it) } },
        label = StringsApp.titleLabel,
        modifier = Modifier.fillMaxWidth(),
        required = true,
    )
    AppTextField(
        value = form.author,
        onValueChange = { onFormChange { current -> current.copy(author = it) } },
        label = StringsApp.authorLabel,
        modifier = Modifier.fillMaxWidth(),
        required = true,
    )
    AppTextField(
        value = form.condition,
        onValueChange = { onFormChange { current -> current.copy(condition = it) } },
        label = StringsApp.conditionLabel,
        modifier = Modifier.fillMaxWidth(),
    )
    AppTextField(
        value = form.price,
        onValueChange = { onFormChange { current -> current.copy(price = it) } },
        label = StringsApp.priceLabel,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        required = true,
    )
    AppTextField(
        value = form.notes,
        onValueChange = { onFormChange { current -> current.copy(notes = it) } },
        label = StringsApp.notesLabel,
        modifier = Modifier.fillMaxWidth(),
        maxLines = 3,
    )
}

@Composable
private fun SellDraftFeedback(message: String?) {
    if (message.isNullOrBlank()) return

    Text(
        text = message,
        color = if (message == StringsApp.listingSavedMessage) BooksColors.Success else BooksColors.Error,
        style = MaterialTheme.typography.bodyMedium,
    )
}
