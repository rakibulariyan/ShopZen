package com.barakwebsoft.shopzen.core.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.barakwebsoft.shopzen.ShopZenApplication
import com.barakwebsoft.shopzen.core.billing.BillingState
import com.barakwebsoft.shopzen.core.ui.components.AdMobBannerView
import com.barakwebsoft.shopzen.core.ui.components.SafeAdPlacementContainer
import com.barakwebsoft.shopzen.feature.about.AboutScreen
import com.barakwebsoft.shopzen.feature.debug.DebugToolsScreen
import com.barakwebsoft.shopzen.feature.history.HistoryScreen
import com.barakwebsoft.shopzen.feature.history.details.HistoricalDetailsScreen
import com.barakwebsoft.shopzen.feature.home.HomeScreen
import com.barakwebsoft.shopzen.feature.items.AddEditItemScreen
import com.barakwebsoft.shopzen.feature.lists.AddEditListScreen
import com.barakwebsoft.shopzen.feature.lists.details.ListDetailsScreen
import com.barakwebsoft.shopzen.feature.market.MarketModeScreen
import com.barakwebsoft.shopzen.feature.settings.SettingsScreen
import com.barakwebsoft.shopzen.feature.support.SupportScreen
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun ShopZenApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isTopLevelDestination = TopLevelDestination.values().any { it.route == currentRoute }

    val context = LocalContext.current
    val appContainer = remember(context) {
        (context.applicationContext as? ShopZenApplication)?.container
    }

    val billingState by (appContainer?.billingManager?.billingState ?: remember { MutableStateFlow(BillingState()) }).collectAsState()
    val isAdsRemoved = billingState.isAdsRemoved
    val canRequestAds = appContainer?.adConsentManager?.canRequestAds() ?: true

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                SafeAdPlacementContainer(
                    currentRoute = currentRoute,
                    isAdsRemoved = isAdsRemoved,
                    canRequestAds = canRequestAds
                ) {
                    AdMobBannerView()
                }

                if (isTopLevelDestination) {
                    ShopZenBottomBar(
                        currentRoute = currentRoute,
                        onNavigateToDestination = { destination ->
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ShopZenRoutes.HOME,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(ShopZenRoutes.HOME) {
                HomeScreen(
                    onCreateListClick = {
                        navController.navigate(ShopZenRoutes.CREATE_LIST)
                    },
                    onEditListClick = { listId ->
                        navController.navigate(ShopZenRoutes.editList(listId))
                    },
                    onListClick = { listId ->
                        navController.navigate(ShopZenRoutes.listDetails(listId))
                    },
                    onDebugClick = {
                        navController.navigate(ShopZenRoutes.DEBUG_TOOLS)
                    }
                )
            }
            composable(
                route = ShopZenRoutes.LIST_DETAILS,
                arguments = listOf(
                    navArgument("listId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val listId = backStackEntry.arguments?.getString("listId") ?: ""
                ListDetailsScreen(
                    listId = listId,
                    onNavigateBack = { navController.popBackStack() },
                    onEditListClick = { id -> navController.navigate(ShopZenRoutes.editList(id)) },
                    onAddItemClick = { id -> navController.navigate(ShopZenRoutes.addEditItem(id)) },
                    onStartMarketModeClick = { id -> navController.navigate(ShopZenRoutes.marketMode(id)) },
                    onItemClick = { itemId -> navController.navigate(ShopZenRoutes.addEditItem(listId, itemId)) }
                )
            }
            composable(
                route = ShopZenRoutes.MARKET_MODE,
                arguments = listOf(
                    navArgument("listId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val listId = backStackEntry.arguments?.getString("listId") ?: ""
                MarketModeScreen(
                    listId = listId,
                    onNavigateBack = { navController.popBackStack() },
                    onEditItemPrice = { itemId ->
                        navController.navigate(ShopZenRoutes.addEditItem(listId, itemId))
                    }
                )
            }
            composable(ShopZenRoutes.CREATE_LIST) {
                AddEditListScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onListSaved = { navController.popBackStack() }
                )
            }
            composable(
                route = ShopZenRoutes.EDIT_LIST,
                arguments = listOf(
                    navArgument("listId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val listId = backStackEntry.arguments?.getString("listId")
                AddEditListScreen(
                    listId = listId,
                    onNavigateBack = { navController.popBackStack() },
                    onListSaved = { navController.popBackStack() }
                )
            }
            composable(
                route = ShopZenRoutes.ADD_EDIT_ITEM,
                arguments = listOf(
                    navArgument("listId") { type = NavType.StringType },
                    navArgument("itemId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val listId = backStackEntry.arguments?.getString("listId") ?: ""
                val itemId = backStackEntry.arguments?.getString("itemId")
                AddEditItemScreen(
                    listId = listId,
                    itemId = itemId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(ShopZenRoutes.HISTORY) {
                HistoryScreen(
                    onHistoryClick = { historyId ->
                        navController.navigate(ShopZenRoutes.historicalDetails(historyId))
                    }
                )
            }
            composable(
                route = ShopZenRoutes.HISTORICAL_DETAILS,
                arguments = listOf(
                    navArgument("historyId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val historyId = backStackEntry.arguments?.getString("historyId") ?: ""
                HistoricalDetailsScreen(
                    historyId = historyId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToListDetails = { listId ->
                        navController.navigate(ShopZenRoutes.listDetails(listId))
                    }
                )
            }
            composable(ShopZenRoutes.SETTINGS) {
                SettingsScreen(
                    onAboutClick = {
                        navController.navigate(ShopZenRoutes.ABOUT)
                    },
                    onSupportClick = {
                        navController.navigate(ShopZenRoutes.SUPPORT)
                    }
                )
            }
            composable(ShopZenRoutes.ABOUT) {
                AboutScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onSupportClick = { navController.navigate(ShopZenRoutes.SUPPORT) }
                )
            }
            composable(ShopZenRoutes.SUPPORT) {
                SupportScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(ShopZenRoutes.DEBUG_TOOLS) {
                DebugToolsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun ShopZenBottomBar(
    currentRoute: String?,
    onNavigateToDestination: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        TopLevelDestination.values().forEach { destination ->
            val isSelected = currentRoute == destination.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigateToDestination(destination) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = destination.title
                    )
                },
                label = { Text(destination.title) }
            )
        }
    }
}
