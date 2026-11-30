package ru.pressurediary.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.pressurediary.domain.model.Measurement

/**
 * Единый контракт хранилища измерений. Все операции, которые могут упасть
 * (запись/удаление), возвращают [Result], чтобы слой UI мог показать ошибку.
 */
interface MeasurementRepository {

    fun observeAll(): Flow<List<Measurement>>

    fun observeLast(): Flow<Measurement?>

    fun observeById(id: Long): Flow<Measurement?>

    suspend fun getById(id: Long): Measurement?

    suspend fun getAllOnce(): List<Measurement>

    suspend fun upsert(measurement: Measurement): Result<Long>

    suspend fun delete(id: Long): Result<Unit>

    suspend fun replaceAll(measurements: List<Measurement>): Result<Int>
}
