package app.macrivo.nutrition.data.repository

import android.util.Log
import app.macrivo.nutrition.data.local.dao.WeightLogDao
import app.macrivo.nutrition.data.mapper.toDomain
import app.macrivo.nutrition.data.mapper.toEntity
import app.macrivo.nutrition.data.mapper.toFirestoreDto
import app.macrivo.nutrition.data.remote.dto.firebase.WeightLogDto
import app.macrivo.nutrition.domain.model.SyncStatus
import app.macrivo.nutrition.domain.model.weight.WeightLog
import app.macrivo.nutrition.domain.repository.WeightRepository
import app.macrivo.nutrition.domain.session.SessionManager
import app.macrivo.nutrition.sync.SyncScheduler
import app.macrivo.nutrition.sync.SyncType
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeightRepositoryImpl @Inject constructor(
    private val dao: WeightLogDao,
    private val firestore: FirebaseFirestore,
    private val sessionManager: SessionManager,
    private val scheduler: SyncScheduler,
) : WeightRepository {

    override fun observeLatestWeight(): Flow<WeightLog?> =
        dao.observeLatestWeight()
            .map { it?.toDomain() }

    override fun observeWeightHistory(): Flow<List<WeightLog>> =
        dao.observeWeightHistory()
            .map { logs ->
                logs.map { it.toDomain() }
            }

    override fun observeWeightBetweenDates(
        startDate: Long,
        endDate: Long,
    ): Flow<List<WeightLog>> =
        dao.observeWeightBetweenDates(
            startDate = startDate,
            endDate = endDate,
        ).map { logs ->
            logs.map { it.toDomain() }
        }

    override suspend fun saveWeight(
        weightLog: WeightLog,
    ) {
        dao.insertWeight(
            weightLog.toEntity()
        )

        scheduler.schedule(
            SyncType.WEIGHT_LOG,
        )
    }

    override suspend fun updateWeight(
        weightLog: WeightLog,
    ) {
        dao.updateWeight(
            weightLog.toEntity()
        )

        scheduler.schedule(
            SyncType.WEIGHT_LOG,
        )
    }

    override suspend fun syncPending() {

        val pending = dao.getPending()

        for (entity in pending) {

            val now = System.currentTimeMillis()

            try {

                collection()
                    .document(entity.id)
                    .set(entity.toFirestoreDto())
                    .await()

                dao.updateSyncStatus(
                    id = entity.id,
                    status = SyncStatus.SYNCED,
                    lastSyncAttempt = now,
                )

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Failed to upload WeightLog: ${entity.id}",
                    e,
                )

                dao.updateRetryInfo(
                    id = entity.id,
                    retryCount = entity.retryCount + 1,
                    lastSyncAttempt = now,
                )

                dao.updateSyncStatus(
                    id = entity.id,
                    status = SyncStatus.FAILED,
                    lastSyncAttempt = now,
                )
            }
        }
    }

    override suspend fun fetchAndCacheAll() {

        try {

            val snapshot = collection()
                .get()
                .await()

            val entities = snapshot.documents
                .mapNotNull { document ->
                    document
                        .toObject(WeightLogDto::class.java)
                        ?.toEntity()
                }

            dao.insertAllFromRemote(entities)

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Failed to fetch WeightLogs from Firestore",
                e,
            )
        }
    }

    private fun collection() =
        firestore
            .collection("users")
            .document(sessionManager.requireUserId())
            .collection("weight_logs")

    companion object {
        private const val TAG = "WeightRepository"
    }
}
