package com.solucionesmoviles.catalogapp.domain.repository

import com.solucionesmoviles.catalogapp.domain.model.Product
import kotlinx.coroutines.flow.Flow

/**
 * Contrato del repositorio de productos (Repository Pattern + Inversión de Dependencias).
 *
 * Expone los datos como [Flow] para que el ViewModel observe los cambios de forma reactiva
 * y la UI se recomponga automáticamente (UI = f(State)).
 */
interface ProductRepository {
    fun getProducts(): Flow<List<Product>>
    suspend fun getProductById(id: Int): Product?
    fun searchProducts(query: String): Flow<List<Product>>
    fun getProductsByCategory(categoryId: Int): Flow<List<Product>>
    suspend fun addProduct(product: Product)
    suspend fun updateProduct(product: Product)
    suspend fun deleteProduct(product: Product)
}
