package app.macrivo.nutrition.presentation.home.mapper

import app.macrivo.nutrition.domain.model.DailySummary
import app.macrivo.nutrition.domain.model.NutritionProgress
import app.macrivo.nutrition.domain.model.NutritionTargets
import app.macrivo.nutrition.presentation.home.model.NutritionReferenceKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionUiMapperTest {

    @Test
    fun mapsAdditionalNutrientsWithTheirReferenceSemantics() {
        val state = DailySummary(
            date = 1L,
            target = NutritionTargets(
                saturatedFat = 20,
                addedSugarLimitPerMeal = 10,
                sodium = 1_500,
                sodiumLimit = 2_300,
                potassium = 4_700,
                vitaminA = 900,
                vitaminC = 90,
                vitaminD = 15,
                calcium = 1_000,
                iron = 18,
            ),
            consumed = NutritionProgress(
                saturatedFat = 25f,
                addedSugars = 12f,
                sugar = 20f,
                sodium = 1_200f,
                potassium = 3_500f,
                vitaminA = 500f,
                vitaminC = 45f,
                vitaminD = 7f,
                calcium = 600f,
                iron = 9f,
                cholesterol = 100f,
                polyunsaturatedFat = 4f,
                monounsaturatedFat = 5f,
                transFat = 0.5f,
            ),
            createdAt = 1L,
            updatedAt = 1L,
        ).toNutritionUiState()

        val nutrients = state.otherNutrients.associateBy { it.key }

        assertEquals(14, state.otherNutrients.size)
        assertEquals(NutritionReferenceKind.TRACKED_ONLY, nutrients.getValue("addedSugar").referenceKind)
        assertTrue(nutrients.getValue("addedSugar").guidanceText.orEmpty().contains("not directly comparable"))
        assertEquals(NutritionReferenceKind.INTAKE_GOAL, nutrients.getValue("sodium").referenceKind)
        assertEquals(1_500, nutrients.getValue("sodium").targetValue)
        assertEquals("CDRR guidance: 2300 mg/day", nutrients.getValue("sodium").guidanceText)
        assertEquals(NutritionReferenceKind.DAILY_GUIDANCE_LIMIT, nutrients.getValue("saturatedFat").referenceKind)
        assertEquals("5 g over limit", nutrients.getValue("saturatedFat").remainingText)
        assertEquals(NutritionReferenceKind.TRACKED_ONLY, nutrients.getValue("sugar").referenceKind)
        assertEquals("No daily limit is defined for total sugar", nutrients.getValue("sugar").guidanceText)
        assertEquals(" / 900 mcg RAE", nutrients.getValue("vitaminA").targetText)
        assertEquals(" / 1000 mg", nutrients.getValue("calcium").targetText)
    }
}
