package com.solucionesmoviles.catalogapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.solucionesmoviles.catalogapp.ui.navigation.CatalogNavHost
import com.solucionesmoviles.catalogapp.ui.theme.CatalogAppTheme

/**
 * Punto de entrada de la app. Solo se encarga de montar el tema y el grafo de navegación,
 * obteniendo el contenedor de dependencias desde la [CatalogApplication].
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as CatalogApplication).container

        setContent {
            CatalogAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CatalogNavHost(container = container)
                }
            }
        }
    }
}
