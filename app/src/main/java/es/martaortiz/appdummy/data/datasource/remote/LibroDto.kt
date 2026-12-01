package es.martaortiz.appdummy.data.datasource.remote

import com.google.gson.annotations.SerializedName

data class LibroDto(

    @SerializedName("key")
    val openLibraryKey: String?,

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

data class BusquedaResponseDto(

    @SerializedName("numFound")
    val totalResultados: Int?,

    @SerializedName("docs")
    val libros: List<LibroDto>?
)