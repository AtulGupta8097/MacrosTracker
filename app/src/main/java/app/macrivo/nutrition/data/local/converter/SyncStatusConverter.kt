package app.macrivo.nutrition.data.local.converter

import androidx.room.TypeConverter
import app.macrivo.nutrition.domain.model.SyncStatus

class SyncStatusConverter {

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String {
        return status.name
    }

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus {
        return SyncStatus.valueOf(value)
    }
}