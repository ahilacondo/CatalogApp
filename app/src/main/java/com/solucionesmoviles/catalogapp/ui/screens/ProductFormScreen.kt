package com.solucionesmoviles.catalogapp.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.solucionesmoviles.catalogapp.domain.model.Category
import com.solucionesmoviles.catalogapp.domain.model.Product
import com.solucionesmoviles.catalogapp.ui.components.AppTextField
import com.solucionesmoviles.catalogapp.ui.components.ProductImage
import com.solucionesmoviles.catalogapp.ui.viewmodel.ProductViewModel

/**
 * Formulario de producto: cubre las operaciones Create y Update del CRUD.
 *
 * Recibe [productId] = -1 para crear, o el id existente para editar (precarga los datos).
 * El estado del formulario se mantiene local (state hoisting a nivel de pantalla) y al
 * guardar delega la persistencia al ViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormScreen(
    productId: Int,
    viewModel: ProductViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isEditing = productId != -1
    val categories by viewModel.categories.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }

    var nameError by remember { mutableStateOf(false) }
    var priceError by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    // Precarga de datos al editar.
    LaunchedEffect(productId, categories) {
        if (isEditing) {
            viewModel.getProduct(productId)?.let { p ->
                name = p.name
                price = if (p.price == 0.0) "" else p.price.toString()
                description = p.description
                imageUri = p.imageUri
                selectedCategory = categories.firstOrNull { it.id == p.categoryId }
            }
        }
    }

    // Selector de imagen desde el almacenamiento, con permiso persistente para que la
    // imagen siga disponible tras reiniciar la app.
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            imageUri = uri.toString()
        }
    }

    fun save() {
        nameError = name.isBlank()
        val parsedPrice = price.toDoubleOrNull()
        priceError = parsedPrice == null || parsedPrice < 0
        if (nameError || priceError) return

        val product = Product(
            id = if (isEditing) productId else 0,
            name = name.trim(),
            price = parsedPrice!!,
            description = description.trim(),
            imageUri = imageUri,
            categoryId = selectedCategory?.id
        )
        if (isEditing) viewModel.updateProduct(product) else viewModel.addProduct(product)
        onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Editar producto" else "Nuevo producto") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Imagen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                ProductImage(imageUri = imageUri, modifier = Modifier.fillMaxSize())
            }
            OutlinedButton(
                onClick = { imagePicker.launch(arrayOf("image/*")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                Text(
                    text = if (imageUri.isBlank()) "  Seleccionar imagen" else "  Cambiar imagen"
                )
            }

            AppTextField(
                value = name,
                onValueChange = { name = it; nameError = false },
                label = "Nombre",
                isError = nameError,
                errorMessage = "El nombre es obligatorio",
                modifier = Modifier.fillMaxWidth()
            )

            AppTextField(
                value = price,
                onValueChange = { price = it; priceError = false },
                label = "Precio",
                isError = priceError,
                errorMessage = "Ingresa un precio válido",
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.fillMaxWidth()
            )

            AppTextField(
                value = description,
                onValueChange = { description = it },
                label = "Descripción",
                singleLine = false,
                modifier = Modifier.fillMaxWidth()
            )

            // Selector de categoría
            ExposedDropdownMenuBox(
                expanded = categoryMenuExpanded,
                onExpandedChange = { categoryMenuExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedCategory?.name ?: "Sin categoría",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryMenuExpanded)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = categoryMenuExpanded,
                    onDismissRequest = { categoryMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Sin categoría") },
                        onClick = { selectedCategory = null; categoryMenuExpanded = false }
                    )
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.name) },
                            onClick = {
                                selectedCategory = category
                                categoryMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = { save() },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text(if (isEditing) "Guardar cambios" else "Crear producto")
            }
        }
    }
}
