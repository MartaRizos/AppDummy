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
        actualizadoEn: Long
    ) = librosDao.actualizarMetadatosConservandoEstado(
        id = id,
        titulo = titulo,
        autor = autor,
        year = year,
        isbn = isbn,
        cover = cover,
        actualizadoEn = actualizadoEn
    )

    suspend fun eliminarTodos() =
        librosDao.eliminarTodos()
}