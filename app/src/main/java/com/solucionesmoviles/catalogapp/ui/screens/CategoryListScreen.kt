package com.solucionesmoviles.catalogapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.solucionesmoviles.catalogapp.domain.model.Category
import com.solucionesmoviles.catalogapp.ui.components.ConfirmDialog
import com.solucionesmoviles.catalogapp.ui.components.LoadingState
import com.solucionesmoviles.catalogapp.ui.components.MessageState
import com.solucionesmoviles.catalogapp.ui.state.CategoryUiState
import com.solucionesmoviles.catalogapp.ui.viewmodel.CategoryViewModel

/** Pantalla de gestión de categorías (CRUD de categorías - requisito 1). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryListScreen(
    viewModel: CategoryViewModel,
    onBack: () -> Unit,
    onAddCategory: () -> Unit,
    onEditCategory: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Categorías") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddCategory) {
                Icon(Icons.Rounded.Add, contentDescription = "Agregar categoría")
            }
        }
    ) { padding ->
        when (val state = uiState) {
            is CategoryUiState.Loading -> LoadingState(Modifier.padding(padding))

            is CategoryUiState.Error -> MessageState(
                icon = Icons.Outlined.Category,
                title = "Ocurrió un error",
                subtitle = state.message,
                modifier = Modifier.padding(padding)
            )

            is CategoryUiState.Success -> {
                if (state.categories.isEmpty()) {
                    MessageState(
                        icon = Icons.Outlined.Category,
                        title = "Sin categorías",
                        subtitle = "Crea categorías para organizar tus productos",
                        modifier = Modifier.padding(padding)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(items = state.categories, key = { it.id }) { category ->
                            CategoryRow(
                                category = category,
                                onEdit = { onEditCategory(category.id) },
                                onDelete = { categoryToDelete = category }
                            )
                        }
                    }
                }
            }
        }
    }

    categoryToDelete?.let { category ->
        ConfirmDialog(
            title = "Eliminar categoría",
            message = "¿Eliminar \"${category.name}\"? Los productos de esta categoría quedarán sin categoría.",
            onConfirm = { viewModel.deleteCategory(category) },
            onDismiss = { categoryToDelete = null }
        )
    }
}

@Composable
private fun CategoryRow(
    category: Category,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (category.description.isNotBlank()) {
                    Text(
                        text = category.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Outlined.Edit, contentDescription = "Editar")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = "Eliminar")
            }
        }
    }
}
