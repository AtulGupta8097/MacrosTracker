package app.macrivo.nutrition.presentation.mymeal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.macrivo.nutrition.core.utils.Resource
import app.macrivo.nutrition.domain.calculator.ToastState
import app.macrivo.nutrition.domain.model.CustomToastProperty
import app.macrivo.nutrition.domain.model.FoodItem
import app.macrivo.nutrition.domain.model.MealIngredient
import app.macrivo.nutrition.domain.model.NutritionInfo
import app.macrivo.nutrition.domain.model.foodlog.LogFoodRequest
import app.macrivo.nutrition.domain.model.mymeals.MyMeal
import app.macrivo.nutrition.domain.use_case.food.SearchFoodsUseCase
import app.macrivo.nutrition.domain.use_case.foodlog.LogFoodUseCase
import app.macrivo.nutrition.domain.use_case.mymeal.DeleteMyMealUseCase
import app.macrivo.nutrition.domain.use_case.mymeal.ObServeMyMealUseCase
import app.macrivo.nutrition.domain.use_case.mymeal.SaveMyMealUseCase
import app.macrivo.nutrition.presentation.commoncomponent.ErrorToast
import app.macrivo.nutrition.presentation.commoncomponent.SuccessToast
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

private const val FOOD_PAGE_SIZE = 20
private const val SEARCH_DEBOUNCE_MS = 300L

