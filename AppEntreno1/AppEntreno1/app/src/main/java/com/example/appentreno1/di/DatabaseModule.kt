//// app/src/main/java/com/example/appentreno1/di/DatabaseModule.kt
//package com.example.appentreno1.di
//
//import android.content.Context
//import androidx.room.Room
//import com.example.appentreno1.data.local.AppDatabase
//import com.example.appentreno1.data.local.Converters
//import com.example.appentreno1.data.local.dao.*
//import dagger.Module
//import dagger.Provides
//import dagger.hilt.InstallIn
//import dagger.hilt.android.qualifiers.ApplicationContext
//import dagger.hilt.components.SingletonComponent
//import javax.inject.Singleton
//
//@Module
//@InstallIn(SingletonComponent::class)
//object DatabaseModule {
//
//    @Provides
//    @Singleton
//    fun provideConverters(): Converters = Converters()
//
//    @Provides
//    @Singleton
//    fun provideAppDatabase(
//        @ApplicationContext ctx: Context,
//        converters: Converters
//    ): AppDatabase =
//        Room.databaseBuilder(ctx, AppDatabase::class.java, "app_entreno_db")
//            .fallbackToDestructiveMigration()       // <-- aquí ya estaba
//            .build()
//
//    @Provides fun provideRutinaDao(db: AppDatabase): RutinaDao = db.rutinaDao()
//    @Provides fun provideDiaDao(db: AppDatabase): DiaDao = db.diaDao()
//    @Provides fun provideEjercicioDao(db: AppDatabase): EjercicioDao = db.ejercicioDao()
//    @Provides fun provideSerieDao(db: AppDatabase): SerieDao = db.serieDao()
//    @Provides fun provideComidaDao(db: AppDatabase): ComidaDao = db.comidaDao()
//    @Provides fun provideActividadFisicaDao(db: AppDatabase): ActividadFisicaDao = db.actividadFisicaDao()
//}
