package com.books.shared.widgets.button

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Convenience wrapper for the default primary button style.
 */
@Composable
fun AppPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    expand: Boolean = false,
) {
    AppButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        expand = expand,
    )
}
