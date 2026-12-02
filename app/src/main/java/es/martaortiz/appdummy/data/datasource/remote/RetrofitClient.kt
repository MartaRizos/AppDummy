package es.martaortiz.appdummy.data.datasource.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL = "https://openlibrary.org/"

    /**
     * Interceptor para identificar nuestra aplicación
     * ante el servidor de Open Library.
     */
    private val userAgentInterceptor = okhttp3.Interceptor { chain ->

        val request = chain.request()
            .newBuilder()
            .header(
                "User-Agent",
                "AppDummy/1.0 (Android; contacto: marortgon8@alu.edu.gva.es)"
            )
            .build()

        chain.proceed(request)
    }

    /**
     * Interceptor para registrar las peticiones HTTP
     * y las respuestas durante el desarrollo.
     */
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    /**
     * Cliente HTTP compartido por Retrofit.
     */
    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(userAgentInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Instancia de Retrofit configurada para Open Library.
     */
    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    /**
     * Servicio que permite realizar las consultas a Open Library.
     */
    val apiService: OpenLibraryApiService =
        retrofit.create(OpenLibraryApiService::class.java)
}