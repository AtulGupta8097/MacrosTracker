package app.macrivo.nutrition.data.mapper

import app.macrivo.nutrition.data.remote.dto.fatsecret.detail.ServingDto
import app.macrivo.nutrition.data.remote.dto.fatsecret.search.FoodItemDto
import app.macrivo.nutrition.domain.model.FoodItem
import app.macrivo.nutrition.domain.model.MacroSummary

fun FoodItemDto.toDomain(): FoodItem {
    val serving = servings?.serving.orEmpty().pickDisplayServing()
    return FoodItem(
        id = foodId,
        name = foodName,
        brand = brandName,
        foodType = foodType ?: "Generic",
        macroSummary = serving?.toMacroSummary()
            ?: MacroSummary(servingLabel = "", calories = 0f, fat = 0f, carbs = 0f, protein = 0f)
    )
}

private fun ServingDto.toMacroSummary() = MacroSummary(
    servingLabel = servingDescription.trim(),
    calories = calories ?: 0f,
    fat = fat ?: 0f,
    carbs = carbohydrate ?: 0f,
    protein = protein ?: 0f,
)

private fun List<ServingDto>.pickDisplayServing(): ServingDto? {
    if (isEmpty()) return null

    firstOrNull { it.isDefault == "1" }?.let { return it }

    val real = filter { it.servingId != "0" }
    real.firstOrNull { !it.isMetricOnly() }?.let { return it }

    return real.firstOrNull() ?: first()
}

private fun ServingDto.isMetricOnly(): Boolean {
    val unit = measurementDescription?.trim()?.lowercase()
    val description = servingDescription.trim().lowercase()
    return unit in METRIC_UNITS || description.startsWith("100 g") || description.startsWith("100 ml")
}

private val METRIC_UNITS = setOf("g", "gram", "grams", "ml", "oz", "ounce", "ounces", "kg", "lb")
