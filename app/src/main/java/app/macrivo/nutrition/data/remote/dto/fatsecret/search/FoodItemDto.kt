package app.macrivo.nutrition.data.remote.dto.fatsecret.search

import com.google.gson.annotations.SerializedName
import app.macrivo.nutrition.data.remote.dto.fatsecret.detail.ServingsContainerDto
data class FoodItemDto(
    @SerializedName("food_id")
    val foodId: String,
    @SerializedName("food_name")
    val foodName: String,
    @SerializedName("food_type")
    val foodType: String?,
    @SerializedName("brand_name")
    val brandName: String?,
    @SerializedName("servings")
    val servings: ServingsContainerDto?,
)




