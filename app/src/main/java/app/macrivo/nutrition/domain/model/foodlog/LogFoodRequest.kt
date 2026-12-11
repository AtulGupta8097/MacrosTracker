package app.macrivo.nutrition.domain.model.foodlog

import app.macrivo.nutrition.domain.model.MealIngredient
import app.macrivo.nutrition.domain.model.NutritionInfo

data class LogFoodRequest(

    val foodName: String,

    val servingDescription: String,

    val quantity: Float,

    val nutrition: NutritionInfo,

    val ingredients: List<MealIngredient> = emptyList()

)