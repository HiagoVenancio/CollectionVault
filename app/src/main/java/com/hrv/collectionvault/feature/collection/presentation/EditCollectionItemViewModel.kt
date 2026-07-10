package com.hrv.collectionvault.feature.collection.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hrv.collectionvault.feature.collection.domain.usecase.GetCollectionItemByIdUseCase
import com.hrv.collectionvault.feature.collection.domain.usecase.UpdateCollectionItemResult
import com.hrv.collectionvault.feature.collection.domain.usecase.UpdateCollectionItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditCollectionItemViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCollectionItemByIdUseCase: GetCollectionItemByIdUseCase,
    private val updateCollectionItemUseCase: UpdateCollectionItemUseCase
) : ViewModel() {

    private val itemId: Long = checkNotNull(savedStateHandle["itemId"])

    private val _uiState = MutableStateFlow(
        EditCollectionItemUiState()
    )

    val uiState: StateFlow<EditCollectionItemUiState> =
        _uiState.asStateFlow()

    private val _events = MutableSharedFlow<EditCollectionItemUiEvent>()

    val events: SharedFlow<EditCollectionItemUiEvent> =
        _events.asSharedFlow()

    init {
        loadItem()
    }

    fun onNameChange(value: String) {
        _uiState.update { currentState ->
            currentState.copy(
                name = value,
                nameError = null
            )
        }
    }

    fun onCategoryChange(value: String) {
        _uiState.update { currentState ->
            currentState.copy(
                category = value,
                categoryError = null
            )
        }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { currentState ->
            currentState.copy(
                description = value,
                descriptionError = null
            )
        }
    }

    fun onSaveClick() {
        val currentState = _uiState.value

        if (currentState.isSaving || currentState.isLoading) {
            return
        }

        viewModelScope.launch {
            try {
                _uiState.update { state ->
                    state.copy(
                        isSaving = true,
                        nameError = null,
                        categoryError = null,
                        descriptionError = null
                    )
                }

                val result = updateCollectionItemUseCase(
                    id = itemId,
                    name = currentState.name,
                    category = currentState.category,
                    description = currentState.description,
                    imageUri = currentState.imageUri
                )

                when (result) {
                    is UpdateCollectionItemResult.Success -> {
                        _uiState.update { state ->
                            state.copy(
                                isSaving = false
                            )
                        }

                        _events.emit(EditCollectionItemUiEvent.NavigateBack)
                    }

                    UpdateCollectionItemResult.NotFound -> {
                        _uiState.update { state ->
                            state.copy(
                                isSaving = false,
                                errorMessage = "Item não encontrado."
                            )
                        }
                    }

                    is UpdateCollectionItemResult.ValidationError -> {
                        _uiState.update { state ->
                            state.copy(
                                isSaving = false,
                                nameError = result.nameError,
                                categoryError = result.categoryError,
                                descriptionError = result.descriptionError
                            )
                        }
                    }
                }
            } catch (exception: Exception) {
                if (exception is CancellationException) {
                    throw exception
                }

                _uiState.update { state ->
                    state.copy(
                        isSaving = false
                    )
                }

                _events.emit(
                    EditCollectionItemUiEvent.ShowMessage(
                        message = "Não foi possível atualizar o item."
                    )
                )
            }
        }
    }

    fun onImageUriChange(imageUri: String?) {
        _uiState.update { currentState ->
            currentState.copy(
                imageUri = imageUri
            )
        }
    }

    private fun loadItem() {
        viewModelScope.launch {
            try {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = true,
                        errorMessage = null
                    )
                }

                val item = getCollectionItemByIdUseCase(itemId)

                if (item == null) {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = "Item não encontrado."
                        )
                    }

                    return@launch
                }

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        name = item.name,
                        category = item.category,
                        description = item.description,
                        imageUri = item.imageUri,
                        errorMessage = null
                    )
                }
            } catch (exception: Exception) {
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
        }
    }
}