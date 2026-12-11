package app.macrivo.nutrition.domain.use_case.myfood

import app.macrivo.nutrition.domain.repository.CustomFoodRepository
import javax.inject.Inject

class DeleteCustomFoodUseCase @Inject constructor(
    private val repository: CustomFoodRepository,
) {
    suspend operator fun invoke(foodId: String) = repository.delete(foodId)
}