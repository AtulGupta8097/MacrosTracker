package app.macrivo.nutrition.sync

interface SyncScheduler {

    fun schedule(syncType: SyncType)

}