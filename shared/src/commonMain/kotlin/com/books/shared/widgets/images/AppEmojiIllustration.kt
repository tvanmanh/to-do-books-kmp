package com.books.shared.widgets.images

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.books.shared.rsc.color.BooksColors

/**
 * Displays an emoji inside the shared rounded illustration frame.
 */
@Composable
fun AppEmojiIllustration(
    emoji: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(BooksColors.CardElevated, RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = emoji,
            fontSize = 40.sp,
            textAlign = TextAlign.Center,
        )
    }
}
