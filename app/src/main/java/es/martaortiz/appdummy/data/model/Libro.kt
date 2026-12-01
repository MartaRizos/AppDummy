package es.martaortiz.appdummy.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "libros")
data class Libro(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "open_library_key")
    val openLibraryKey: String? = null,

    val titulo: String,

    val autor: String,

    @ColumnInfo(name = "year")
    val year: Int?,

    val isbn: String,

    val cover: String,

    @ColumnInfo(name = "es_favorito")
    val esFavorito: Boolean = false,

    val leido: Boolean = false,

    @ColumnInfo(name = "actualizado_en")
    val actualizadoEn: Long = 0L
)