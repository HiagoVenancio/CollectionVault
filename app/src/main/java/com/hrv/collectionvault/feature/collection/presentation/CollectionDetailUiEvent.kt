package com.hrv.collectionvault.feature.collection.presentation

sealed interface CollectionDetailUiEvent {

    data object NavigateBack : CollectionDetailUiEvent

    data class ShowMessage(
        val message: String
    ) : CollectionDetailUiEvent
}