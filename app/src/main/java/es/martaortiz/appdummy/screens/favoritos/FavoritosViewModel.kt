package es.martaortiz.appdummy.screens.favoritos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.martaortiz.appdummy.data.model.Libro
import es.martaortiz.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class FavoritosViewModel(
    repository: LibrosRepository
) : ViewModel() {

    val librosFavoritos: StateFlow<List<Libro>> =
        repository.observarFavoritos()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )
}