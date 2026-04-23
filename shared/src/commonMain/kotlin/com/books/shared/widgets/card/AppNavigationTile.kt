package com.books.shared.widgets.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.shared.rsc.color.BooksColors
import com.books.shared.widgets.state.AppStateChip

/**
 * Clickable card for navigating from the home screen into a feature flow.
 */
@Composable
fun AppNavigationTile(
    title: String,
    description: String,
    badge: String,
    onClick: () -> Unit,
) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = BooksColors.CardElevated,
        onClick = onClick,
        contentPadding = 14,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppNavigationTileHeader(title = title, badge = badge)
            AppNavigationTileDescription(description = description)
        }
    }
}

@Composable
private fun AppNavigationTileHeader(
    title: String,
    badge: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            color = BooksColors.Ink,
            style = MaterialTheme.typography.titleMedium,
        )
        AppStateChip(
            text = badge,
            containerColor = BooksColors.Sand,
            contentColor = BooksColors.Ink,
        )
    }
}

@Composable
private fun AppNavigationTileDescription(description: String) {
    Text(
        text = description,
        color = BooksColors.MutedText,
        style = MaterialTheme.typography.bodyMedium,
    )
}
