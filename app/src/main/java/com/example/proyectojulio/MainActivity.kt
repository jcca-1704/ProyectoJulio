package com.example.proyectojulio

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyectojulio.analytics.ui.AnalyticsScreen
import com.example.proyectojulio.analytics.viewmodels.AnalyticsViewModel
import com.example.proyectojulio.civicguides.ui.CivicGuidesScreen
import com.example.proyectojulio.civicguides.viewmodels.CivicGuidesViewModel
import com.example.proyectojulio.core.theme.CiudadActivaTheme
import com.example.proyectojulio.incidents.ui.CreateIncidentScreen
import com.example.proyectojulio.incidents.ui.IncidentDetailScreen
import com.example.proyectojulio.incidents.ui.IncidentsScreen
import com.example.proyectojulio.incidents.viewmodels.IncidentsViewModel
import com.example.proyectojulio.settings.ui.SettingsScreen
import com.example.proyectojulio.settings.viewmodels.SettingsViewModel

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as CiudadActivaApp).container
        setContent {
            CiudadActivaTheme {
                CiudadActivaRoot(container = container)
            }
        }
    }
}

private enum class TopLevelTab(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector
) {
    REPORTS("reports", R.string.nav_reports, Icons.Rounded.ReportProblem),
    GUIDES("guides", R.string.nav_guides, Icons.Rounded.OndemandVideo),
    ANALYTICS("analytics", R.string.nav_analytics, Icons.Rounded.Assessment),
    SETTINGS("settings", R.string.nav_settings, Icons.Rounded.Settings)
}

@Composable
private fun CiudadActivaRoot(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val incidentsViewModel: IncidentsViewModel = viewModel(
        factory = IncidentsViewModel.factory(
            incidentRepository = container.incidentRepository,
            weatherRepository = container.weatherAndLocationRepository
        )
    )
    val civicGuidesViewModel: CivicGuidesViewModel = viewModel(
        factory = CivicGuidesViewModel.factory(container.civicGuidesRepository)
    )
    val analyticsViewModel: AnalyticsViewModel = viewModel(
        factory = AnalyticsViewModel.factory(container.incidentRepository)
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.factory(
            networkModule = container.networkModule,
            incidentRepository = container.incidentRepository
        )
    )

    val showBottomBar = TopLevelTab.entries.any { it.route == currentDestination?.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopLevelTab.entries.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                            label = { Text(stringResource(tab.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelTab.REPORTS.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(TopLevelTab.REPORTS.route) {
                IncidentsScreen(
                    viewModel = incidentsViewModel,
                    onOpenDetail = { id -> navController.navigate("detail/$id") },
                    onCreateNew = { navController.navigate("create") }
                )
            }
            composable("create") {
                CreateIncidentScreen(
                    viewModel = incidentsViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "detail/{incidentId}",
                arguments = listOf(navArgument("incidentId") { type = NavType.StringType })
            ) { entry ->
                val incidentId = entry.arguments?.getString("incidentId").orEmpty()
                IncidentDetailScreen(
                    incidentId = incidentId,
                    viewModel = incidentsViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(TopLevelTab.GUIDES.route) {
                CivicGuidesScreen(viewModel = civicGuidesViewModel)
            }
            composable(TopLevelTab.ANALYTICS.route) {
                AnalyticsScreen(viewModel = analyticsViewModel)
            }
            composable(TopLevelTab.SETTINGS.route) {
                SettingsScreen(viewModel = settingsViewModel)
            }
        }
    }
}
