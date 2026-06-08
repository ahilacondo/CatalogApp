package com.solucionesmoviles.catalogapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.solucionesmoviles.catalogapp.ui.components.LoadingState
import com.solucionesmoviles.catalogapp.ui.components.MessageState
import com.solucionesmoviles.catalogapp.ui.components.ProductCard
import com.solucionesmoviles.catalogapp.ui.components.SearchBar
import com.solucionesmoviles.catalogapp.ui.state.ProductUiState
import com.solucionesmoviles.catalogapp.ui.viewmodel.ProductViewModel

/**
 * Pantalla principal: lista de productos (operación Read del CRUD) con búsqueda en vivo.
 *
 * La UI solo observa el estado del ViewModel y delega los eventos (UI = f(State)).
 * No contiene lógica de negocio.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    viewModel: ProductViewModel,
    onAddProduct: () -> Unit,
    onProductClick: (Int) -> Unit,
    onOpenCategories: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val categoryNames = categories.associate { it.id to it.name }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catálogo") },
                actions = {
                    IconButton(onClick = onOpenCategories) {
                        Icon(Icons.Outlined.Category, contentDescription = "Categorías")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text("Producto") },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                onClick = onAddProduct
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            SearchBar(
                query = query,
                onQueryChange = viewModel::onSearchQueryChange,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            when (val state = uiState) {
                is ProductUiState.Loading -> LoadingState()

                is ProductUiState.Error -> MessageState(
                    icon = Icons.Outlined.Inventory2,
                    title = "Ocurrió un error",
                    subtitle = state.message
                )

                is ProductUiState.Success -> {
                    if (state.products.isEmpty()) {
                        MessageState(
                            icon = if (query.isBlank()) Icons.Outlined.Inventory2 else Icons.Outlined.SearchOff,
                            title = if (query.isBlank()) "Aún no hay productos" else "Sin resultados",
                            subtitle = if (query.isBlank())
                                "Toca el botón + para agregar tu primer producto"
                            else
                                "No se encontraron productos para \"$query\""
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(
                                items = state.products,
                                key = { it.id }
                            ) { product ->
                                ProductCard(
                                    product = product,
                                    categoryName = product.categoryId?.let { categoryNames[it] },
                                    onClick = { onProductClick(product.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
