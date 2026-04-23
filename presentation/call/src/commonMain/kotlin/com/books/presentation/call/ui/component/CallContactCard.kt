package com.books.presentation.call.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.domain.model.domain.CallBookContactDomain
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.utils.Formatters
import com.books.shared.widgets.button.AppButton
import com.books.shared.widgets.card.AppSurfaceCard
import com.books.shared.widgets.state.AppStateChip

@Composable
fun CallContactCard(
    contact: CallBookContactDomain,
    onCall: () -> Unit,
) {
    AppSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = BooksColors.CardElevated,
        contentPadding = 14,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                CallContactAvatar(
                    initial = contact.name.firstOrNull()?.uppercase() ?: "?",
                )
                CallContactDetails(contact = contact)
            }
            CallContactActions(
                priorityLabel = Formatters.priority(contact.priority),
                onCall = onCall,
            )
        }
    }
}

@Composable
private fun CallContactDetails(contact: CallBookContactDomain) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = contact.name,
            color = BooksColors.Ink,
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = contact.genre,
            color = BooksColors.MutedText,
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = contact.phone,
            color = BooksColors.MutedText,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun CallContactActions(
    priorityLabel: String,
    onCall: () -> Unit,
) {
    Column(
        modifier = Modifier.width(90.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AppStateChip(
            text = priorityLabel,
            containerColor = BooksColors.Sand,
            contentColor = BooksColors.Ink,
        )
        AppButton(
            text = StringsApp.callAction,
            onClick = onCall,
            compact = true,
        )
    }
}
