package es.martaortiz.appdummy.data.datasource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import es.martaortiz.appdummy.data.model.Libro
import androidx.room.Transaction

@Dao
interface LibrosDao {

    // --------------------------------------------------
    // CONSULTAS REACTIVAS
    // --------------------------------------------------

    /**
     * Observa todos los libros de la base de datos.
     * Emite una nueva lista cuando cambia la tabla.
     */
    @Query("SELECT * FROM libros ORDER BY titulo ASC")
    fun observarTodos(): Flow<List<Libro>>

    /**
     * Observa únicamente los libros marcados como favoritos.
     */
    @Query("SELECT * FROM libros WHERE es_favorito = 1 ORDER BY titulo ASC")
    fun observarFavoritos(): Flow<List<Libro>>

    /**
     * Observa un libro concreto a partir de su identificador.
     * Devuelve null si no existe.
     */
    @Query("SELECT * FROM libros WHERE id = :id LIMIT 1")
    fun observarPorId(id: Int): Flow<Libro?>

    /**
     * Busca libros cuyo título contenga el texto indicado.
     * La búsqueda se realiza directamente en SQLite.
     */
    @Query("""
        SELECT * FROM libros
        WHERE titulo LIKE '%' || :texto || '%'
        ORDER BY titulo ASC
    """)
    fun observarPorTitulo(texto: String): Flow<List<Libro>>


    // --------------------------------------------------
    // CONSULTAS PARA SINCRONIZACIÓN
    // --------------------------------------------------

    /**
     * Obtiene los libros cuya información está caducada.
     */
    /**
     * Obtiene los libros con información caducada
     * que disponen de ISBN para poder sincronizarlos.
     */
    @Query("""
    SELECT * FROM libros
    WHERE actualizado_en < :fechaLimite
      AND isbn != ''
    """)
    suspend fun obtenerCaducados(fechaLimite: Long): List<Libro>


    // --------------------------------------------------
    // OPERACIONES DE ESCRITURA
    // --------------------------------------------------

    /**
     * Inserta un libro.
     * Si ya existe otro con el mismo ID, lo reemplaza.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(libro: Libro)

    /**
     * Inserta o actualiza varios libros.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(libros: List<Libro>)

    /**
     * Actualiza un libro existente.
     */
    @Update
    suspend fun actualizar(libro: Libro)

    /**
     * Alterna el estado de favorito de un libro.
     */
    @Query("""
        UPDATE libros
        SET es_favorito = CASE
            WHEN es_favorito = 1 THEN 0
            ELSE 1
        END
        WHERE id = :id
    """)
    suspend fun toggleFavorito(id: Int)

    /**
     * Actualiza los metadatos de un libro conservando
     * el estado de favorito y de lectura almacenados localmente.
     */
    @Query("""
    UPDATE libros
    SET titulo = :titulo,
        autor = :autor,
        year = :year,
        isbn = :isbn,
        cover = :cover,
        open_library_key = :openLibraryKey,
        actualizado_en = :actualizadoEn
    WHERE id = :id
    """)
    suspend fun actualizarMetadatosConservandoEstado(
        id: Int,
        titulo: String,
        autor: String,
        year: Int?,
        isbn: String,
        cover: String,
        openLibraryKey: String?,
        actualizadoEn: Long
    )

    /**
     * Elimina todos los libros de la base de datos.
     */
    @Query("DELETE FROM libros")
    suspend fun eliminarTodos()


    /**
     * Busca un libro por ISBN.
     * Devuelve null si todavía no está almacenado.
     */
    @Query("SELECT * FROM libros WHERE isbn = :isbn LIMIT 1")
    suspend fun obtenerPorIsbn(isbn: String): Libro?

    /**
     * Inserta un libro y devuelve el ID generado por Room.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarSiNoExiste(libro: Libro): Long

    /**
     * Busca un libro por su identificador de Open Library.
     */
    @Query("""
    SELECT * FROM libros
    WHERE open_library_key = :openLibraryKey
    LIMIT 1
    """)
    suspend fun obtenerPorOpenLibraryKey(
        openLibraryKey: String
    ): Libro?

    /**
     * Busca un libro utilizando ISBN o identificador de Open Library.
     */
    @Query("""
    SELECT * FROM libros
    WHERE (:isbn != '' AND isbn = :isbn)
       OR (:openLibraryKey IS NOT NULL AND open_library_key = :openLibraryKey)
    LIMIT 1
    """)
    suspend fun obtenerPorIdentificadores(
        isbn: String,
        openLibraryKey: String?
    ): Libro?

    @Transaction
    suspend fun guardarLibroRemoto(libro: Libro): Int {

        val libroExistente = obtenerPorIdentificadores(
            isbn = libro.isbn,
            openLibraryKey = libro.openLibraryKey
        )

        return if (libroExistente != null) {

            actualizarMetadatosConservandoEstado(
                id = libroExistente.id,
                titulo = libro.titulo,
                autor = libro.autor,
                year = libro.year,
                isbn = libro.isbn,
                cover = libro.cover,
                openLibraryKey = libro.openLibraryKey,
                actualizadoEn = System.currentTimeMillis()
            )

            libroExistente.id

        } else {

            insertarSiNoExiste(
                libro.copy(
                    id = 0,
                    actualizadoEn = System.currentTimeMillis()
                )
            ).toInt()
        }
    }
}