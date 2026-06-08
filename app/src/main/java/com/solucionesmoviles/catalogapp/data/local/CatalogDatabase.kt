package com.solucionesmoviles.catalogapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.solucionesmoviles.catalogapp.data.local.dao.CategoryDao
import com.solucionesmoviles.catalogapp.data.local.dao.ProductDao
import com.solucionesmoviles.catalogapp.data.local.entity.CategoryEntity
import com.solucionesmoviles.catalogapp.data.local.entity.ProductEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Base de datos Room. Es el "Data Source" local del Repository Pattern, garantizando
 * el guardado persistente de productos y categorías entre ejecuciones de la app.
 */
@Database(
    entities = [ProductEntity::class, CategoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CatalogDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: CatalogDatabase? = null

        fun getInstance(context: Context): CatalogDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    CatalogDatabase::class.java,
                    "catalog.db"
                )
                    .addCallback(SeedCallback())
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }

    /**
     * Precarga algunas categorías y productos de ejemplo la primera vez que se crea la BD,
     * para que el catálogo no arranque vacío en una demostración.
     */
    private class SeedCallback : Callback() {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            val database = INSTANCE ?: return
            scope.launch {
                val categoryDao = database.categoryDao()
                val productDao = database.productDao()

                categoryDao.insert(CategoryEntity(1, "Tecnología", "Equipos y accesorios electrónicos"))
                categoryDao.insert(CategoryEntity(2, "Hogar", "Artículos para el hogar"))
                categoryDao.insert(CategoryEntity(3, "Oficina", "Útiles y mobiliario de oficina"))

                productDao.insert(ProductEntity(0, "Laptop Pro 14", 3500.0, "Portátil de 14\" con 16 GB de RAM", "", 1))
                productDao.insert(ProductEntity(0, "Mouse inalámbrico", 80.0, "Ergonómico y silencioso", "", 1))
                productDao.insert(ProductEntity(0, "Teclado mecánico", 150.0, "Switches azules retroiluminado", "", 1))
                productDao.insert(ProductEntity(0, "Lámpara LED", 45.0, "Luz cálida regulable", "", 2))
                productDao.insert(ProductEntity(0, "Silla ergonómica", 620.0, "Soporte lumbar ajustable", "", 3))
            }
        }
    }
}
