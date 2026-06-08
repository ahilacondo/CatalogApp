# Product Catalog App — Documentación (Lab 7: MVVM en Compose)

App de catálogo de productos construida con **Jetpack Compose** y arquitectura **MVVM +
Repository Pattern + UI State Pattern**, con persistencia local en **Room**, navegación con
**Navigation Compose**, carga de imágenes con **Coil** e inyección de dependencias por
**ViewModelFactory**.

> **Diseño / tipografía:** la app usa una paleta moderna (acento índigo sobre superficies
> neutras) y una jerarquía tipográfica estilo *San Francisco / Inter* basada en la fuente
> sans-serif del sistema, con pesos y *tracking* afinados.
> Definición: [Type.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/theme/Type.kt) ·
> [Color.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/theme/Color.kt) ·
> [Theme.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/theme/Theme.kt)

---

## Arquitectura general

```
ui/ (View)            → Composables + ViewModels (estado de pantalla)
   navigation/        → Grafo y rutas
   screens/           → Pantallas (lista, detalle, formularios)
   components/        → Composables reutilizables
   state/             → UI State Pattern (sealed interfaces)
   viewmodel/         → ViewModels + ViewModelFactory
   theme/             → Tipografía, color y tema
domain/ (Model)       → Modelos y contratos (interfaces) de repositorio
   model/             → Product, Category
   repository/        → ProductRepository, CategoryRepository (abstracciones)
data/                 → Implementación de datos
   local/             → Room: Database, DAOs, Entities + mappers
   repository/        → Implementaciones de los repositorios
di/                   → AppContainer (inyección de dependencias)
```

**Flujo (MVVM):** `Usuario → View → ViewModel → Repository → Room` y de vuelta
`Room → Repository → StateFlow → View (recomposición)`.

---

## 1. CRUD de productos y categorías

CRUD completo (Crear, Leer, Actualizar, Eliminar) para **ambas** entidades.

**Productos**
- Contrato (operaciones): [ProductRepository.kt](app/src/main/java/com/solucionesmoviles/catalogapp/domain/repository/ProductRepository.kt) — `addProduct`, `getProducts`, `getProductById`, `updateProduct`, `deleteProduct`.
- Implementación con Room: [ProductRepositoryImpl.kt](app/src/main/java/com/solucionesmoviles/catalogapp/data/repository/ProductRepositoryImpl.kt)
- Consultas SQL: [ProductDao.kt](app/src/main/java/com/solucionesmoviles/catalogapp/data/local/dao/ProductDao.kt) (`@Insert`, `@Update`, `@Delete`, `@Query`)
- Lógica en el ViewModel: [ProductViewModel.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/viewmodel/ProductViewModel.kt) — `addProduct`, `updateProduct`, `deleteProduct`.
- UI:
  - Leer (lista): [ProductListScreen.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/screens/ProductListScreen.kt)
  - Leer (detalle): [ProductDetailScreen.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/screens/ProductDetailScreen.kt)
  - Crear / Actualizar: [ProductFormScreen.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/screens/ProductFormScreen.kt)
  - Eliminar: acción con diálogo de confirmación en la pantalla de detalle.

**Categorías**
- Contrato: [CategoryRepository.kt](app/src/main/java/com/solucionesmoviles/catalogapp/domain/repository/CategoryRepository.kt)
- Implementación: [CategoryRepositoryImpl.kt](app/src/main/java/com/solucionesmoviles/catalogapp/data/repository/CategoryRepositoryImpl.kt)
- DAO: [CategoryDao.kt](app/src/main/java/com/solucionesmoviles/catalogapp/data/local/dao/CategoryDao.kt)
- ViewModel: [CategoryViewModel.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/viewmodel/CategoryViewModel.kt)
- UI: lista con editar/eliminar [CategoryListScreen.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/screens/CategoryListScreen.kt) y formulario crear/editar [CategoryFormScreen.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/screens/CategoryFormScreen.kt)

**Persistencia (guardado de datos):** Room garantiza que los datos sobreviven al cierre de
la app → [CatalogDatabase.kt](app/src/main/java/com/solucionesmoviles/catalogapp/data/local/CatalogDatabase.kt) (incluye datos de ejemplo precargados la primera vez).

---

## 2. Cada producto tiene: nombre, precio, descripción, imagen

Definición del modelo con esos cuatro campos (más relación con categoría):

- Modelo de dominio: [Product.kt](app/src/main/java/com/solucionesmoviles/catalogapp/domain/model/Product.kt)
  ```kotlin
  data class Product(
      val id: Int = 0,
      val name: String,        // nombre
      val price: Double,       // precio
      val description: String, // descripción
      val imageUri: String,    // imagen
      val categoryId: Int? = null
  )
  ```
- Persistencia de esos campos: [ProductEntity.kt](app/src/main/java/com/solucionesmoviles/catalogapp/data/local/entity/ProductEntity.kt)
- Captura de los 4 campos en el formulario (incluye selector de imagen del dispositivo con
  permiso persistente): [ProductFormScreen.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/screens/ProductFormScreen.kt)
