package com.solucionesmoviles.catalogapp.domain.repository

import com.solucionesmoviles.catalogapp.domain.model.Category
import kotlinx.coroutines.flow.Flow

/**
 * Contrato del repositorio de categorías (Repository Pattern + principio de Inversión
 * de Dependencias de SOLID).
 *
 * El ViewModel depende de esta abstracción, NO de la implementación concreta de Room.
 * Esto permite reemplazar la fuente de datos (Room, API, memoria) sin tocar el ViewModel
 * y facilita las pruebas unitarias.
 */
interface CategoryRepository {
    fun getCategories(): Flow<List<Category>>
    suspend fun getCategoryById(id: Int): Category?
    suspend fun addCategory(category: Category)
    suspend fun updateCategory(category: Category)
    suspend fun deleteCategory(category: Category)
}
