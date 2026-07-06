package com.hrv.collectionvault.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hrv.collectionvault.feature.collection.presentation.AddCollectionItemScreen
import com.hrv.collectionvault.feature.collection.presentation.CollectionDetailScreen
import com.hrv.collectionvault.feature.collection.presentation.CollectionListScreen
import com.hrv.collectionvault.feature.collection.presentation.EditCollectionItemScreen
import com.hrv.collectionvault.feature.home.presentation.HomeScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.Home.route
    ) {
        composable(route = AppRoutes.Home.route) {
            HomeScreen(
                onNavigateToCollections = {
                    navController.navigate(AppRoutes.CollectionList.route)
                }
            )
        }

        composable(
            route = AppRoutes.CollectionList.route
        ) {
            CollectionListScreen(
                onItemClick = { itemId ->
                    navController.navigate(
                        AppRoutes.CollectionDetail.createRoute(itemId)
                    )
                },
                onAddItemClick = {
                    navController.navigate(AppRoutes.AddCollectionItem.route)
                }
            )
        }

        composable(
            route = AppRoutes.CollectionDetail.route,
            arguments = listOf(
                navArgument("itemId") {
                    type = NavType.LongType
                }
            )
        ) {
            CollectionDetailScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onEditClick = { itemId ->
                    navController.navigate(
                        AppRoutes.EditCollectionItem.createRoute(itemId)
                    )
                }
            )
        }

        composable(route = AppRoutes.AddCollectionItem.route) {
            AddCollectionItemScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = AppRoutes.EditCollectionItem.route,
            arguments = listOf(
                navArgument("itemId") {
                    type = NavType.LongType
                }
            )
        ) {
            EditCollectionItemScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}