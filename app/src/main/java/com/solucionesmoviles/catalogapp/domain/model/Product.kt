package com.solucionesmoviles.catalogapp.domain.model

/**
 * Modelo de dominio de un Producto.
 *
 * Cada producto cumple con lo solicitado en el Lab 7: nombre, precio, descripción e imagen.
 * Adicionalmente se relaciona con una Categoría mediante [categoryId].
 */
data class Product(
    val id: Int = 0,
    val name: String,
    val price: Double,
    val description: String = "",
    val imageUri: String = "",
    val categoryId: Int? = null
)
