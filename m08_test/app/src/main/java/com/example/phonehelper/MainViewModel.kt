package com.example.phonehelper

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    private val favorites: FavoritesRepository,
    settings: SettingsRepository,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    private val _state = MutableStateFlow(HomeState(query = savedState[KEY_QUERY] ?: ""))
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        load()
        viewModelScope.launch {
            favorites.favorites.collect { set -> _state.update { it.copy(favorites = set) } }
        }
        viewModelScope.launch {
            settings.favoritesFirst.collect { on -> _state.update { it.copy(favoritesFirst = on) } }
        }
    }

    // 화면이 ViewModel에 말을 거는 입구는 이 함수 하나입니다
    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.QueryChanged -> {
                savedState[KEY_QUERY] = event.query  // 프로세스가 죽어도 남는 곳에 같이 적어 둡니다
                _state.update { it.copy(query = event.query) }
            }
            HomeEvent.SortClicked -> _state.update { it.copy(descending = !it.descending) }
            HomeEvent.RetryClicked -> load()
            is HomeEvent.AppClicked -> _effects.trySend(HomeEffect.OpenDetail(event.app.packageName))
            is HomeEvent.FavoriteClicked -> toggleFavorite(event.app)
        }
    }

    private fun toggleFavorite(app: AppItem) {
        val now = app.packageName in _state.value.favorites
        // 화면 상태는 직접 안 고칩니다. Room에 쓰면 favorites Flow가 새 값을 보내 줍니다
        viewModelScope.launch { favorites.setFavorite(app.packageName, !now) }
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

    private companion object { const val KEY_QUERY = "query" }
}
