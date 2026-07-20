package com.hrv.collectionvault.feature.collection.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hrv.collectionvault.feature.collection.domain.storage.CollectionImageStorage
import com.hrv.collectionvault.feature.collection.domain.usecase.AddCollectionItemResult
import com.hrv.collectionvault.feature.collection.domain.usecase.AddCollectionItemUseCase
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
class AddCollectionItemViewModel @Inject constructor(
    private val addCollectionItemUseCase: AddCollectionItemUseCase,
    private val collectionImageStorage: CollectionImageStorage
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AddCollectionItemUiState()
    )

    val uiState: StateFlow<AddCollectionItemUiState> =
        _uiState.asStateFlow()

    // NOVO:
    // SharedFlow para eventos únicos, como navegação e snackbar.
    private val _events = MutableSharedFlow<AddCollectionItemUiEvent>()

    val events: SharedFlow<AddCollectionItemUiEvent> =
        _events.asSharedFlow()

    fun onImageUriChange(imageUri: String?) {
        val previousImageUri = _uiState.value.imageUri

        if (imageUri == null) {
            viewModelScope.launch {
                if (previousImageUri != null) {
                    collectionImageStorage.deleteImage(
                        imageUri = previousImageUri
                    )
                }

                _uiState.update { currentState ->
                    currentState.copy(
                        imageUri = null
                    )
                }
            }

            return
        }

        viewModelScope.launch {
            try {
                val savedImageUri = collectionImageStorage.saveImage(
                    sourceUri = imageUri
                )

                if (savedImageUri == null) {
                    _events.emit(
                        AddCollectionItemUiEvent.ShowMessage(
                            message = "Não foi possível salvar a imagem."
                        )
                    )
                    return@launch
                }

                if (previousImageUri != null && previousImageUri != savedImageUri) {
                    collectionImageStorage.deleteImage(
                        imageUri = previousImageUri
                    )
                }

                _uiState.update { currentState ->
                    currentState.copy(
                        imageUri = savedImageUri
                    )
                }
            } catch (exception: Exception) {
                if (exception is CancellationException) {
                    throw exception
                }

                _events.emit(
                    AddCollectionItemUiEvent.ShowMessage(
                        message = "Não foi possível salvar a imagem."
                    )
                )
            }
        }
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

        if (currentState.isSaving) {
            return
        }

        viewModelScope.launch {
            try {
                _uiState.update {
                    it.copy(
                        isSaving = true,
                        nameError = null,
                        categoryError = null,
                        descriptionError = null
                    )
                }

                val result = addCollectionItemUseCase(
                    name = currentState.name.trim(),
                    category = currentState.category.trim(),
                    description = currentState.description.trim(),
                    imageUri = currentState.imageUri
                )

                when (result) {
                    is AddCollectionItemResult.Success -> {
                        _uiState.update {
                            it.copy(
                                isSaving = false
                            )
                        }

                        _events.emit(AddCollectionItemUiEvent.NavigateBack)
                    }

                    is AddCollectionItemResult.ValidationError -> {
                        _uiState.update {
                            it.copy(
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

                _uiState.update {
                    it.copy(
                        isSaving = false
                    )
                }

                _events.emit(
                    AddCollectionItemUiEvent.ShowMessage(
                        message = "Não foi possível salvar o item."
                    )
                )
            }
        }
    }
}