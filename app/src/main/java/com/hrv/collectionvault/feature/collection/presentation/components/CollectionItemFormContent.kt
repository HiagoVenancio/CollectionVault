package com.hrv.collectionvault.feature.collection.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CollectionItemFormContent(
    descriptionText: String,

    name: String,
    category: String,
    description: String,

    nameError: String?,
    categoryError: String?,
    descriptionError: String?,

    isSaving: Boolean,
    isSaveButtonEnabled: Boolean,

    saveButtonText: String,
    savingButtonText: String,

    onNameChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSaveClick: () -> Unit,

    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = descriptionText,
            style = MaterialTheme.typography.bodyLarge
        )

        if (isSaving) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = {
                Text(text = "Nome")
            },
            isError = nameError != null,
            supportingText = nameError?.let { errorMessage ->
                {
                    Text(text = errorMessage)
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = category,
            onValueChange = onCategoryChange,
            label = {
                Text(text = "Categoria")
            },
            isError = categoryError != null,
            supportingText = categoryError?.let { errorMessage ->
                {
                    Text(text = errorMessage)
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = {
                Text(text = "Descrição")
            },
            isError = descriptionError != null,
            supportingText = descriptionError?.let { errorMessage ->
                {
                    Text(text = errorMessage)
                }
            },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = onSaveClick,
            enabled = isSaveButtonEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isSaving) {
                    savingButtonText
                } else {
                    saveButtonText
                }
            )
        }
    }
}