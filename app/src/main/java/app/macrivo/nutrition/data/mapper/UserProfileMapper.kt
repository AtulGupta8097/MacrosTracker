@file:JvmName("UserProfileMapperKt")

package app.macrivo.nutrition.data.mapper
import app.macrivo.nutrition.data.local.entity.UserProfileEntity
import app.macrivo.nutrition.data.remote.dto.firebase.UserProfileDto
import app.macrivo.nutrition.domain.model.ActivityLevel
import app.macrivo.nutrition.domain.model.Gender
import app.macrivo.nutrition.domain.model.Goal
import app.macrivo.nutrition.domain.model.SyncStatus
import app.macrivo.nutrition.domain.model.UserProfile

fun UserProfileEntity.toDomain(): UserProfile =
    UserProfile(
        id = id,
        name = name,
        gender = Gender.valueOf(gender),
        age = age,
        height = height,
        weight = weight,
        targetWeight = targetWeight,
        activityLevel = ActivityLevel.valueOf(activityLevel),
        goal = Goal.valueOf(goal),
        updatedAt = updatedAt
    )

fun UserProfile.toEntity(
    syncStatus: SyncStatus = SyncStatus.PENDING,
    retryCount: Int = 0,
    lastSyncAttempt: Long? = null,
): UserProfileEntity =
    UserProfileEntity(
        id = id,
        name = name,
        gender = gender.name,
        age = age,
        height = height,
        weight = weight,
        targetWeight = targetWeight,
        activityLevel = activityLevel.name,
        goal = goal.name,
        updatedAt = updatedAt,
        syncStatus = syncStatus,
        retryCount = retryCount,
        lastSyncAttempt = lastSyncAttempt
    )

fun UserProfileDto.toDomain(id: String): UserProfile? {
    if (
        gender == null || age == null || height == null ||
        weight == null || activityLevel == null || goal == null
    ) return null

    return UserProfile(
        id = id,
        name = name.orEmpty(),
        gender = Gender.valueOf(gender),
        age = age,
        height = height,
        weight = weight,
        targetWeight = targetWeight ?: 62.8f,
        activityLevel = ActivityLevel.valueOf(activityLevel),
        goal = Goal.valueOf(goal),
        updatedAt = updatedAt ?: System.currentTimeMillis()
    )
}

fun UserProfile.toDto(): UserProfileDto =
    UserProfileDto(
        name = name,
        gender = gender.name,
        age = age,
        height = height,
        weight = weight,
        targetWeight = targetWeight,
        activityLevel = activityLevel.name,
        goal = goal.name,
        updatedAt = updatedAt
    )

fun UserProfileEntity.toFirestoreDto(): UserProfileDto =
    UserProfileDto(
        name = name,
        gender = gender,
        age = age,
        height = height,
        weight = weight,
        targetWeight = targetWeight,
        activityLevel = activityLevel,
        goal = goal,
        updatedAt = updatedAt
    )
