package es.martaortiz.appdummy.data.datasource.local

import es.martaortiz.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

class LocalDataSource(
    private val librosDao: LibrosDao
) {

    // --------------------------------------------------
    // CONSULTAS
    // --------------------------------------------------

    fun observarTodos(): Flow<List<Libro>> =
        librosDao.observarTodos()

    fun observarFavoritos(): Flow<List<Libro>> =
        librosDao.observarFavoritos()

    fun observarPorId(id: Int): Flow<Libro?> =
        librosDao.observarPorId(id)

    fun observarPorTitulo(texto: String): Flow<List<Libro>> =
        librosDao.observarPorTitulo(texto)

    suspend fun obtenerCaducados(fechaLimite: Long): List<Libro> =
        librosDao.obtenerCaducados(fechaLimite)


    // --------------------------------------------------
    // OPERACIONES DE ESCRITURA
    // --------------------------------------------------

    suspend fun insertar(libro: Libro) =
        librosDao.insertar(libro)

    suspend fun insertarTodos(libros: List<Libro>) =
        librosDao.insertarTodos(libros)

    suspend fun actualizar(libro: Libro) =
        librosDao.actualizar(libro)

    suspend fun toggleFavorito(id: Int) =
        librosDao.toggleFavorito(id)

    suspend fun actualizarMetadatosConservandoEstado(
        id: Int,
        titulo: String,
        autor: String,
        year: Int?,
        isbn: String,
        cover: String,
        openLibraryKey: String?,
        actualizadoEn: Long
    ) = librosDao.actualizarMetadatosConservandoEstado(
        id = id,
        titulo = titulo,
        autor = autor,
        year = year,
        isbn = isbn,
        cover = cover,
        openLibraryKey = openLibraryKey,
        actualizadoEn = actualizadoEn
    )

    suspend fun eliminarTodos() =
        librosDao.eliminarTodos()

    suspend fun obtenerPorIsbn(isbn: String): Libro? =
        librosDao.obtenerPorIsbn(isbn)

    suspend fun insertarSiNoExiste(libro: Libro): Long =
        librosDao.insertarSiNoExiste(libro)

    /**
     * Inserta un libro remoto o actualiza sus metadatos
     * si ya existe en la base de datos.
     *
     * Busca primero por ISBN y después por Open Library Key.
     * Conserva el ID, los favoritos y el estado de lectura.
     */
    suspend fun guardarLibroRemoto(libro: Libro) {

        // Buscamos primero por ISBN, si está disponible.
        val libroExistentePorIsbn = libro.isbn
            .takeIf { it.isNotBlank() }
            ?.let { librosDao.obtenerPorIsbn(it) }

        // Si no existe por ISBN, buscamos por Open Library Key.
        val libroExistente = libroExistentePorIsbn
            ?: libro.openLibraryKey
                ?.let { librosDao.obtenerPorOpenLibraryKey(it) }

        if (libroExistente != null) {

            librosDao.actualizarMetadatosConservandoEstado(
                id = libroExistente.id,
                titulo = libro.titulo,
                autor = libro.autor,
                year = libro.year,
                isbn = libro.isbn,
                cover = libro.cover,
                openLibraryKey = libro.openLibraryKey,
                actualizadoEn = System.currentTimeMillis()
            )

        } else {

            librosDao.insertarSiNoExiste(
                libro.copy(
                    id = 0,
                    actualizadoEn = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun obtenerPorOpenLibraryKey(
        openLibraryKey: String
    ): Libro? =
        librosDao.obtenerPorOpenLibraryKey(openLibraryKey)
}