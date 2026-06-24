package com.example.pantry.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.pantry.feature.additem.AddItemRoute
import com.example.pantry.feature.expiry.ExpiryRoute
import com.example.pantry.feature.pantrylist.PantryListRoute
import com.example.pantry.feature.recipes.RecipesRoute
import com.example.pantry.feature.shoppinglist.ShoppingListRoute

@Composable
fun PantryNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = PantryRoute.PantryList.route,
        modifier = modifier,
    ) {
        composable(PantryRoute.PantryList.route) {
            PantryListRoute(
                onAddItem = { navController.navigate(PantryRoute.AddItem.route) },
                onItemClick = { id -> navController.navigate(PantryRoute.ItemDetail.withId(id)) },
            )
        }

        composable(PantryRoute.AddItem.route) {
            AddItemRoute(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(PantryRoute.Expiry.route) {
            ExpiryRoute()
        }

        composable(PantryRoute.Recipes.route) {
            RecipesRoute()
        }

        composable(PantryRoute.ShoppingList.route) {
            ShoppingListRoute()
        }
    }
}
