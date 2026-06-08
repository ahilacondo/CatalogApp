package com.solucionesmoviles.catalogapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.solucionesmoviles.catalogapp.domain.model.Category
import com.solucionesmoviles.catalogapp.ui.components.AppTextField
import com.solucionesmoviles.catalogapp.ui.viewmodel.CategoryViewModel

/** Formulario de categoría: operaciones Create y Update del CRUD de categorías. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryFormScreen(
    categoryId: Int,
    viewModel: CategoryViewModel,
    onBack: () -> Unit
) {
    val isEditing = categoryId != -1

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }

    LaunchedEffect(categoryId) {
        if (isEditing) {
            viewModel.getCategory(categoryId)?.let { c ->
                name = c.name
                description = c.description
            }
        }
    }

    fun save() {
        nameError = name.isBlank()
        if (nameError) return
        val category = Category(
            id = if (isEditing) categoryId else 0,
            name = name.trim(),
            description = description.trim()
        )
        if (isEditing) viewModel.updateCategory(category) else viewModel.addCategory(category)
        onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Editar categoría" else "Nueva categoría") },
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AppTextField(
                value = name,
                onValueChange = { name = it; nameError = false },
                label = "Nombre",
                isError = nameError,
                errorMessage = "El nombre es obligatorio",
                modifier = Modifier.fillMaxWidth()
            )
            AppTextField(
                value = description,
                onValueChange = { description = it },
                label = "Descripción",
                singleLine = false,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { save() },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text(if (isEditing) "Guardar cambios" else "Crear categoría")
            }
        }
    }
}
