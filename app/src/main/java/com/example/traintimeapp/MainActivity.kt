package com.example.traintimeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.traintimeapp.ui.theme.TrainTimeAppTheme
import androidx.navigation.compose.rememberNavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.traintimeapp.pages.Map
import com.example.traintimeapp.pages.Times
import com.example.traintimeapp.pages.Saved
import com.example.traintimeapp.pages.Recent
import com.example.traintimeapp.pages.Search
import com.example.traintimeapp.pages.Settings
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import android.util.Log
import com.example.traintimeapp.data.AppDb
import androidx.compose.runtime.remember
import com.example.traintimeapp.data.GtfsRepository
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrainTimeAppTheme {
                MainFunction()
            }
        }
    }
}

sealed class Screen(val route: String) {
    object Search : Screen(route = "search")
    object Times : Screen(route = "times")
    object Saved : Screen(route = "saved")
    object Recent : Screen(route = "recent")
    object Map : Screen(route = "map")
    object Settings : Screen(route = "settings")
}

data class NavItem (
    val label: String,
    val icon: ImageVector,
    val screen: Screen
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainFunction() {
    val context = LocalContext.current
    val repository = remember { GtfsRepository(context.applicationContext, AppDb.get(context)) }
    val factory = remember { MyViewModelFactory(repository) }

    LaunchedEffect(Unit) {
        try {
            repository.loadDataIfNeeded()
            Log.d("GTFS", "stop_times rows: ${repository.stopTimeCount()}")
        } catch (e: Exception) {
            Log.e("GTFS", "Load failed", e)
        }
    }

    val navController = rememberNavController()

    val navItemList = listOf(
        NavItem("Search", Icons.Default.Search, Screen.Search),
        NavItem("Times", Icons.Default.Train, Screen.Times),
        NavItem("Map", Icons.Default.LocationOn, Screen.Map),
        NavItem("Saved", Icons.Default.Star, Screen.Saved),
        NavItem("Recent", Icons.Default.History, Screen.Recent)
    )

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route.orEmpty()
    val currentItem = navItemList.firstOrNull { currentRoute.startsWith(it.screen.route) }

    fun navigateTo(route: String) {
        if (route == Screen.Search.route) {
            // Search is the start destination, so it's always at the bottom of the stack
            if (!navController.popBackStack(Screen.Search.route, inclusive = false)) {
                navController.navigate(Screen.Search.route) { launchSingleTop = true }
            }
            return
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(currentItem?.label ?: "Settings") },
                actions = {
                    IconButton(onClick = { navigateTo(Screen.Settings.route) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                navItemList.forEach { item ->
                    NavigationBarItem(
                        selected = item == currentItem,
                        onClick = { navigateTo(item.screen.route) },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Search.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Search.route) { Search(navController, viewModel(factory = factory)) }
            composable(Screen.Saved.route) { Saved(navController, viewModel(factory = factory)) }
            composable(Screen.Recent.route) { Recent(navController, viewModel(factory = factory)) }
            composable(Screen.Settings.route) { Settings(navController) }
            composable(
                route = "times?originId={originId}&destId={destId}",
                arguments = listOf(
                    navArgument("originId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("destId") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) {
                Times(
                    navController, viewModel(factory = factory),
                    it.arguments?.getString("originId"), it.arguments?.getString("destId")
                )
            }
            composable(
                route = "map?originId={originId}&destId={destId}",
                arguments = listOf(
                    navArgument("originId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("destId") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) {
                Map(
                    navController, viewModel(factory = factory),
                    it.arguments?.getString("originId"), it.arguments?.getString("destId")
                )
            }
        }
    }
}