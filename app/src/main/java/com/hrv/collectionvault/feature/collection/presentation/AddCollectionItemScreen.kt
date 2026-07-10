package com.hrv.collectionvault.feature.collection.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hrv.collectionvault.feature.collection.presentation.components.CollectionItemFormContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCollectionItemScreen(
    onNavigateBack: () -> Unit,
    viewModel: AddCollectionItemViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    // NOVO:
    // Coleta eventos únicos da ViewModel.
    // Navegação e snackbar não devem ficar dentro do UiState.
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                AddCollectionItemUiEvent.NavigateBack -> {
                    onNavigateBack()
                }

                is AddCollectionItemUiEvent.ShowMessage -> {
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
                    Text(text = "Adicionar item")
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

        CollectionItemFormContent(
            descriptionText = "Cadastre um novo item para sua coleção.",

            name = state.name,
            category = state.category,
            description = state.description,
            imageUri = state.imageUri,

            nameError = state.nameError,
            categoryError = state.categoryError,
            descriptionError = state.descriptionError,

            isSaving = state.isSaving,
            isSaveButtonEnabled = state.isSaveButtonEnabled,

            saveButtonText = "Salvar item",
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