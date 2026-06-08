package com.solucionesmoviles.catalogapp.data.repository

import com.solucionesmoviles.catalogapp.data.local.dao.ProductDao
import com.solucionesmoviles.catalogapp.data.local.entity.toDomain
import com.solucionesmoviles.catalogapp.data.local.entity.toEntity
import com.solucionesmoviles.catalogapp.domain.model.Product
import com.solucionesmoviles.catalogapp.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementación concreta de [ProductRepository] respaldada por Room.
 */
class ProductRepositoryImpl(
    private val dao: ProductDao
) : ProductRepository {

    override fun getProducts(): Flow<List<Product>> =
        dao.getAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getProductById(id: Int): Product? =
        dao.getById(id)?.toDomain()

    override fun searchProducts(query: String): Flow<List<Product>> =
        dao.search(query).map { list -> list.map { it.toDomain() } }

    override fun getProductsByCategory(categoryId: Int): Flow<List<Product>> =
        dao.getByCategory(categoryId).map { list -> list.map { it.toDomain() } }

    override suspend fun addProduct(product: Product) =
        dao.insert(product.toEntity())

    override suspend fun updateProduct(product: Product) =
        dao.update(product.toEntity())

    override suspend fun deleteProduct(product: Product) =
        dao.delete(product.toEntity())
}
