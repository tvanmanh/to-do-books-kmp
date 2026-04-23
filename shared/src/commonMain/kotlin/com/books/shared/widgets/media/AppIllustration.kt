package com.books.shared.widgets.media

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.books.shared.widgets.images.AppEmojiIllustration

/**
 * Placeholder illustration renderer for shared asset identifiers.
 */
@Composable
fun AppIllustration(
    drawableRes: Int,
    modifier: Modifier = Modifier,
) {
    AppEmojiIllustration(
        emoji = "\uD83D\uDCDA",
        modifier = modifier,
    )
}
