package app.macrivo.nutrition.domain.model

import androidx.compose.runtime.Immutable
import androidx.room.ColumnInfo

@Immutable
data class NutritionProgress(
    // Macronutrients
    val calories: Float = 0f,
    val protein: Float = 0f,
    val carbs: Float = 0f,
    val fats: Float = 0f,

    // Fat breakdown
    @ColumnInfo(defaultValue = "0")
    val saturatedFat: Float = 0f,
    @ColumnInfo(defaultValue = "0")
    val polyunsaturatedFat: Float = 0f,
    @ColumnInfo(defaultValue = "0")
    val monounsaturatedFat: Float = 0f,
    @ColumnInfo(defaultValue = "0")
    val transFat: Float = 0f,

    // Other nutrients
    @ColumnInfo(defaultValue = "0")
    val cholesterol: Float = 0f,
    val fiber: Float = 0f,
    // Total sugars include naturally occurring sugars and have no daily limit here.
    val sugar: Float = 0f,
    @ColumnInfo(defaultValue = "0")
    // Daily total; the current added-sugar guidance is per meal.
    val addedSugars: Float = 0f,
    val sodium: Float = 0f,
    @ColumnInfo(defaultValue = "0")
    val potassium: Float = 0f,

    // Vitamins
    @ColumnInfo(defaultValue = "0")
    val vitaminA: Float = 0f,
    @ColumnInfo(defaultValue = "0")
    val vitaminC: Float = 0f,
    @ColumnInfo(defaultValue = "0")
    val vitaminD: Float = 0f,

    // Minerals
    @ColumnInfo(defaultValue = "0")
    val calcium: Float = 0f,
    @ColumnInfo(defaultValue = "0")
    val iron: Float = 0f
)

operator fun NutritionProgress.plus(
    info: NutritionInfo
): NutritionProgress {
    return NutritionProgress(
        calories = calories + info.calories,
        protein = protein + info.protein,
        carbs = carbs + info.carbs,
        fats = fats + info.fat,

        saturatedFat = saturatedFat + info.saturatedFat,
        polyunsaturatedFat = polyunsaturatedFat + info.polyunsaturatedFat,
        monounsaturatedFat = monounsaturatedFat + info.monounsaturatedFat,
        transFat = transFat + info.transFat,

        cholesterol = cholesterol + info.cholesterol,
        fiber = fiber + info.fiber,
        sugar = sugar + info.sugar,
        addedSugars = addedSugars + info.addedSugars,
        sodium = sodium + info.sodium,
        potassium = potassium + info.potassium,

        vitaminA = vitaminA + info.vitaminA,
        vitaminC = vitaminC + info.vitaminC,
        vitaminD = vitaminD + info.vitaminD,

        calcium = calcium + info.calcium,
        iron = iron + info.iron
    )
}

operator fun NutritionProgress.minus(
    info: NutritionInfo
): NutritionProgress {
    return NutritionProgress(
        calories = (calories - info.calories).coerceAtLeast(0f),
        protein = (protein - info.protein).coerceAtLeast(0f),
        carbs = (carbs - info.carbs).coerceAtLeast(0f),
        fats = (fats - info.fat).coerceAtLeast(0f),

        saturatedFat = (saturatedFat - info.saturatedFat).coerceAtLeast(0f),
        polyunsaturatedFat = (polyunsaturatedFat - info.polyunsaturatedFat).coerceAtLeast(0f),
        monounsaturatedFat = (monounsaturatedFat - info.monounsaturatedFat).coerceAtLeast(0f),
        transFat = (transFat - info.transFat).coerceAtLeast(0f),

        cholesterol = (cholesterol - info.cholesterol).coerceAtLeast(0f),
        fiber = (fiber - info.fiber).coerceAtLeast(0f),
        sugar = (sugar - info.sugar).coerceAtLeast(0f),
        addedSugars = (addedSugars - info.addedSugars).coerceAtLeast(0f),
        sodium = (sodium - info.sodium).coerceAtLeast(0f),
        potassium = (potassium - info.potassium).coerceAtLeast(0f),

        vitaminA = (vitaminA - info.vitaminA).coerceAtLeast(0f),
        vitaminC = (vitaminC - info.vitaminC).coerceAtLeast(0f),
        vitaminD = (vitaminD - info.vitaminD).coerceAtLeast(0f),

        calcium = (calcium - info.calcium).coerceAtLeast(0f),
        iron = (iron - info.iron).coerceAtLeast(0f)
    )
}
