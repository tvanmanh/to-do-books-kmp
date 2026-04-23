package com.books.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import com.books.presentation.buy.ui.BuyDetailScreen
import com.books.presentation.buy.ui.BuyScreen
import com.books.presentation.call.ui.CallScreen
import com.books.presentation.home.ui.HomeScreen
import com.books.presentation.sell.ui.SellScreen
import com.books.presentation.sync.ui.SyncScreen

@Composable
fun BooksNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = BooksRoute.Home.route,
    ) {
        composable(BooksRoute.Home.route) {
            HomeScreen(onNavigate = navController::navigate)
        }
        composable(BooksRoute.Call.route) {
            CallScreen(onBack = navController::popBackStack)
        }
        composable(BooksRoute.Buy.route) {
            BuyScreen(
                onBack = navController::popBackStack,
                onOpenDetail = { navController.navigate(BooksRoute.BuyDetail.create(it)) },
            )
        }
        composable(
            route = BooksRoute.BuyDetail.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType }),
        ) { entry ->
            BuyDetailScreen(
                bookId = entry.arguments?.read { getString("bookId") }.orEmpty(),
                onBack = navController::popBackStack,
            )
        }
        composable(BooksRoute.Sell.route) {
            SellScreen(onBack = navController::popBackStack)
        }
        composable(BooksRoute.Sync.route) {
            SyncScreen(onBack = navController::popBackStack)
        }
    }
}
