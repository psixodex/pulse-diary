package ru.pressurediary.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ru.pressurediary.data.repository.MeasurementRepositoryImpl
import ru.pressurediary.domain.repository.MeasurementRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMeasurementRepository(
        impl: MeasurementRepositoryImpl
    ): MeasurementRepository
}
