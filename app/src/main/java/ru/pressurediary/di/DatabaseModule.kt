package ru.pressurediary.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ru.pressurediary.data.local.AppDatabase
import ru.pressurediary.data.local.DatabaseFactory
import ru.pressurediary.data.local.MeasurementDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        DatabaseFactory.create(context)

    @Provides
    fun provideMeasurementDao(database: AppDatabase): MeasurementDao =
        database.measurementDao()
}
