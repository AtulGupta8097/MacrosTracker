package app.macrivo.nutrition.data.mapper

import app.macrivo.nutrition.data.local.entity.MacroTargetEntity
import app.macrivo.nutrition.data.remote.dto.firebase.MacroTargetDto
import app.macrivo.nutrition.domain.model.SyncStatus
import app.macrivo.nutrition.domain.model.macros.MacroTarget

fun MacroTarget.toEntity() =
    MacroTargetEntity(
        id = id,
        targets = targets,
        bmr = bmr,
        tdee = tdee,
        bmi = bmi,
        createdAt = createdAt,
        updatedAt = updatedAt,
        syncStatus = syncStatus,
        retryCount = retryCount,
        lastSyncAttempt = lastSyncAttempt
)

fun MacroTargetEntity.toDomain() =
    MacroTarget(
    id = id,
    targets = targets,
    bmr = bmr,
    tdee = tdee,
        bmi = bmi,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus,
    retryCount = retryCount,
    lastSyncAttempt = lastSyncAttempt
)

fun MacroTargetDto.toEntity(
    syncStatus: SyncStatus = SyncStatus.SYNCED,
    lastSyncAttempt: Long? = System.currentTimeMillis()
) =
    MacroTargetEntity(
        id = id,
        targets = targets,
        bmr = bmr,
        tdee = tdee,
        bmi = bmi,
        createdAt = createdAt,
        updatedAt = updatedAt,
        syncStatus = syncStatus,
        retryCount = 0,
        lastSyncAttempt = lastSyncAttempt
    )

fun MacroTargetEntity.toFirestoreDto() =
    MacroTargetDto(
        id = id,
        targets = targets,
        bmr = bmr,
        tdee = tdee,
        bmi = bmi,
        createdAt = createdAt,
        updatedAt = updatedAt
    )