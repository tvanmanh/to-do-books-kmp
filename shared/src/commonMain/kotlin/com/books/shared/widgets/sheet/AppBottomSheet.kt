package com.books.shared.widgets.sheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.widgets.button.AppButton
import com.books.shared.widgets.card.AppSurfaceCard
import com.books.shared.widgets.text.AppTextField as SharedAppTextField

/**
 * Shared modal bottom sheet shell with title, description, scrollable body, and apply action.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(
    title: String,
    description: String,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
    content: @Composable () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = BooksColors.Paper,
    ) {
        AppBottomSheetContent(
            title = title,
            description = description,
            onApply = onApply,
            content = content,
        )
    }
}

@Composable
private fun AppBottomSheetContent(
    title: String,
    description: String,
    onApply: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppBottomSheetHeader(title = title, description = description)
            AppBottomSheetBody(content = content)
            AppBottomSheetFooter(onApply = onApply)
        }
    }
}

@Composable
private fun AppBottomSheetHeader(
    title: String,
    description: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = BooksColors.Ink)
        Text(description, color = BooksColors.MutedText)
    }
}

@Composable
private fun AppBottomSheetBody(content: @Composable () -> Unit) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = BooksColors.CardElevated,
    ) {
        content()
    }
}

@Composable
private fun AppBottomSheetFooter(onApply: () -> Unit) {
    AppButton(
        text = StringsApp.apply,
        onClick = onApply,
        expand = true,
        modifier = Modifier.padding(bottom = 12.dp),
    )
}

/**
 * Simple full-width text field for bottom-sheet forms.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
) {
    SharedAppTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = Modifier.fillMaxWidth(),
    )
}
