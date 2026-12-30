package com.example.phonehelper

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
) : ViewModel() {
    val favoritesFirst: StateFlow<Boolean> = settings.favoritesFirst
        // 화면이 보는 동안만 모으고, 화면 회전은 5초 안에 끝나므로 끊지 않습니다
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun setFavoritesFirst(value: Boolean) {
        viewModelScope.launch { settings.setFavoritesFirst(value) }
    }
}

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenStatus: () -> Unit,
    vm: SettingsViewModel = hiltViewModel(),
) {
    val favoritesFirst by vm.favoritesFirst.collectAsStateWithLifecycle()
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        TextButton(onClick = onBack) { Text("뒤로") }
        Text("설정", style = MaterialTheme.typography.headlineSmall)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("즐겨찾기를 위로", Modifier.weight(1f))
            Switch(checked = favoritesFirst, onCheckedChange = vm::setFavoritesFirst)
        }
        TextButton(onClick = onOpenStatus) { Text("기기 상태") }
        TextButton(onClick = {
            context.startActivity(Intent(context, LabActivity::class.java))
        }) { Text("진단 실습") }
    }
}
