package com.revest.pos.presentation.navigation

sealed class NavDestination(val route: String) {
    data object Catalog : NavDestination("catalog")
    data object Cart : NavDestination("cart")
    data object Orders : NavDestination("orders")
}