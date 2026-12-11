package app.macrivo.nutrition.core.di

import android.content.Context
import androidx.room.Room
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
import app.macrivo.nutrition.data.local.database.MacrosTrackerDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): MacrosTrackerDatabase =
        Room.databaseBuilder(
            context,
            MacrosTrackerDatabase::class.java,
            MacrosTrackerDatabase.DATABASE_NAME,
        ).build()

    @Provides
    @Singleton
    fun provideFoodDetailDao(database: MacrosTrackerDatabase): FoodDetailDao =
        database.foodDetailDao()

    @Provides
    @Singleton
    fun provideFoodLogDao(database: MacrosTrackerDatabase): FoodLogDao =
        database.foodLogDao()

    @Provides
    @Singleton
    fun provideMyMealsDao(database: MacrosTrackerDatabase): MyMealsDao =
        database.myMealsDAo()

    @Provides
    @Singleton
    fun provideCustomFoodDao(database: MacrosTrackerDatabase): CustomFoodDao =
        database.customFoodDao()

    @Provides
    @Singleton
    fun provideFoodSearchDao(database: MacrosTrackerDatabase): FoodSearchDao =
        database.foodSearchDao()

    @Provides
    @Singleton
    fun provideMacroTargetDao(
        database: MacrosTrackerDatabase
    ): MacroTargetDao =
        database.macroTargetDao()

    @Provides
    @Singleton
    fun provideDailySummaryDao(
        database: MacrosTrackerDatabase
    ): DailySummaryDao =
        database.dailySummaryDao()

    @Provides
    @Singleton
    fun provideUserProfileDao(
        database: MacrosTrackerDatabase
    ): UserProfileDao =
        database.userProfileDao()

    @Provides
    @Singleton
    fun provideWeightLogDao(
        database: MacrosTrackerDatabase
    ): WeightLogDao =
        database.weightLogDao()

    @Provides
    @Singleton
    fun provideSavedFoodDao(
        database: MacrosTrackerDatabase
    ): SavedFoodDao =
        database.savedFoodDao()
}
