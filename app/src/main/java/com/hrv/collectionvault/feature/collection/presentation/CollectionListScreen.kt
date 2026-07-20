package com.hrv.collectionvault.feature.collection.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.hrv.collectionvault.feature.collection.domain.model.CollectibleItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionListScreen(
    onItemClick: (Long) -> Unit,
    onAddItemClick: () -> Unit,
    viewModel: CollectionListViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Minhas coleções",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddItemClick
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Adicionar item"
                )
            }
        }
    ) { paddingValues ->
        CollectionListContent(
            uiState = uiState.value,
            onItemClick = onItemClick,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onCategorySelected = viewModel::onCategorySelected,
            onSortOptionSelected = viewModel::onSortOptionSelected,
            onRetryClick = viewModel::onRetryClick,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
private fun CollectionListContent(
    uiState: CollectionListUiState,
    onItemClick: (Long) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onSortOptionSelected: (CollectionSortOption) -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        Text(
            text = "Itens cadastrados na sua coleção.",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 8.dp)
        )

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            label = {
                Text(text = "Buscar")
            },
            placeholder = {
                Text(text = "Nome, categoria ou descrição")
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        )

        if (uiState.availableCategories.isNotEmpty()) {
            CollectionCategoryFilters(
                categories = uiState.availableCategories,
                selectedCategory = uiState.selectedCategory,
                onCategorySelected = onCategorySelected,
                modifier = Modifier.padding(top = 16.dp)
            )
        }

        CollectionSortSelector(
            selectedSortOption = uiState.selectedSortOption,
            onSortOptionSelected = onSortOptionSelected,
            modifier = Modifier.padding(top = 12.dp)
        )

        when {
            uiState.isLoading -> {
                CollectionLoadingState()
            }

            uiState.errorMessage != null -> {
                CollectionErrorState(
                    uiState.errorMessage,
                    onRetryClick = onRetryClick
                )
            }

            uiState.items.isEmpty() && uiState.searchQuery.isNotBlank() -> {
                CollectionSearchEmptyState(
                    query = uiState.searchQuery,
                    selectedCategory = uiState.selectedCategory
                )
            }

            uiState.items.isEmpty() -> {
                CollectionEmptyState()
            }

            else -> {
                CollectionList(uiState.items, onItemClick = onItemClick)
            }
        }
    }
}

@Composable
private fun CollectionLoadingState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()

        Text(
            text = "Carregando coleções...",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
private fun CollectionErrorState(
    message: String,
    onRetryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )

        Button(
            onClick = onRetryClick,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text(text = "Tentar novamente")
        }
    }
}

@Composable
private fun CollectionEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Nenhum item cadastrado ainda.",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = "Em breve você poderá adicionar seus itens favoritos.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun CollectionList(
    items: List<CollectibleItem>,
    onItemClick: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        items(
            items = items,
            key = { item -> item.id }
        ) { item ->
            CollectibleItemCard(
                item = item,
                onClick = {
                    onItemClick(item.id)
                }
            )
        }
    }
}

@Composable
private fun CollectibleItemCard(
    item: CollectibleItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            if (item.imageUri != null) {
                AsyncImage(
                    model = item.imageUri,
                    contentDescription = "Imagem de ${item.name}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = item.category,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 4.dp)
            )

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun CollectionSearchEmptyState(
    query: String,
    selectedCategory: String?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Nenhum resultado encontrado.",
            style = MaterialTheme.typography.titleMedium
        )

        val message = when {
            query.isNotBlank() && selectedCategory != null -> {
                "Não encontramos itens para \"$query\" na categoria \"$selectedCategory\"."
            }

            query.isNotBlank() -> {
                "Não encontramos itens para \"$query\"."
            }

            selectedCategory != null -> {
                "Não encontramos itens na categoria \"$selectedCategory\"."
            }

            else -> {
                "Nenhum item encontrado."
            }
        }

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun CollectionCategoryFilters(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = {
                    onCategorySelected(null)
                },
                label = {
                    Text(text = "Todas")
                }
            )
        }

        items(
            items = categories,
            key = { category ->
                category
            }
        ) { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = {
                    onCategorySelected(category)
                },
                label = {
                    Text(text = category)
                }
            )
        }
    }
}

@Composable
private fun CollectionSortSelector(
    selectedSortOption: CollectionSortOption,
    onSortOptionSelected: (CollectionSortOption) -> Unit,
    modifier: Modifier = Modifier
) {
    var isMenuExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedButton(
            onClick = {
                isMenuExpanded = true
            }
        ) {
            Text(
                text = "Ordenar: ${selectedSortOption.label}"
            )
        }

        DropdownMenu(
            expanded = isMenuExpanded,
            onDismissRequest = {
                isMenuExpanded = false
            }
        ) {
            CollectionSortOption.entries.forEach { sortOption ->
                DropdownMenuItem(
                    text = {
                        Text(text = sortOption.label)
                    },
                    onClick = {
                        onSortOptionSelected(sortOption)
                        isMenuExpanded = false
                    }
                )
            }
        }
    }
}