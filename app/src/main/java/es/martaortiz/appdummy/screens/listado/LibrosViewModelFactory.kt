package es.martaortiz.appdummy.screens.listado

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import es.martaortiz.appdummy.AppDummyApplication



val librosViewModelFactory: ViewModelProvider.Factory =
    viewModelFactory {
        initializer {

            val application =
                this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as AppDummyApplication

            LibrosViewModel(
                repository = application.container.librosRepository,
                connectivityObserver = application.container.connectivityObserver
            )
        }
    }