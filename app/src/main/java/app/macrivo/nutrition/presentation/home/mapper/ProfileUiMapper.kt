package app.macrivo.nutrition.presentation.home.mapper

import app.macrivo.nutrition.core.utils.avatarInitial
import app.macrivo.nutrition.domain.model.UserProfile
import app.macrivo.nutrition.presentation.home.model.AppBarUiState
import app.macrivo.nutrition.presentation.home.model.ProfileUiModel

fun UserProfile?.toAppBarUiState(): AppBarUiState {

    if (this == null) {
        return AppBarUiState()
    }

    return AppBarUiState(
        avatarInitial = name.avatarInitial(),
        profile = ProfileUiModel(
            name = name.ifBlank { "Your Profile" },
            avatarInitial = name.avatarInitial(),
            ageText = "$age years",
            heightText = "${height.toInt()} cm",
            weightText = "$weight kg",
            targetWeightText = "$targetWeight kg",
            activityLabel = activityLevel.label,
            goalLabel = goal.label,
        )
    )
}

