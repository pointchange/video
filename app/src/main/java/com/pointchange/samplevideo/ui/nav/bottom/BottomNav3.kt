package com.pointchange.samplevideo.ui.nav.bottom

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.pointchange.samplevideo.ui.components.VideoView
import com.pointchange.samplevideo.ui.nav.Navigation3Manager
import com.pointchange.samplevideo.ui.view.Playlist

@Composable
fun BottomNav3() {
    NavDisplay(
        backStack = Navigation3Manager.bottomBackStack,
        onBack = { Navigation3Manager.pop() },
        transitionSpec = {
            // Slide in from right when navigating forward
            slideInHorizontally(initialOffsetX = { it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { -it })
        },
        popTransitionSpec = {
            // Slide in from left when navigating back
            slideInHorizontally(initialOffsetX = { -it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { it })
        },
        predictivePopTransitionSpec = {
            // Slide in from left when navigating back
            slideInHorizontally(initialOffsetX = { -it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { it })
        },
    ) { route ->
        when (route) {
            BottomRoute.HOME ->
                NavEntry(route) {
                    VideoView()
                }

            BottomRoute.PLAYLIST ->
                NavEntry(route) {
                    Playlist()
                }
        }
    }
}