package com.solucionesmoviles.catalogapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.solucionesmoviles.catalogapp.domain.model.Category
import com.solucionesmoviles.catalogapp.domain.repository.CategoryRepository
import com.solucionesmoviles.catalogapp.ui.state.CategoryUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de categorías. Gestiona el CRUD de categorías y expone su estado
 * siguiendo el UI State Pattern.
 */
class CategoryViewModel(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    val uiState: StateFlow<CategoryUiState> = categoryRepository.getCategories()
        .map<List<Category>, CategoryUiState> { CategoryUiState.Success(it) }
        .catch { emit(CategoryUiState.Error(it.message ?: "Error desconocido")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoryUiState.Loading)

    fun addCategory(category: Category) = viewModelScope.launch {
        categoryRepository.addCategory(category)
    }

    fun updateCategory(category: Category) = viewModelScope.launch {
        categoryRepository.updateCategory(category)
    }

    fun deleteCategory(category: Category) = viewModelScope.launch {
        categoryRepository.deleteCategory(category)
    }

    suspend fun getCategory(id: Int): Category? = categoryRepository.getCategoryById(id)
}
