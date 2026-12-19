
package app.macrivo.nutrition.data.repository

import android.util.Log
import app.macrivo.nutrition.core.di.IoDispatcher
import app.macrivo.nutrition.core.utils.Resource
import app.macrivo.nutrition.data.local.CachePolicy.MAX_CACHED_QUERIES
import app.macrivo.nutrition.data.local.CachePolicy.canServe
import app.macrivo.nutrition.data.local.CachePolicy.isCacheFresh
import app.macrivo.nutrition.data.local.dao.FoodDetailDao
import app.macrivo.nutrition.data.local.dao.FoodSearchDao
import app.macrivo.nutrition.data.local.entity.SearchQueryEntity
import app.macrivo.nutrition.data.local.entity.SearchResultCrossRef
import app.macrivo.nutrition.data.mapper.toDomain
import app.macrivo.nutrition.data.mapper.toEntity
import app.macrivo.nutrition.data.remote.api.FatSecretApiService
import app.macrivo.nutrition.domain.model.FoodDetail
import app.macrivo.nutrition.domain.model.FoodItem
import app.macrivo.nutrition.domain.repository.FoodRepository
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
        if (trimmedQuery.isEmpty()) {
            emit(Resource.Success(emptyList()))
            return@flow
        }

        // Increment SEARCH_CACHE_VERSION when search response parsing or cache validation changes.
        val cacheKey = "$SEARCH_CACHE_VERSION:${trimmedQuery.lowercase(Locale.ROOT)}"
        val requestedLimit = limit.coerceAtLeast(1)

        searchLocks.getOrPut(cacheKey) { Mutex() }.withLock {
            val snapshot = foodSearchDao.getSearchCacheSnapshot(cacheKey)
            val cachedFoods = snapshot.foods.map { it.toDomain() }

            // Trust cached metadata only when its counts match the rows returned by Room.
            val cachedQuery = snapshot.searchQuery
                ?.takeIf { it.isConsistentWith(snapshot.foods.size) }

            // Return immediately when the cache is fresh and contains enough results.
            // A complete empty result is also served here without making another API request.
            if (cachedQuery != null && cachedQuery.canServe(requestedLimit)) {
                emit(Resource.Success(cachedFoods))
                return@withLock
            }

            // Emit existing cached results while fetching the remaining pages.
            // Avoid emitting an empty list when there is no cached data.
            if (cachedFoods.isNotEmpty()) {
                emit(Resource.Success(cachedFoods))
            }
            emit(Resource.Loading())

            // Append to a fresh, incomplete cache; otherwise, restart from page 0.
            var appending = cachedQuery != null &&
                    cachedQuery.isCacheFresh() &&
                    !cachedQuery.isComplete

            val known = if (appending) cachedFoods.toMutableList() else mutableListOf()
            val knownIds = known.mapTo(HashSet()) { it.id }
            var complete: Boolean

            do {
                val pageIndex = known.size / PAGE_SIZE

                val page = try {
                    fetchPage(trimmedQuery, pageIndex)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (exception: Exception) {
                    emit(Resource.Error(exception.message ?: "Unable to search foods"))
                    return@withLock
                }

                // Treat an empty response as a valid no-results search only when the API confirms a zero total.
                if (known.isEmpty() && page.foods.isEmpty() && page.total != 0) {
                    Log.w(TAG, "Food search for \"$trimmedQuery\" had no foods and no zero total")
                    emit(Resource.Error(UNEXPECTED_RESPONSE))
                    return@withLock
                }

                // Remove duplicate food IDs before updating the cache.
                val newFoods = page.foods.filter { knownIds.add(it.id) }
                val newCount = known.size + newFoods.size

                // Determine whether all available results have been fetched.
                complete = newFoods.isEmpty() ||
                        (page.total != null && newCount >= page.total) ||
                        (page.total == null && page.foods.size < PAGE_SIZE)

                // Keep cached metadata consistent with the number of stored results.
                val totalResults = if (complete) newCount
                else maxOf(page.total ?: 0, newCount + 1)

                val queryEntity = SearchQueryEntity(
                    query = cacheKey,
                    totalResults = totalResults,
                    cachedCount = newCount,
                    isComplete = complete,
                    lastFetchedAt = System.currentTimeMillis(),
                )

                val entities = newFoods.map { it.toEntity() }
                val mappings = newFoods.mapIndexed { index, food ->
                    SearchResultCrossRef(
                        query = cacheKey,
                        foodId = food.id,
                        position = known.size + index,
                    )
                }

                try {
                    // Replace results on the initial fetch; append subsequent pages.
                    if (appending) {
                        foodSearchDao.appendSearchResults(queryEntity, entities, mappings)
                    } else {
                        foodSearchDao.replaceSearchResults(queryEntity, entities, mappings)
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (exception: Exception) {
                    emit(Resource.Error(exception.message ?: "Unable to save search results"))
                    return@withLock
                }

                known += newFoods
                appending = true
            } while (!complete && known.size < requestedLimit)

            // Cache cleanup is best-effort and should not fail an otherwise successful search.
            try {
                foodSearchDao.deleteOldQueries(MAX_CACHED_QUERIES)
                foodSearchDao.deleteOrphanedFoods()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                Log.w(TAG, "Unable to clean up old search cache entries", exception)
            }

            emit(Resource.Success(known.toList()))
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

            // removed Log.d of the full barcode response (debug noise in release)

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

    private class RemotePage(val foods: List<FoodItem>, val total: Int?)

    private class SearchFailure(message: String) : Exception(message)

    private suspend fun fetchPage(query: String, pageIndex: Int): RemotePage {
        val response = api.searchFoodsV6(
            searchExpression = query,
            pageNumber = pageIndex,
            maxResults = PAGE_SIZE,
        )
        if (!response.isSuccessful) throw SearchFailure("API error: ${response.code()}")

        val container = response.body()?.foodsSearch ?: throw SearchFailure(UNEXPECTED_RESPONSE)

        return RemotePage(
            foods = container.results?.food.orEmpty().map { it.toDomain() },
            total = container.totalResults?.toIntOrNull()?.takeIf { it >= 0 },
        )
    }

    private fun SearchQueryEntity.isConsistentWith(rowCount: Int): Boolean =
        totalResults >= 0 &&
                cachedCount >= 0 &&
                cachedCount == rowCount &&
                cachedCount <= totalResults &&
                isComplete == (cachedCount >= totalResults)

    private companion object {
        const val TAG = "FoodRepositoryImpl"
        const val PAGE_SIZE = 20
        const val UNEXPECTED_RESPONSE =
            "The food service returned an unexpected response. Please try again."
        const val SEARCH_CACHE_VERSION = "food-search-v1"
        const val NO_BARCODE_MATCH = "no_barcode_match"
    }
}
