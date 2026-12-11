package app.macrivo.nutrition.domain.calculator

import app.macrivo.nutrition.domain.model.ActivityLevel
import app.macrivo.nutrition.domain.model.Gender
import app.macrivo.nutrition.domain.model.Goal
import app.macrivo.nutrition.domain.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class UsDietaryReferenceIntakesTest {
    private val calculator = MacroCalculator()

    @Test
    fun childAgeBandsUseChildReferencesAndSafetyLimits() {
        val age3 = calculator.calculate(profile(age = 3, gender = Gender.MALE))

        assertEquals(19, age3.targets.fiber)
        assertEquals(800, age3.targets.sodium)
        assertEquals(1_200, age3.targets.sodiumLimit)
        assertEquals(2_000, age3.targets.potassium)
        assertEquals(7, age3.targets.iron)
        assertEquals(700, age3.targets.calcium)
        assertEquals(300, age3.targets.vitaminA)
        assertEquals(15, age3.targets.vitaminC)
        assertEquals(15, age3.targets.vitaminD)
        assertEquals(0, age3.targets.addedSugarLimitPerMeal)
        assertEquals(1.05, age3.dietaryReferenceIntakes.proteinRdaGrams / 60.0, 0.01)
        assertEquals(5..20, age3.dietaryReferenceIntakes.macronutrientAmDr.proteinPercentEnergy)
        assertEquals(30..40, age3.dietaryReferenceIntakes.macronutrientAmDr.totalFatPercentEnergy)
        assertEquals(600, age3.dietaryReferenceIntakes.upperSafetyLimits.preformedVitaminAMicrograms)
        assertEquals(400, age3.dietaryReferenceIntakes.upperSafetyLimits.vitaminCMg)
        assertEquals(63, age3.dietaryReferenceIntakes.upperSafetyLimits.vitaminDMicrograms)
        assertEquals(2_500, age3.dietaryReferenceIntakes.upperSafetyLimits.calciumMg)

        val age4 = calculator.calculate(profile(age = 4, gender = Gender.FEMALE))
        assertEquals(25, age4.targets.fiber)
        assertEquals(1_000, age4.targets.sodium)
        assertEquals(1_500, age4.targets.sodiumLimit)
        assertEquals(2_300, age4.targets.potassium)
        assertEquals(10, age4.targets.iron)
        assertEquals(1_000, age4.targets.calcium)
        assertEquals(400, age4.targets.vitaminA)
        assertEquals(25, age4.targets.vitaminC)
        assertEquals(0, age4.targets.addedSugarLimitPerMeal)
        assertEquals(900, age4.dietaryReferenceIntakes.upperSafetyLimits.preformedVitaminAMicrograms)
        assertEquals(650, age4.dietaryReferenceIntakes.upperSafetyLimits.vitaminCMg)
        assertEquals(75, age4.dietaryReferenceIntakes.upperSafetyLimits.vitaminDMicrograms)

        val age5 = calculator.calculate(profile(age = 5, gender = Gender.FEMALE))
        assertEquals(10, age5.targets.addedSugarLimitPerMeal)
    }

    @Test
    fun age13MaleUsesNineToThirteenReferences() {
        val result = calculator.calculate(profile(age = 13, gender = Gender.MALE))

        assertEquals(31, result.targets.fiber)
        assertEquals(1_200, result.targets.sodium)
        assertEquals(1_800, result.targets.sodiumLimit)
        assertEquals(2_500, result.targets.potassium)
        assertEquals(8, result.targets.iron)
        assertEquals(1_300, result.targets.calcium)
        assertEquals(600, result.targets.vitaminA)
        assertEquals(45, result.targets.vitaminC)
        assertEquals(15, result.targets.vitaminD)
        assertEquals(0.95, result.dietaryReferenceIntakes.proteinRdaGrams / 60.0, 0.01)
        assertEquals(10..30, result.dietaryReferenceIntakes.macronutrientAmDr.proteinPercentEnergy)
        assertEquals(25..35, result.dietaryReferenceIntakes.macronutrientAmDr.totalFatPercentEnergy)
        assertNull(result.dietaryReferenceIntakes.upperSafetyLimits.sodiumMg)
        assertNull(result.dietaryReferenceIntakes.upperSafetyLimits.potassiumMg)
    }

    @Test
    fun age14FemaleUsesAdolescentSexSpecificReferences() {
        val result = calculator.calculate(profile(age = 14, gender = Gender.FEMALE))

        assertEquals(26, result.targets.fiber)
        assertEquals(1_500, result.targets.sodium)
        assertEquals(2_300, result.targets.sodiumLimit)
        assertEquals(2_300, result.targets.potassium)
        assertEquals(15, result.targets.iron)
        assertEquals(1_300, result.targets.calcium)
        assertEquals(700, result.targets.vitaminA)
        assertEquals(65, result.targets.vitaminC)
        assertEquals(15, result.targets.vitaminD)
        assertEquals(2_800, result.dietaryReferenceIntakes.upperSafetyLimits.preformedVitaminAMicrograms)
        assertEquals(1_800, result.dietaryReferenceIntakes.upperSafetyLimits.vitaminCMg)
    }

    @Test
    fun adultFemaleTargetsUseAdultReferencesAndKeepUlSeparate() {
        val result = calculator.calculate(profile(age = 31, gender = Gender.FEMALE))

        assertEquals(25, result.targets.fiber)
        assertEquals(1_500, result.targets.sodium)
        assertEquals(2_600, result.targets.potassium)
        assertEquals(18, result.targets.iron)
        assertEquals(1_000, result.targets.calcium)
        assertEquals(700, result.targets.vitaminA)
        assertEquals(75, result.targets.vitaminC)
        assertEquals(15, result.targets.vitaminD)
        assertEquals(2_500, result.dietaryReferenceIntakes.upperSafetyLimits.calciumMg)
        assertEquals(45, result.dietaryReferenceIntakes.upperSafetyLimits.ironMg)
        assertEquals(10..35, result.dietaryReferenceIntakes.macronutrientAmDr.proteinPercentEnergy)
        assertEquals(20..35, result.dietaryReferenceIntakes.macronutrientAmDr.totalFatPercentEnergy)
        assertEquals(130, result.dietaryReferenceIntakes.carbohydrateRdaGrams)
    }

    @Test
    fun olderAdultReferencesUseOlderAgeBands() {
        val age51Female = calculator.calculate(profile(age = 51, gender = Gender.FEMALE))
        assertEquals(21, age51Female.targets.fiber)
        assertEquals(1_500, age51Female.targets.sodium)
        assertEquals(1_200, age51Female.targets.calcium)
        assertEquals(8, age51Female.targets.iron)
        assertEquals(15, age51Female.targets.vitaminD)
        assertEquals(2_000, age51Female.dietaryReferenceIntakes.upperSafetyLimits.calciumMg)

        val age71Male = calculator.calculate(profile(age = 71, gender = Gender.MALE))
        assertEquals(30, age71Male.targets.fiber)
        assertEquals(1_500, age71Male.targets.sodium)
        assertEquals(3_400, age71Male.targets.potassium)
        assertEquals(1_200, age71Male.targets.calcium)
        assertEquals(20, age71Male.targets.vitaminD)
    }

    @Test
    fun addedSugarAndSaturatedFatGuidanceKeepTheirUnitsAndMeaning() {
        val targets = calculator.calculate(profile(age = 30, gender = Gender.FEMALE)).targets

        assertEquals(10, targets.addedSugarLimitPerMeal)
        assertEquals(0, targets.sugarLimit)
        assertEquals(
            (targets.calories * 0.10 / 9.0).toInt(),
            targets.saturatedFat,
        )
    }

    @Test
    fun allProfileEditorAgesAreSupportedAndOutOfRangeValuesAreRejected() {
        assertEquals(26, calculator.calculate(profile(age = 12, gender = Gender.FEMALE)).targets.fiber)
        val age120 = calculator.calculate(profile(age = 120, gender = Gender.MALE))
        assertEquals(1_500, age120.targets.sodium)
        assertEquals(2_300, age120.targets.sodiumLimit)
        assertEquals(20, age120.targets.vitaminD)
        assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(profile(age = 0, gender = Gender.FEMALE))
        }
        assertThrows(IllegalArgumentException::class.java) {
            calculator.calculate(profile(age = 121, gender = Gender.MALE))
        }
    }

    private fun profile(age: Int, gender: Gender) = UserProfile(
        id = "test-user",
        name = "Test User",
        gender = gender,
        age = age,
        height = 170f,
        weight = 60f,
        targetWeight = 60f,
        activityLevel = ActivityLevel.MODERATE,
        goal = Goal.MAINTAIN,
    )
}
