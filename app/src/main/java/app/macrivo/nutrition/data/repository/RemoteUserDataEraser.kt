package app.macrivo.nutrition.data.repository

import app.macrivo.nutrition.core.utils.DateUtils.toLocalDateKey
import app.macrivo.nutrition.data.local.dao.FoodLogDao
import app.macrivo.nutrition.domain.session.SessionManager
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteUserDataEraser @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val sessionManager: SessionManager,
    private val foodLogDao: FoodLogDao,
) {

    suspend fun deleteAll() {
        val userDoc = firestore.collection("users").document(sessionManager.requireUserId())

        deleteFoodLogs(userDoc)

        FLAT_COLLECTIONS.forEach { name -> deleteCollection(userDoc.collection(name)) }

        userDoc.delete().await()
    }

    // food_logs/{date}/logs/{id}: delete the nested logs first, then the date document
    private suspend fun deleteFoodLogs(userDoc: DocumentReference) {
        val foodLogs = userDoc.collection("food_logs")

        // Date documents that exist, plus every date we know locally. The local dates cover
        // "phantom" date documents (a date doc that was never written but has logs under it),
        // which a collection query does not return.
        val remoteDates = foodLogs.get().await().documents.map { it.id }
        val localDates = foodLogDao.observeLoggedDates().first().map { it.toLocalDateKey() }

        (remoteDates + localDates).distinct().forEach { dateKey ->
            val dateDoc = foodLogs.document(dateKey)
            deleteCollection(dateDoc.collection("logs"))
            dateDoc.delete().await()
        }
    }

    // Firestore cannot delete a collection in one call: read a page, delete it in a batch, repeat.
    private suspend fun deleteCollection(collection: CollectionReference) {
        while (true) {
            val page = collection.limit(PAGE_SIZE).get().await()
            if (page.isEmpty) return

            val batch = firestore.batch()
            page.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
        }
    }

    private companion object {
        const val PAGE_SIZE = 400L // a batch allows 500 writes

        val FLAT_COLLECTIONS = listOf(
            "daily_summaries",
            "weight_logs",
            "saved_foods",
            "my_meals",
            "custom_foods",
            "macro_targets",
        )
    }
}
