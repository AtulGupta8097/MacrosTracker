package app.macrivo.nutrition.domain.use_case.food

import app.macrivo.nutrition.domain.repository.SavedFoodRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveIsFoodSavedUseCase @Inject constructor(
    private val savedFoodRepository: SavedFoodRepository
) {
    operator fun invoke(foodId: String): Flow<Boolean> =
        savedFoodRepository.observeIsSaved(foodId)
}
