package app.macrivo.nutrition.domain.use_case.weight

import app.macrivo.nutrition.domain.model.SyncStatus
import app.macrivo.nutrition.domain.model.weight.WeightLog
import app.macrivo.nutrition.domain.repository.WeightRepository
import javax.inject.Inject

class UpdateWeightUseCase @Inject constructor(
    private val weightRepository: WeightRepository,
) {
    suspend operator fun invoke(weightLog: WeightLog) {

        val updated = weightLog.copy(
            updatedAt = System.currentTimeMillis(),
            syncStatus = SyncStatus.PENDING,
        )

        weightRepository.updateWeight(updated)
    }
}
