package com.solucionesmoviles.catalogapp.data.repository

import com.solucionesmoviles.catalogapp.data.local.dao.CategoryDao
import com.solucionesmoviles.catalogapp.data.local.entity.toDomain
import com.solucionesmoviles.catalogapp.data.local.entity.toEntity
import com.solucionesmoviles.catalogapp.domain.model.Category
import com.solucionesmoviles.catalogapp.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementación concreta de [CategoryRepository] respaldada por Room.
 * Traduce entre entidades de base de datos y modelos de dominio.
 */
class CategoryRepositoryImpl(
    private val dao: CategoryDao
) : CategoryRepository {

    override fun getCategories(): Flow<List<Category>> =
        dao.getAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getCategoryById(id: Int): Category? =
        dao.getById(id)?.toDomain()

    override suspend fun addCategory(category: Category) =
        dao.insert(category.toEntity())

    override suspend fun updateCategory(category: Category) =
        dao.update(category.toEntity())

    override suspend fun deleteCategory(category: Category) =
        dao.delete(category.toEntity())
}
