package com.ghafour.marrakechguide.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ghafour.marrakechguide.ui.screen.auth.ForgotPasswordScreen
import com.ghafour.marrakechguide.ui.screen.auth.LoginScreen
import com.ghafour.marrakechguide.ui.screen.auth.SignUpScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object ForgotPassword : Screen("forgot_password")
    object Home : Screen("home")
    object Discover : Screen("discover")
    object Map : Screen("map")
    object Favorites : Screen("favorites")
    object Itineraries : Screen("itineraries")
    object Profile : Screen("profile")
    object PlaceDetail : Screen("place_detail/{placeId}") {
        fun createRoute(placeId: String) = "place_detail/$placeId"
    }
    object ExperienceDetail : Screen("experience_detail/{experienceId}") {
        fun createRoute(experienceId: String) = "experience_detail/$experienceId"
    }
    object ItineraryDetail : Screen("itinerary_detail/{itineraryId}") {
        fun createRoute(itineraryId: String) = "itinerary_detail/$itineraryId"
    }
    object Tips : Screen("tips")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route,
    authViewModel: com.ghafour.marrakechguide.ui.viewmodel.AuthViewModel,
    onNavigateToHome: () -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                navController = navController,
                onLoginSuccess = onNavigateToHome
            )
        }
        composable(Screen.SignUp.route) {
            SignUpScreen(
                viewModel = authViewModel,
                navController = navController,
                onSignUpSuccess = onNavigateToHome
            )
        }
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                viewModel = authViewModel,
                navController = navController
            )
        }
        // Main screens will be added here
    }
}

