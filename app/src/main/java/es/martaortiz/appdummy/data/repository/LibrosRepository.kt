package es.martaortiz.appdummy.data.repository

import es.martaortiz.appdummy.data.datasource.local.LocalDataSource
import es.martaortiz.appdummy.data.datasource.remote.RemoteDataSource
import es.martaortiz.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import retrofit2.HttpException

class LibrosRepository(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource
) {

    // --------------------------------------------------
    // CONSULTAS REACTIVAS LOCALES
    // --------------------------------------------------

    fun observarTodos(): Flow<List<Libro>> =
        localDataSource.observarTodos()

    fun observarFavoritos(): Flow<List<Libro>> =
        localDataSource.observarFavoritos()

    fun observarPorId(id: Int): Flow<Libro?> =
        localDataSource.observarPorId(id)

    fun observarPorTitulo(texto: String): Flow<List<Libro>> =
        localDataSource.observarPorTitulo(texto)


    // --------------------------------------------------
    // OPERACIONES DE ESCRITURA LOCALES
    // --------------------------------------------------

    suspend fun insertar(libro: Libro) =
        localDataSource.insertar(libro)

    suspend fun insertarTodos(libros: List<Libro>) =
        localDataSource.insertarTodos(libros)

    suspend fun actualizar(libro: Libro) =
        localDataSource.actualizar(libro)

    suspend fun toggleFavorito(id: Int) =
        localDataSource.toggleFavorito(id)

    suspend fun eliminarTodos() =
        localDataSource.eliminarTodos()

    /**
     * Añade un libro procedente de Open Library a la biblioteca.
     *
     * Si ya existe, actualiza sus metadatos conservando
     * el estado de favorito y lectura.
     *
     * Devuelve el ID del libro almacenado.
     */
    suspend fun añadirLibro(libro: Libro): Int {
        return localDataSource.guardarLibroRemoto(libro)
    }


    // --------------------------------------------------
    // OPERACIONES REMOTAS
    // --------------------------------------------------

    /**
     * Busca libros por título en Open Library.
     *
     * Si la búsqueda tiene éxito, guarda los resultados en Room.
     */
    suspend fun buscarRemotoPorTitulo(
        titulo: String
    ): Result<List<Libro>> {

        return ejecutarOperacionRemota {

            remoteDataSource.buscarPorTitulo(titulo)
        }
    }

    /**
     * Busca un libro por ISBN en Open Library.
     *
     * Si la búsqueda tiene éxito, guarda los resultados en Room.
     */
    suspend fun buscarRemotoPorIsbn(
        isbn: String
    ): Result<List<Libro>> {

        return ejecutarOperacionRemota {

            remoteDataSource.buscarPorIsbn(isbn)
        }
    }


    // --------------------------------------------------
    // GESTIÓN CENTRALIZADA DE ERRORES
    // --------------------------------------------------

    /**
     * Ejecuta una operación remota y captura sus posibles errores.
     */
    private suspend fun <T> ejecutarOperacionRemota(
        operacion: suspend () -> T
    ): Result<T> {

        return try {

            Result.success(operacion())

        } catch (e: IOException) {

            Result.failure(
                Exception("No se ha podido conectar con Open Library. Comprueba tu conexión a Internet.")
            )

        } catch (e: HttpException) {

            val mensaje = when (e.code()) {

                403 -> "Open Library ha rechazado la petición."

                404 -> "No se ha encontrado el recurso solicitado."

                429 -> "Se han realizado demasiadas peticiones. Inténtalo más tarde."

                else -> "Error del servidor: código ${e.code()}."
            }

            Result.failure(Exception(mensaje))

        } catch (e: Exception) {

            Result.failure(
                Exception("Ha ocurrido un error inesperado: ${e.message}")
            )
        }
    }
}