package com.deenislam.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.deenislam.app.data.ThemeMode
import com.deenislam.app.ui.screens.DuasScreen
import com.deenislam.app.ui.screens.HomeScreen
import com.deenislam.app.ui.screens.IslamicBasicsScreen
import com.deenislam.app.ui.screens.NamazShikshaScreen
import com.deenislam.app.ui.screens.PrayerTimesScreen
import com.deenislam.app.ui.screens.QiblaScreen
import com.deenislam.app.ui.screens.QuranScreen
import com.deenislam.app.ui.screens.SettingsScreen
import com.deenislam.app.ui.screens.TasbihScreen
import com.deenislam.app.ui.theme.EmeraldPrimary
import kotlinx.serialization.Serializable

@Serializable object HomeRoute
@Serializable object QuranRoute
@Serializable object NamazShikshaRoute
@Serializable object IslamicBasicsRoute
@Serializable object PrayerRoute
@Serializable object QiblaRoute
@Serializable object TasbihRoute
@Serializable object DuasRoute
@Serializable object SettingsRoute

@Composable
fun DeenIslamNavHost(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {},
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomItems = listOf(
        Triple(HomeRoute, "হোম", Icons.Filled.Home),
        Triple(QuranRoute, "কুরআন", Icons.AutoMirrored.Filled.List),
        Triple(NamazShikshaRoute, "নামাজ শিক্ষা", Icons.Filled.Place),
        Triple(SettingsRoute, "সেটিংস", Icons.Filled.Settings),
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    bottomItems.forEach { (route, label, icon) ->
                        val selected = currentDestination?.hasRoute(route::class) == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = {
                                Text(
                                    label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(navController = navController, startDestination = HomeRoute, modifier = Modifier.padding(padding)) {
            composable<HomeRoute> { HomeScreen(navController) }
            composable<QuranRoute> { QuranScreen() }
            composable<NamazShikshaRoute> { NamazShikshaScreen() }
            composable<IslamicBasicsRoute> { IslamicBasicsScreen() }
            composable<PrayerRoute> { PrayerTimesScreen() }
            composable<QiblaRoute> { QiblaScreen() }
            composable<TasbihRoute> { TasbihScreen() }
            composable<DuasRoute> { DuasScreen() }
            composable<SettingsRoute> {
                SettingsScreen(
                    navController = navController,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                )
            }
        }
    }
}
