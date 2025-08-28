// app/src/main/java/com/example/appentreno1/di/LocalModule.kt

package com.example.appentreno1.di

import android.content.Context
import androidx.room.Room
import com.example.appentreno1.data.local.AppDatabase
import com.example.appentreno1.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocalModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "entreno_app_db"
        )
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideUsuarioDao(db: AppDatabase): UsuarioDao = db.usuarioDao()
    @Provides fun provideComidaDao(db: AppDatabase): ComidaDao = db.comidaDao()
    @Provides fun provideEjercicioDao(db: AppDatabase): EjercicioDao = db.ejercicioDao()
    @Provides fun provideSerieDao(db: AppDatabase): SerieDao = db.serieDao()
    @Provides fun provideDiaDao(db: AppDatabase): DiaDao = db.diaDao()
    @Provides fun provideRutinaDao(db: AppDatabase): RutinaDao = db.rutinaDao()
    @Provides fun provideActividadFisicaDao(db: AppDatabase): ActividadFisicaDao = db.actividadFisicaDao()
    @Provides fun provideActivitySampleDao(db: AppDatabase): ActivitySampleDao = db.activitySampleDao()
    @Provides fun provideRestingHeartRateDao(db: AppDatabase): RestingHeartRateDao = db.restingHeartRateDao()
    @Provides fun provideRecoverySurveyDao(db: AppDatabase): RecoverySurveyDao = db.recoverySurveyDao()  // ← añadido
    @Provides fun provideSuenoDao(db: AppDatabase): SuenoDao = db.suenoDao()
}
