package com.books.presentation.call.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.books.domain.model.domain.CallBookContactDomain
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.utils.Formatters
import com.books.shared.widgets.button.AppButton
import com.books.shared.widgets.card.AppSurfaceCard

@Composable
fun CallActiveDialog(
    contact: CallBookContactDomain,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BooksColors.CardElevated,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = StringsApp.calling,
                    color = BooksColors.Ink,
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CallContactAvatar(
                        initial = contact.name.firstOrNull()?.uppercase() ?: "?",
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = contact.name,
                            color = BooksColors.Ink,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = contact.genre,
                            color = BooksColors.MutedText,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = BooksColors.Sand.copy(alpha = 0.42f),
                    contentPadding = 14,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = contact.phone,
                            color = BooksColors.Ink,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = StringsApp.priority(Formatters.priority(contact.priority)),
                            color = BooksColors.MutedText,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                AppButton(
                    text = StringsApp.endCall,
                    onClick = onDismiss,
                    expand = true,
                    containerColor = BooksColors.Error,
                    contentColor = BooksColors.Paper,
                )
            }
        },
        confirmButton = {},
    )
}
