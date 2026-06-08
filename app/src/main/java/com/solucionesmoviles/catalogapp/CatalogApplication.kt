package com.solucionesmoviles.catalogapp

import android.app.Application
import com.solucionesmoviles.catalogapp.di.AppContainer

/**
 * Clase Application. Crea una única instancia del [AppContainer] que vive durante toda
 * la vida del proceso, sirviendo de raíz para la inyección de dependencias.
 */
class CatalogApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
