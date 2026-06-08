package com.solucionesmoviles.catalogapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.solucionesmoviles.catalogapp.domain.model.Category

/**
 * Entidad de Room que persiste una categoría en la base de datos local (tabla "categories").
 *
 * Se mantiene separada del modelo de dominio [Category] para no acoplar la UI/ViewModel
 * a los detalles de Room (Principio de Responsabilidad Única - SOLID).
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String
)

/** Mappers entre la entidad de Room y el modelo de dominio. */
fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    description = description
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    description = description
)
