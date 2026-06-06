package com.mindmatrix.parisara_cycle.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mindmatrix.parisara_cycle.ParisaraCycleApp
import com.mindmatrix.parisara_cycle.ui.artistconnect.*
import com.mindmatrix.parisara_cycle.ui.gallery.*
import com.mindmatrix.parisara_cycle.ui.historyfeed.HistoryFeedScreen
import com.mindmatrix.parisara_cycle.ui.liveassist.*
import com.mindmatrix.parisara_cycle.ui.splash.SplashScreen

@Composable
fun NavGraph(
    navController : NavHostController,
    app           : ParisaraCycleApp,
    isMuted       : Boolean,
    onToggleMute  : () -> Unit
) {
    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(onFinished = {
                navController.navigate(Screen.LiveAssist.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        composable(Screen.LiveAssist.route) {
            LiveAssistScreen(
                repository    = app.sceneRepository,
                onPlaySelected = { playName ->
                    navController.navigate(Screen.PlayScenes.withPlay(playName))
                }
            )
        }

        composable(
            route     = Screen.PlayScenes.route,
            arguments = listOf(navArgument("playName") { type = NavType.StringType })
        ) { backStackEntry ->
            val playName = backStackEntry.arguments?.getString("playName") ?: "Ramayana"
            PlayScenesScreen(
                playName   = playName,
                repository = app.sceneRepository,
                onBack     = { navController.popBackStack() }
            )
        }

        composable(Screen.Gallery.route) {
            GalleryScreen(
                repository = app.puppetRepository,
                onPuppetClick = { puppetId ->
                    navController.navigate(Screen.PuppetDetail.withId(puppetId))
                }
            )
        }

        composable(
            route     = Screen.PuppetDetail.route,
            arguments = listOf(navArgument("puppetId") { type = NavType.IntType })
        ) { backStackEntry ->
            val puppetId = backStackEntry.arguments?.getInt("puppetId") ?: 1
            PuppetDetailScreen(
                puppetId         = puppetId,
                puppetRepository = app.puppetRepository,
                cartRepository   = app.cartRepository,
                onBack           = { navController.popBackStack() }
            )
        }

        composable(Screen.ArtistConnect.route) {
            ArtistConnectScreen(
                onBookWorkshop = { navController.navigate(Screen.WorkshopBooking.route) },
                onBuyPuppets   = { navController.navigate(Screen.PuppetShop.route) },
                onViewCart     = { navController.navigate(Screen.Cart.route) }
            )
        }

        composable(Screen.WorkshopBooking.route) {
            WorkshopBookingScreen(
                repository = app.workshopRepository,
                onBack     = { navController.popBackStack() }
            )
        }

        composable(Screen.PuppetShop.route) {
            PuppetShopScreen(
                puppetRepository = app.puppetRepository,
                cartRepository   = app.cartRepository,
                onViewCart       = { navController.navigate(Screen.Cart.route) },
                onBack           = { navController.popBackStack() }
            )
        }

        composable(Screen.Cart.route) {
            CartScreen(
                cartRepository = app.cartRepository,
                onCheckout     = {
                    navController.navigate(Screen.OrderPlaced.route) {
                        popUpTo(Screen.Cart.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.OrderPlaced.route) {
            OrderPlacedScreen(onDone = {
                navController.navigate(Screen.ArtistConnect.route) {
                    popUpTo(Screen.ArtistConnect.route) { inclusive = true }
                }
            })
        }

        composable(Screen.HistoryFeed.route) {
            HistoryFeedScreen(repository = app.videoRepository)
        }
    }
}
