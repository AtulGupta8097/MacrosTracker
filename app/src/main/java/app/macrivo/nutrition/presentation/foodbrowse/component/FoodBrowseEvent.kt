package app.macrivo.nutrition.presentation.foodbrowse.component

sealed interface FoodBrowseEvent {
    data object FoodLogged : FoodBrowseEvent
}