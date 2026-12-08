
package com.macrivo.app.data.repository

import android.util.Log
import com.macrivo.app.core.di.IoDispatcher
import com.macrivo.app.core.utils.Resource
import com.macrivo.app.data.local.CachePolicy.MAX_CACHED_QUERIES
import com.macrivo.app.data.local.CachePolicy.canServe
import com.macrivo.app.data.local.dao.FoodDetailDao
import com.macrivo.app.data.local.dao.FoodSearchDao
import com.macrivo.app.data.local.entity.SearchQueryEntity
import com.macrivo.app.data.local.entity.SearchResultCrossRef
import com.macrivo.app.data.mapper.toDomain
import com.macrivo.app.data.mapper.toEntity
import com.macrivo.app.data.remote.api.FatSecretApiService
import com.macrivo.app.domain.model.FoodDetail
import com.macrivo.app.domain.model.FoodItem
import com.macrivo.app.domain.repository.FoodRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FoodRepositoryImpl @Inject constructor(
    private val foodSearchDao: FoodSearchDao,
    private val foodDetailDao: FoodDetailDao,
    private val api: FatSecretApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : FoodRepository {

    private val searchLocks = ConcurrentHashMap<String, Mutex>()

    override fun searchFoods(
        query: String,
        limit: Int,
    ): Flow<Resource<List<FoodItem>>> = flow {

        val trimmedQuery = query.trim()

        if (trimmedQuery.isBlank()) {
            emit(Resource.Success(emptyList()))
            return@flow
        }

        val normalizedQuery = trimmedQuery.lowercase(Locale.ROOT)

        // Bump this namespace after changing response/cache validation
        // so old empty entries created by the permissive parser are fetched again.
        val cacheKey = "$SEARCH_CACHE_VERSION:$normalizedQuery"
        val requestedLimit = limit.coerceAtLeast(1)
        val searchLock = searchLocks.getOrPut(cacheKey) { Mutex() }

        searchLock.withLock {

            val snapshot = foodSearchDao.getSearchCacheSnapshot(cacheKey)
            val cachedQuery = snapshot.searchQuery
            val cachedEntities = snapshot.foods

            // Metadata is only trusted when its count and completion flag
            // agree with the rows actually returned by Room.
            val cacheIsConsistent = cachedQuery != null &&
                    cachedQuery.totalResults >= 0 &&
                    cachedQuery.cachedCount >= 0 &&
                    cachedQuery.cachedCount == cachedEntities.size &&
                    cachedQuery.cachedCount <= cachedQuery.totalResults &&
                    cachedQuery.isComplete ==
                    (cachedQuery.cachedCount >= cachedQuery.totalResults)

            // Joined rows can still be displayed as a stale preview while
            // a refresh runs, even when their metadata is inconsistent.
            // The consistency check controls whether they can satisfy cache.
            val cachedFoods = cachedEntities.map { it.toDomain() }

            val validEmptyCache = cacheIsConsistent &&
                    cachedQuery != null &&
                    cachedFoods.isEmpty() &&
                    cachedQuery.totalResults == 0 &&
                    cachedQuery.isComplete

            val hasCachedPreview = cachedFoods.isNotEmpty() || validEmptyCache

            // Emit stale rows first; the ViewModel keeps them visible
            // when the following Loading state arrives.
            if (hasCachedPreview) {
                emit(Resource.Success(cachedFoods))
            }

            val canUseCache = cacheIsConsistent &&
                    cachedQuery?.canServe(requestedLimit) == true

            if (canUseCache) {
                return@withLock
            }

            emit(Resource.Loading())

            // V6 (servings included), falling back to v1 inside searchRemote().
            val remote = try {
                searchRemote(trimmedQuery, requestedLimit)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: SearchFailure) {
                emit(
                    Resource.Error(
                        failure.message ?: "Unable to search foods"
                    )
                )
                return@withLock
            } catch (exception: Exception) {
                emit(
                    Resource.Error(
                        exception.message ?: "Unable to search foods"
                    )
                )
                return@withLock
            }

            val remoteFoods = remote.foods
            val reportedTotal = remote.total

            // A legitimate empty search includes an explicit zero count.
            // A missing count or missing foods wrapper must not become
            // a cached empty success.
            if (remoteFoods.isEmpty() && reportedTotal != 0) {
                Log.w(
                    TAG,
                    "Food search response had no foods and no zero total for $normalizedQuery"
                )

                emit(
                    Resource.Error(
                        "The food service returned an unexpected response. Please try again."
                    )
                )
                return@withLock
            }

            val savedFoods: List<FoodItem>

            try {
                val domainFoods = remoteFoods.distinctBy { it.id }

                val foodEntities = domainFoods.map { it.toEntity() }

                val totalResults = maxOf(
                    reportedTotal ?: foodEntities.size,
                    foodEntities.size,
                )

                val searchMappings = foodEntities.mapIndexed { position, food ->
                    SearchResultCrossRef(
                        query = cacheKey,
                        foodId = food.id,
                        position = position,
                    )
                }

                val searchQueryEntity = SearchQueryEntity(
                    query = cacheKey,
                    totalResults = totalResults,
                    cachedCount = foodEntities.size,
                    isComplete = foodEntities.size >= totalResults,
                    lastFetchedAt = System.currentTimeMillis(),
                )

                foodSearchDao.replaceSearchResults(
                    searchQuery = searchQueryEntity,
                    foods = foodEntities,
                    results = searchMappings,
                )

                savedFoods = domainFoods

            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                emit(
                    Resource.Error(
                        exception.message ?: "Unable to save search results"
                    )
                )
                return@withLock
            }

            // Cache cleanup must not turn a successful search into an error.
            try {
                foodSearchDao.deleteOldQueries(MAX_CACHED_QUERIES)
                foodSearchDao.deleteOrphanedFoods()

            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                Log.w(
                    TAG,
                    "Unable to clean up old search cache entries",
                    exception
                )
            }

            emit(Resource.Success(savedFoods))
        }
    }.flowOn(ioDispatcher)

    override suspend fun getFoodDetail(
        foodId: String,
    ): Result<FoodDetail> = withContext(ioDispatcher) {

        runCatching {
            val cachedDetail = foodDetailDao.getById(foodId)

            if (cachedDetail != null && cachedDetail.servings.isNotEmpty()) {
                return@runCatching cachedDetail.toDomain()
            }

            val apiResponse = api.getFoodById(foodId)

            if (!apiResponse.isSuccessful) {
                error("Food not found: ${apiResponse.code()}")
            }

            val foodDto = apiResponse.body()?.food
                ?: error("Empty response body for food $foodId")

            val foodDetail = foodDto.toDomain()

            runCatching {
                foodDetailDao.insert(foodDetail.toEntity())
            }

            foodDetail
        }
    }

    override suspend fun getFoodDetailByBarcode(
        barcode: String,
    ): Result<FoodDetail> = withContext(ioDispatcher) {

        runCatching {
            val lookupResponse = api.findFoodIdForBarcode(barcode)

            Log.d("TAG", "getFoodDetailByBarcode: $lookupResponse")

            if (!lookupResponse.isSuccessful) {
                error("Barcode lookup failed: ${lookupResponse.code()}")
            }

            val foodId = lookupResponse.body()?.foodId?.value
                ?: error("Empty barcode lookup response")

            if (foodId == "0") {
                throw NoSuchElementException(NO_BARCODE_MATCH)
            }

            getFoodDetail(foodId).getOrThrow()
        }
    }

    // Result of one remote search, already mapped to list items.
    private class RemoteSearch(
        val foods: List<FoodItem>,
        val total: Int?,
    )

    private class SearchFailure(message: String) : Exception(message)

    /**
     * Search V6 only (the old V1 search was removed).
     * Every food comes with its servings, so the list can show a useful one.
     * Any failure is reported as a search error.
     */
    private suspend fun searchRemote(
        query: String,
        limit: Int,
    ): RemoteSearch {

        val response = api.searchFoodsV6(
            searchExpression = query,
            maxResults = limit.coerceAtMost(MAX_PAGE_SIZE),
        )

        if (!response.isSuccessful) {
            throw SearchFailure("API error: ${response.code()}")
        }

        val container = response.body()?.foodsSearch
            ?: throw SearchFailure(
                "The food service returned an unexpected response. Please try again."
            )

        return RemoteSearch(
            foods = container.results?.food.orEmpty().map { it.toDomain() },
            total = container.totalResults
                ?.toIntOrNull()
                ?.takeIf { it >= 0 },
        )
    }

    private companion object {
        const val TAG = "FoodRepositoryImpl"
        const val MAX_PAGE_SIZE = 50

        const val SEARCH_CACHE_VERSION = "food-search-v1"

        const val NO_BARCODE_MATCH = "no_barcode_match"
    }
}
