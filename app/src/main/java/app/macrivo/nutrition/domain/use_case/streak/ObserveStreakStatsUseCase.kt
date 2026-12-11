package app.macrivo.nutrition.domain.use_case.streak

import app.macrivo.nutrition.domain.calculator.StreakCalculator
import app.macrivo.nutrition.domain.model.streak.StreakRange
import app.macrivo.nutrition.domain.model.streak.StreakStats
import app.macrivo.nutrition.domain.repository.FoodLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveStreakStatsUseCase @Inject constructor(
    private val foodLogRepository: FoodLogRepository,
    private val streakCalculator: StreakCalculator,
) {
    operator fun invoke(range: StreakRange = StreakRange.ALL_TIME): Flow<StreakStats> =
        foodLogRepository.observeLoggedDates().map { loggedDates ->
            streakCalculator.calculate(
                loggedDates = loggedDates,
                range = range,
            )
        }
}
