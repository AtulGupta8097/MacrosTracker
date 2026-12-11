package app.macrivo.nutrition.domain.use_case.mymeal

import app.macrivo.nutrition.domain.model.mymeals.MyMeal
import app.macrivo.nutrition.domain.repository.MyMealRepository
import javax.inject.Inject

class SaveMyMealUseCase @Inject constructor(
    private val myMealRepository: MyMealRepository
) {
    suspend operator fun invoke(myMeal: MyMeal) {
        myMealRepository.saveMeal(myMeal)
    }
}