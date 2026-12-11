package app.macrivo.nutrition.data.remote.api

import app.macrivo.nutrition.data.remote.dto.fatsecret.barcode.BarcodeResponseDto
import app.macrivo.nutrition.data.remote.dto.fatsecret.detail.FoodDetailResponseDto
import app.macrivo.nutrition.data.remote.dto.fatsecret.search.FoodSearchResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface FatSecretApiService {

    @GET("rest/foods/search/v6")
    suspend fun searchFoodsV6(
        @Query("search_expression") searchExpression: String,
        @Query("page_number") pageNumber: Int = 0,
        @Query("max_results") maxResults: Int = 50,
        @Query("flag_default_serving") flagDefaultServing: Boolean = true,
        @Query("format") format: String = "json"
    ): Response<FoodSearchResponseDto>

    @GET("rest/server.api")
    suspend fun getFoodById(
        @Query("food_id") foodId: String,
        @Query("method") method: String = "food.get.v2",
        @Query("format") format: String = "json"
    ): Response<FoodDetailResponseDto>

    @GET("rest/server.api")
    suspend fun findFoodIdForBarcode(
        @Query("barcode") barcode: String,
        @Query("method") method: String = "food.find_id_for_barcode",
        @Query("format") format: String = "json"
    ): Response<BarcodeResponseDto>
}