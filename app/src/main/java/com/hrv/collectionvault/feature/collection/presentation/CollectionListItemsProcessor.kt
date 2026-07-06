package com.hrv.collectionvault.feature.collection.presentation

import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import javax.inject.Inject

class CollectionListItemsProcessor @Inject constructor() {

    // NOVO:
    // Centraliza o processamento dos itens da lista:
    // filtro por busca, filtro por categoria, ordenação e categorias disponíveis.
    fun process(
        items: List<CollectibleItem>,
        query: String,
        selectedCategory: String?,
        sortOption: CollectionSortOption
    ): CollectionListProcessingResult {
        val availableCategories = extractCategories(
            items = items
        )

        val filteredAndSortedItems = filterAndSortItems(
            items = items,
            query = query,
            selectedCategory = selectedCategory,
            sortOption = sortOption
        )

        return CollectionListProcessingResult(
            items = filteredAndSortedItems,
            availableCategories = availableCategories
        )
    }

    private fun filterAndSortItems(
        items: List<CollectibleItem>,
        query: String,
        selectedCategory: String?,
        sortOption: CollectionSortOption
    ): List<CollectibleItem> {
        val normalizedQuery = query.trim()
        val normalizedSelectedCategory = selectedCategory?.trim()

        val filteredItems = items.filter { item ->
            val matchesQuery = normalizedQuery.isBlank() ||
                    item.name.contains(
                        other = normalizedQuery,
                        ignoreCase = true
                    ) ||
                    item.category.contains(
                        other = normalizedQuery,
                        ignoreCase = true
                    ) ||
                    item.description.contains(
                        other = normalizedQuery,
                        ignoreCase = true
                    )

            val matchesCategory = normalizedSelectedCategory == null ||
                    item.category.trim().equals(
                        other = normalizedSelectedCategory,
                        ignoreCase = true
                    )

            matchesQuery && matchesCategory
        }

        return when (sortOption) {
            CollectionSortOption.NEWEST -> {
                filteredItems.sortedByDescending { item ->
                    item.id
                }
            }

            CollectionSortOption.OLDEST -> {
                filteredItems.sortedBy { item ->
                    item.id
                }
            }

            CollectionSortOption.NAME_ASC -> {
                filteredItems.sortedBy { item ->
                    item.name.lowercase()
                }
            }

            CollectionSortOption.NAME_DESC -> {
                filteredItems.sortedByDescending { item ->
                    item.name.lowercase()
                }
            }

            CollectionSortOption.CATEGORY_ASC -> {
                filteredItems.sortedBy { item ->
                    item.category.lowercase()
                }
            }
        }
    }

    private fun extractCategories(
        items: List<CollectibleItem>
    ): List<String> {
        return items
            .map { item ->
                item.category.trim()
            }
            .filter { category ->
                category.isNotBlank()
            }
            .distinctBy { category ->
                category.lowercase()
            }
            .sorted()
    }
}