package app.macrivo.nutrition.presentation.settings.model

import androidx.compose.runtime.Immutable
import app.macrivo.nutrition.domain.model.ActivityLevel
import app.macrivo.nutrition.domain.model.Gender
import app.macrivo.nutrition.domain.model.Goal
import app.macrivo.nutrition.domain.model.ThemeMode

@Immutable
data class SettingsUiState(
    val isLoading: Boolean = true,
    val profile: ProfileSummaryUiState = ProfileSummaryUiState(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

@Immutable
data class ProfileSummaryUiState(
    val name: String = "",
    val avatarInitial: String = "?",
    val email: String = "",
    val currentWeightText: String = "—",
    val targetWeightText: String = "—",
    val bodyDetailsText: String = "",
    val goal: Goal = Goal.MAINTAIN,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
    val gender: Gender = Gender.MALE,
    val rawWeight: Float = 0f,
    val rawTargetWeight: Float = 0f,
    val rawHeight: Float = 0f,
    val rawAge: Int = 0,
)
