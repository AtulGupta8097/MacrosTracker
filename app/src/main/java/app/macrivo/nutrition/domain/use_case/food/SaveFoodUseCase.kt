package app.macrivo.nutrition.domain.use_case.food

import app.macrivo.nutrition.domain.model.FoodDetail
import app.macrivo.nutrition.domain.repository.SavedFoodRepository
import javax.inject.Inject

class SaveFoodUseCase @Inject constructor(
    private val savedFoodRepository: SavedFoodRepository
) {
    suspend operator fun invoke(food: FoodDetail) {
        savedFoodRepository.save(food)
    }
}
