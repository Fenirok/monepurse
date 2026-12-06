package com.aditya.monepurse.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aditya.monepurse.features.splash.SplashScreen
import com.aditya.monepurse.features.auth.CreateAccountScreen
import com.aditya.monepurse.features.main.MainAppScreen
import com.aditya.monepurse.features.profile.ProfileScreen
import com.aditya.monepurse.features.settings.SettingsScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = NavRoutes.SPLASH) {

        // 1. Splash Screen
        composable(NavRoutes.SPLASH) {
            SplashScreen(
                onSplashComplete = { /* Ignored if you removed this */ },
                onGetStartedClick = {
                    // Navigate to Create Account when "Get Started" is clicked
                    navController.navigate(NavRoutes.CREATE_ACCOUNT)
                },
                onLoginClick = {


                }
            )
        }

        // 2. Create Account Screen
        composable(NavRoutes.CREATE_ACCOUNT) {
            CreateAccountScreen(
                onBackClick = { navController.popBackStack() },
                onContinueClick = {
                    navController.navigate(NavRoutes.MAIN_APP){
                        popUpTo(NavRoutes.SPLASH) {inclusive = true}
                    }
                },
                onLoginClick = {  }
            )
        }

        composable(NavRoutes.MAIN_APP) {
            MainAppScreen(
                onProfileClick = {navController.navigate(NavRoutes.PROFILE)},
                onSettingsClick = {navController.navigate(NavRoutes.SETTINGS)}
            )
        }

        composable(NavRoutes.PROFILE) {
            ProfileScreen (
                onBackClick = {navController.popBackStack()}
            )
        }

        composable(NavRoutes.SETTINGS) {
            SettingsScreen (
                onBackClick = {navController.popBackStack()}
            )
        }
    }
}