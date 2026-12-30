package com.example.phonehelper

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

// 목적지 하나에 클래스 하나. 넘길 값은 생성자에 적습니다
@Serializable data object HomeRoute
@Serializable data class DetailRoute(val packageName: String)
@Serializable data object SettingsRoute

@Composable
fun HelperNavHost() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = HomeRoute) {
        composable<HomeRoute> {
            HelperScreen(
                onOpenDetail = { packageName ->
                    nav.navigate(DetailRoute(packageName)) { launchSingleTop = true }
                },
                onOpenSettings = { nav.navigate(SettingsRoute) { launchSingleTop = true } },
            )
        }
        composable<DetailRoute> { DetailScreen(onBack = { nav.navigateUp() }) }
        composable<SettingsRoute> { SettingsScreen(onBack = { nav.navigateUp() }) }
    }
}
