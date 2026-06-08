package com.solucionesmoviles.catalogapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.solucionesmoviles.catalogapp.di.AppContainer

/**
 * ViewModelFactory (requisito 5 del Lab 7).
 *
 * Los ViewModels de esta app reciben dependencias por constructor (los repositorios),
 * por lo que NO pueden ser creados con el constructor por defecto. Esta factory sabe
 * cómo construir cada ViewModel inyectándole los repositorios del [AppContainer].
 *
 * Se usa con la función `viewModel(factory = ...)` de Compose en cada pantalla.
 */
class ViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(ProductViewModel::class.java) ->
                ProductViewModel(
                    productRepository = container.productRepository,
                    categoryRepository = container.categoryRepository
                ) as T

            modelClass.isAssignableFrom(CategoryViewModel::class.java) ->
                CategoryViewModel(
                    categoryRepository = container.categoryRepository
                ) as T

            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}
