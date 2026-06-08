package com.solucionesmoviles.catalogapp.di

import android.content.Context
import com.solucionesmoviles.catalogapp.data.local.CatalogDatabase
import com.solucionesmoviles.catalogapp.data.repository.CategoryRepositoryImpl
import com.solucionesmoviles.catalogapp.data.repository.ProductRepositoryImpl
import com.solucionesmoviles.catalogapp.domain.repository.CategoryRepository
import com.solucionesmoviles.catalogapp.domain.repository.ProductRepository

/**
 * Contenedor de dependencias (inyección de dependencias manual).
 *
 * Crea y expone los repositorios como abstracciones. La ViewModelFactory los consume,
 * de modo que los ViewModels nunca construyen sus propias dependencias (SOLID).
 */
class AppContainer(context: Context) {

    private val database = CatalogDatabase.getInstance(context)

    val productRepository: ProductRepository by lazy {
        ProductRepositoryImpl(database.productDao())
    }

    val categoryRepository: CategoryRepository by lazy {
        CategoryRepositoryImpl(database.categoryDao())
    }
}
