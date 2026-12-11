package app.macrivo.nutrition.data.remote.dto.fatsecret.search

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName
import java.lang.reflect.Type
import kotlin.collections.emptyList

data class FoodsContainerDto(
    @SerializedName("results")
    val results: FoodResultsDto?,
    @SerializedName("max_results")
    val maxResults: String?,
    @SerializedName("page_number")
    val pageNumber: String?,
    @SerializedName("total_results")
    val totalResults: String?
)

@JsonAdapter(FoodResultsDto.Deserializer::class)
data class FoodResultsDto(
    val food: List<FoodItemDto>,
) {
    class Deserializer : JsonDeserializer<FoodResultsDto> {
        override fun deserialize(
            json: JsonElement,
            typeOfT: Type,
            context: JsonDeserializationContext,
        ): FoodResultsDto {
            val element = if (json.isJsonObject) json.asJsonObject.get("food") else null
            val foods = when {
                element == null || element.isJsonNull -> emptyList()
                element.isJsonArray -> element.asJsonArray.map {
                    context.deserialize(it, FoodItemDto::class.java)
                }
                element.isJsonObject -> listOf(
                    context.deserialize<FoodItemDto>(element, FoodItemDto::class.java)
                )
                else -> emptyList()
            }
            return FoodResultsDto(foods)
        }
    }
}