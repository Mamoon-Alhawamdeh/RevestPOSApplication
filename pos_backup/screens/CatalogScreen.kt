package com.revest.pos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.revest.pos.presentation.events.ProductListEvent
import com.revest.pos.presentation.viewmodels.ProductListViewModel
import com.revest.pos.ui.components.ErrorMessage
import com.revest.pos.ui.components.LoadingIndicator
import com.revest.pos.ui.components.ProductCard
import com.revest.pos.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    viewModel: ProductListViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Search Bar with Refresh Button
        SearchBarWithRefresh(
            query = state.searchQuery,
            onQueryChange = { query ->
                viewModel.onEvent(ProductListEvent.SearchProducts(query))
            },
            onClear = {
                viewModel.onEvent(ProductListEvent.SearchProducts(""))
            },
            onRefresh = {
                viewModel.onEvent(ProductListEvent.RefreshProducts)
            },
            isRefreshing = state.isRefreshing,
            modifier = Modifier.padding(Spacing.screenPadding)
        )

        // Error Message
        if (state.hasError) {
            ErrorMessage(
                message = state.error ?: "Unknown error",
                onRetry = {
                    viewModel.onEvent(ProductListEvent.ClearError)
                    viewModel.onEvent(ProductListEvent.LoadProducts)
                },
                modifier = Modifier.padding(Spacing.screenPadding)
            )
        }

        // Content
        when {
            state.isLoading && state.products.isEmpty() -> {
                LoadingIndicator(
                    message = "Loading products..."
                )
            }

            state.isEmpty -> {
                EmptyProductsMessage(
                    onRefresh = { viewModel.onEvent(ProductListEvent.RefreshProducts) }
                )
            }

            else -> {
                ProductGrid(
                    products = state.displayProducts,
                    onAddToCart = { product ->
                        viewModel.onEvent(ProductListEvent.AddToCart(product))
                    }
                )
            }
        }
    }
}

@Composable
private fun SearchBarWithRefresh(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onRefresh: () -> Unit,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search products...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search"
                )
            },
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            singleLine = true
        )

        // Refresh Button
        IconButton(
            onClick = onRefresh,
            enabled = !isRefreshing
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = if (isRefreshing) "Refreshing..." else "Refresh products"
            )
        }
    }
}

@Composable
private fun ProductGrid(
    products: List<com.revest.pos.domain.entities.Product>,
    onAddToCart: (com.revest.pos.domain.entities.Product) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = Spacing.productCardWidth),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.screenPadding),
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        verticalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        items(
            items = products,
            key = { product -> product.id }
        ) { product ->
            ProductCard(
                product = product,
                onAddToCart = onAddToCart
            )
        }
    }
}

@Composable
private fun EmptyProductsMessage(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    ErrorMessage(
        message = "No products available",
        onRetry = onRefresh,
        modifier = modifier
    )
}