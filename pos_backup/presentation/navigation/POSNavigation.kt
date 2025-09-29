package com.revest.pos.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.revest.pos.presentation.ui.screens.CatalogScreen
import com.revest.pos.presentation.ui.screens.CartScreen
import com.revest.pos.presentation.ui.screens.OrdersScreen
import com.revest.pos.presentation.viewmodels.ProductListViewModel
import com.revest.pos.presentation.viewmodels.CartViewModel
import com.revest.pos.presentation.viewmodels.OrderListViewModel

@Composable
fun POSNavigation(
    navController: NavHostController,
    productViewModel: ProductListViewModel,
    cartViewModel: CartViewModel,
    orderViewModel: OrderListViewModel
) {
    NavHost(
        navController = navController,
        startDestination = NavDestination.Catalog.route
    ) {
        composable(NavDestination.Catalog.route) {
            val state by productViewModel.state.collectAsState()
            CatalogScreen(
                state = state,
                onEvent = productViewModel::handleEvent
            )
        }

        composable(NavDestination.Cart.route) {
            val state by cartViewModel.state.collectAsState()
            CartScreen(
                state = state,
                onEvent = cartViewModel::handleEvent
            )
        }

        composable(NavDestination.Orders.route) {
            val state by orderViewModel.state.collectAsState()
            OrdersScreen(
                state = state,
                onEvent = orderViewModel::handleEvent
            )
        }
    }
}