@HiltViewModel
class MyMealViewModel @Inject constructor(
    private val observeMyMeals: ObServeMyMealUseCase,
    private val saveMyMeal: SaveMyMealUseCase,
    private val deleteMyMeal: DeleteMyMealUseCase,
    private val searchFoodUseCase: SearchFoodsUseCase,
    private val logFoodUseCase: LogFoodUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(MyMealUIState())
    val state = _state.asStateFlow()

    private var originalMealName: String = ""
    private var originalIngredients: Map<String, MealIngredient> = emptyMap()

    // CHANGED: the Add Food search is one state-driven pipeline (like Food Browse) instead of a new
    // coroutine per call, so an older search can never overwrite a newer one.
    //  - sheetQuery:  null = sheet closed (no search), otherwise the trimmed query ("" = discovery feed)
    //  - pageLimit:   how many results the list wants so far; grows by a page per loadMoreFoods()
    //  - retryTick:   re-runs the current search for "Retry"
    private val sheetQuery = MutableStateFlow<String?>(null)
    private val pageLimit = MutableStateFlow(FOOD_PAGE_SIZE)
    private val retryTick = MutableStateFlow(0)

    init {
        loadMyMeals()
        observeSheetSearch()
    }

    fun onQueryChange(query: String) {
        _state.update {
            it.copy(sheetSearchQuery = query)
        }
        // reset BEFORE publishing the new query, so it never starts with the old page limit
        pageLimit.value = FOOD_PAGE_SIZE
        sheetQuery.value = query.trim()
    }

    fun onMealNameChange(mealName: String) {
        _state.update {
            it.copy(mealName = mealName)
        }
        recomputeUnsavedChanges()
    }

    private fun loadMyMeals() {
        observeMyMeals()
            .onEach { meals ->
                _state.update {
                    it.copy(meals = meals)
                }
            }
            .launchIn(viewModelScope)

    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeSheetSearch() {
        sheetQuery
            .flatMapLatest { query ->
                if (query == null) {
                    emptyFlow()
                } else {
                    flow {
                        // debounce typing only; loading the next page must not wait
                        if (query.isNotBlank()) delay(SEARCH_DEBOUNCE_MS)
                        emitAll(
                            combine(pageLimit, retryTick) { limit, _ -> limit }
                                .flatMapLatest { limit ->
                                    searchFoodUseCase(query, limit).map { result -> limit to result }
                                }
                        )
                    }
                }
            }
            .onEach { (limit, result) -> handleSheetResult(result, limit) }
            .launchIn(viewModelScope)
    }

    private fun handleSheetResult(result: Resource<List<FoodItem>>, limit: Int) {
        // page 2+ of a list that is already on screen
        val loadingMore = limit > FOOD_PAGE_SIZE && _state.value.sheetFoods.isNotEmpty()

        when (result) {
            is Resource.Loading -> _state.update {
                if (loadingMore) it.copy(isFoodListLoadingMore = true, sheetLoadMoreError = null)
                else it.copy(isFoodListLoading = true, sheetErrorMessage = null)
            }

            is Resource.Success -> {
                val foods = result.data ?: emptyList()
                _state.update {
                    it.copy(
                        sheetFoods = foods,
                        isFoodListLoading = false,
                        isFoodListLoadingMore = false,
                        sheetErrorMessage = null,
                        sheetLoadMoreError = null,
                        // fewer rows than asked for = the last page was reached
                        canLoadMoreFoods = foods.size >= limit,
                    )
                }
            }

            is Resource.Error -> _state.update {
                if (loadingMore) {
                    it.copy(
                        isFoodListLoadingMore = false,
                        sheetLoadMoreError = "Couldn't load more foods.",
                    )
                } else {
                    it.copy(
                        isFoodListLoading = false,
                        sheetErrorMessage = result.message,
                    )
                }
            }
        }
    }

    // CHANGED: called by the sheet when the user scrolls near the end (or taps Retry on the footer).
    fun loadMoreFoods() {
        val current = _state.value
        if (current.isFoodListLoading || current.isFoodListLoadingMore) return

        if (current.sheetLoadMoreError != null) {
            // retry the page that failed: same limit, the repository fetches the missing page
            _state.update { it.copy(sheetLoadMoreError = null) }
            retryTick.update { it + 1 }
            return
        }

        if (!current.canLoadMoreFoods) return
        pageLimit.update { it + FOOD_PAGE_SIZE }
    }

    fun onFoodLogClicked(meal: MyMeal) {
        viewModelScope.launch {
            val request = LogFoodRequest(
                foodName = meal.name,
                servingDescription = "1 serving",
                quantity = 1f,
                nutrition = meal.totalNutritionInfo,
                ingredients = meal.ingredients
            )

            when (val result = logFoodUseCase(request)) {
                is Resource.Success -> showToast("Meal logged successfully", SuccessToast())
                is Resource.Error -> showToast(result.message ?: "Unable to log meal", ErrorToast())
                else -> Unit
            }
        }
    }

    private fun recomputeUnsavedChanges() {
        val currentState = _state.value
        val isEdit = currentState.editingMeal != null
        val changed = isEdit && (
                currentState.mealName.trim() != originalMealName.trim() ||
                        currentState.ingredient.keys != originalIngredients.keys
                )
        if (currentState.hasUnsavedChanges != changed) {
            _state.update { it.copy(hasUnsavedChanges = changed) }
        }
    }

    fun onMealCardClick(meal: MyMeal) {
        val ingredientMap = meal.ingredients.associateBy { it.foodId }
        originalMealName  = meal.name
        originalIngredients = ingredientMap

        _state.update {
            it.copy(
                destination = MyMealDestination.Edit(meal.id),
                editingMeal = meal,
                mealName = meal.name,
                ingredient = ingredientMap,
                hasUnsavedChanges = false,
            )
        }
    }


    fun onAddFoodToMeal(food: FoodItem) {
        viewModelScope.launch {
            val ingredient = MealIngredient(
                foodId = food.id,
                foodName = food.name,
                brand = food.brand,
                quantity = 1f,
                nutrition = NutritionInfo(
                    calories = food.macroSummary.calories,
                    protein = food.macroSummary.protein,
                    fat = food.macroSummary.fat,
                    carbs = food.macroSummary.carbs
                )
            )
            _state.update {
                it.copy(
                    showCreateSheet = false,
                    ingredient = it.ingredient.plus(food.id to ingredient)
                )
            }
            recomputeUnsavedChanges()
        }
    }

    fun onRemoveFoodToMeal(foodId: String) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    ingredient = it.ingredient.minus(foodId)
                )
            }
            recomputeUnsavedChanges()

        }
    }

    fun onDeleteMeal() {
        viewModelScope.launch {
            val mealId = _state.value.editingMeal?.id ?: return@launch
            deleteMyMeal(mealId)
            showToast("Meal deleted", SuccessToast())
            _state.update {
                it.copy(
                    destination = MyMealDestination.MyMealList,
                    editingMeal = null,
                    mealName    = "",
                    ingredient  = emptyMap(),
                )
            }
        }
    }

    fun onBack() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    destination = MyMealDestination.MyMealList,
                    editingMeal = null,
                    mealName    = "",
                    ingredient  = emptyMap(),
                    hasUnsavedChanges = false,
                )
            }
        }
    }

    fun onCreateMealClicked() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    destination = MyMealDestination.Create,
                    editingMeal = null,
                    mealName = "",
                    ingredient = emptyMap(),
                )
            }
        }
    }

    fun onShowAddSheet() {
        _state.update {
            it.copy(
                showCreateSheet = true,
                sheetSearchQuery = it.sheetSearchQuery,
                // CHANGED: a freshly opened sheet starts on the first page
                canLoadMoreFoods = false,
                isFoodListLoadingMore = false,
                sheetLoadMoreError = null,
            )
        }

        pageLimit.value = FOOD_PAGE_SIZE
        sheetQuery.value = _state.value.sheetSearchQuery.trim()
    }

    fun onHideAddSheet() {
        _state.update {
            it.copy(
                showCreateSheet = false,
                sheetSearchQuery = ""
            )
        }
        // CHANGED: closing the sheet stops the search
        sheetQuery.value = null
        pageLimit.value = FOOD_PAGE_SIZE
    }

    fun onSaveMeal() {
        viewModelScope.launch {
            val current = _state.value

            if (current.mealName.isBlank()) {
                showToast(
                    message = "Please enter meal name",
                    type = ErrorToast()
                )
                return@launch
            }

            else if(current.ingredient.isEmpty()) {
                showToast(
                    message = "Please add at least one food",
                    type = ErrorToast()
                )
                return@launch
            }

            val totalNutrition =
                current.ingredient.values.fold(NutritionInfo()) { acc, ingredient ->
                    acc.copy(
                        calories = acc.calories + ingredient.nutrition.calories,
                        protein = acc.protein + ingredient.nutrition.protein,
                        carbs = acc.carbs + ingredient.nutrition.carbs,
                        fat = acc.fat + ingredient.nutrition.fat,
                        fiber = acc.fiber + ingredient.nutrition.fiber,
                        sugar = acc.sugar + ingredient.nutrition.sugar,
                        sodium = acc.sodium + ingredient.nutrition.sodium,
                    )
                }


            val mealId = current.editingMeal?.id ?: UUID.randomUUID().toString()

            val myMeal = MyMeal(
                id = mealId,
                name = current.mealName,
                ingredients = current.ingredient.values.toList(),
                totalNutritionInfo = totalNutrition,
                createAt = current.editingMeal?.createAt ?: System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            saveMyMeal(myMeal)
            val successMsg = if(current.editingMeal != null) "Meal updated successfully" else "Meal saved successfully"

            showToast(
                message = successMsg,
                type = SuccessToast()
            )

            _state.update {
                it.copy(
                    mealName = "",
                    ingredient = emptyMap(),
                    destination = MyMealDestination.MyMealList,
                    editingMeal = null,
                    hasUnsavedChanges = false,
                )
            }
        }
    }


    private fun showToast(
        message: String,
        type: CustomToastProperty = SuccessToast(),
        duration: Long = 3000L
    ) {
        _state.update {
            it.copy(
                toast = ToastState(
                    visible = true,
                    message = message,
                    type = type,
                    duration = duration
                )
            )
        }
    }

    fun hideToast() {
        _state.update {
            it.copy(
                toast = it.toast.copy(
                    visible = false
                )
            )
        }
    }
}