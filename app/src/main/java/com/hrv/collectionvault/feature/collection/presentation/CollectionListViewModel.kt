package com.hrv.collectionvault.feature.collection.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem
import com.hrv.collectionvault.feature.collection.domain.usecase.GetCollectionItemsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CollectionListViewModel @Inject constructor(
    private val getCollectionItemsUseCase: GetCollectionItemsUseCase,
    private val collectionListItemsProcessor: CollectionListItemsProcessor
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CollectionListUiState()
    )

    val uiState: StateFlow<CollectionListUiState> = _uiState.asStateFlow()

    private var loadItemsJob: Job? = null

    private val searchQuery = MutableStateFlow("")

    private val selectedCategory = MutableStateFlow<String?>(null)

    private val selectedSortOption = MutableStateFlow(
        CollectionSortOption.NEWEST
    )

    init {
        loadItems()
    }

    fun onSortOptionSelected(sortOption: CollectionSortOption) {
        selectedSortOption.value = sortOption
    }

    fun onCategorySelected(category: String?) {
        val newCategory = if (selectedCategory.value == category) {
            null
        } else {
            category
        }

        selectedCategory.value = newCategory
    }

    fun onSearchQueryChange(value: String) {
        searchQuery.value = value

        _uiState.update { currentState ->
            currentState.copy(
                searchQuery = value
            )
        }
    }

    @OptIn(FlowPreview::class)
    private fun loadItems() {

        loadItemsJob?.cancel()

        loadItemsJob = viewModelScope.launch {
            combine(
                getCollectionItemsUseCase(),
                searchQuery.debounce(300),
                selectedCategory,
                selectedSortOption
            ) { items, query, category, sortOption ->
                val processingResult = collectionListItemsProcessor.process(
                    items = items,
                    query = query,
                    selectedCategory = category,
                    sortOption = sortOption
                )

                CollectionListResult(
                    items = processingResult.items,
                    availableCategories = processingResult.availableCategories,
                    selectedCategory = category,
                    selectedSortOption = sortOption
                )
            }
                .onStart {
                    _uiState.update { currentState ->
                        currentState.copy(isLoading = true, errorMessage = null)
                    }
                }
                .catch { exception ->
                    if (exception is CancellationException) {
                        throw exception
                    }

                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = "Não foi possivel carregar coleções"
                        )
                    }
                }
                .collectLatest { result ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = result.items,
                            availableCategories = result.availableCategories,
                            selectedCategory = result.selectedCategory,
                            selectedSortOption = result.selectedSortOption,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    private data class CollectionListResult(
        val items: List<CollectibleItem>,
        val availableCategories: List<String>,
        val selectedCategory: String?,
        val selectedSortOption: CollectionSortOption
    )

    fun onRetryClick() {
        loadItems()
    }
}