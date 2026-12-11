package app.macrivo.nutrition.domain.use_case.mymeal

import app.macrivo.nutrition.domain.repository.MyMealRepository
import javax.inject.Inject

class DeleteMyMealUseCase @Inject constructor(
    private val myMealRepository: MyMealRepository
) {
    suspend operator fun invoke(id: String) {
        myMealRepository.deleteMeal(id)
    }
}
