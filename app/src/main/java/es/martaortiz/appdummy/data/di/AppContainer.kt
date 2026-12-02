package es.martaortiz.appdummy.data.di

import android.content.Context
import es.martaortiz.appdummy.data.datasource.local.AppDatabase
import es.martaortiz.appdummy.data.datasource.local.LocalDataSource
import es.martaortiz.appdummy.data.datasource.remote.RemoteDataSource
import es.martaortiz.appdummy.data.datasource.remote.RetrofitClient
import es.martaortiz.appdummy.data.repository.LibrosRepository
import es.martaortiz.appdummy.data.datasource.local.ConnectivityObserver

interface AppContainer {
    val librosRepository: LibrosRepository
    val connectivityObserver: ConnectivityObserver
}

class DefaultAppContainer(
    private val context: Context
) : AppContainer {

    // --------------------------------------------------
    // BASE DE DATOS LOCAL
    // --------------------------------------------------

    private val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    private val localDataSource: LocalDataSource by lazy {
        LocalDataSource(database.librosDao())
    }


    // --------------------------------------------------
    // FUENTE DE DATOS REMOTA
    // --------------------------------------------------

    private val remoteDataSource: RemoteDataSource by lazy {
        RemoteDataSource(RetrofitClient.apiService)
    }


    // --------------------------------------------------
    // REPOSITORIO
    // --------------------------------------------------

    override val librosRepository: LibrosRepository by lazy {
        LibrosRepository(
            localDataSource = localDataSource,
            remoteDataSource = remoteDataSource
        )
    }

    override val connectivityObserver: ConnectivityObserver by lazy {
        ConnectivityObserver(context)
    }
}