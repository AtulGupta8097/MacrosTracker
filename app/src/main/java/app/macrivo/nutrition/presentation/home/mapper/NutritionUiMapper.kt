package app.macrivo.nutrition.presentation.home.mapper

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Opacity
import app.macrivo.nutrition.core.utils.formatMacroValue
import app.macrivo.nutrition.domain.model.DailySummary
import app.macrivo.nutrition.domain.model.NutritionProgress
import app.macrivo.nutrition.domain.model.NutritionTargets
import app.macrivo.nutrition.presentation.home.model.CaloriesUiModel
import app.macrivo.nutrition.presentation.home.model.NutritionReferenceKind
import app.macrivo.nutrition.presentation.home.model.NutrientProgressUiModel
import app.macrivo.nutrition.presentation.home.model.NutritionUiState
import app.macrivo.nutrition.presentation.ui.theme.CarbsColor
import app.macrivo.nutrition.presentation.ui.theme.FatColor
import app.macrivo.nutrition.presentation.ui.theme.FiberColor
import app.macrivo.nutrition.presentation.ui.theme.ProteinColor
import kotlin.math.roundToInt

fun DailySummary?.toNutritionUiState(
    fallbackTarget: NutritionTargets? = null,
): NutritionUiState {

    val target = this?.target ?: fallbackTarget ?: NutritionTargets()
    val consumed = this?.consumed ?: NutritionProgress()

    val calories = CaloriesUiModel(
        targetValue = target.calories,
        consumedText = consumed.calories.roundToInt().toString(),
        targetText = " / ${target.calories} kcal",
        remainingText = remainingText(
            consumed = consumed.calories,
            target = target.calories,
            unit = "kcal",
        ),
        progress = progressOf(
            consumed = consumed.calories,
            target = target.calories,
        ),
    )

    val macros = listOf(
        macroProgressOf(
            key = "protein",
            icon = Icons.Default.FitnessCenter,
            label = "Protein",
            consumedGrams = consumed.protein,
            targetGrams = target.protein,
            accentColor = ProteinColor,
        ),
        macroProgressOf(
            key = "carbs",
            icon = Icons.Default.Grain,
            label = "Carbs",
            consumedGrams = consumed.carbs,
            targetGrams = target.carbs,
            accentColor = CarbsColor,
        ),
        macroProgressOf(
            key = "fats",
            icon = Icons.Default.Opacity,
            label = "Fats",
            consumedGrams = consumed.fats,
            targetGrams = target.fats,
            accentColor = FatColor,
        ),
        macroProgressOf(
            key = "fiber",
            icon = Icons.Default.Eco,
            label = "Fiber",
            consumedGrams = consumed.fiber,
            targetGrams = target.fiber,
            accentColor = FiberColor,
        ),
    )

    val otherNutrients = listOf(
        nutrientProgressOf(
            key = "saturatedFat",
            icon = Icons.Default.Opacity,
            label = "Saturated fat",
            consumed = consumed.saturatedFat,
            target = target.saturatedFat,
            unit = "g",
            accentColor = FatColor,
            referenceKind = NutritionReferenceKind.DAILY_GUIDANCE_LIMIT,
        ),
        nutrientProgressOf(
            key = "sodium",
            icon = Icons.Default.Opacity,
            label = "Sodium",
            consumed = consumed.sodium,
            target = target.sodium,
            unit = "mg",
            accentColor = ProteinColor,
            referenceKind = NutritionReferenceKind.INTAKE_GOAL,
            guidanceText = target.sodiumLimit.takeIf { it > 0 }?.let {
                "CDRR guidance: $it mg/day"
            },
        ),
        nutrientProgressOf(
            key = "vitaminA",
            icon = Icons.Default.Eco,
            label = "Vitamin A",
            consumed = consumed.vitaminA,
            target = target.vitaminA,
            unit = "mcg RAE",
            accentColor = ProteinColor,
        ),
        nutrientProgressOf(
            key = "vitaminC",
            icon = Icons.Default.Eco,
            label = "Vitamin C",
            consumed = consumed.vitaminC,
            target = target.vitaminC,
            unit = "mg",
            accentColor = CarbsColor,
        ),
        nutrientProgressOf(
            key = "vitaminD",
            icon = Icons.Default.Eco,
            label = "Vitamin D",
            consumed = consumed.vitaminD,
            target = target.vitaminD,
            unit = "mcg",
            accentColor = FiberColor,
        ),
        nutrientProgressOf(
            key = "calcium",
            icon = Icons.Default.FitnessCenter,
            label = "Calcium",
            consumed = consumed.calcium,
            target = target.calcium,
            unit = "mg",
            accentColor = ProteinColor,
        ),
        nutrientProgressOf(
            key = "iron",
            icon = Icons.Default.FitnessCenter,
            label = "Iron",
            consumed = consumed.iron,
            target = target.iron,
            unit = "mg",
            accentColor = FatColor,
        ),
        nutrientProgressOf(
            key = "potassium",
            icon = Icons.Default.Eco,
            label = "Potassium",
            consumed = consumed.potassium,
            target = target.potassium,
            unit = "mg",
            accentColor = FiberColor,
        ),
        nutrientProgressOf(
            key = "addedSugar",
            icon = Icons.Default.Grain,
            label = "Added sugar",
            consumed = consumed.addedSugars,
            target = 0,
            unit = "g",
            accentColor = CarbsColor,
            referenceKind = NutritionReferenceKind.TRACKED_ONLY,
            guidanceText = target.addedSugarLimitPerMeal.takeIf { it > 0 }?.let {
                "Per-meal guidance: $it g; daily total is not directly comparable"
            } ?: "No added-sugar reference for this age",
        ),
        nutrientProgressOf(
            key = "sugar",
            icon = Icons.Default.Grain,
            label = "Total sugar",
            consumed = consumed.sugar,
            target = 0,
            unit = "g",
            accentColor = CarbsColor,
            referenceKind = NutritionReferenceKind.TRACKED_ONLY,
            guidanceText = "No daily limit is defined for total sugar",
        ),
        nutrientProgressOf(
            key = "cholesterol",
            icon = Icons.Default.FitnessCenter,
            label = "Cholesterol",
            consumed = consumed.cholesterol,
            target = 0,
            unit = "mg",
            accentColor = ProteinColor,
            referenceKind = NutritionReferenceKind.TRACKED_ONLY,
            guidanceText = "Tracked; no daily DRI goal is defined",
        ),
        nutrientProgressOf(
            key = "polyunsaturatedFat",
            icon = Icons.Default.Opacity,
            label = "Polyunsaturated fat",
            consumed = consumed.polyunsaturatedFat,
            target = 0,
            unit = "g",
            accentColor = FatColor,
            referenceKind = NutritionReferenceKind.TRACKED_ONLY,
            guidanceText = "Tracked; no single daily DRI goal is defined",
        ),
        nutrientProgressOf(
            key = "monounsaturatedFat",
            icon = Icons.Default.Opacity,
            label = "Monounsaturated fat",
            consumed = consumed.monounsaturatedFat,
            target = 0,
            unit = "g",
            accentColor = FatColor,
            referenceKind = NutritionReferenceKind.TRACKED_ONLY,
            guidanceText = "Tracked; no single daily DRI goal is defined",
        ),
        nutrientProgressOf(
            key = "transFat",
            icon = Icons.Default.Opacity,
            label = "Trans fat",
            consumed = consumed.transFat,
            target = 0,
            unit = "g",
            accentColor = FatColor,
            referenceKind = NutritionReferenceKind.TRACKED_ONLY,
            guidanceText = "Tracked; no daily target is defined",
        ),
    )

    return NutritionUiState(
        calories = calories,
        macros = macros,
        otherNutrients = otherNutrients,
    )
}

