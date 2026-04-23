package com.books.shared.widgets.state

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.widgets.button.AppPrimaryButton
import com.books.shared.widgets.card.AppSurfaceCard

/**
 * Shared error card with optional retry action.
 */
@Composable
fun AppErrorState(
    message: String,
    drawableRes: Int,
    onRetry: (() -> Unit)? = null,
) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = BooksColors.ErrorContainer,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.Text(
                text = message,
                color = BooksColors.Error,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (onRetry != null) {
                AppPrimaryButton(
                    text = StringsApp.retry,
                    onClick = onRetry,
                )
            }
        }
    }
}
