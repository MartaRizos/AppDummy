package es.martaortiz.appdummy.data.datasource.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApiService {

    companion object {
        const val CAMPOS_BUSQUEDA =
            "key,title,author_name,first_publish_year,isbn,cover_i"
    }

    @GET("search.json")
    suspend fun buscarPorTitulo(
        @Query("title") titulo: String,
        @Query("fields") campos: String = CAMPOS_BUSQUEDA
    ): BusquedaResponseDto

    @GET("search.json")
    suspend fun buscarPorIsbn(
        @Query("isbn") isbn: String,
        @Query("fields") campos: String = CAMPOS_BUSQUEDA
    ): BusquedaResponseDto
}