package app.macrivo.nutrition.domain.use_case.food

import app.macrivo.nutrition.domain.repository.SavedFoodRepository
import javax.inject.Inject

class RemoveSavedFoodUseCase @Inject constructor(
    private val savedFoodRepository: SavedFoodRepository
) {
    suspend operator fun invoke(foodId: String) {
        savedFoodRepository.remove(foodId)
    }
}
