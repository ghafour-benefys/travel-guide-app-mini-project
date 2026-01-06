package com.ghafour.marrakechguide

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ghafour.marrakechguide.data.local.DatabaseProvider
import com.ghafour.marrakechguide.data.local.DataSeeder
import com.ghafour.marrakechguide.data.local.SessionManager
import com.ghafour.marrakechguide.data.repository.*
import com.ghafour.marrakechguide.data.repository.ExperienceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import com.ghafour.marrakechguide.ui.components.BottomNavigationBar
import com.ghafour.marrakechguide.ui.navigation.Screen
import com.ghafour.marrakechguide.ui.screen.favorites.FavoritesScreen
import com.ghafour.marrakechguide.ui.screen.home.HomeScreen
import com.ghafour.marrakechguide.ui.screen.itineraries.ItinerariesScreen
import com.ghafour.marrakechguide.ui.screen.map.MapScreen
import com.ghafour.marrakechguide.ui.screen.place.PlaceDetailScreen
import com.ghafour.marrakechguide.ui.screen.profile.ProfileScreen
import com.ghafour.marrakechguide.ui.screen.tips.TipsScreen
import com.ghafour.marrakechguide.ui.theme.MarrakechGuideTheme
import com.ghafour.marrakechguide.ui.viewmodel.AuthViewModel
import com.ghafour.marrakechguide.ui.viewmodel.FavoritesViewModel
import com.ghafour.marrakechguide.ui.viewmodel.HomeViewModel
import com.ghafour.marrakechguide.ui.viewmodel.PlaceViewModel
import com.ghafour.marrakechguide.ui.viewmodel.ExperienceViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize database
        val database = DatabaseProvider.getDatabase(this)
        val sessionManager = SessionManager(this)

        // Initialize repositories
        val authRepository = AuthRepository(database.userDao())
        val categoryRepository = CategoryRepository(database.categoryDao())
        val placeRepository = PlaceRepository(database.placeDao())
        val reviewRepository = ReviewRepository(database.reviewDao(), database.placeDao())
        val favoriteRepository = FavoriteRepository(database.favoriteDao(), database.placeDao())
        val experienceRepository = ExperienceRepository(database.experienceDao())
        val videoRepository = com.ghafour.marrakechguide.data.repository.VideoRepository(database.videoDao())
        val itineraryRepository = ItineraryRepository(
            database.itineraryDao(),
            database.itineraryItemDao(),
            database.placeDao()
        )

        // Seed sample data - wait for it to complete
        val dataSeeder = DataSeeder(categoryRepository, placeRepository, experienceRepository, videoRepository, authRepository)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                android.util.Log.d("MainActivity", "Starting data seeding...")
                dataSeeder.seedData()
                android.util.Log.d("MainActivity", "Data seeding completed")
            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "Data seeding failed: ${e.message}", e)
            }
        }

        // Initialize ViewModels
        val authViewModel = AuthViewModel(authRepository, sessionManager)
        val homeViewModel = HomeViewModel(placeRepository, categoryRepository, experienceRepository, videoRepository, authViewModel)

        setContent {
            MarrakechGuideTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        authViewModel = authViewModel,
                        homeViewModel = homeViewModel,
                        placeRepository = placeRepository,
                        reviewRepository = reviewRepository,
                        favoriteRepository = favoriteRepository,
                        experienceRepository = experienceRepository,
                        videoRepository = videoRepository,
                        sessionManager = sessionManager
                    )
                }
            }
        }
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel,
    placeRepository: PlaceRepository,
    reviewRepository: ReviewRepository,
    favoriteRepository: FavoriteRepository,
    experienceRepository: ExperienceRepository,
    videoRepository: com.ghafour.marrakechguide.data.repository.VideoRepository,
    sessionManager: SessionManager
) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()
    val currentRoute = navController.currentBackStackEntry?.destination?.route

    // Start directly with Home screen
    val startDestination = Screen.Home.route

    // Main app scaffold with bottom navigation
    val showBottomNav = currentRoute !in listOf(
        Screen.Login.route,
        Screen.SignUp.route,
        Screen.ForgotPassword.route,
        Screen.PlaceDetail.route,
        Screen.ExperienceDetail.route
    )

    // Always include both auth and main screens in navigation graph
    // Main screens will guard themselves against unauthorized access
    if (showBottomNav) {
        // User is authenticated - show with bottom nav
        androidx.compose.material3.Scaffold(
            bottomBar = {
                BottomNavigationBar(navController, currentRoute)
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(padding)
            ) {
                addAuthScreens(navController, authViewModel, authState)
                addMainScreens(
                    navController = navController,
                    authViewModel = authViewModel,
                    homeViewModel = homeViewModel,
                    placeRepository = placeRepository,
                    reviewRepository = reviewRepository,
                    favoriteRepository = favoriteRepository,
                    experienceRepository = experienceRepository,
                    authState = authState
                )
            }
        }
    } else {
        // User is NOT authenticated - show without bottom nav
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            addAuthScreens(navController, authViewModel, authState)
            addMainScreens(
                navController = navController,
                authViewModel = authViewModel,
                homeViewModel = homeViewModel,
                placeRepository = placeRepository,
                reviewRepository = reviewRepository,
                favoriteRepository = favoriteRepository,
                experienceRepository = experienceRepository,
                authState = authState
            )
        }
    }
}

