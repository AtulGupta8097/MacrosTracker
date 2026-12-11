package app.macrivo.nutrition.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import app.macrivo.nutrition.data.local.entity.FoodItemEntity
import app.macrivo.nutrition.data.local.entity.SearchQueryEntity
import app.macrivo.nutrition.data.local.entity.SearchResultCrossRef
import kotlinx.coroutines.flow.Flow

/** A single-transaction view of a query's metadata and its joined food rows. */
data class SearchCacheSnapshot(
    val searchQuery: SearchQueryEntity?,
    val foods: List<FoodItemEntity>,
)

@Dao
interface FoodSearchDao {

    @Query(
        """
        SELECT f.*
        FROM food_items f
        INNER JOIN search_result_cross_ref r
            ON f.id = r.foodId
        WHERE r.`query` = :query
        ORDER BY r.position
        """
    )
    fun observeSearchResults(
        query: String,
    ): Flow<List<FoodItemEntity>>

    @Query(
        """
        SELECT f.*
        FROM food_items f
        INNER JOIN search_result_cross_ref r
            ON f.id = r.foodId
        WHERE r.`query` = :query
        ORDER BY r.position
        """
    )
    suspend fun getSearchResults(
        query: String,
    ): List<FoodItemEntity>

    @Query(
        """
        SELECT *
        FROM search_queries
        WHERE `query` = :query
        """
    )
    suspend fun getSearchQuery(
        query: String,
    ): SearchQueryEntity?

    @Transaction
    suspend fun getSearchCacheSnapshot(
        query: String,
    ): SearchCacheSnapshot = SearchCacheSnapshot(
        searchQuery = getSearchQuery(query),
        foods = getSearchResults(query),
    )

    @Upsert
    suspend fun upsertFoods(
        foods: List<FoodItemEntity>,
    )

    @Upsert
    suspend fun upsertSearchQuery(
        searchQuery: SearchQueryEntity,
    )

    @Upsert
    suspend fun upsertSearchResults(
        results: List<SearchResultCrossRef>,
    )

    @Query(
        """
        DELETE FROM search_result_cross_ref
        WHERE `query` = :query
        """
    )
    suspend fun deleteSearchResults(
        query: String,
    )

    @Query(
        """
        DELETE FROM search_queries
        WHERE `query` NOT IN (
            SELECT `query`
            FROM search_queries
            ORDER BY lastFetchedAt DESC
            LIMIT :maxQueries
        )
        """
    )
    suspend fun deleteOldQueries(
        maxQueries: Int,
    )

    @Query(
        """
        DELETE FROM food_items
        WHERE id NOT IN (
            SELECT DISTINCT foodId
            FROM search_result_cross_ref
        )
        """
    )
    suspend fun deleteOrphanedFoods()

    @Transaction
    suspend fun replaceSearchResults(
        searchQuery: SearchQueryEntity,
        foods: List<FoodItemEntity>,
        results: List<SearchResultCrossRef>,
    ) {
        deleteSearchResults(searchQuery.query)
        upsertFoods(foods)
        upsertSearchQuery(searchQuery)
        upsertSearchResults(results)
    }

    /**
     * Appends the next page of search results without removing previously cached results.
     * Assumes result positions are assigned by the caller.
     */
    @Transaction
    suspend fun appendSearchResults(
        searchQuery: SearchQueryEntity,
        foods: List<FoodItemEntity>,
        results: List<SearchResultCrossRef>,
    ) {
        upsertFoods(foods)
        upsertSearchQuery(searchQuery)
        upsertSearchResults(results)
    }
}
