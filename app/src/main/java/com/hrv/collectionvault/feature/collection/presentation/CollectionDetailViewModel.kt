package com.hrv.collectionvault.feature.collection.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hrv.collectionvault.feature.collection.domain.usecase.DeleteCollectionItemUseCase
import com.hrv.collectionvault.feature.collection.domain.usecase.GetCollectionItemByIdUseCase
import com.hrv.collectionvault.feature.collection.domain.usecase.ObserveCollectionItemByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class CollectionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCollectionItemByIdUseCase: GetCollectionItemByIdUseCase,
    private val observeCollectionItemByIdUseCase: ObserveCollectionItemByIdUseCase,
    private val deleteCollectionItemUseCase: DeleteCollectionItemUseCase
) : ViewModel() {

    private val itemId: Long = checkNotNull(savedStateHandle["itemId"])

    private val _uiState = MutableStateFlow(
        CollectionDetailUiState()
    )

    val uiState: StateFlow<CollectionDetailUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CollectionDetailUiEvent>()

    val events: SharedFlow<CollectionDetailUiEvent> =
        _events.asSharedFlow()

    init {
        observeItem()
    }

    fun onDeleteClick() {
        _uiState.update { currentState ->
            currentState.copy(
                isDeleteConfirmationVisible = true
            )
        }
    }

    fun onDismissDeleteConfirmation() {
        _uiState.update { currentState ->
            currentState.copy(
                isDeleteConfirmationVisible = false
            )
        }
    }

    fun onConfirmDeleteClick() {
        val currentState = _uiState.value

        if (currentState.isDeleting) {
            return
        }

        viewModelScope.launch {
            try {
                _uiState.update { state ->
                    state.copy(
                        isDeleting = true,
                        isDeleteConfirmationVisible = false
                    )
                }

                deleteCollectionItemUseCase(itemId)

                _uiState.update { state ->
                    state.copy(
                        isDeleting = false
                    )
                }

                _events.emit(CollectionDetailUiEvent.NavigateBack)
            } catch (exception: Exception) {
                if (exception is CancellationException) {
                    throw exception
                }

                _uiState.update { state ->
                    state.copy(
                        isDeleting = false
                    )
                }

                _events.emit(
                    CollectionDetailUiEvent.ShowMessage(
                        message = "Não foi possível excluir o item."
                    )
                )
            }
        }
    }

    private fun observeItem() {
        viewModelScope.launch {
            observeCollectionItemByIdUseCase(itemId)
                .onStart {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = true,
                            errorMessage = null
                        )
                    }
                }
                .catch { exception ->
                    if (exception is CancellationException) {
                        throw exception
                    }

                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = "Não foi possível carregar o item."
                        )
                    }
                }
                .collectLatest { item ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            item = item,
                            errorMessage = null
                        )
                    }
                }
        }
    }

}