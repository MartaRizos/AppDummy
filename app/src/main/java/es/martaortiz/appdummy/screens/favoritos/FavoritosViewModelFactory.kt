package es.martaortiz.appdummy.screens.favoritos

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import es.martaortiz.appdummy.AppDummyApplication

val favoritosViewModelFactory: ViewModelProvider.Factory =
    viewModelFactory {
        initializer {

            val application =
                this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as AppDummyApplication

            FavoritosViewModel(
                repository = application.container.librosRepository
            )
        }
    }