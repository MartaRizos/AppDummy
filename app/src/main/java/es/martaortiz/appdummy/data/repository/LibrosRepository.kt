package es.martaortiz.appdummy.data.repository

import es.martaortiz.appdummy.data.datasource.local.LocalDataSource
import es.martaortiz.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

class LibrosRepository(
    private val localDataSource: LocalDataSource
) {

    // --------------------------------------------------
    // CONSULTAS REACTIVAS
    // --------------------------------------------------

    /**
     * Obtiene todos los libros de la biblioteca.
     */
    fun observarTodos(): Flow<List<Libro>> =
        localDataSource.observarTodos()

    /**
     * Obtiene los libros favoritos.
     */
    fun observarFavoritos(): Flow<List<Libro>> =
        localDataSource.observarFavoritos()

    /**
     * Observa un libro por su identificador.
     */
    fun observarPorId(id: Int): Flow<Libro?> =
        localDataSource.observarPorId(id)

    /**
     * Busca libros por título.
     */
    fun observarPorTitulo(texto: String): Flow<List<Libro>> =
        localDataSource.observarPorTitulo(texto)


    // --------------------------------------------------
    // OPERACIONES DE ESCRITURA
    // --------------------------------------------------

    /**
     * Inserta un libro en la biblioteca.
     */
    suspend fun insertar(libro: Libro) =
        localDataSource.insertar(libro)

    /**
     * Inserta varios libros.
     */
    suspend fun insertarTodos(libros: List<Libro>) =
        localDataSource.insertarTodos(libros)

    /**
     * Actualiza un libro.
     */
    suspend fun actualizar(libro: Libro) =
        localDataSource.actualizar(libro)

    /**
     * Cambia el estado de favorito de un libro.
     */
    suspend fun toggleFavorito(id: Int) =
        localDataSource.toggleFavorito(id)

    /**
     * Elimina todos los libros.
     */
    suspend fun eliminarTodos() =
        localDataSource.eliminarTodos()
}