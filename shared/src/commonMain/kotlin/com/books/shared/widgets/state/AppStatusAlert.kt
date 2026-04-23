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
import com.books.shared.widgets.card.AppSurfaceCard

/**
 * Shared offline alert card shown when network-dependent actions are unavailable.
 */
@Composable
fun AppOfflineAlert(
    title: String = StringsApp.offlineTitle,
    message: String,
) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = BooksColors.ErrorContainer,
        contentPadding = 14,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            androidx.compose.material3.Text(
                text = title,
                color = BooksColors.Error,
                style = MaterialTheme.typography.titleMedium,
            )
            androidx.compose.material3.Text(
                text = message,
                color = BooksColors.Error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
