package ru.pressurediary.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import ru.pressurediary.data.local.MeasurementDao
import ru.pressurediary.data.local.toDomain
import ru.pressurediary.data.local.toEntity
import ru.pressurediary.domain.model.Measurement
import ru.pressurediary.domain.repository.MeasurementRepository
import ru.pressurediary.widget.WidgetUpdater
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MeasurementRepositoryImpl @Inject constructor(
    private val dao: MeasurementDao,
    @ApplicationContext private val context: Context
) : MeasurementRepository {

    override fun observeAll(): Flow<List<Measurement>> =
        dao.observeAll()
            .map { entities -> entities.map { it.toDomain() } }
            .catch { emit(emptyList()) }

    override fun observeLast(): Flow<Measurement?> =
        dao.observeLast()
            .map { it?.toDomain() }
            .catch { emit(null) }

    override fun observeById(id: Long): Flow<Measurement?> =
        dao.observeById(id)
            .map { it?.toDomain() }
            .catch { emit(null) }

    override suspend fun getById(id: Long): Measurement? = runCatching {
        dao.getById(id)?.toDomain()
    }.getOrNull()

    override suspend fun getAllOnce(): List<Measurement> = runCatching {
        dao.getAll().map { it.toDomain() }
    }.getOrDefault(emptyList())

    override suspend fun upsert(measurement: Measurement): Result<Long> = runCatching {
        val entity = measurement.toEntity()
        if (measurement.id == 0L) {
            dao.insert(entity)
        } else {
            dao.update(entity)
            measurement.id
        }
    }.onSuccess {
        WidgetUpdater.requestRefresh(context)
    }

    override suspend fun delete(id: Long): Result<Unit> = runCatching {
        dao.deleteById(id)
    }.onSuccess {
        WidgetUpdater.requestRefresh(context)
    }

    override suspend fun replaceAll(measurements: List<Measurement>): Result<Int> = runCatching {
        dao.replaceAll(measurements.map { it.toEntity() })
        measurements.size
    }.onSuccess {
        WidgetUpdater.requestRefresh(context)
    }
}
