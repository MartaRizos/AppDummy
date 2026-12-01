package es.martaortiz.appdummy.data.datasource.remote

import es.martaortiz.appdummy.data.model.Libro

/**
 * Convierte los DTO recibidos de Open Library
 * en entidades Libro compatibles con Room.
 */
object LibroMapper {

    /**
     * Convierte un LibroDto en una entidad Libro.
     */
    fun toLibro(dto: LibroDto): Libro {

        // Obtenemos el primer ISBN disponible.
        val isbn = dto.isbn
            ?.firstOrNull()
            .orEmpty()

        // Obtenemos el primer autor disponible.
        val autor = dto.autores
            ?.firstOrNull()
            ?: "Autor desconocido"

        // Construimos la URL de la portada.
        val cover = dto.coverId?.let {
            "https://covers.openlibrary.org/b/id/$it-L.jpg"
        } ?: ""

        return Libro(
            id = 0,
            openLibraryKey = dto.openLibraryKey,
            titulo = dto.titulo ?: "Título desconocido",
            autor = autor,
            year = dto.anioPublicacion,
            isbn = isbn,
            cover = cover
        )
    }

    /**
     * Convierte una lista de LibroDto en entidades Libro.
     */
    fun toLibros(dtos: List<LibroDto>): List<Libro> {
        return dtos.map { toLibro(it) }
    }
}