package com.books.presentation.sell.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.books.domain.usecase.sell.DeleteSellBooksUseCase
import com.books.domain.usecase.sell.ObserveSellBooksUseCase
import com.books.domain.usecase.sell.SaveSellBookParams
import com.books.domain.usecase.sell.SaveSellBookUseCase
import com.books.domain.usecase.sell.UndoSellDeleteUseCase
import com.books.presentation.sell.state.SellFormState
import com.books.shared.rsc.strings.StringsApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the sell screen.
 *
 * It manages local listing form state, pending listings, delete actions, and undo recovery.
 */
class SellViewModel(
    observeSellBooksUseCase: ObserveSellBooksUseCase,
    private val saveSellBookUseCase: SaveSellBookUseCase,
    private val deleteSellBooksUseCase: DeleteSellBooksUseCase,
    private val undoSellDeleteUseCase: UndoSellDeleteUseCase,
) : ViewModel() {
    val books = observeSellBooksUseCase.call()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _form = MutableStateFlow(SellFormState())
    val form: StateFlow<SellFormState> = _form.asStateFlow()

    fun updateForm(transform: (SellFormState) -> SellFormState) = _form.update(transform)

    fun save() {
        viewModelScope.launch {
            saveSellBookUseCase.call(
                SaveSellBookParams(
                    id = form.value.id,
                    title = form.value.title,
                    author = form.value.author,
                    condition = form.value.condition,
                    price = form.value.price,
                    notes = form.value.notes,
                ),
            ).onSuccess {
                _form.value = SellFormState(message = StringsApp.listingSavedMessage)
            }.onFailure { error ->
                _form.update { current -> current.copy(message = error.message) }
            }
        }
    }

    fun delete(ids: List<String>) {
        viewModelScope.launch {
            deleteSellBooksUseCase.call(ids)
            _form.update { it.copy(message = StringsApp.deletedItems(ids.size)) }
        }
    }

    fun undoDelete() {
        viewModelScope.launch {
            undoSellDeleteUseCase.call()
            _form.update { it.copy(message = StringsApp.undoCompletedMessage) }
        }
    }
}
