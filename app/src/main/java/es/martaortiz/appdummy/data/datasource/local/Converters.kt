package es.martaortiz.appdummy.data.datasource.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {

    private val gson = Gson()

    /**
     * Convierte una lista de cadenas en un String JSON.
     */
    @TypeConverter
    fun fromStringList(lista: List<String>?): String {
        return gson.toJson(lista)
    }

    /**
     * Convierte un String JSON en una lista de cadenas.
     */
    @TypeConverter
    fun toStringList(json: String): List<String> {

        val tipoLista = object : TypeToken<List<String>>() {}.type

        return gson.fromJson(json, tipoLista)
    }
}