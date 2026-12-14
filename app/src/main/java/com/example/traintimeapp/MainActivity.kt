package com.example.traintimeapp

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.traintimeapp.data.AppDb
import com.example.traintimeapp.data.GtfsRepository
import com.example.traintimeapp.pages.Map
import com.example.traintimeapp.pages.Recent
import com.example.traintimeapp.pages.Saved
import com.example.traintimeapp.pages.Search
import com.example.traintimeapp.pages.Settings
import com.example.traintimeapp.pages.Times
import com.example.traintimeapp.data.AppSettings
import com.example.traintimeapp.ui.theme.AppTheme
import androidx.compose.runtime.collectAsState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val repository = remember { GtfsRepository(context.applicationContext, AppDb.get(context)) }
            val settings: AppSettings? by repository.settings.collectAsState(initial = null)

            settings?.let { loaded ->
                AppTheme(loaded) { MainFunction(repository) }
            }
        }
    }
}

sealed class Screen(val route: String) {
    object Search : Screen("search")
    object Times : Screen("times")
    object Saved : Screen("saved")
    object Recent : Screen("recent")
    object Map : Screen("map")
    object Settings : Screen("settings")
}

data class NavItem(
    val label: String,
    val icon: ImageVector,
    val screen: Screen
)

private const val JOURNEY_ARGS = "?originId={originId}&destId={destId}"

private val journeyArguments = listOf(
    navArgument("originId") { type = NavType.StringType; nullable = true; defaultValue = null },
    navArgument("destId") { type = NavType.StringType; nullable = true; defaultValue = null }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainFunction(repository: GtfsRepository) {
    val factory = remember { MyViewModelFactory(repository) }

    LaunchedEffect(Unit) {
        try {
            repository.loadDataIfNeeded()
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

    var lastOrigin by rememberSaveable { mutableStateOf<String?>(null) }
    var lastDest by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(backStackEntry) {
        val o = backStackEntry?.arguments?.getString("originId")
        val d = backStackEntry?.arguments?.getString("destId")
        if (o != null && d != null) {
            lastOrigin = o
            lastDest = d
        }
    }

    fun navigateTo(route: String) {
        if (navController.popBackStack(route, inclusive = false)) return

        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openTab(item: NavItem) {
        val o = lastOrigin
        val d = lastDest
        val hasJourney = item.screen == Screen.Map || item.screen == Screen.Times

        if (hasJourney && o != null && d != null) {
            navController.navigate(
                "${item.screen.route}?originId=${Uri.encode(o)}&destId=${Uri.encode(d)}"
            ) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
            }
        } else {
            navigateTo(item.screen.route)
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
                        onClick = { openTab(item) },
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
            composable(Screen.Settings.route) { Settings(navController, viewModel(factory = factory)) }
            composable(Screen.Times.route + JOURNEY_ARGS, journeyArguments) {
                Times(
                    navController, viewModel(factory = factory),
                    it.arguments?.getString("originId"), it.arguments?.getString("destId")
                )
            }
            composable(Screen.Map.route + JOURNEY_ARGS, journeyArguments) {
                Map(
                    navController, viewModel(factory = factory),
                    it.arguments?.getString("originId"), it.arguments?.getString("destId")
                )
            }
        }
    }
}