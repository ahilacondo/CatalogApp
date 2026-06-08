package com.solucionesmoviles.catalogapp.domain.model

/**
 * Modelo de dominio de una Categoría.
 *
 * Pertenece a la capa Model del patrón MVVM (ver Lab 7 - "Model y entidades de dominio").
 * Es una data class de Kotlin, lo que aporta inmutabilidad, comparación automática y menos código.
 */
data class Category(
    val id: Int = 0,
    val name: String,
    val description: String = ""
)
