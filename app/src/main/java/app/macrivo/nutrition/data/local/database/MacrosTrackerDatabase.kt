package app.macrivo.nutrition.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import app.macrivo.nutrition.data.local.converter.IngredientConverters
import app.macrivo.nutrition.data.local.converter.NutritionInfoConverter
import app.macrivo.nutrition.data.local.converter.ServingConverter
import app.macrivo.nutrition.data.local.converter.SyncStatusConverter
import app.macrivo.nutrition.data.local.dao.CustomFoodDao
import app.macrivo.nutrition.data.local.dao.DailySummaryDao
import app.macrivo.nutrition.data.local.dao.FoodDetailDao
import app.macrivo.nutrition.data.local.dao.FoodLogDao
import app.macrivo.nutrition.data.local.dao.FoodSearchDao
import app.macrivo.nutrition.data.local.dao.MacroTargetDao
import app.macrivo.nutrition.data.local.dao.MyMealsDao
import app.macrivo.nutrition.data.local.dao.SavedFoodDao
import app.macrivo.nutrition.data.local.dao.UserProfileDao
import app.macrivo.nutrition.data.local.dao.WeightLogDao
import app.macrivo.nutrition.data.local.entity.CustomFoodEntity
import app.macrivo.nutrition.data.local.entity.DailySummaryEntity
import app.macrivo.nutrition.data.local.entity.FoodDetailEntity
import app.macrivo.nutrition.data.local.entity.FoodItemEntity
import app.macrivo.nutrition.data.local.entity.FoodLogEntity
import app.macrivo.nutrition.data.local.entity.MacroTargetEntity
import app.macrivo.nutrition.data.local.entity.MyMealsEntity
import app.macrivo.nutrition.data.local.entity.SavedFoodEntity
import app.macrivo.nutrition.data.local.entity.SearchQueryEntity
import app.macrivo.nutrition.data.local.entity.SearchResultCrossRef
import app.macrivo.nutrition.data.local.entity.UserProfileEntity
import app.macrivo.nutrition.data.local.entity.WeightLogEntity

@Database(
    entities = [
        FoodItemEntity::class,
        FoodDetailEntity::class,
        FoodLogEntity::class,
        MyMealsEntity::class,
        DailySummaryEntity::class,
        CustomFoodEntity::class,
        SearchQueryEntity::class,
        SearchResultCrossRef::class,
        MacroTargetEntity::class,
        UserProfileEntity::class,
        WeightLogEntity::class,
        SavedFoodEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(
    ServingConverter::class,
    NutritionInfoConverter::class,
    IngredientConverters::class,
    SyncStatusConverter::class
)
abstract class MacrosTrackerDatabase : RoomDatabase() {

    abstract fun foodDetailDao(): FoodDetailDao
    abstract fun foodLogDao(): FoodLogDao
    abstract fun myMealsDAo(): MyMealsDao
    abstract fun customFoodDao(): CustomFoodDao
    abstract fun foodSearchDao(): FoodSearchDao
    abstract fun macroTargetDao(): MacroTargetDao
    abstract fun dailySummaryDao(): DailySummaryDao
    abstract fun userProfileDao(): UserProfileDao

    abstract fun weightLogDao(): WeightLogDao
    abstract fun savedFoodDao(): SavedFoodDao


    companion object {
        const val DATABASE_NAME = "macros_tracker_db"

    }
}
