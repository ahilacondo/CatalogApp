package com.solucionesmoviles.catalogapp.ui.state

import com.solucionesmoviles.catalogapp.domain.model.Product

/**
 * UI State Pattern (Lab 7 - "Estados de carga y error").
 *
 * Representa de forma explícita los estados posibles de la pantalla de productos:
 * cargando, éxito (con la lista) o error. Hace el código más seguro y predecible.
 */
sealed interface ProductUiState {
    data object Loading : ProductUiState
    data class Success(val products: List<Product>) : ProductUiState
    data class Error(val message: String) : ProductUiState
}
