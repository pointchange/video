package com.pointchange.samplevideo.ui.nav

import androidx.compose.runtime.mutableStateListOf
import com.pointchange.samplevideo.ui.nav.bottom.BottomRoute

object Navigation3Manager {
    val backStack = mutableStateListOf<Route>(Route.Home)

    val bottomBackStack = mutableStateListOf(BottomRoute.HOME)

    fun navigate(route: Route) {
        backStack.add(route)
    }

    fun pop() {
        backStack.removeLastOrNull()
    }

    fun bottomNavigate(route: BottomRoute) {
        bottomBackStack.add(route)
    }

    fun bottomPop() {
        bottomBackStack.removeLastOrNull()
    }
}