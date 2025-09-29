package com.revest.pos.presentation.states

data class AppState(
    val isOnline: Boolean = true,
    val isInitialized: Boolean = false,
    val currentScreen: String = "catalog",
    val showBottomSheet: Boolean = false,
    val bottomSheetContent: String? = null,
    val globalError: String? = null,
    val globalLoading: Boolean = false
) {
    val hasGlobalError: Boolean
        get() = globalError != null

    val networkStatus: String
        get() = if (isOnline) "Online" else "Offline"
}