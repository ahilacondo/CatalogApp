package com.solucionesmoviles.catalogapp.ui.navigation

/**
 * Rutas de navegación de la app (Navigation Compose).
 *
 * Existe una pantalla dedicada para cada operación, cumpliendo el requisito 4 del Lab:
 * lista (Read), formulario (Create/Update), detalle (Read) y lista de categorías.
 */
object Routes {
    const val PRODUCT_LIST = "products"
    const val PRODUCT_DETAIL = "product_detail"
    const val PRODUCT_FORM = "product_form"
    const val CATEGORY_LIST = "categories"
    const val CATEGORY_FORM = "category_form"

    const val ARG_PRODUCT_ID = "productId"
    const val ARG_CATEGORY_ID = "categoryId"

    /** product_detail/{productId} */
    fun productDetail(id: Int) = "$PRODUCT_DETAIL/$id"

    /** product_form?productId={id}  (id = -1 para crear uno nuevo) */
    fun productForm(id: Int = -1) = "$PRODUCT_FORM?$ARG_PRODUCT_ID=$id"

    /** category_form?categoryId={id} (id = -1 para crear una nueva) */
    fun categoryForm(id: Int = -1) = "$CATEGORY_FORM?$ARG_CATEGORY_ID=$id"
}
