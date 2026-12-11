package app.macrivo.nutrition.domain.use_case.foodlog

import app.macrivo.nutrition.domain.model.foodlog.FoodLog
import app.macrivo.nutrition.domain.repository.FoodLogRepository
import javax.inject.Inject

// CHANGED: new file.
class GetFoodLogUseCase @Inject constructor(
    private val foodLogRepository: FoodLogRepository
) {
    suspend operator fun invoke(id: String): FoodLog? =
        foodLogRepository.getFoodLog(id)
}
