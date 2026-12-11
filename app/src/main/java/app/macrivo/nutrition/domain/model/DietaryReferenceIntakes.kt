package app.macrivo.nutrition.domain.model

/**
 * Age/sex specific DRIs and related dietary guidance for profile ages 1–120.
 * RDA and AI values are intake goals; CDRR, AMDR, and UL values retain their distinct meanings.
 *
 * Based on NIH ODS and National Academies tables:
 * https://ods.od.nih.gov/HealthInformation/nutrientrecommendations/
 * https://www.ncbi.nlm.nih.gov/sites/books/NBK545442/
 * https://www.ncbi.nlm.nih.gov/books/NBK56068/?report=reader
 * https://cdn.realfood.gov/DGA_508.pdf
 */
data class DietaryReferenceIntakes(
    /** Protein RDA estimated from the DRI g/kg/day rate and the profile's body weight. */
    val proteinRdaGrams: Int,
    val carbohydrateRdaGrams: Int,
    val fiberAiGrams: Int,
    val sodiumAiMg: Int,
    /** Chronic Disease Risk Reduction Intake guidance; it is not a UL or an intake goal. */
    val sodiumCdrrMg: Int,
    val potassiumAiMg: Int,
    val ironRdaMg: Int,
    val calciumRdaMg: Int,
    val vitaminARdaMicrogramsRae: Int,
    val vitaminCRdaMg: Int,
    val vitaminDRdaMicrograms: Int,
    /** DGA: avoid added sugars through age 4, then at most 10 g per meal; no daily target. */
    val addedSugarLimitPerMealGrams: Int,
    /** Current DGA saturated-fat guidance as percent of daily energy. */
    val saturatedFatGuidancePercentEnergy: Int,
    val macronutrientAmDr: MacronutrientAmDr,
    /** Safety limits are separate from intake goals and are never used as targets. */
    val upperSafetyLimits: UpperSafetyLimits,
)

/** AMDRs are percentages of energy, not single gram targets. */
data class MacronutrientAmDr(
    val proteinPercentEnergy: IntRange,
    val carbohydratePercentEnergy: IntRange,
    val totalFatPercentEnergy: IntRange,
)

/** Numeric ULs where established for tracked nutrients. Vitamin A UL applies to preformed vitamin A. */
data class UpperSafetyLimits(
    val preformedVitaminAMicrograms: Int,
    val vitaminCMg: Int,
    val vitaminDMicrograms: Int,
    val calciumMg: Int,
    val ironMg: Int,
    /** The 2019 sodium/potassium report did not establish a UL for either nutrient. */
    val sodiumMg: Int? = null,
    val potassiumMg: Int? = null,
)
