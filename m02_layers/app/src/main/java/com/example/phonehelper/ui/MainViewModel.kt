package com.example.phonehelper.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phonehelper.domain.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: AppRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init { load() }

    // 화면이 ViewModel에 말을 거는 입구는 이 함수 하나입니다
    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.QueryChanged -> _state.update { it.copy(query = event.query) }
            HomeEvent.SortClicked -> _state.update { it.copy(descending = !it.descending) }
            HomeEvent.RetryClicked -> load()
            is HomeEvent.AppClicked -> _effects.trySend(HomeEffect.OpenApp(event.app))
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val apps = repository.load()
                _state.update { it.copy(loading = false, apps = apps) }
            } catch (e: CancellationException) {
                throw e  // 취소는 오류가 아니므로 그대로 넘깁니다
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message ?: "불러오기 실패") }
            }
        }
    }
}
