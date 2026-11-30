package es.martaortiz.appdummy.data.datasource.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import es.martaortiz.appdummy.data.model.Libro

@Database(
    entities = [Libro::class],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // Acceso al DAO de libros
    abstract fun librosDao(): LibrosDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Devuelve la instancia única de la base de datos.
         */
        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "appdummy_database"
                )
                    .fallbackToDestructiveMigration(
                        dropAllTables = true
                    )
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}