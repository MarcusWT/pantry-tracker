package com.example.pantry.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Items displayed in the bottom navigation bar.
 */
enum class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String,
) {
    PANTRY(PantryRoute.PantryList.route, Icons.Filled.Home, "Pantry"),
    EXPIRY(PantryRoute.Expiry.route, Icons.Filled.DateRange, "Expiry"),
    RECIPES(PantryRoute.Recipes.route, Icons.Filled.Restaurant, "Recipes"),
    SHOPPING(PantryRoute.ShoppingList.route, Icons.Filled.List, "Shopping"),
}
