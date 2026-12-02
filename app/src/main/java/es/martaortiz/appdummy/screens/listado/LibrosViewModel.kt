package es.martaortiz.appdummy.screens.listado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.martaortiz.appdummy.data.model.Libro
import es.martaortiz.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import es.martaortiz.appdummy.data.datasource.local.ConnectivityObserver
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch

@OptIn(FlowPreview::class)
class LibrosViewModel(
    private val repository: LibrosRepository,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private var busquedaRemotaJob: Job? = null

    // --------------------------------------------------
    // ESTADOS DE LA INTERFAZ
    // --------------------------------------------------

    private val _uiState = MutableStateFlow<LibrosUiState>(
        LibrosUiState.Cargando
    )

    val uiState: StateFlow<LibrosUiState> = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<LibrosEvento>()

    val eventos: SharedFlow<LibrosEvento> = _eventos.asSharedFlow()

    private val _busquedaRemota =
        MutableStateFlow<BusquedaRemotaUiState>(BusquedaRemotaUiState.Inicial)

    val busquedaRemota: StateFlow<BusquedaRemotaUiState> =
        _busquedaRemota.asStateFlow()

    private val _busqueda = MutableStateFlow("")

    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _autorSeleccionado = MutableStateFlow("Todos")

    val autorSeleccionado: StateFlow<String> =
        _autorSeleccionado.asStateFlow()

    val hayConexion: StateFlow<Boolean> =
        connectivityObserver.observarConectividad()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = false
            )

    // --------------------------------------------------
    // ESTADO DE SINCRONIZACIÓN
    // --------------------------------------------------

    private val _sincronizando = MutableStateFlow(false)

    val sincronizando: StateFlow<Boolean> =
        _sincronizando.asStateFlow()


    // --------------------------------------------------
    // LIBROS OBSERVADOS DESDE ROOM
    // --------------------------------------------------

    private val librosDesdeRoom = repository.observarTodos()

    val librosGuardados: StateFlow<List<Libro>> = librosDesdeRoom
        .catch {
            emit(emptyList())
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )

    /**
     * Busca por título directamente en SQLite.
     * Espera 300 ms desde la última modificación del texto.
     */
    private val librosPorTitulo = _busqueda
        .debounce(300)
        .flatMapLatest { texto ->
            if (texto.isBlank()) {
                repository.observarTodos()
            } else {
                repository.observarPorTitulo(texto)
            }
        }

    /**
     * Estado de la lista.
     * Room es la fuente de verdad.
     */
    val librosFiltrados: StateFlow<List<Libro>> =
        combine(
            librosPorTitulo,
            _autorSeleccionado
        ) { libros, autor ->

            if (autor == "Todos") {
                libros
            } else {
                libros.filter { it.autor == autor }
            }

        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )

    // --------------------------------------------------
    // SINCRONIZACIÓN MANUAL
    // --------------------------------------------------

    fun sincronizarLibros() {

        if (_sincronizando.value) return

        if (!hayConexion.value) {
            viewModelScope.launch {
                _eventos.emit(
                    LibrosEvento.MostrarMensaje(
                        "No hay conexión a Internet. No se puede sincronizar."
                    )
                )
            }
            return
        }

        _sincronizando.value = true

        viewModelScope.launch {

            try {
                val resultado = repository.sincronizarLibros()

                val mensaje = """
                Sincronización completada.
                Actualizados: ${resultado.actualizados}.
                No encontrados: ${resultado.noEncontrados}.
                Errores: ${resultado.errores}.
            """.trimIndent()

                _eventos.emit(
                    LibrosEvento.MostrarMensaje(mensaje)
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _eventos.emit(
                    LibrosEvento.MostrarMensaje(
                        "No se pudo completar la sincronización."
                    )
                )

            } finally {
                _sincronizando.value = false
            }
        }
    }

    // --------------------------------------------------
    // CARGA INICIAL
    // --------------------------------------------------

    init {
        cargarLibros()
    }

    private fun cargarLibros() {

        viewModelScope.launch {

            try {

                librosDesdeRoom.collect { libros ->

                    _uiState.value = LibrosUiState.Exito(libros)
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _uiState.value = LibrosUiState.Error(
                    "No se pudieron cargar los libros de la biblioteca."
                )
            }
        }
    }


    // --------------------------------------------------
    // BÚSQUEDA Y FILTROS
    // --------------------------------------------------

    fun actualizarBusqueda(texto: String) {
        _busqueda.value = texto
    }

    fun seleccionarAutor(autor: String) {
        _autorSeleccionado.value = autor
    }

    // --------------------------------------------------
// BÚSQUEDA REMOTA EN OPEN LIBRARY
// --------------------------------------------------

    fun buscarRemotoPorTitulo(titulo: String) {
        if (titulo.isBlank()) return

        busquedaRemotaJob?.cancel()

        busquedaRemotaJob = viewModelScope.launch {
            _busquedaRemota.value = BusquedaRemotaUiState.Cargando

            repository.buscarRemotoPorTitulo(titulo)
                .onSuccess { libros ->
                    _busquedaRemota.value =
                        if (libros.isEmpty()) {
                            BusquedaRemotaUiState.SinResultados(
                                "No se han encontrado libros con ese título."
                            )
                        } else {
                            BusquedaRemotaUiState.Exito(libros)
                        }
                }
                .onFailure { error ->
                    _busquedaRemota.value =
                        BusquedaRemotaUiState.Error(
                            error.message ?: "Error al buscar libros."
                        )
                }
        }
    }

    fun buscarRemotoPorIsbn(isbn: String) {
        if (isbn.isBlank()) return

        busquedaRemotaJob?.cancel()

        busquedaRemotaJob = viewModelScope.launch {
            _busquedaRemota.value = BusquedaRemotaUiState.Cargando

            repository.buscarRemotoPorIsbn(isbn)
                .onSuccess { libros ->
                    _busquedaRemota.value =
                        if (libros.isEmpty()) {
                            BusquedaRemotaUiState.SinResultados(
                                "No se ha encontrado ningún libro con ese ISBN."
                            )
                        } else {
                            BusquedaRemotaUiState.Exito(libros)
                        }
                }
                .onFailure { error ->
                    _busquedaRemota.value =
                        BusquedaRemotaUiState.Error(
                            error.message ?: "Error al buscar libros."
                        )
                }
        }
    }

    fun limpiarBusquedaRemota() {
        busquedaRemotaJob?.cancel()
        busquedaRemotaJob = null
        _busquedaRemota.value = BusquedaRemotaUiState.Inicial
    }

    // --------------------------------------------------
    // AÑADIR LIBROS A LA BIBLIOTECA
    // --------------------------------------------------

    fun añadirLibro(
        libro: Libro,
        onResultado: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.añadirLibro(libro)

                _eventos.emit(
                    LibrosEvento.MostrarMensaje(
                        "Libro añadido a tu biblioteca"
                    )
                )

                onResultado(true)

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _eventos.emit(
                    LibrosEvento.MostrarMensaje(
                        "No se pudo añadir el libro"
                    )
                )

                onResultado(false)
            }
        }
    }


    // --------------------------------------------------
    // FAVORITOS
    // --------------------------------------------------

    fun alternarFavorito(id: Int) {

        viewModelScope.launch {

            try {

                repository.toggleFavorito(id)

                val libro = (_uiState.value as? LibrosUiState.Exito)
                    ?.libros
                    ?.find { it.id == id }

                val mensaje = if (libro != null && !libro.esFavorito) {
                    "Libro añadido a favoritos"
                } else {
                    "Libro eliminado de favoritos"
                }

                _eventos.emit(
                    LibrosEvento.MostrarMensaje(mensaje)
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _eventos.emit(
                    LibrosEvento.MostrarMensaje(
                        "No se pudo actualizar el favorito"
                    )
                )
            }
        }
    }


    // --------------------------------------------------
    // ESTADO DE LECTURA
    // --------------------------------------------------

    fun alternarLeido(id: Int) {

        viewModelScope.launch {

            val libro = (_uiState.value as? LibrosUiState.Exito)
                ?.libros
                ?.find { it.id == id }

            if (libro != null) {

                try {

                    repository.actualizar(
                        libro.copy(leido = !libro.leido)
                    )

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    _eventos.emit(
                        LibrosEvento.MostrarMensaje(
                            "No se pudo actualizar el estado de lectura"
                        )
                    )
                }
            }
        }
    }
}