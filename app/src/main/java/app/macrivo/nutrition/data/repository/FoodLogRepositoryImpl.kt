package app.macrivo.nutrition.data.repository

import android.util.Log
import app.macrivo.nutrition.core.utils.DateUtils.toLocalDateKey
import app.macrivo.nutrition.data.local.dao.FoodLogDao
import app.macrivo.nutrition.data.mapper.toDomain
import app.macrivo.nutrition.data.mapper.toEntity
import app.macrivo.nutrition.data.mapper.toFirestoreDto
import app.macrivo.nutrition.data.remote.dto.firebase.FoodLogDto
import app.macrivo.nutrition.domain.model.foodlog.FoodLog
import app.macrivo.nutrition.domain.model.SyncStatus
import app.macrivo.nutrition.domain.repository.FoodLogRepository
import app.macrivo.nutrition.domain.session.SessionManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions // CHANGED: needed to merge-set the date doc below
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FoodLogRepositoryImpl @Inject constructor(
    private val foodLogDao: FoodLogDao,
    private val firestore: FirebaseFirestore,
    private val sessionManager: SessionManager,
) : FoodLogRepository {

    override suspend fun logFood(foodLog: FoodLog) {
        foodLogDao.insertFoodLog(foodLog.toEntity())
    }


    override suspend fun getFoodLog(id: String): FoodLog? =
        foodLogDao
            .getFoodLogById(id)
            ?.takeIf { it.syncStatus != SyncStatus.PENDING_DELETE }
            ?.toDomain()

    override suspend fun updateFoodLog(foodLog: FoodLog) {
        foodLogDao.updateFoodLog(foodLog.toEntity())
    }

    override suspend fun deleteFoodLog(id: String) {
        foodLogDao.markPendingDelete(
            logId = id,
            updatedAt = System.currentTimeMillis(),
        )
    }

    override fun observeFoodLogsForDate(date: Long): Flow<List<FoodLog>> =
        foodLogDao
            .getFoodLogsForDate(date)
            .map { entities ->
                entities.map { entity ->
                    entity.toDomain()
                }
            }

    override fun observeLoggedDates(): Flow<List<Long>> =
        foodLogDao.observeLoggedDates()

    override fun observeMealCountsBetweenDates(
        startDate: Long,
        endDate: Long,
    ): Flow<Map<Long, Int>> =
        foodLogDao
            .observeMealCountsBetweenDates(startDate, endDate)
            .map { rows -> rows.associate { it.date to it.count } }

    override suspend fun syncPending() {

        syncPendingDeletes()

        val pending = foodLogDao.getPending()

        for (entity in pending) {

            val now = System.currentTimeMillis()

            try {

                val dateDocRef = collection()
                    .document(entity.date.toLocalDateKey())

                dateDocRef
                    .set(mapOf("date" to entity.date), SetOptions.merge())
                    .await()

                dateDocRef
                    .collection("logs")
                    .document(entity.id)
                    .set(entity.toFirestoreDto())
                    .await()

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Failed to upload FoodLog: ${entity.id}",
                    e
                )

                foodLogDao.updateRetryInfo(
                    logId = entity.id,
                    retryCount = entity.retryCount + 1,
                    lastSyncAttempt = now
                )

                foodLogDao.updateSyncStatus(
                    logId = entity.id,
                    status = SyncStatus.FAILED,
                    lastSyncAttempt = now
                )

                continue
            }

            try {

                foodLogDao.updateSyncStatus(
                    logId = entity.id,
                    status = SyncStatus.SYNCED,
                    lastSyncAttempt = now
                )

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Uploaded FoodLog ${entity.id} to Firestore but failed to update local sync status.",
                    e
                )
            }
        }
    }

    private suspend fun syncPendingDeletes() {

        for (entity in foodLogDao.getPendingDeletes()) {

            val now = System.currentTimeMillis()

            try {

                collection()
                    .document(entity.date.toLocalDateKey())
                    .collection("logs")
                    .document(entity.id)
                    .delete()
                    .await()

            } catch (e: Exception) {

                Log.e(TAG, "Failed to delete FoodLog from Firestore: ${entity.id}", e)

                foodLogDao.updateRetryInfo(
                    logId = entity.id,
                    retryCount = entity.retryCount + 1,
                    lastSyncAttempt = now
                )

                continue
            }

            foodLogDao.deleteFoodLog(entity.id)
        }
    }

    override suspend fun fetchAndCacheAll() {

        val userId = sessionManager.requireUserId()

        Log.d(TAG, "Fetching food logs for user: $userId")

        val dateDocs = collection()
            .get()
            .await()

        Log.d(
            TAG,
            "Date documents found: ${dateDocs.documents.size}"
        )

        for (dateDoc in dateDocs.documents) {

            Log.d(
                TAG,
                "Date document: ${dateDoc.id}"
            )

            val logsSnapshot = dateDoc.reference
                .collection("logs")
                .get()
                .await()

            Log.d(
                TAG,
                "Logs found for ${dateDoc.id}: ${logsSnapshot.documents.size}"
            )

            for (logDoc in logsSnapshot.documents) {
                Log.d(
                    TAG,
                    "Raw Firestore log ${logDoc.id}: ${logDoc.data}"
                )
            }
        }

        val entities = dateDocs.documents.flatMap { dateDoc ->

            dateDoc.reference
                .collection("logs")
                .get()
                .await()
                .documents
                .mapNotNull { document ->

                    try {
                        document
                            .toObject(FoodLogDto::class.java)
                            ?.toEntity()

                    } catch (e: Exception) {

                        Log.e(
                            TAG,
                            "Failed to convert document ${document.id}",
                            e
                        )

                        null
                    }
                }
        }

        Log.d(
            TAG,
            "Total entities converted: ${entities.size}"
        )

        val unsyncedIds = foodLogDao.getUnsyncedIds().toSet()

        foodLogDao.insertAllFromRemote(entities.filter { it.id !in unsyncedIds })

        Log.d(
            TAG,
            "Inserted entities into Room: ${entities.size}"
        )
    }

    private fun collection() = firestore
        .collection("users")
        .document(sessionManager.requireUserId())
        .collection("food_logs")

    companion object {
        private const val TAG = "FoodLogRepository"
    }
}