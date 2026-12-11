package app.macrivo.nutrition.domain.model

import androidx.room.ColumnInfo

/**
 * Daily macro targets and age/sex based nutrient references.
 *
 * [protein], [carbs], and [fats] retain Macrivo's existing goal calculation. DRI ranges,
 * sodium CDRR guidance, and upper safety limits are returned separately by the calculator.
 * [sugarLimit] is retained for stored-data compatibility and is no longer a daily target.
 */
data class NutritionTargets(
    // Macrivo macro goals (not DRI RDA values).
    val calories: Int = 0,
    val protein: Int = 0,
    val carbs: Int = 0,
    val fats: Int = 0,

    // Daily saturated-fat guidance ceiling, derived from 10% of calories.
    @ColumnInfo(defaultValue = "0")
    val saturatedFat: Int = 0,

    // No single DRI value maps to these aggregate food-log fields.
    @ColumnInfo(defaultValue = "0")
    val polyunsaturatedFat: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val monounsaturatedFat: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val transFat: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val cholesterol: Int = 0,

    // Age/sex based DRI intake goal (AI).
    @ColumnInfo(defaultValue = "0")
    val fiber: Int = 0,

    /** Legacy daily sugar cap; zero means no daily cap is defined by current guidance. */
    val sugarLimit: Int = 0,

    /** Current federal guidance is a per-meal added-sugars ceiling, not a daily target. */
    @ColumnInfo(name = "addedSugars", defaultValue = "0")
    val addedSugarLimitPerMeal: Int = 0,

    /** Age-based sodium AI. */
    @ColumnInfo(defaultValue = "0")
    val sodium: Int = 0,

    /**
     * Legacy property name containing the sodium CDRR guidance value, not a tolerable upper
     * intake level (UL). The explicit CDRR value is also available in CalculationResult.
     */
    val sodiumLimit: Int = 0,

    // Age/sex based DRI intake goals.
    @ColumnInfo(defaultValue = "0")
    val potassium: Int = 0,

    // Vitamins (vitamin A in mcg RAE, C in mg, D in mcg).
    @ColumnInfo(defaultValue = "0")
    val vitaminA: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val vitaminC: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val vitaminD: Int = 0,

    // Minerals (mg/day).
    @ColumnInfo(defaultValue = "0")
    val calcium: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val iron: Int = 0,
)
