package com.books.shared.widgets.appBar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.books.shared.rsc.color.BooksColors

/**
 * Shared top app bar with optional back navigation, subtitle, and trailing action content.
 */
@Composable
fun AppTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            AppBackButton(onBack = onBack)
        }
        AppTopBarTitle(
            title = title,
            subtitle = subtitle,
            isCentered = onBack == null,
            modifier = Modifier.weight(1f),
        )
        AppTopBarAction(action = action, showPlaceholder = onBack != null)
    }
}

@Composable
private fun AppBackButton(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .border(1.dp, BooksColors.Border, CircleShape)
            .background(BooksColors.CardElevated, CircleShape)
            .clickable(onClick = onBack),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = "Back",
            tint = BooksColors.Ink,
            modifier = Modifier.size(26.dp),
        )
    }
}

@Composable
private fun AppTopBarTitle(
    title: String,
    subtitle: String?,
    isCentered: Boolean,
    modifier: Modifier,
) {
    val alignment = if (isCentered) TextAlign.Center else TextAlign.Start

    Column(modifier = modifier) {
        Text(
            text = title,
            color = BooksColors.Ink,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = alignment,
            modifier = Modifier.fillMaxWidth(),
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                color = BooksColors.MutedText,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = alignment,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AppTopBarAction(
    action: (@Composable () -> Unit)?,
    showPlaceholder: Boolean,
) {
    when {
        action != null -> action()
        showPlaceholder -> Box(modifier = Modifier.size(42.dp))
    }
}
