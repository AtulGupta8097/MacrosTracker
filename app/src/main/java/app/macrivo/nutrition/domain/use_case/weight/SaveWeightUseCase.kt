package app.macrivo.nutrition.domain.use_case.weight

import app.macrivo.nutrition.domain.model.SyncStatus
import app.macrivo.nutrition.domain.model.weight.WeightLog
import app.macrivo.nutrition.domain.repository.WeightRepository
import java.util.UUID
import javax.inject.Inject

class SaveWeightUseCase @Inject constructor(
    private val weightRepository: WeightRepository,
) {
    suspend operator fun invoke(weight: Float, date: Long): WeightLog {

        val now = System.currentTimeMillis()

        val weightLog = WeightLog(
            id = UUID.randomUUID().toString(),
            weight = weight,
            date = date,
            createdAt = now,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING,
        )

        weightRepository.saveWeight(weightLog)

        return weightLog
    }
}
