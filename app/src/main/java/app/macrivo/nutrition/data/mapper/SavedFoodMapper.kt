package app.macrivo.nutrition.data.mapper

import app.macrivo.nutrition.data.local.converter.ServingConverter
import app.macrivo.nutrition.data.local.entity.SavedFoodEntity
import app.macrivo.nutrition.data.remote.dto.firebase.SavedFoodDto
import app.macrivo.nutrition.domain.model.FoodDetail
import app.macrivo.nutrition.domain.model.SyncStatus

private val servingConverter = ServingConverter()

fun FoodDetail.toSavedEntity(
    savedAt: Long = System.currentTimeMillis(),
): SavedFoodEntity = SavedFoodEntity(
    id = id,
    name = name,
    brand = brand,
    foodType = foodType,
    imageUrl = imageUrl,
    barcode = barcode,
    isVerified = isVerified,
    servings = servings.map { it.toEntity() },
    savedAt = savedAt,
)

fun SavedFoodEntity.toDomain(): FoodDetail = FoodDetail(
    id = id,
    name = name,
    brand = brand,
    foodType = foodType,
    imageUrl = imageUrl,
    barcode = barcode,
    isVerified = isVerified,
    servings = servings.map { it.toDomain() },
    cachedAt = savedAt,
)

fun SavedFoodEntity.toFirestoreDto(): SavedFoodDto = SavedFoodDto(
    id = id,
    name = name,
    brand = brand,
    foodType = foodType,
    imageUrl = imageUrl,
    barcode = barcode,
    verified = isVerified,
    servingsJson = servingConverter.fromServingList(servings),
    savedAt = savedAt,
)

fun SavedFoodDto.toEntity(
    syncStatus: SyncStatus = SyncStatus.SYNCED,
    lastSyncAttempt: Long? = System.currentTimeMillis(),
): SavedFoodEntity = SavedFoodEntity(
    id = id,
    name = name,
    brand = brand,
    foodType = foodType,
    imageUrl = imageUrl,
    barcode = barcode,
    isVerified = verified,
    servings = servingConverter.toServingList(servingsJson),
    savedAt = savedAt,
    syncStatus = syncStatus,
    retryCount = 0,
    lastSyncAttempt = lastSyncAttempt,
)
