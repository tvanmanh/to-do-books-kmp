package com.books.presentation.sell.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.books.domain.model.domain.SellBookDomain
import com.books.presentation.sell.state.SellFormState
import com.books.presentation.sell.ui.component.SellBookCard
import com.books.presentation.sell.ui.component.SellCreateListingSheet
import com.books.presentation.sell.viewmodel.SellViewModel
import com.books.shared.utils.rememberNetworkStatus
import com.books.shared.rsc.color.BooksColors
import com.books.shared.rsc.strings.StringsApp
import com.books.shared.utils.toggleItem
import com.books.shared.widgets.appBar.AppTopBar
import com.books.shared.widgets.button.AppButton
import com.books.shared.widgets.card.AppHeroCard
import com.books.shared.widgets.state.AppOfflineAlert
import org.koin.compose.viewmodel.koinViewModel

/**
 * Sell screen that manages local listings, create-listing entry, bulk selection, delete, and undo.
 */
@Composable
fun SellScreen(
    onBack: () -> Unit,
    viewModel: SellViewModel = koinViewModel(),
) {
    val books by viewModel.books.collectAsState()
    val form by viewModel.form.collectAsState()

    SellScaffold(
        onBack = onBack,
        books = books,
        form = form,
        onFormChange = viewModel::updateForm,
        onSave = viewModel::save,
        onUndoDelete = viewModel::undoDelete,
        onDelete = viewModel::delete,
    )
}

@Composable
private fun SellScaffold(
    onBack: () -> Unit,
    books: List<SellBookDomain>,
    form: SellFormState,
    onFormChange: ((SellFormState) -> SellFormState) -> Unit,
    onSave: () -> Unit,
    onUndoDelete: () -> Unit,
    onDelete: (List<String>) -> Unit,
) {
    var showCreateSheet by remember { mutableStateOf(false) }
    var awaitingSaveResult by remember { mutableStateOf(false) }
    var selectionMode by rememberSaveable { mutableStateOf(false) }
    var selectedIds by rememberSaveable { mutableStateOf(emptySet<String>()) }
    val snackbarHostState = remember { SnackbarHostState() }
    var deletedCount by remember { mutableStateOf(0) }
    var deleteEventNonce by remember { mutableStateOf(0) }
    val isOnline = rememberNetworkStatus()

    LaunchedEffect(form.message, awaitingSaveResult) {
        if (!awaitingSaveResult || form.message == null) return@LaunchedEffect
        if (form.message == StringsApp.listingSavedMessage) {
            showCreateSheet = false
        }
        awaitingSaveResult = false
    }

    LaunchedEffect(books, selectionMode) {
        selectedIds = selectedIds.intersect(books.map { it.id }.toSet())
        if (selectionMode && books.isEmpty()) {
            selectionMode = false
        }
    }

    LaunchedEffect(deleteEventNonce) {
        if (deletedCount <= 0) return@LaunchedEffect

        when (
            snackbarHostState.showSnackbar(
                message = StringsApp.deletedItems(deletedCount),
                actionLabel = StringsApp.undo,
                withDismissAction = true,
            )
        ) {
            SnackbarResult.ActionPerformed -> onUndoDelete()
            SnackbarResult.Dismissed -> Unit
        }
        deletedCount = 0
    }

    val deleteWithUndo: (List<String>) -> Unit = { ids ->
        onDelete(ids)
        deletedCount = ids.size
        deleteEventNonce += 1
    }

    Scaffold(
        topBar = {
            SellHeader(
                onBack = onBack,
                selectionMode = selectionMode,
                selectedCount = selectedIds.size,
                canSelect = books.isNotEmpty(),
                onEnterSelectionMode = { selectionMode = true },
                onExitSelectionMode = {
                    selectionMode = false
                    selectedIds = emptySet()
                },
                onDeleteSelected = {
                    if (selectedIds.isNotEmpty()) {
                        deleteWithUndo(selectedIds.toList())
                        selectedIds = emptySet()
                        selectionMode = false
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (!selectionMode) {
                SellAddButton(onClick = { showCreateSheet = true })
            }
        },
    ) { innerPadding ->
        SellList(
            books = books,
            isOnline = isOnline,
            selectionMode = selectionMode,
            selectedIds = selectedIds,
            onDelete = deleteWithUndo,
            onSelectionToggle = { id -> selectedIds = selectedIds.toggleItem(id) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        )
    }

    if (showCreateSheet) {
        SellCreateListingSheet(
            form = form,
            onDismiss = {
                showCreateSheet = false
                awaitingSaveResult = false
            },
            onApply = {
                awaitingSaveResult = true
                onSave()
            },
            onFormChange = onFormChange,
        )
    }
}

@Composable
private fun SellList(
    books: List<SellBookDomain>,
    isOnline: Boolean,
    selectionMode: Boolean,
    selectedIds: Set<String>,
    onDelete: (List<String>) -> Unit,
    onSelectionToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        sellListHeader(isOnline = isOnline)
        sellBookRows(
            books = books,
            selectionMode = selectionMode,
            selectedIds = selectedIds,
            onDelete = onDelete,
            onSelectionToggle = onSelectionToggle,
        )
    }
}

private fun LazyListScope.sellListHeader(isOnline: Boolean) {
    item { SellHeroSection() }
    if (!isOnline) {
        item { AppOfflineAlert(message = StringsApp.sellOfflineMessage) }
    }
}

private fun LazyListScope.sellBookRows(
    books: List<SellBookDomain>,
    selectionMode: Boolean,
    selectedIds: Set<String>,
    onDelete: (List<String>) -> Unit,
    onSelectionToggle: (String) -> Unit,
) {
    items(books, key = { it.id }) { book ->
        SellBookCard(
            book = book,
            onDelete = { onDelete(listOf(book.id)) },
            selectionMode = selectionMode,
            selected = book.id in selectedIds,
            onSelectionToggle = { onSelectionToggle(book.id) },
        )
    }
}

@Composable
private fun SellHeader(
    onBack: () -> Unit,
    selectionMode: Boolean,
    selectedCount: Int,
    canSelect: Boolean,
    onEnterSelectionMode: () -> Unit,
    onExitSelectionMode: () -> Unit,
    onDeleteSelected: () -> Unit,
) {
    AppTopBar(
        title = StringsApp.sellTitle,
        onBack = onBack,
        action = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (selectionMode) {
                    AppButton(
                        text = StringsApp.cancel,
                        onClick = onExitSelectionMode,
                        compact = true,
                        tonal = true,
                    )
                    if (selectedCount > 0) {
                        AppButton(
                            text = "${StringsApp.delete} (${selectedCount})",
                            onClick = onDeleteSelected,
                            compact = true,
                        )
                    }
                } else if (canSelect) {
                    AppButton(
                        text = StringsApp.select,
                        onClick = onEnterSelectionMode,
                        compact = true,
                        tonal = true,
                    )
                }
            }
        },
    )
}

@Composable
private fun SellAddButton(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = BooksColors.Ink,
        contentColor = BooksColors.Paper,
    ) {
        Text(
            text = "+",
            style = MaterialTheme.typography.headlineMedium,
        )
    }
}

@Composable
private fun SellHeroSection() {
    AppHeroCard(
        eyebrow = StringsApp.sellHeroEyebrow,
        title = StringsApp.sellHeroTitle,
        description = StringsApp.sellHeroDescription,
        emoji = "\uD83E\uDDFE",
        compact = true,
    )
}
