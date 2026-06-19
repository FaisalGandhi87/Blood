package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.BloodHeroViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: BloodHeroViewModel by lazy {
        BloodHeroViewModel(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppHost(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppHost(viewModel: BloodHeroViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navigationItems = listOf(
        NavigationItem("dashboard", "Home", Icons.Default.Home, "nav_tab_home"),
        NavigationItem("search", "Search", Icons.Default.Search, "nav_tab_search"),
        NavigationItem("request_blood", "Request", Icons.Default.AddBox, "nav_tab_request"),
        NavigationItem("directory", "Directory", Icons.Default.LocalHospital, "nav_tab_directory"),
        NavigationItem("profile", "Donor Card", Icons.Default.AccountBox, "nav_tab_profile"),
        NavigationItem("admin", "Admin", Icons.Default.Shield, "nav_tab_admin")
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            // Only show bottom navigation if NOT in tracking screen for optimal focus
            if (currentRoute != "sos_tracking") {
                NavigationBar(
                    modifier = Modifier.testTag("app_bottom_navigation")
                ) {
                    navigationItems.forEach { item ->
                        val isSelected = currentRoute == item.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            alwaysShowLabel = true,
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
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
                    onNavigateToRequest = { navController.navigate("request_blood") },
                    onNavigateToSosTracking = { navController.navigate("sos_tracking") },
                    onNavigateToSearch = { navController.navigate("search") },
                    onNavigateToProfile = { navController.navigate("profile") }
                )
            }

            composable("search") {
                SearchScreen(viewModel = viewModel)
            }

            composable("request_blood") {
                RequestBloodScreen(
                    viewModel = viewModel,
                    onSuccessSubmitted = {
                        // If it is emergency, navigate directly to tracking, else back home
                        val requests = viewModel.allRequests.value
                        val newestSos = requests.firstOrNull { it.isEmergencySos && it.status == "Pending" }
                        if (newestSos != null) {
                            viewModel.selectTrackedRequest(newestSos.id)
                            navController.navigate("sos_tracking") {
                                popUpTo("dashboard")
                            }
                        } else {
                            navController.navigate("dashboard") {
                                popUpTo("dashboard") { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable("directory") {
                DirectoryScreen(viewModel = viewModel)
            }

            composable("profile") {
                ProfileScreen(viewModel = viewModel)
            }

            composable("admin") {
                AdminScreen(viewModel = viewModel)
            }

            composable("sos_tracking") {
                SosTrackingScreen(
                    viewModel = viewModel,
                    onNavigateHome = {
                        navController.navigate("dashboard") {
                            popUpTo("dashboard") { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)
