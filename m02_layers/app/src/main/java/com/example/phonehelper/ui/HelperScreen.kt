package com.example.phonehelper.ui

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.phonehelper.domain.AppItem

// ViewModel과 이어 주는 곳. 상태를 모으고 한 번만 할 일(Effect)을 처리합니다
@Composable
fun HelperScreen(vm: MainViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(vm) {
        vm.effects.collect { effect ->
            when (effect) {
                is HomeEffect.OpenApp -> openApp(context, effect.app)
            }
        }
    }
    HomeContent(state, vm::onEvent)
}

// 상태를 받아 그리고, 일어난 일을 onEvent로 올려 보내기만 합니다
@Composable
fun HomeContent(state: HomeState, onEvent: (HomeEvent) -> Unit) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        Text("내 폰 도우미", style = MaterialTheme.typography.headlineSmall)
        BatteryText()
        OutlinedTextField(
            value = state.query,
            onValueChange = { onEvent(HomeEvent.QueryChanged(it)) },
            label = { Text("앱 찾기") },
        )
        TextButton(onClick = { onEvent(HomeEvent.SortClicked) }) {
            Text(if (state.descending) "역순" else "이름순")
        }
        when {
            state.loading -> Text("불러오는 중...")
            state.error != null -> Button(onClick = { onEvent(HomeEvent.RetryClicked) }) {
                Text("${state.error}. 다시 시도")
            }
            else -> AppList(state.visibleApps, onClick = { onEvent(HomeEvent.AppClicked(it)) })
        }
    }
}

@Composable
fun AppList(apps: List<AppItem>, onClick: (AppItem) -> Unit) {
    val context = LocalContext.current
    LazyColumn {
        items(apps, key = { it.packageName }) { app ->
            Text(
                app.label,
                Modifier.fillMaxWidth()
                    .combinedClickable(
                        onClick = { onClick(app) },
                        onLongClick = { openAppInfo(context, app) },
                    )
                    .padding(vertical = 12.dp),
            )
        }
    }
}
