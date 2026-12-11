package app.macrivo.nutrition.data.mapper

import app.macrivo.nutrition.data.local.entity.DailySummaryEntity
import app.macrivo.nutrition.data.remote.dto.firebase.DailySummaryDto
import app.macrivo.nutrition.domain.model.DailySummary
import app.macrivo.nutrition.domain.model.SyncStatus

fun DailySummaryEntity.toDomain() = DailySummary(
    date = date,
    target = target,
    consumed = consumed,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun DailySummary.toEntity(
    syncStatus: SyncStatus = SyncStatus.PENDING,
    retryCount: Int = 0,
    lastSyncAttempt: Long? = null
) = DailySummaryEntity(
    date = date,
    target = target,
    consumed = consumed,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus,
    retryCount = retryCount,
    lastSyncAttempt = lastSyncAttempt
)


fun DailySummaryDto.toEntity(
    syncStatus: SyncStatus = SyncStatus.SYNCED,
    lastSyncAttempt: Long? = System.currentTimeMillis()
) = DailySummaryEntity(
    date = date,
    target = target,
    consumed = consumed,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = syncStatus,
    retryCount = 0,
    lastSyncAttempt = lastSyncAttempt
)

fun DailySummaryEntity.toFirestoreDto() =
    DailySummaryDto(
        date = date,
        target = target,
        consumed = consumed,
        createdAt = createdAt,
        updatedAt = updatedAt
    )