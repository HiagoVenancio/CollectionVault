package com.hrv.collectionvault.navigation

sealed class AppRoutes(
    val route: String
) {
    data object Home : AppRoutes("home")
    data object CollectionList : AppRoutes("collection_list")
    data object CollectionDetail : AppRoutes("collection_detail/{itemId}") {
        fun createRoute(itemId: Long): String {
            return "collection_detail/$itemId"
        }
    }
    data object AddCollectionItem : AppRoutes("add_collection_item")
    data object EditCollectionItem : AppRoutes("edit_collection_item/{itemId}") {
        fun createRoute(itemId: Long): String {
            return "edit_collection_item/$itemId"
        }
    }
}