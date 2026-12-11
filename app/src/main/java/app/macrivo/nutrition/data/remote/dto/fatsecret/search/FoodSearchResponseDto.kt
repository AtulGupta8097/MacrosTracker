package app.macrivo.nutrition.data.remote.dto.fatsecret.search

import com.google.gson.annotations.SerializedName

data class FoodSearchResponseDto(
    @SerializedName("foods_search")
    val foodsSearch: FoodsContainerDto?,
)
