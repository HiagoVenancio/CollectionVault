package com.hrv.collectionvault.feature.collection.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hrv.collectionvault.feature.collection.presentation.components.CollectionItemFormContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCollectionItemScreen(
    onNavigateBack: () -> Unit,
    viewModel: EditCollectionItemViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                EditCollectionItemUiEvent.NavigateBack -> {
                    onNavigateBack()
                }

                is EditCollectionItemUiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(
                        message = event.message
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Editar item")
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        }
    ) { paddingValues ->
        val state = uiState.value

        when {
            state.isLoading -> {
                EditCollectionItemLoadingState(
                    modifier = Modifier.padding(paddingValues)
                )
            }

            state.errorMessage != null -> {
                EditCollectionItemErrorState(
                    message = state.errorMessage,
                    modifier = Modifier.padding(paddingValues)
                )
            }

            else -> {
                // ALTERADO:
                // Antes o formulário estava duplicado nesta tela.
                // Agora usamos o Composable compartilhado.
                CollectionItemFormContent(
                    descriptionText = "Atualize as informações do item.",

                    name = state.name,
                    category = state.category,
                    description = state.description,
                    imageUri = state.imageUri,

                    nameError = state.nameError,
                    categoryError = state.categoryError,
                    descriptionError = state.descriptionError,

                    isSaving = state.isSaving,
                    isSaveButtonEnabled = state.isSaveButtonEnabled,

                    saveButtonText = "Salvar alterações",
                    savingButtonText = "Salvando...",

                    onNameChange = viewModel::onNameChange,
                    onCategoryChange = viewModel::onCategoryChange,
                    onDescriptionChange = viewModel::onDescriptionChange,
                    onImageUriChange = viewModel::onImageUriChange,
                    onSaveClick = viewModel::onSaveClick,

                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

@Composable
private fun EditCollectionItemLoadingState(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()

        Text(
            text = "Carregando item...",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
private fun EditCollectionItemErrorState(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
    }
}