# 일부러 고장 내 보기

한 번에 하나씩 고치고 테스트를 돌립니다. 13시 실습(`m08_test`)에서는 `.\gradlew testDebugUnitTest`, 14시(`m08_harness`)에서는 하네스를 씁니다. 확인한 뒤에는 원래대로 돌려놓습니다.

| 번호 | 파일 | 원래 | 고장 | 잡는 테스트 |
|---|---|---|---|---|
| 1 | MainViewModel.kt | `setFavorite(app.packageName, !now)` | `setFavorite(app.packageName, now)` | 별을 누르면 저장되고, 다시 누르면 빠진다 (`m08_test`에서는 실습에서 만든 즐겨찾기 테스트) |
| 2 | AppFilter.kt | `ignoreCase = true` | `ignoreCase = false` | 대소문자는 무시, 그 밖에 소문자로 검색하는 테스트 3개 |
| 3 | MainViewModel.kt | `savedState[KEY_QUERY] = event.query` | 줄 지우기 | 검색어는 ViewModel을 다시 만들어도 남는다 |
| 4 | TickHub.kt | `observe` 안의 `override fun onDestroy` 줄 | 줄 지우기 | 화면이 끝나면 리스너가 남지 않는다 |
