package com.books.presentation.call.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.books.shared.rsc.color.BooksColors

@Composable
fun CallContactAvatar(
    initial: String,
    accentColor: Color = BooksColors.AccentBlue,
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .border(1.dp, accentColor.copy(alpha = 0.22f), CircleShape)
            .background(accentColor.copy(alpha = 0.12f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            color = accentColor,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}
