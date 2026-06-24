package com.example.pantry.app.navigation

/**
 * All navigation routes in the app, collected in a single sealed class for type safety.
 */
sealed class PantryRoute(val route: String) {
    data object PantryList : PantryRoute("pantry_list")
    data object AddItem : PantryRoute("add_item")
    data object ItemDetail : PantryRoute("item_detail/{itemId}") {
        fun withId(id: Long): String = "item_detail/$id"
    }
    data object Expiry : PantryRoute("expiry")
    data object Recipes : PantryRoute("recipes")
    data object ShoppingList : PantryRoute("shopping_list")
}
