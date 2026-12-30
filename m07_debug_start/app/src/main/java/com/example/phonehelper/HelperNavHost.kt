package com.example.phonehelper

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

// 목적지 하나에 클래스 하나. 넘길 값은 생성자에 적습니다
@Serializable data object HomeRoute
@Serializable data class DetailRoute(val packageName: String)
@Serializable data object SettingsRoute
@Serializable data object StatusRoute

@Composable
fun HelperNavHost() {
    val nav = rememberNavController()
    Column(Modifier.fillMaxSize()) {
        NavHost(nav, startDestination = HomeRoute, modifier = Modifier.weight(1f)) {
            composable<HomeRoute> {
                HelperScreen(
                    onOpenDetail = { packageName ->
                        nav.navigate(DetailRoute(packageName)) { launchSingleTop = true }
                    },
                    onOpenSettings = { nav.navigate(SettingsRoute) { launchSingleTop = true } },
                )
            }
            composable<DetailRoute> { DetailScreen(onBack = { nav.navigateUp() }) }
            composable<SettingsRoute> {
                SettingsScreen(
                    onBack = { nav.navigateUp() },
                    onOpenStatus = { nav.navigate(StatusRoute) { launchSingleTop = true } },
                )
            }
            composable<StatusRoute> { StatusScreen(onBack = { nav.navigateUp() }) }
        }
        MiniPlayer()  // 화면이 바뀌어도 NavHost 바깥이라 그대로 있습니다
    }
}
