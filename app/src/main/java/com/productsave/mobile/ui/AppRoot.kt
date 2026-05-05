package com.productsave.mobile.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.productsave.mobile.data.AppContainer
import com.productsave.mobile.ui.screen.batches.BatchEditScreen
import com.productsave.mobile.ui.screen.batches.BatchesScreen
import com.productsave.mobile.ui.screen.dashboard.DashboardScreen
import com.productsave.mobile.ui.screen.login.LoginScreen
import com.productsave.mobile.ui.screen.measurements.MeasurementsScreen
import com.productsave.mobile.ui.screen.products.ProductsScreen
import com.productsave.mobile.ui.screen.sensors.SensorsScreen
import com.productsave.mobile.ui.screen.settings.SettingsScreen

object Routes {
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val MEASUREMENTS = "measurements"
    const val SENSORS = "sensors"
    const val BATCHES = "batches"
    const val PRODUCTS = "products"
    const val SETTINGS = "settings"
    const val BATCH_EDIT = "batch_edit"
    const val BATCH_NEW = "batch_new"
    fun batchEdit(id: String) = "$BATCH_EDIT/$id"
}

private data class TopTab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TopTab(Routes.DASHBOARD, "Огляд", Icons.Outlined.Speed),
    TopTab(Routes.MEASUREMENTS, "Виміри", Icons.Outlined.Sensors),
    TopTab(Routes.BATCHES, "Партії", Icons.Outlined.Inventory2),
    TopTab(Routes.PRODUCTS, "Продукти", Icons.Outlined.Storefront),
    TopTab(Routes.SETTINGS, "Профіль", Icons.Outlined.AccountCircle),
)

@Composable
fun AppRoot(container: AppContainer) {
    val navController = rememberNavController()
    val token by container.tokenStore.token.collectAsState()
    val isLoggedIn = !token.isNullOrBlank()

    if (!isLoggedIn) {
        Scaffold { padding ->
            LoginScreen(
                modifier = Modifier.padding(padding),
                container = container,
                onLoggedIn = { /* token state will recompose */ }
            )
        }
        return
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute == null || tabs.any { it.route == currentRoute }) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val selected = backStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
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
                            icon = { androidx.compose.material3.Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelLarge) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(container = container)
            }
            composable(Routes.MEASUREMENTS) {
                MeasurementsScreen(container = container)
            }
            composable(Routes.SENSORS) {
                SensorsScreen(container = container)
            }
            composable(Routes.BATCHES) {
                BatchesScreen(
                    container = container,
                    onCreate = { navController.navigate(Routes.BATCH_NEW) },
                    onEdit = { id -> navController.navigate(Routes.batchEdit(id)) }
                )
            }
            composable(Routes.PRODUCTS) {
                ProductsScreen(container = container)
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(container = container)
            }
            composable(Routes.BATCH_NEW) {
                BatchEditScreen(
                    container = container,
                    batchId = null,
                    onDone = { navController.popBackStack() }
                )
            }
            composable("${Routes.BATCH_EDIT}/{id}") { entry ->
                val id = entry.arguments?.getString("id")
                BatchEditScreen(
                    container = container,
                    batchId = id,
                    onDone = { navController.popBackStack() }
                )
            }
        }
    }
}
