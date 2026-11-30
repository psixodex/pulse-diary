package ru.pressurediary.domain.usecase

import ru.pressurediary.domain.model.Measurement
import ru.pressurediary.domain.repository.MeasurementRepository
import ru.pressurediary.domain.validation.MeasurementValidator
import javax.inject.Inject

class SaveMeasurementUseCase @Inject constructor(
    private val repository: MeasurementRepository
) {
    suspend operator fun invoke(measurement: Measurement): Result<Long> {
        if (!MeasurementValidator.isValid(
                measurement.systolic,
                measurement.diastolic,
                measurement.pulse
            )
        ) {
            return Result.failure(
                IllegalArgumentException("Некорректные показатели измерения")
            )
        }
        return repository.upsert(measurement)
    }
}

class DeleteMeasurementUseCase @Inject constructor(
    private val repository: MeasurementRepository
) {
    suspend operator fun invoke(id: Long): Result<Unit> = repository.delete(id)
}

class GetMeasurementUseCase @Inject constructor(
    private val repository: MeasurementRepository
) {
    suspend operator fun invoke(id: Long): Measurement? = repository.getById(id)
}

class GetMeasurementsUseCase @Inject constructor(
    private val repository: MeasurementRepository
) {
    suspend operator fun invoke(): List<Measurement> = repository.getAllOnce()
}
