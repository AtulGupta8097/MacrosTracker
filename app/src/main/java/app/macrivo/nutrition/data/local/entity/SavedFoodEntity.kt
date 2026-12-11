package app.macrivo.nutrition.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import app.macrivo.nutrition.domain.model.SyncStatus

@Entity(tableName = "saved_foods")
data class SavedFoodEntity(
    @PrimaryKey val id: String,
    val name: String,
    val brand: String?,
    val foodType: String,
    val imageUrl: String?,
    val barcode: String?,
    val isVerified: Boolean,
    val servings: List<ServingEntity>,
    val savedAt: Long,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val retryCount: Int = 0,
    val lastSyncAttempt: Long? = null,
)
