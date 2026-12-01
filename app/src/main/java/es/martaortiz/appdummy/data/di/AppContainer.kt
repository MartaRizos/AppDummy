package es.martaortiz.appdummy.data.di

import android.content.Context
import es.martaortiz.appdummy.data.datasource.local.AppDatabase
import es.martaortiz.appdummy.data.datasource.local.LocalDataSource
import es.martaortiz.appdummy.data.repository.LibrosRepository

/**
 * Interfaz que define las dependencias de la aplicación.
 */
interface AppContainer {

    val librosRepository: LibrosRepository
}

/**
 * Implementación del contenedor de dependencias.
 */
class DefaultAppContainer(
    private val context: Context
) : AppContainer {

    // Base de datos Room
    private val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    // Fuente de datos local
    private val localDataSource: LocalDataSource by lazy {
        LocalDataSource(database.librosDao())
    }

    // Repositorio de libros
    override val librosRepository: LibrosRepository by lazy {
        LibrosRepository(localDataSource)
    }
}