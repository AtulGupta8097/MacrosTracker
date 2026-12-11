package app.macrivo.nutrition.domain.model.macros

import app.macrivo.nutrition.domain.model.DietaryReferenceIntakes
import app.macrivo.nutrition.domain.model.NutritionTargets

data class CalculationResult(
    val targets: NutritionTargets,
    val bmr: Int,
    val tdee: Int,
    val bmi: Float,
    /** DRI ranges, UL safety values, and CDRR guidance kept distinct from daily goals. */
    val dietaryReferenceIntakes: DietaryReferenceIntakes,
)
