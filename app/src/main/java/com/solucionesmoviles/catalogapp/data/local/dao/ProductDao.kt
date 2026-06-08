package com.solucionesmoviles.catalogapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.solucionesmoviles.catalogapp.data.local.entity.ProductEntity
import kotlinx.coroutines.flow.Flow

/** Data Access Object para los productos. */
@Dao
interface ProductDao {

    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE ASC")
    fun getAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Int): ProductEntity?

    @Query("SELECT * FROM products WHERE categoryId = :categoryId ORDER BY name COLLATE NOCASE ASC")
    fun getByCategory(categoryId: Int): Flow<List<ProductEntity>>

    /**
     * Búsqueda por nombre del producto o por nombre de su categoría (requisito 3 del Lab).
     */
    @Query(
        """
        SELECT p.* FROM products p
        LEFT JOIN categories c ON p.categoryId = c.id
        WHERE p.name LIKE '%' || :query || '%'
           OR c.name LIKE '%' || :query || '%'
        ORDER BY p.name COLLATE NOCASE ASC
        """
    )
    fun search(query: String): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity)

    @Update
    suspend fun update(product: ProductEntity)

    @Delete
    suspend fun delete(product: ProductEntity)
}
