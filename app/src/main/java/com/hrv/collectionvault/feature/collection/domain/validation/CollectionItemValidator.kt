package com.hrv.collectionvault.feature.collection.domain.validation

import javax.inject.Inject

class CollectionItemValidator @Inject constructor() {

    // Centraliza as regras de validação usadas tanto no cadastro quanto na edição.
    fun validate(
        name: String,
        category: String,
        description: String
    ): CollectionItemValidationResult {
        val nameError = when {
            name.isBlank() -> {
                "Informe o nome do item."
            }

            name.length < 2 -> {
                "O nome precisa ter pelo menos 2 caracteres."
            }

            else -> null
        }

        val categoryError = when {
            category.isBlank() -> {
                "Informe a categoria do item."
            }

            category.length < 2 -> {
                "A categoria precisa ter pelo menos 2 caracteres."
            }

            else -> null
        }

        val descriptionError = when {
            description.length > 300 -> {
                "A descrição deve ter no máximo 300 caracteres."
            }

            else -> null
        }

        return CollectionItemValidationResult(
            nameError = nameError,
            categoryError = categoryError,
            descriptionError = descriptionError
        )
    }
}