- Render de imagen con Coil + formato de precio: [ProductComponents.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/components/ProductComponents.kt) (`ProductImage`, `formatPrice`)
- Visualización de los 4 campos: tarjeta en la lista (`ProductCard`) y `ProductDetailScreen`.

---

## 3. Búsqueda de productos por nombre o categoría

- Consulta SQL que busca por **nombre del producto** o por **nombre de la categoría** (JOIN):
  [ProductDao.kt](app/src/main/java/com/solucionesmoviles/catalogapp/data/local/dao/ProductDao.kt) → método `search(query)`.
- Exposición reactiva: [ProductRepository.kt](app/src/main/java/com/solucionesmoviles/catalogapp/domain/repository/ProductRepository.kt) → `searchProducts`.
- Búsqueda en vivo: el ViewModel reacciona al texto con `flatMapLatest` y actualiza el estado:
  [ProductViewModel.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/viewmodel/ProductViewModel.kt) (`searchQuery` + `uiState`).
- UI: barra de búsqueda reutilizable `SearchBar` en [ProductComponents.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/components/ProductComponents.kt), usada en [ProductListScreen.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/screens/ProductListScreen.kt) (incluye estado "Sin resultados").

---

## 4. Navegación entre pantallas (una para cada operación CRUD)

Navigation Compose con una pantalla dedicada por operación:

- Rutas y argumentos: [Destinations.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/navigation/Destinations.kt)
- Grafo de navegación: [CatalogNavHost.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/navigation/CatalogNavHost.kt)

| Operación | Pantalla | Ruta |
|-----------|----------|------|
| Listar productos (Read) | `ProductListScreen` | `products` |
| Ver producto (Read) | `ProductDetailScreen` | `product_detail/{id}` |
| Crear / Editar producto (Create/Update) | `ProductFormScreen` | `product_form?productId={id}` |
| Listar categorías | `CategoryListScreen` | `categories` |
| Crear / Editar categoría | `CategoryFormScreen` | `category_form?categoryId={id}` |

El borrado se realiza desde detalle/lista con diálogo de confirmación, sin pantalla aparte.

---

## 5. Proyecto implementado con ViewModelFactory

Los ViewModels reciben sus repositorios por constructor, por lo que **no** pueden crearse con
el constructor por defecto. La factory los construye inyectando las dependencias del contenedor:

- Factory: [ViewModelFactory.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/viewmodel/ViewModelFactory.kt)
- Contenedor de dependencias: [AppContainer.kt](app/src/main/java/com/solucionesmoviles/catalogapp/di/AppContainer.kt)
- Inicialización en Application: [CatalogApplication.kt](app/src/main/java/com/solucionesmoviles/catalogapp/CatalogApplication.kt)
- Uso desde Compose (`viewModel(factory = ...)`): [CatalogNavHost.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/navigation/CatalogNavHost.kt)

```kotlin
val factory = ViewModelFactory(container)
val productViewModel: ProductViewModel = viewModel(factory = factory)
val categoryViewModel: CategoryViewModel = viewModel(factory = factory)
```

---

## Requisitos transversales

| Requisito | Dónde se cumple |
|-----------|-----------------|
| **Composable Reutilizables** | [CommonComponents.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/components/CommonComponents.kt) (`AppTextField`, `LoadingState`, `MessageState`, `ConfirmDialog`) y [ProductComponents.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/components/ProductComponents.kt) (`ProductCard`, `ProductImage`, `SearchBar`) |
| **Estado y Recomposición** | `StateFlow` + `collectAsStateWithLifecycle`; el estado se eleva al ViewModel (state hoisting). Ej.: `ProductViewModel.uiState` |
| **Navegación Compose** | [CatalogNavHost.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/navigation/CatalogNavHost.kt) |
| **Optimización de Listas** | `LazyColumn` con `key` en [ProductListScreen.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/screens/ProductListScreen.kt) y [CategoryListScreen.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/screens/CategoryListScreen.kt) |
| **SOLID** | Repositorios como interfaces (DIP), separación dominio/datos/ui (SRP), ViewModels que dependen de abstracciones |
| **MVVM** | View (Composables) ⇄ ViewModel (StateFlow) ⇄ Model (Repository/Room) |
| **Repository Pattern** | Interfaces en `domain/repository` + impl en `data/repository` |
| **UI State Pattern** | [ProductUiState.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/state/ProductUiState.kt) y [CategoryUiState.kt](app/src/main/java/com/solucionesmoviles/catalogapp/ui/state/CategoryUiState.kt) (`Loading` / `Success` / `Error`) |

---

## Cómo ejecutar

1. Abrir el proyecto en Android Studio (o `./gradlew :app:assembleDebug`).
2. Ejecutar en un emulador/dispositivo con **Android 8.0 (API 26)** o superior.
3. La primera ejecución precarga categorías y productos de ejemplo.

**Dependencias clave** (ver [gradle/libs.versions.toml](gradle/libs.versions.toml)): Room,
Navigation Compose, Lifecycle ViewModel/Runtime Compose, Coil, Material 3.
