package app.macrivo.nutrition.domain.model.mymeals

import app.macrivo.nutrition.domain.model.MealIngredient
import app.macrivo.nutrition.domain.model.NutritionInfo

data class MyMeal(
    val id: String,
    val name: String,
    val ingredients: List<MealIngredient>,
    val totalNutritionInfo: NutritionInfo,
    val createAt: Long,
    val updatedAt: Long,
)
