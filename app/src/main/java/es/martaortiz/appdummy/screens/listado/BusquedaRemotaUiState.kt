package es.martaortiz.appdummy.screens.listado

import es.martaortiz.appdummy.data.model.Libro

sealed class BusquedaRemotaUiState {

    data object Inicial : BusquedaRemotaUiState()

    data object Cargando : BusquedaRemotaUiState()

    data class Exito(
        val libros: List<Libro>
    ) : BusquedaRemotaUiState()

    data class SinResultados(
        val mensaje: String
    ) : BusquedaRemotaUiState()

    data class Error(
        val mensaje: String
    ) : BusquedaRemotaUiState()
}