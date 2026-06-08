package com.solucionesmoviles.catalogapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.solucionesmoviles.catalogapp.domain.model.Product

/**
 * Entidad de Room que persiste un producto en la base de datos local (tabla "products").
 *
 * Tiene una clave foránea hacia [CategoryEntity]. Si la categoría se elimina, el campo
 * categoryId de sus productos queda en NULL (onDelete = SET_NULL), evitando perder productos.
 */
@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("categoryId")]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Double,
    val description: String,
    val imageUri: String,
    val categoryId: Int?
)

fun ProductEntity.toDomain(): Product = Product(
    id = id,
    name = name,
    price = price,
    description = description,
    imageUri = imageUri,
    categoryId = categoryId
)

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    name = name,
    price = price,
    description = description,
    imageUri = imageUri,
    categoryId = categoryId
)
