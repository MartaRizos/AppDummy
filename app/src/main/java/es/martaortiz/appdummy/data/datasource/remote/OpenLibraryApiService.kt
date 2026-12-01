package es.martaortiz.appdummy.data.datasource.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApiService {

    @GET("search.json")
    suspend fun buscarPorTitulo(
        @Query("title") titulo: String
    ): BusquedaResponseDto

    @GET("search.json")
    suspend fun buscarPorIsbn(
        @Query("isbn") isbn: String
    ): BusquedaResponseDto
}