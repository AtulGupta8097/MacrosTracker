package app.macrivo.nutrition.domain.use_case.weight

import app.macrivo.nutrition.domain.model.weight.WeightLog
import app.macrivo.nutrition.domain.repository.WeightRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveWeightBetweenDatesUseCase @Inject constructor(
    private val weightRepository: WeightRepository,
) {
    operator fun invoke(startDate: Long, endDate: Long): Flow<List<WeightLog>> =
        weightRepository.observeWeightBetweenDates(startDate, endDate)
}
