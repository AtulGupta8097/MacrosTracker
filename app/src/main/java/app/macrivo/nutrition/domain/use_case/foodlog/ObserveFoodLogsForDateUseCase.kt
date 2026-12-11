package app.macrivo.nutrition.domain.use_case.foodlog

import app.macrivo.nutrition.domain.model.foodlog.FoodLog
import app.macrivo.nutrition.domain.repository.FoodLogRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ObserveFoodLogsForDateUseCase @Inject constructor(
    private val foodLogRepository: FoodLogRepository
) {
    operator fun invoke(date: Long): Flow<List<FoodLog>> =
        foodLogRepository.observeFoodLogsForDate(date)
}
