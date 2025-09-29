package com.mamoon.revesttechnicalassignment

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.jetbrains.compose.ui.tooling.preview.Preview
import com.revest.pos.ui.theme.POSTheme
import com.revest.pos.ui.viewmodels.POSViewModel
import org.koin.compose.koinInject
import com.revest.pos.ui.screens.FunctionalCatalogScreen
import com.revest.pos.ui.screens.FunctionalCartScreen
import com.revest.pos.ui.screens.FunctionalOrdersScreen
import com.revest.pos.ui.components.SimpleOnlineOfflineToggle

@Composable
@Preview
fun App() {
    POSTheme {
        POSApp()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun POSApp() {
    val navController = rememberNavController()
    val viewModel: POSViewModel = koinInject()
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("POS System") },
                actions = {
                    SimpleOnlineOfflineToggle(
                        isOnline = uiState.isOnline,
                        onToggle = { viewModel.toggleOnlineStatus() }
                    )
                }
            )
        },
        bottomBar = {
            POSBottomNavigation(
                navController = navController,
                cartItemCount = uiState.cartItems.values.sumOf { it.quantity }
            )
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "catalog",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("catalog") {
                FunctionalCatalogScreen(
                    onAddToCart = { product ->
                        viewModel.addToCart(product)
                    },
                    onRefresh = {
                        // Refresh action - in real app would reload from repository
                    }
                )
            }

            composable("cart") {
                FunctionalCartScreen(
                    cartItems = uiState.cartItems.values.toList(),
                    subtotal = viewModel.subtotal,
                    tax = viewModel.tax,
                    discount = viewModel.discount,
                    total = viewModel.total,
                    onIncreaseQuantity = viewModel::increaseQuantity,
                    onDecreaseQuantity = viewModel::decreaseQuantity,
                    onRemoveItem = viewModel::removeFromCart,
                    onCheckout = {
                        viewModel.checkout()
                        navController.navigate("orders")
                    },
                    onClearCart = viewModel::clearCart
                )
            }

            composable("orders") {
                FunctionalOrdersScreen(
                    orders = uiState.orders,
                    onSyncOrders = viewModel::syncPendingOrders,
                    isOnline = uiState.isOnline,
                    isSyncing = uiState.isSyncing
                )
            }
        }
    }
}

@Composable
fun POSBottomNavigation(
    navController: NavController,
    cartItemCount: Int
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Default.List, contentDescription = "Catalog") },
            label = { Text("Catalog") },
            selected = currentRoute == "catalog",
            onClick = {
                navController.navigate("catalog") {
                    popUpTo("catalog") { inclusive = true }
                    launchSingleTop = true
                }
            }
        )

        NavigationBarItem(
            icon = {
                BadgedBox(
                    badge = {
                        if (cartItemCount > 0) {
                            Badge {
                                Text("$cartItemCount")
                            }
                        }
                    }
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                }
            },
            label = { Text("Cart") },
            selected = currentRoute == "cart",
            onClick = {
                navController.navigate("cart") {
                    launchSingleTop = true
                }
            }
        )

        NavigationBarItem(
            icon = { Icon(Icons.Default.List, contentDescription = "Orders") },
            label = { Text("Orders") },
            selected = currentRoute == "orders",
            onClick = {
                navController.navigate("orders") {
                    launchSingleTop = true
                }
            }
        )
    }
}