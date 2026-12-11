package app.macrivo.nutrition.data.mapper

import app.macrivo.nutrition.data.local.entity.WeightLogEntity
import app.macrivo.nutrition.data.remote.dto.firebase.WeightLogDto
import app.macrivo.nutrition.domain.model.SyncStatus
import app.macrivo.nutrition.domain.model.weight.WeightLog

fun WeightLogEntity.toDomain() = WeightLog(
    id = id,
    weight = weight,
    date = date,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus,
    retryCount = retryCount,
    lastSyncAttempt = lastSyncAttempt,
)

fun WeightLog.toEntity() = WeightLogEntity(
    id = id,
    weight = weight,
    date = date,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus,
    retryCount = retryCount,
    lastSyncAttempt = lastSyncAttempt,
)

fun WeightLogDto.toEntity(
    syncStatus: SyncStatus = SyncStatus.SYNCED,
    lastSyncAttempt: Long? = System.currentTimeMillis(),
) = WeightLogEntity(
    id = id,
    weight = weight,
    date = date,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus,
    retryCount = 0,
    lastSyncAttempt = lastSyncAttempt,
)

fun WeightLogEntity.toFirestoreDto() =
    WeightLogDto(
        id = id,
        weight = weight,
        date = date,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
