package com.books.shared.widgets.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.books.shared.rsc.color.BooksColors
import com.books.shared.widgets.images.AppEmojiIllustration
import com.books.shared.widgets.media.AppIllustration

/**
 * Hero card variant that renders an emoji illustration.
 */
@Composable
fun AppHeroCard(
    eyebrow: String,
    title: String,
    description: String,
    emoji: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    AppHeroCardScaffold(
        eyebrow = eyebrow,
        title = title,
        description = description,
        modifier = modifier,
        compact = compact,
    ) { artworkModifier ->
        AppEmojiIllustration(
            emoji = emoji,
            modifier = artworkModifier,
        )
    }
}

/**
 * Hero card variant that renders a shared drawable-style illustration identifier.
 */
@Composable
fun AppHeroCard(
    eyebrow: String,
    title: String,
    description: String,
    drawableRes: Int,
    modifier: Modifier = Modifier,
) {
    AppHeroCardScaffold(
        eyebrow = eyebrow,
        title = title,
        description = description,
        modifier = modifier,
        compact = false,
    ) { artworkModifier ->
        AppIllustration(
            drawableRes = drawableRes,
            modifier = artworkModifier,
        )
    }
}

@Composable
private fun AppHeroCardScaffold(
    eyebrow: String,
    title: String,
    description: String,
    modifier: Modifier,
    compact: Boolean,
    artwork: @Composable (Modifier) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heroCardBackground()
            .padding(if (compact) 16.dp else 20.dp),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppHeroCopy(
            eyebrow = eyebrow,
            title = title,
            description = description,
            compact = compact,
            modifier = Modifier.weight(1f),
        )
        AppHeroArtworkFrame(compact = compact, artwork = artwork)
    }
}

@Composable
private fun AppHeroCopy(
    eyebrow: String,
    title: String,
    description: String,
    compact: Boolean,
    modifier: Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
    ) {
        Text(
            text = eyebrow.uppercase(),
            color = BooksColors.Sand,
            style = MaterialTheme.typography.labelMedium,
        )
        Text(
            text = title,
            color = BooksColors.Paper,
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = description,
            color = BooksColors.Sand,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun AppHeroArtworkFrame(
    compact: Boolean,
    artwork: @Composable (Modifier) -> Unit,
) {
    Box(
        modifier = Modifier
            .background(BooksColors.Paper.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
            .border(1.dp, BooksColors.Paper.copy(alpha = 0.18f), RoundedCornerShape(24.dp))
            .width(if (compact) 88.dp else 112.dp)
            .height(if (compact) 88.dp else 112.dp),
        contentAlignment = Alignment.Center,
    ) {
        artwork(
            Modifier
                .width(if (compact) 64.dp else 88.dp)
                .height(if (compact) 64.dp else 88.dp),
        )
    }
}

private fun Modifier.heroCardBackground(): Modifier {
    val shape = RoundedCornerShape(32.dp)
    return background(
        brush = Brush.linearGradient(
            colors = listOf(BooksColors.Ink, BooksColors.AccentBlue),
        ),
        shape = shape,
    ).border(width = 1.dp, color = BooksColors.Border.copy(alpha = 0.2f), shape = shape)
}
