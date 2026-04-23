package com.books.shared.widgets.button

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.books.shared.rsc.color.BooksColors

/**
 * Branded button used across screens for primary and tonal actions.
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expand: Boolean = false,
    compact: Boolean = false,
    tonal: Boolean = false,
    enabled: Boolean = true,
    containerColor: Color? = null,
    contentColor: Color? = null,
) {
    val resolvedContainerColor = containerColor ?: if (tonal) BooksColors.Sand else BooksColors.Ink
    val resolvedContentColor = contentColor ?: if (tonal) BooksColors.Ink else BooksColors.Paper

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = if (expand) {
            modifier.fillMaxWidth().height(if (compact) 42.dp else 50.dp)
        } else {
            modifier.height(if (compact) 42.dp else 50.dp)
        },
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = resolvedContainerColor,
            contentColor = resolvedContentColor,
        ),
    ) {
        Text(
            text = text,
            style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
        )
    }
}
