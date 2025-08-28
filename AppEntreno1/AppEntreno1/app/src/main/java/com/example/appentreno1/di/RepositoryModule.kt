// src/main/java/com/example/appentreno1/di/RepositoryModule.kt
package com.example.appentreno1.di

import com.example.appentreno1.data.local.dao.*
import com.example.appentreno1.data.repository.*
import com.example.appentreno1.data.remote.LogMealApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    /** 1) RutinaRepository */
    @Provides
    @Singleton
    fun provideRutinaRepository(
        rutinaDao: RutinaDao,
        diaDao: DiaDao
    ): RutinaRepository =
        RutinaRepository(rutinaDao, diaDao)

    /** 2) DiaRepository */
    @Provides
    @Singleton
    fun provideDiaRepository(
        diaDao: DiaDao
    ): DiaRepository =
        DiaRepository(diaDao)

    /** 3) EjercicioRepository */
    @Provides
    @Singleton
    fun provideEjercicioRepository(
        ejercicioDao: EjercicioDao
    ): EjercicioRepository =
        EjercicioRepository(ejercicioDao)

    /** 4) SerieRepository */
    @Provides
    @Singleton
    fun provideSerieRepository(
        serieDao: SerieDao
    ): SerieRepository =
        SerieRepository(serieDao)

    /** 5) NutricionRepository (ahora recibe ComidaDao + LogMealApiService) */
    @Provides
    @Singleton
    fun provideNutricionRepository(
        comidaDao: ComidaDao,
        api: LogMealApiService         // ← Nuevo parámetro que antes faltaba
    ): NutricionRepository =
        NutricionRepository(comidaDao, api)

    /** 6) ActividadFisicaRepository */
    @Provides
    @Singleton
    fun provideActividadFisicaRepository(
        actividadFisicaDao: ActividadFisicaDao
    ): ActividadFisicaRepository =
        ActividadFisicaRepository(actividadFisicaDao)

    /** 7) ComidaRepository (no se modifica) */
    @Provides
    @Singleton
    fun provideComidaRepository(
        api: LogMealApiService,
        comidaDao: ComidaDao
    ): ComidaRepository =
        ComidaRepository(api, comidaDao)
}
