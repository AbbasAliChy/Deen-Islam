package com.deenislam.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.deenislam.app.ui.screens.DuasScreen
import com.deenislam.app.ui.screens.HomeScreen
import com.deenislam.app.ui.screens.IslamicBasicsScreen
import com.deenislam.app.ui.screens.NamazShikshaScreen
import com.deenislam.app.ui.screens.PrayerTimesScreen
import com.deenislam.app.ui.screens.QiblaScreen
import com.deenislam.app.ui.screens.QuranScreen
import com.deenislam.app.ui.screens.SettingsScreen
import com.deenislam.app.ui.screens.TasbihScreen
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
fun DeenIslamNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomItems = listOf(
        Triple(HomeRoute, "হোম", Icons.Filled.Home),
        Triple(QuranRoute, "কুরআন", Icons.Filled.Search),
        Triple(NamazShikshaRoute, "নামাজ শিক্ষা", Icons.Filled.Favorite),
        Triple(SettingsRoute, "সেটিংস", Icons.Filled.Settings),
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomItems.forEach { (route, label, icon) ->
                    val selected = currentDestination?.hasRoute(route::class) == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navController.navigate(route) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                    )
                }
            }
        }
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
            composable<SettingsRoute> { SettingsScreen(navController) }
        }
    }
}
