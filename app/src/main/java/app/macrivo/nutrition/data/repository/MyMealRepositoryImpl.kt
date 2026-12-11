package app.macrivo.nutrition.data.repository

import android.util.Log
import app.macrivo.nutrition.data.local.dao.MyMealsDao
import app.macrivo.nutrition.data.mapper.toDomain
import app.macrivo.nutrition.data.mapper.toEntity
import app.macrivo.nutrition.data.mapper.toFirestoreDto
import app.macrivo.nutrition.data.remote.dto.firebase.MyMealDto
import app.macrivo.nutrition.domain.model.SyncStatus
import app.macrivo.nutrition.domain.model.mymeals.MyMeal
import app.macrivo.nutrition.domain.repository.MyMealRepository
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
class MyMealRepositoryImpl @Inject constructor(
    private val myMealDao: MyMealsDao,
    private val firestore: FirebaseFirestore,
    private val sessionManager: SessionManager,
    private val scheduler: SyncScheduler,
) : MyMealRepository {

    override suspend fun saveMeal(meal: MyMeal) {
        myMealDao.insertMyMeal(meal.toEntity())
        scheduler.schedule(SyncType.MY_MEAL)
    }

    override fun observeMeals(): Flow<List<MyMeal>> =
        myMealDao.observeMyMeals().map { meals ->
            meals.toDomain()
        }

    override suspend fun syncPending() {

        val pending = myMealDao.getPending()

        for (entity in pending) {

            val now = System.currentTimeMillis()

            try {

                collection()
                    .document(entity.id)
                    .set(entity.toFirestoreDto())
                    .await()

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Failed to upload MyMeal: ${entity.id}",
                    e
                )

                myMealDao.updateRetryInfo(
                    id = entity.id,
                    retryCount = entity.retryCount + 1,
                    lastSyncAttempt = now
                )

                myMealDao.updateSyncStatus(
                    id = entity.id,
                    status = SyncStatus.FAILED,
                    lastSyncAttempt = now
                )

                continue
            }

            try {

                myMealDao.updateSyncStatus(
                    id = entity.id,
                    status = SyncStatus.SYNCED,
                    lastSyncAttempt = now
                )

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Uploaded MyMeal ${entity.id} to Firestore but failed to update local sync status.",
                    e
                )
            }
        }
    }

    override suspend fun deleteMeal(id: String) {
        myMealDao.deleteMyMealsById(id)
    }


    override suspend fun fetchAndCacheAll() {

        try {

            val snapshot = collection().get().await()

            val entities = snapshot.documents.mapNotNull {
                it.toObject(MyMealDto::class.java)?.toEntity()
            }

            myMealDao.insertAllFromRemote(entities)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch MyMeals from Firestore", e)
        }
    }

    private fun collection() = firestore
        .collection("users")
        .document(sessionManager.requireUserId())
        .collection("my_meals")

    companion object {
        private const val TAG = "MyMealRepository"
    }
}