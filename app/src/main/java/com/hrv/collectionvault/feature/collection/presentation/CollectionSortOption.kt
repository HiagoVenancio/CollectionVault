package com.hrv.collectionvault.feature.collection.presentation

enum class CollectionSortOption(
    val label: String
) {
    NEWEST(
        label = "Mais recentes"
    ),

    OLDEST(
        label = "Mais antigos"
    ),

    NAME_ASC(
        label = "Nome A-Z"
    ),

    NAME_DESC(
        label = "Nome Z-A"
    ),

    CATEGORY_ASC(
        label = "Categoria A-Z"
    )
}