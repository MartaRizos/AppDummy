package es.martaortiz.appdummy.data.datasource.remote

import com.google.gson.annotations.SerializedName

/**
 * Representa un libro recibido desde Open Library.
 *
 * Sus propiedades corresponden a los campos del JSON
 * que devuelve el endpoint search.json.
 */
data class LibroDto(

    @SerializedName("key")
    val key: String?,

    @SerializedName("title")
    val titulo: String?,

    @SerializedName("author_name")
    val autores: List<String>?,

    @SerializedName("first_publish_year")
    val anioPublicacion: Int?,

    @SerializedName("isbn")
    val isbn: List<String>?,

    @SerializedName("cover_i")
    val coverId: Int?
)

/**
 * Representa la respuesta completa de una búsqueda.
 */
data class BusquedaResponseDto(

    @SerializedName("numFound")
    val totalResultados: Int?,

    @SerializedName("docs")
    val libros: List<LibroDto>?
)