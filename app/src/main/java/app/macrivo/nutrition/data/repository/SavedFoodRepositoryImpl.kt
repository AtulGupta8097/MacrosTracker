package app.macrivo.nutrition.data.repository

import android.util.Log
import app.macrivo.nutrition.data.local.dao.SavedFoodDao
import app.macrivo.nutrition.data.mapper.toDomain
import app.macrivo.nutrition.data.mapper.toEntity
import app.macrivo.nutrition.data.mapper.toFirestoreDto
import app.macrivo.nutrition.data.mapper.toSavedEntity
import app.macrivo.nutrition.data.remote.dto.firebase.SavedFoodDto
import app.macrivo.nutrition.domain.model.FoodDetail
import app.macrivo.nutrition.domain.model.SyncStatus
import app.macrivo.nutrition.domain.repository.SavedFoodRepository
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
class SavedFoodRepositoryImpl @Inject constructor(
    private val dao: SavedFoodDao,
    private val firestore: FirebaseFirestore,
    private val sessionManager: SessionManager,
    private val scheduler: SyncScheduler,
) : SavedFoodRepository {

    override fun observeAll(): Flow<List<FoodDetail>> =
        dao.observeAll().map { foods -> foods.map { it.toDomain() } }

    override fun observeIsSaved(foodId: String): Flow<Boolean> =
        dao.observeIsSaved(foodId)

    override suspend fun save(food: FoodDetail) {
        dao.insert(food.toSavedEntity())
        scheduler.schedule(SyncType.SAVED_FOOD)
    }

    override suspend fun remove(foodId: String) {
        dao.deleteById(foodId)


        try {
            collection().document(foodId).delete().await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete SavedFood $foodId from Firestore", e)
        }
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

            } catch (e: Exception) {

                Log.e(TAG, "Failed to upload SavedFood: ${entity.id}", e)

                dao.updateRetryInfo(
                    id = entity.id,
                    retryCount = entity.retryCount + 1,
                    lastSyncAttempt = now
                )

                dao.updateSyncStatus(
                    id = entity.id,
                    status = SyncStatus.FAILED,
                    lastSyncAttempt = now
                )

                continue
            }

            try {

                dao.updateSyncStatus(
                    id = entity.id,
                    status = SyncStatus.SYNCED,
                    lastSyncAttempt = now
                )

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Uploaded SavedFood ${entity.id} to Firestore but failed to update local sync status.",
                    e
                )
            }
        }
    }

    override suspend fun fetchAndCacheAll() {
        try {

            val snapshot = collection().get().await()

            val entities = snapshot.documents.mapNotNull {
                it.toObject(SavedFoodDto::class.java)?.toEntity()
            }

            dao.insertAllFromRemote(entities)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch SavedFoods from Firestore", e)
        }
    }

    private fun collection() = firestore
        .collection("users")
        .document(sessionManager.requireUserId())
        .collection("saved_foods")

    companion object {
        private const val TAG = "SavedFoodRepository"
    }
}
