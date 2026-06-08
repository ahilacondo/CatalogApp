package com.solucionesmoviles.catalogapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.solucionesmoviles.catalogapp.di.AppContainer
import com.solucionesmoviles.catalogapp.ui.screens.CategoryFormScreen
import com.solucionesmoviles.catalogapp.ui.screens.CategoryListScreen
import com.solucionesmoviles.catalogapp.ui.screens.ProductDetailScreen
import com.solucionesmoviles.catalogapp.ui.screens.ProductFormScreen
import com.solucionesmoviles.catalogapp.ui.screens.ProductListScreen
import com.solucionesmoviles.catalogapp.ui.viewmodel.CategoryViewModel
import com.solucionesmoviles.catalogapp.ui.viewmodel.ProductViewModel
import com.solucionesmoviles.catalogapp.ui.viewmodel.ViewModelFactory

/**
 * Grafo de navegación de la app (Navigation Compose).
 *
 * Los ViewModels se crean aquí mediante la [ViewModelFactory] y se comparten entre las
 * pantallas, manteniendo una fuente única de verdad (state hoisting a nivel de app).
 */
@Composable
fun CatalogNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val factory = ViewModelFactory(container)

    val productViewModel: ProductViewModel = viewModel(factory = factory)
    val categoryViewModel: CategoryViewModel = viewModel(factory = factory)

    NavHost(
        navController = navController,
        startDestination = Routes.PRODUCT_LIST
    ) {
        // Lista de productos (Read)
        composable(Routes.PRODUCT_LIST) {
            ProductListScreen(
                viewModel = productViewModel,
                onAddProduct = { navController.navigate(Routes.productForm()) },
                onProductClick = { id -> navController.navigate(Routes.productDetail(id)) },
                onOpenCategories = { navController.navigate(Routes.CATEGORY_LIST) }
            )
        }

        // Detalle de producto (Read)
        composable(
            route = "${Routes.PRODUCT_DETAIL}/{${Routes.ARG_PRODUCT_ID}}",
            arguments = listOf(navArgument(Routes.ARG_PRODUCT_ID) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(Routes.ARG_PRODUCT_ID) ?: -1
            ProductDetailScreen(
                productId = id,
                viewModel = productViewModel,
                onBack = { navController.popBackStack() },
                onEdit = { editId -> navController.navigate(Routes.productForm(editId)) }
            )
        }

        // Formulario de producto (Create / Update)
        composable(
            route = "${Routes.PRODUCT_FORM}?${Routes.ARG_PRODUCT_ID}={${Routes.ARG_PRODUCT_ID}}",
            arguments = listOf(
                navArgument(Routes.ARG_PRODUCT_ID) {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->
            val id = entry.arguments?.getInt(Routes.ARG_PRODUCT_ID) ?: -1
            ProductFormScreen(
                productId = id,
                viewModel = productViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // Lista de categorías (CRUD de categorías)
        composable(Routes.CATEGORY_LIST) {
            CategoryListScreen(
                viewModel = categoryViewModel,
                onBack = { navController.popBackStack() },
                onAddCategory = { navController.navigate(Routes.categoryForm()) },
                onEditCategory = { id -> navController.navigate(Routes.categoryForm(id)) }
            )
        }

        // Formulario de categoría (Create / Update)
        composable(
            route = "${Routes.CATEGORY_FORM}?${Routes.ARG_CATEGORY_ID}={${Routes.ARG_CATEGORY_ID}}",
            arguments = listOf(
                navArgument(Routes.ARG_CATEGORY_ID) {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->
            val id = entry.arguments?.getInt(Routes.ARG_CATEGORY_ID) ?: -1
            CategoryFormScreen(
                categoryId = id,
                viewModel = categoryViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
