package com.example.phonehelper

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// ViewModel과 이어 주는 곳. 상태를 모으고 한 번만 할 일(Effect)을 처리합니다
@Composable
fun HelperScreen(
    onOpenDetail: (String) -> Unit,
    onOpenSettings: () -> Unit,
    vm: MainViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(vm) {
        vm.effects.collect { effect ->
            when (effect) {
                is HomeEffect.OpenDetail -> onOpenDetail(effect.packageName)
            }
        }
    }
    HomeContent(state, vm::onEvent, onOpenSettings)
}

// 상태를 받아 그리고, 일어난 일을 onEvent로 올려 보내기만 합니다
@Composable
fun HomeContent(state: HomeState, onEvent: (HomeEvent) -> Unit, onOpenSettings: () -> Unit) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        Text("내 폰 도우미", style = MaterialTheme.typography.headlineSmall)
        BatteryText()
        OutlinedTextField(
            value = state.query,
            onValueChange = { onEvent(HomeEvent.QueryChanged(it)) },
            label = { Text("앱 찾기") },
        )
        Row {
            TextButton(onClick = { onEvent(HomeEvent.SortClicked) }) {
                Text(if (state.descending) "역순" else "이름순")
            }
            TextButton(onClick = onOpenSettings) { Text("설정") }
        }
        when {
            state.loading -> Text("불러오는 중...")
            state.error != null -> Button(onClick = { onEvent(HomeEvent.RetryClicked) }) {
                Text("${state.error}. 다시 시도")
            }
            else -> AppList(state.visibleApps, state.favorites, onEvent)
        }
    }
}

@Composable
fun AppList(apps: List<AppItem>, favorites: Set<String>, onEvent: (HomeEvent) -> Unit) {
    LazyColumn {
        items(apps, key = { it.packageName }) { app ->
            AppRow(app, app.packageName in favorites, onEvent)
        }
    }
}

@Composable
fun AppRow(app: AppItem, favorite: Boolean, onEvent: (HomeEvent) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onEvent(HomeEvent.AppClicked(app)) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(app.label, Modifier.weight(1f))
        TextButton(onClick = { onEvent(HomeEvent.FavoriteClicked(app)) }) {
            Text(if (favorite) "★" else "☆")
        }
    }
}
