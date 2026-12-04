package com.poe.app.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.poe.app.PoeApp
import com.poe.app.ui.calendar.CalendarScreen
import com.poe.app.ui.home.HomeScreen
import com.poe.app.ui.onboarding.OnboardingScreen
import com.poe.app.ui.recipe.RecipeDetailScreen
import com.poe.app.ui.settings.SettingsScreen
import com.poe.app.ui.shopping.ShoppingListScreen

private data class TabItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val tabs = listOf(
    TabItem("home", "Сегодня", Icons.Filled.Home),
    TabItem("calendar", "Календарь", Icons.Filled.DateRange),
    TabItem("shopping", "Покупки", Icons.AutoMirrored.Filled.List),
    TabItem("settings", "Настройки", Icons.Filled.Settings)
)

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val container = (context.applicationContext as PoeApp).container
    val onboardingDone by produceState<Boolean?>(initialValue = null) {
        value = container.prefs.current().onboardingDone
    }

    when (onboardingDone) {
        null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        else -> {
            val nav = rememberNavController()
            val backStack by nav.currentBackStackEntryAsState()
            val currentRoute = backStack?.destination?.route
            val showBottomBar = tabs.any { it.route == currentRoute }

            Scaffold(
                bottomBar = {
                    if (showBottomBar) {
                        NavigationBar(
                            containerColor = com.poe.app.ui.theme.BrandForest,
                            contentColor = com.poe.app.ui.theme.BrandCream
                        ) {
                            tabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentRoute == tab.route,
                                    onClick = {
                                        nav.navigate(tab.route) {
                                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                        selectedIconColor = com.poe.app.ui.theme.BrandForest,
                                        selectedTextColor = com.poe.app.ui.theme.BrandCream,
                                        indicatorColor = com.poe.app.ui.theme.BrandOrange,
                                        unselectedIconColor = com.poe.app.ui.theme.BrandCream.copy(alpha = 0.7f),
                                        unselectedTextColor = com.poe.app.ui.theme.BrandCream.copy(alpha = 0.7f)
                                    )
                                )
                            }
                        }
                    }
                }
            ) { padding ->
                NavHost(
                    navController = nav,
                    startDestination = if (onboardingDone == true) "home" else "onboarding",
                    modifier = Modifier.padding(padding),
                    enterTransition = {
                        slideInHorizontally(tween(300)) { it / 4 } + fadeIn(tween(300))
                    },
                    exitTransition = {
                        slideOutHorizontally(tween(300)) { -it / 4 } + fadeOut(tween(300))
                    },
                    popEnterTransition = {
                        slideInHorizontally(tween(300)) { -it / 4 } + fadeIn(tween(300))
                    },
                    popExitTransition = {
                        slideOutHorizontally(tween(300)) { it / 4 } + fadeOut(tween(300))
                    }
                ) {
                    composable("onboarding") {
                        OnboardingScreen(onFinished = {
                            nav.navigate("home") {
                                popUpTo("onboarding") { inclusive = true }
                            }
                        })
                    }
                    composable("home") { HomeScreen(onNavigate = { nav.navigate(it) }) }
                    composable("calendar") {
                        CalendarScreen(onRecipeClick = { nav.navigate("recipe/$it") })
                    }
                    composable("shopping") { ShoppingListScreen() }
                    composable("settings") {
                        SettingsScreen(onReset = {
                            nav.navigate("onboarding") {
                                popUpTo(0) { inclusive = true }
                            }
                        })
                    }
                    composable("recipe/{recipeId}") { entry ->
                        RecipeDetailScreen(
                            recipeId = entry.arguments?.getString("recipeId").orEmpty(),
                            onBack = { nav.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
