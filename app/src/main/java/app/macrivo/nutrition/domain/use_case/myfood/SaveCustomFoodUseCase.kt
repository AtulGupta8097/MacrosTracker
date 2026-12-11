package app.macrivo.nutrition.domain.use_case.myfood

import app.macrivo.nutrition.domain.model.myfood.CustomFood
import app.macrivo.nutrition.domain.repository.CustomFoodRepository
import javax.inject.Inject

class SaveCustomFoodUseCase @Inject constructor(
    private val repository: CustomFoodRepository,
) {
    suspend operator fun invoke(food: CustomFood) = repository.save(food)
}