package app.macrivo.nutrition.presentation.mymeal

import app.macrivo.nutrition.domain.calculator.ToastState
import app.macrivo.nutrition.domain.model.FoodItem
import app.macrivo.nutrition.domain.model.MealIngredient
import app.macrivo.nutrition.domain.model.mymeals.MyMeal

data class MyMealUIState(
    val meals: List<MyMeal> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val mealName: String = "",
    val ingredient: Map<String, MealIngredient> = emptyMap(),
    val editingMeal: MyMeal? = null,
    val hasUnsavedChanges : Boolean = false,
    val showCreateSheet: Boolean = false,
    val destination: MyMealDestination = MyMealDestination.MyMealList,

    // ToastUI
    val toast: ToastState = ToastState(),

    // FoodBottomSheetUI
    val sheetSearchQuery: String= "",
    val sheetFoods: List<FoodItem> = emptyList(),
    val isFoodListLoading: Boolean= false,
    val sheetErrorMessage: String? = null,
    // CHANGED: pagination of the food list in the Add Food sheet
    val isFoodListLoadingMore: Boolean = false,
    val canLoadMoreFoods: Boolean = false,
    val sheetLoadMoreError: String? = null,
)