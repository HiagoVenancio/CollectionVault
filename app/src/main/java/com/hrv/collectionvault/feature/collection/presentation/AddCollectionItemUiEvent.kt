package com.hrv.collectionvault.feature.collection.presentation

sealed interface AddCollectionItemUiEvent {

    // NOVO:
    // Evento único para voltar após salvar.
    data object NavigateBack : AddCollectionItemUiEvent

    // NOVO:
    // Evento único para mostrar mensagem.
    data class ShowMessage(
        val message: String
    ) : AddCollectionItemUiEvent
}