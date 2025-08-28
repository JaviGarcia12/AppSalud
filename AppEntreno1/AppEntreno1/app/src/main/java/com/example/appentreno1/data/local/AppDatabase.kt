// app/src/main/java/com/example/appentreno1/data/local/AppDatabase.kt

package com.example.appentreno1.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.appentreno1.data.local.dao.*
import com.example.appentreno1.data.local.entity.*

@Database(
    entities = [
        RutinaEntity::class,
        DiaEntity::class,
        EjercicioEntity::class,
        SerieEntity::class,
        ComidaEntity::class,
        ActividadFisicaEntity::class,
        UsuarioEntity::class,
        ActivitySampleEntity::class,
        RestingHeartRateEntity::class,
        RecoverySurveyEntity::class,
        SuenoEntity::class
    ],
    version = 11,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun rutinaDao(): RutinaDao
    abstract fun diaDao(): DiaDao
    abstract fun ejercicioDao(): EjercicioDao
    abstract fun serieDao(): SerieDao
    abstract fun comidaDao(): ComidaDao
    abstract fun actividadFisicaDao(): ActividadFisicaDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun activitySampleDao(): ActivitySampleDao
    abstract fun restingHeartRateDao(): RestingHeartRateDao
    abstract fun recoverySurveyDao(): RecoverySurveyDao
    abstract fun suenoDao(): SuenoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
