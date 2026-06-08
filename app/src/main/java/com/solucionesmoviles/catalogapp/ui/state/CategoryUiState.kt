package com.solucionesmoviles.catalogapp.ui.state

import com.solucionesmoviles.catalogapp.domain.model.Category

/** UI State Pattern para la pantalla de categorías. */
sealed interface CategoryUiState {
    data object Loading : CategoryUiState
    data class Success(val categories: List<Category>) : CategoryUiState
    data class Error(val message: String) : CategoryUiState
}
