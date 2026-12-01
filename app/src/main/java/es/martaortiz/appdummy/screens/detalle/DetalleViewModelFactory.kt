package es.martaortiz.appdummy.screens.detalle

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import es.martaortiz.appdummy.AppDummyApplication

val detalleViewModelFactory: ViewModelProvider.Factory =
    viewModelFactory {
        initializer {
            val savedStateHandle = createSavedStateHandle()

            val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as AppDummyApplication

            DetalleViewModel(
                savedStateHandle = savedStateHandle,
                repository = application.container.librosRepository
            )
        }
    }