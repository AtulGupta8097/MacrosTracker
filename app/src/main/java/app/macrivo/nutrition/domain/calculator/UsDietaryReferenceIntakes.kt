package app.macrivo.nutrition.domain.calculator

import app.macrivo.nutrition.domain.model.DietaryReferenceIntakes
import app.macrivo.nutrition.domain.model.Gender
import app.macrivo.nutrition.domain.model.MacronutrientAmDr
import app.macrivo.nutrition.domain.model.UpperSafetyLimits
import app.macrivo.nutrition.domain.model.UserProfile
import kotlin.math.roundToInt

/**
 * Table-backed US DRI values for the ages accepted by Macrivo's profile editor (1–120).
 * The profile has no pregnancy or lactation field, so female values are for nonpregnant,
 * nonlactating people. Ages outside the supported range fail explicitly instead of being guessed.
 */
internal object UsDietaryReferenceIntakes {
    fun calculate(profile: UserProfile): DietaryReferenceIntakes {
        val age = profile.age
        require(age in MIN_SUPPORTED_AGE..MAX_SUPPORTED_AGE) {
            "US DRI targets are currently supported for ages $MIN_SUPPORTED_AGE–$MAX_SUPPORTED_AGE"
        }

        val male = profile.gender == Gender.MALE
        val proteinRdaPerKg = when {
            age <= 3 -> 1.05
            age <= 13 -> 0.95
            age <= 18 -> 0.85
            else -> 0.80
        }
        val amdr = when {
            age <= 3 -> MacronutrientAmDr(
                proteinPercentEnergy = 5..20,
                carbohydratePercentEnergy = 45..65,
                totalFatPercentEnergy = 30..40,
            )
            age <= 18 -> MacronutrientAmDr(
                proteinPercentEnergy = 10..30,
                carbohydratePercentEnergy = 45..65,
                totalFatPercentEnergy = 25..35,
            )
            else -> MacronutrientAmDr(
                proteinPercentEnergy = 10..35,
                carbohydratePercentEnergy = 45..65,
                totalFatPercentEnergy = 20..35,
            )
        }

        return DietaryReferenceIntakes(
            proteinRdaGrams = (profile.weight * proteinRdaPerKg).roundToInt(),
            carbohydrateRdaGrams = 130,
            fiberAiGrams = fiberAi(age, male),
            sodiumAiMg = sodiumAi(age),
            sodiumCdrrMg = sodiumCdrr(age),
            potassiumAiMg = potassiumAi(age, male),
            ironRdaMg = ironRda(age, male),
            calciumRdaMg = calciumRda(age, male),
            vitaminARdaMicrogramsRae = vitaminARda(age, male),
            vitaminCRdaMg = vitaminCRda(age, male),
            vitaminDRdaMicrograms = if (age > 70) 20 else 15,
            // DGA says to avoid added sugars in early childhood (ages 1–4 here), then gives
            // the general per-meal ceiling of 10 g. Neither is a daily sugar target.
            addedSugarLimitPerMealGrams = if (age <= 4) 0 else 10,
            saturatedFatGuidancePercentEnergy = 10,
            macronutrientAmDr = amdr,
            upperSafetyLimits = UpperSafetyLimits(
                preformedVitaminAMicrograms = when {
                    age <= 3 -> 600
                    age <= 8 -> 900
                    age <= 13 -> 1_700
                    age <= 18 -> 2_800
                    else -> 3_000
                },
                vitaminCMg = when {
                    age <= 3 -> 400
                    age <= 8 -> 650
                    age <= 13 -> 1_200
                    age <= 18 -> 1_800
                    else -> 2_000
                },
                vitaminDMicrograms = when {
                    age <= 3 -> 63
                    age <= 8 -> 75
                    else -> 100
                },
                calciumMg = when {
                    age <= 8 -> 2_500
                    age <= 18 -> 3_000
                    age <= 50 -> 2_500
                    else -> 2_000
                },
                ironMg = if (age <= 13) 40 else 45,
            ),
        )
    }

    private fun fiberAi(age: Int, male: Boolean): Int = when {
        age <= 3 -> 19
        age <= 8 -> 25
        age <= 13 -> if (male) 31 else 26
        age <= 18 -> if (male) 38 else 26
        age <= 50 -> if (male) 38 else 25
        else -> if (male) 30 else 21
    }

    private fun sodiumAi(age: Int): Int = when {
        age <= 3 -> 800
        age <= 8 -> 1_000
        age <= 13 -> 1_200
        else -> 1_500
    }

    private fun sodiumCdrr(age: Int): Int = when {
        age <= 3 -> 1_200
        age <= 8 -> 1_500
        age <= 13 -> 1_800
        else -> 2_300
    }

    private fun potassiumAi(age: Int, male: Boolean): Int = when {
        age <= 3 -> 2_000
        age <= 8 -> 2_300
        age <= 13 -> if (male) 2_500 else 2_300
        age <= 18 -> if (male) 3_000 else 2_300
        else -> if (male) 3_400 else 2_600
    }

    private fun ironRda(age: Int, male: Boolean): Int = when {
        age <= 3 -> 7
        age <= 8 -> 10
        age <= 13 -> 8
        age <= 18 -> if (male) 11 else 15
        age <= 50 -> if (male) 8 else 18
        else -> 8
    }

    private fun calciumRda(age: Int, male: Boolean): Int = when {
        age <= 3 -> 700
        age <= 8 -> 1_000
        age <= 18 -> 1_300
        age <= 50 -> 1_000
        age <= 70 -> if (male) 1_000 else 1_200
        else -> 1_200
    }

    private fun vitaminARda(age: Int, male: Boolean): Int = when {
        age <= 3 -> 300
        age <= 8 -> 400
        age <= 13 -> 600
        else -> if (male) 900 else 700
    }

    private fun vitaminCRda(age: Int, male: Boolean): Int = when {
        age <= 3 -> 15
        age <= 8 -> 25
        age <= 13 -> 45
        age <= 18 -> if (male) 75 else 65
        else -> if (male) 90 else 75
    }

    private const val MIN_SUPPORTED_AGE = 1
    private const val MAX_SUPPORTED_AGE = 120
}