private fun macroProgressOf(
    key: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    consumedGrams: Float,
    targetGrams: Int,
    accentColor: androidx.compose.ui.graphics.Color,
): NutrientProgressUiModel = nutrientProgressOf(
    key = key,
    icon = icon,
    label = label,
    consumed = consumedGrams,
    target = targetGrams,
    unit = "g",
    accentColor = accentColor,
)

private fun nutrientProgressOf(
    key: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    consumed: Float,
    target: Int,
    unit: String,
    accentColor: androidx.compose.ui.graphics.Color,
    referenceKind: NutritionReferenceKind = NutritionReferenceKind.INTAKE_GOAL,
    guidanceText: String? = null,
): NutrientProgressUiModel {
    val effectiveReferenceKind = if (target > 0) {
        referenceKind
    } else {
        NutritionReferenceKind.TRACKED_ONLY
    }

    val targetText = when (effectiveReferenceKind) {
        NutritionReferenceKind.INTAKE_GOAL -> " / $target $unit"
        NutritionReferenceKind.DAILY_GUIDANCE_LIMIT -> " / $target $unit limit"
        // CHANGED: just the unit (e.g. "12 g"); the "Tracked" pill on the card says the rest
        NutritionReferenceKind.TRACKED_ONLY -> " $unit"
    }

    val remaining = (target - consumed).roundToInt()
    val remainingLabel = when (effectiveReferenceKind) {
        NutritionReferenceKind.INTAKE_GOAL -> remainingText(consumed, target, unit)
        NutritionReferenceKind.DAILY_GUIDANCE_LIMIT -> if (remaining >= 0) {
            "$remaining $unit under limit"
        } else {
            "${-remaining} $unit over limit"
        }
        NutritionReferenceKind.TRACKED_ONLY -> ""
    }

    return NutrientProgressUiModel(
        key = key,
        icon = icon,
        label = label,
        targetValue = target,
        consumedText = formatMacroValue(consumed),
        targetText = targetText,
        remainingText = remainingLabel,
        progress = if (effectiveReferenceKind == NutritionReferenceKind.TRACKED_ONLY) {
            0f
        } else {
            progressOf(consumed, target)
        },
        accentColor = accentColor,
        referenceKind = effectiveReferenceKind,
        guidanceText = guidanceText,
    )
}

private fun progressOf(consumed: Float, target: Int): Float =
    if (target > 0) (consumed / target).coerceIn(0f, 1f) else 0f

private fun remainingText(consumed: Float, target: Int, unit: String): String {
    val remaining = (target - consumed).roundToInt()
    return if (remaining >= 0) {
        "$remaining $unit left"
    } else {
        "${-remaining} $unit over"
    }
}