fun androidx.navigation.NavGraphBuilder.addAuthScreens(
    navController: androidx.navigation.NavController,
    authViewModel: AuthViewModel,
    authState: com.ghafour.marrakechguide.ui.viewmodel.AuthUiState
) {
    composable(Screen.Login.route) {
        // Monitor auth state and navigate when authenticated
        LaunchedEffect(authState.isAuthenticated, authState.currentUser) {
            if (authState.isAuthenticated && authState.currentUser != null) {
                val currentDestination = navController.currentBackStackEntry?.destination?.route
                if (currentDestination == Screen.Login.route) {
                    kotlinx.coroutines.delay(300)
                    try {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("Login", "Navigation error: ${e.message}")
                    }
                }
            }
        }
        
        com.ghafour.marrakechguide.ui.screen.auth.LoginScreen(
            viewModel = authViewModel,
            navController = navController,
            onLoginSuccess = {
                // Navigation is handled by LaunchedEffect above
            }
        )
    }
    composable(Screen.SignUp.route) {
        com.ghafour.marrakechguide.ui.screen.auth.SignUpScreen(
            viewModel = authViewModel,
            navController = navController,
            onSignUpSuccess = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }
        )
    }
    composable(Screen.ForgotPassword.route) {
        com.ghafour.marrakechguide.ui.screen.auth.ForgotPasswordScreen(
            viewModel = authViewModel,
            navController = navController
        )
    }
}

fun androidx.navigation.NavGraphBuilder.addMainScreens(
    navController: androidx.navigation.NavController,
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel,
    placeRepository: PlaceRepository,
    reviewRepository: ReviewRepository,
    favoriteRepository: FavoriteRepository,
    experienceRepository: ExperienceRepository,
    authState: com.ghafour.marrakechguide.ui.viewmodel.AuthUiState
) {
    composable(Screen.Home.route) {
        HomeScreen(
            viewModel = homeViewModel,
            navController = navController
        )
    }
    composable(Screen.Map.route) {
        val places = remember {
            runBlocking {
                placeRepository.getTrendingPlaces(50).first()
            }
        }
        MapScreen(
            places = places,
            onPlaceClick = { placeId ->
                navController.navigate(Screen.PlaceDetail.createRoute(placeId))
            }
        )
    }
    composable(Screen.Favorites.route) {
        val favoritesViewModel = remember {
            FavoritesViewModel(favoriteRepository, authState.currentUser?.id)
        }
        FavoritesScreen(
            viewModel = favoritesViewModel,
            navController = navController
        )
    }
    composable(Screen.Itineraries.route) {
        ItinerariesScreen(navController = navController)
    }
    composable(Screen.Profile.route) {
        ProfileScreen(
            viewModel = authViewModel,
            navController = navController,
            onLogout = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
    composable(Screen.Tips.route) {
        TipsScreen()
    }
    composable(
        route = Screen.PlaceDetail.route,
        arguments = listOf(
            navArgument("placeId") {
                type = NavType.StringType
            }
        )
    ) { backStackEntry ->
        val placeId = backStackEntry.arguments?.getString("placeId") ?: ""
        val currentUserId = authState.currentUser?.id
        val placeViewModel = remember {
            PlaceViewModel(
                placeRepository = placeRepository,
                reviewRepository = reviewRepository,
                favoriteRepository = favoriteRepository,
                currentUserId = currentUserId
            )
        }
        PlaceDetailScreen(
            placeId = placeId,
            viewModel = placeViewModel,
            navController = navController
        )
    }
    composable(
        route = Screen.ExperienceDetail.route,
        arguments = listOf(
            navArgument("experienceId") {
                type = NavType.StringType
            }
        )
    ) { backStackEntry ->
        val experienceId = backStackEntry.arguments?.getString("experienceId") ?: ""
        val experienceViewModel = remember {
            com.ghafour.marrakechguide.ui.viewmodel.ExperienceViewModel(
                experienceRepository = experienceRepository
            )
        }
        com.ghafour.marrakechguide.ui.screen.experience.ExperienceDetailScreen(
            experienceId = experienceId,
            viewModel = experienceViewModel,
            navController = navController
        )
    }
}
