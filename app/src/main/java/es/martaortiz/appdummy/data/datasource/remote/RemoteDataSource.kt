package es.martaortiz.appdummy.data.datasource.remote

import es.martaortiz.appdummy.data.model.Libro

/**
 * Fuente de datos remota.
 *
 * Se encarga de comunicarse con Open Library y transformar
 * las respuestas recibidas en entidades Libro.
 */
class RemoteDataSource(
    private val apiService: OpenLibraryApiService
) {

    /**
     * Busca libros por título.
     */
    suspend fun buscarPorTitulo(titulo: String): List<Libro> {

        val respuesta = apiService.buscarPorTitulo(titulo)

        return LibroMapper.toLibros(
            respuesta.libros.orEmpty()
        )
    }

    /**
     * Busca un libro por ISBN.
     */
    suspend fun buscarPorIsbn(isbn: String): List<Libro> {

        val respuesta = apiService.buscarPorIsbn(isbn)

        return LibroMapper.toLibros(
            respuesta.libros.orEmpty()
        )
    }
}