package com.pointchange.samplevideo.ui.nav

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.pointchange.samplevideo.ui.components.resusable.WhiteScope
import com.pointchange.samplevideo.ui.view.AddPlaylist
import com.pointchange.samplevideo.ui.view.FolderItem
import com.pointchange.samplevideo.ui.view.Home
import com.pointchange.samplevideo.ui.view.Information
import com.pointchange.samplevideo.ui.view.OperatePlaylist
import com.pointchange.samplevideo.ui.view.PlayerScreen
import com.pointchange.samplevideo.ui.view.PlaylistDetail
import com.pointchange.samplevideo.ui.view.ScanPage

@Composable
fun Nav3() {
    NavDisplay(
        backStack = Navigation3Manager.backStack,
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
            Route.Home -> {
                NavEntry(route) {
                    Home()
                }
            }

            is Route.FolderItem -> {
                NavEntry(route) {
                    FolderItem(route.folderItem)
                }
            }

            Route.AddPlaylist -> {
                NavEntry(route) {
                    AddPlaylist()
                }
            }

            is Route.PlaylistDetail -> {
                NavEntry(route) {
                    PlaylistDetail(route.playlistUI)
                }
            }

            is Route.OperatePlaylist -> {
                NavEntry(route) {
                    OperatePlaylist(
                        route.playlistId,
                        route.playlistName,
                        route.list
                    )
                }
            }

            Route.PlayerScreen -> {
                NavEntry(route) {
                    WhiteScope {
                        PlayerScreen()
                    }
                }
            }

            is Route.Info -> {
                NavEntry(route) {
                    Information(route.path, route.coverUri)
                }
            }

            Route.SCAN -> {
                NavEntry(route) {
                    ScanPage()
                }
            }

        }

    }
}