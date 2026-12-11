package app.macrivo.nutrition.domain.model

enum class SyncStatus {
    SYNCING,
    SYNCED,
    PENDING,
    FAILED,
    PENDING_DELETE
}
