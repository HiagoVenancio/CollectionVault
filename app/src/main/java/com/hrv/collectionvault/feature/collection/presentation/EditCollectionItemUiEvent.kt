package com.hrv.collectionvault.feature.collection.presentation

sealed interface EditCollectionItemUiEvent {

    data object NavigateBack : EditCollectionItemUiEvent

    data class ShowMessage(
        val message: String
    ) : EditCollectionItemUiEvent
}