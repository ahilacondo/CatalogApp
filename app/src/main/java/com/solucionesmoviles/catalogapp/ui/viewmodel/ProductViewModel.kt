package com.solucionesmoviles.catalogapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.solucionesmoviles.catalogapp.domain.model.Category
import com.solucionesmoviles.catalogapp.domain.model.Product
import com.solucionesmoviles.catalogapp.domain.repository.CategoryRepository
import com.solucionesmoviles.catalogapp.domain.repository.ProductRepository
import com.solucionesmoviles.catalogapp.ui.state.ProductUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de productos (capa ViewModel de MVVM).
 *
 * - Mantiene el estado de la pantalla con StateFlow (state hoisting: la fuente única de
 *   verdad vive aquí, no en los composables).
 * - Expone [uiState] siguiendo el UI State Pattern (Loading / Success / Error).
 * - Reacciona al texto de búsqueda con flatMapLatest para filtrar la lista.
 * - Depende de abstracciones [ProductRepository] y [CategoryRepository] (SOLID).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProductViewModel(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    /** Lista de categorías, usada para mostrar nombres y poblar el selector del formulario. */
    val categories: StateFlow<List<Category>> = categoryRepository.getCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Estado de la pantalla de productos, derivado del texto de búsqueda. */
    val uiState: StateFlow<ProductUiState> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) productRepository.getProducts()
            else productRepository.searchProducts(query.trim())
        }
        .map<List<Product>, ProductUiState> { ProductUiState.Success(it) }
        .catch { emit(ProductUiState.Error(it.message ?: "Error desconocido")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProductUiState.Loading)

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun addProduct(product: Product) = viewModelScope.launch {
        productRepository.addProduct(product)
    }

    fun updateProduct(product: Product) = viewModelScope.launch {
        productRepository.updateProduct(product)
    }

    fun deleteProduct(product: Product) = viewModelScope.launch {
        productRepository.deleteProduct(product)
    }

    /** Carga un producto por id para la pantalla de edición. */
    suspend fun getProduct(id: Int): Product? = productRepository.getProductById(id)
}
