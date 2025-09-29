package com.revest.pos.presentation.events

sealed class AppEvent {
    data class ToggleOnlineStatus(val isOnline: Boolean) : AppEvent()
    data class NavigateToScreen(val screen: String) : AppEvent()
    data class ShowBottomSheet(val content: String) : AppEvent()
    data object HideBottomSheet : AppEvent()
    data class ShowGlobalError(val message: String) : AppEvent()
    data object ClearGlobalError : AppEvent()
    data class SetGlobalLoading(val isLoading: Boolean) : AppEvent()
    data object Initialize : AppEvent()
}