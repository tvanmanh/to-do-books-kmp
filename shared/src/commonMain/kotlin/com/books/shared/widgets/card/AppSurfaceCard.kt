package com.books.shared.widgets.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.books.shared.rsc.color.BooksColors

/**
 * Shared elevated surface with the app border, corner radius, optional click handling, and padding.
 */
@Composable
fun AppSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = BooksColors.Card,
    onClick: (() -> Unit)? = null,
    contentPadding: Int = 18,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .border(width = 1.dp, color = BooksColors.Border, shape = shape)
            .background(containerColor, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding.dp),
    ) {
        content()
    }
}
