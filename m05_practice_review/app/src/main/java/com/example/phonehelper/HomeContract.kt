package com.example.phonehelper

// 화면이 그릴 것을 한 곳에 모은 상태. 화면은 이 값만 보고 그립니다
data class HomeState(
    val loading: Boolean = true,
    val error: String? = null,
    val apps: List<AppItem> = emptyList(),
    val query: String = "",
    val descending: Boolean = false,
    val favorites: Set<String> = emptySet(),
    val favoritesFirst: Boolean = false,
) {
    // 다른 값에서 계산되는 값은 따로 저장하지 않습니다
    val visibleApps: List<AppItem>
        get() = filterApps(apps, query)
            .let { if (descending) it.reversed() else it }
            .let { list ->
                // sortedByDescending은 순서가 같은 항목의 앞뒤를 바꾸지 않습니다
                if (favoritesFirst) list.sortedByDescending { it.packageName in favorites } else list
            }
}

// 화면에서 일어날 수 있는 일 전부
sealed interface HomeEvent {
    data class QueryChanged(val query: String) : HomeEvent
    data object SortClicked : HomeEvent
    data object RetryClicked : HomeEvent
    data class AppClicked(val app: AppItem) : HomeEvent
    data class FavoriteClicked(val app: AppItem) : HomeEvent
}

// 상태로 남기지 않고 한 번만 처리할 일
sealed interface HomeEffect {
    data class OpenDetail(val packageName: String) : HomeEffect
}
