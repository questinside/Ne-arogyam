package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.database.AppDatabase
import com.example.data.repository.HealthRepository
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.HealthViewModel
import com.example.ui.viewmodel.HealthViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Initialize local database and repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = HealthRepository(database.healthDao())
        
        // 2. Instantiate centralized state ViewModel
        val viewModel: HealthViewModel by viewModels {
            HealthViewModelFactory(application, repository)
        }

        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                var currentRoute by remember { mutableStateOf("dashboard") }

                // Synchronize current route on state transitions
                LaunchedEffect(navController) {
                    navController.currentBackStackEntryFlow.collect { backStackEntry ->
                        backStackEntry.destination.route?.let {
                            currentRoute = it
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        // Show navigation bar only on primary screens
                        val primaryScreens = listOf("dashboard", "yoga", "food", "analytics", "profile")
                        if (currentRoute in primaryScreens) {
                            NavigationBar(
                                containerColor = BentoNavBg,
                                modifier = Modifier.testTag("bottom_nav_bar")
                            ) {
                                val itemColors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BentoOnBg,
                                    selectedTextColor = BentoOnBg,
                                    unselectedIconColor = BentoTextSecondary,
                                    unselectedTextColor = BentoTextSecondary,
                                    indicatorColor = BentoNavPill
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "dashboard",
                                    onClick = { navController.navigate("dashboard") { popUpTo("dashboard") { saveState = true }; launchSingleTop = true; restoreState = true } },
                                    icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Dashboard") },
                                    label = { Text("Dashboard") },
                                    colors = itemColors,
                                    modifier = Modifier.testTag("nav_dashboard_tab")
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "yoga",
                                    onClick = { navController.navigate("yoga") { popUpTo("dashboard"); launchSingleTop = true; restoreState = true } },
                                    icon = { Icon(imageVector = Icons.Default.Favorite, contentDescription = "Yoga") },
                                    label = { Text("Yoga") },
                                    colors = itemColors,
                                    modifier = Modifier.testTag("nav_yoga_tab")
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "food",
                                    onClick = { navController.navigate("food") { popUpTo("dashboard"); launchSingleTop = true; restoreState = true } },
                                    icon = { Icon(imageVector = Icons.Default.List, contentDescription = "Diet") },
                                    label = { Text("Food") },
                                    colors = itemColors,
                                    modifier = Modifier.testTag("nav_food_tab")
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "analytics",
                                    onClick = { navController.navigate("analytics") { popUpTo("dashboard"); launchSingleTop = true; restoreState = true } },
                                    icon = { Icon(imageVector = Icons.Default.Notifications, contentDescription = "Analytics") },
                                    label = { Text("Schedules") },
                                    colors = itemColors,
                                    modifier = Modifier.testTag("nav_analytics_tab")
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "profile",
                                    onClick = { navController.navigate("profile") { popUpTo("dashboard"); launchSingleTop = true; restoreState = true } },
                                    icon = { Icon(imageVector = Icons.Default.AccountCircle, contentDescription = "Profile") },
                                    label = { Text("Profile") },
                                    colors = itemColors,
                                    modifier = Modifier.testTag("nav_profile_tab")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "dashboard",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("dashboard") {
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToYoga = { navController.navigate("yoga") },
                                onNavigateToFood = { navController.navigate("food") },
                                onNavigateToWearables = { navController.navigate("wearables") },
                                onNavigateToChat = { navController.navigate("chat") }
                            )
                        }
                        
                        composable("yoga") {
                            YogaScreen(viewModel = viewModel)
                        }
                        
                        composable("food") {
                            FoodLogScreen(viewModel = viewModel)
                        }
                        
                        composable("analytics") {
                            AnalyticsScreen(viewModel = viewModel)
                        }
                        
                        composable("profile") {
                            ProfileScreen(viewModel = viewModel)
                        }

                        // Fullscreen sub-routes accessible via Dashboard shortcuts
                        composable("chat") {
                            Scaffold(
                                topBar = {
                                    @OptIn(ExperimentalMaterial3Api::class)
                                    TopAppBar(
                                        title = { Text("Prana AI Coach") },
                                        navigationIcon = {
                                            IconButton(onClick = { navController.popBackStack() }) {
                                                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go Back")
                                            }
                                        }
                                    )
                                }
                            ) { chatPadding ->
                                ChatbotScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.padding(chatPadding)
                                )
                            }
                        }

                        composable("wearables") {
                            Scaffold(
                                topBar = {
                                    @OptIn(ExperimentalMaterial3Api::class)
                                    TopAppBar(
                                        title = { Text("Wearables Sync") },
                                        navigationIcon = {
                                            IconButton(onClick = { navController.popBackStack() }) {
                                                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go Back")
                                            }
                                        }
                                    )
                                }
                            ) { wearablePadding ->
                                WearablesScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.padding(wearablePadding)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
