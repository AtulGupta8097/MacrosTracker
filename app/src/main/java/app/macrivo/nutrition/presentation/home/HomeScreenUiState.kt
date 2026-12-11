package app.macrivo.nutrition.presentation.home

import androidx.compose.runtime.Immutable
import app.macrivo.nutrition.presentation.home.model.DatePickerUiState
import app.macrivo.nutrition.presentation.home.model.HealthMetricsUiState
import app.macrivo.nutrition.presentation.home.model.InsightsUiState
import app.macrivo.nutrition.presentation.home.model.NutritionUiState
import app.macrivo.nutrition.presentation.home.model.RecentMealsUiState
import app.macrivo.nutrition.presentation.home.model.StreakWeekUiState
import app.macrivo.nutrition.presentation.home.model.WeekUiState

@Immutable
data class HomeUiState(
    val isLoading: Boolean = true,
    val streak: StreakWeekUiState = StreakWeekUiState(),
    val userName: String = "",
    val datePicker: DatePickerUiState = DatePickerUiState(
        week = WeekUiState(),
    ),
    val nutrition: NutritionUiState = NutritionUiState(),
    val healthMetrics: HealthMetricsUiState = HealthMetricsUiState(),
    val recentMeals: RecentMealsUiState = RecentMealsUiState(),
    val insights: InsightsUiState = InsightsUiState(),
)
