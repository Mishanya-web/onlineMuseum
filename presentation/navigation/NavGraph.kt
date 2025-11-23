package com.example.onlinemusem.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.onlinemusem.presentation.screen.detail.DetailScreen
import com.example.onlinemusem.presentation.screen.favorites.FavoritesScreen
import com.example.onlinemusem.presentation.screen.feed.FeedScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Feed.route
    ) {
        composable(Screen.Feed.route) {
            FeedScreen(
                onArtworkClick = { artworkId ->
                    navController.navigate(Screen.Detail.createRoute(artworkId))
                },
                onFavoritesClick = {
                    navController.navigate(Screen.Favorites.route)  // ДОБАВИЛИ
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("artworkId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val artworkId = backStackEntry.arguments?.getInt("artworkId") ?: 0
            DetailScreen(
                artworkId = artworkId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Favorites.route) {
            FavoritesScreen(
                onArtworkClick = { artworkId ->
                    navController.navigate(Screen.Detail.createRoute(artworkId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

sealed class Screen(val route: String) {
    object Feed : Screen("feed")
    object Detail : Screen("detail/{artworkId}") {
        fun createRoute(artworkId: Int) = "detail/$artworkId"
    }
    object Favorites : Screen("favorites")
}