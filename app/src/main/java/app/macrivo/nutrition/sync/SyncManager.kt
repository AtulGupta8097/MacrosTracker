package app.macrivo.nutrition.sync

interface SyncManager {

    suspend fun sync(syncType: SyncType)
}
