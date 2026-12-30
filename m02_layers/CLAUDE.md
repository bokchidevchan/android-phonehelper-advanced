# 내 폰 도우미

설치된 앱 목록을 보여 주는 안드로이드 앱 (Kotlin, Compose, Hilt, MVI)

## 코드 규칙
- 화면 상태는 `HomeState` 한 곳에 둔다. Composable 안에 `remember`로 화면 상태를 만들지 않는다.
- 화면에서 일어난 일은 `HomeEvent`에 더하고 `onEvent`에서 처리한다. ViewModel에 public 함수를 새로 만들지 않는다.
- 다른 값에서 계산할 수 있는 값은 상태에 저장하지 않는다. `visibleApps`처럼 계산한다.
- 라이브러리를 새로 넣지 않는다.

## 폴더(레이어) 규칙
- `ui`: 화면과 ViewModel. `domain`만 부르고 `data`는 부르지 않는다.
- `domain`: 데이터 클래스, 저장소 인터페이스, 계산 함수. `android`, `androidx`를 import하지 않는다.
- `data`: 저장소 구현. `domain`의 인터페이스를 구현한다. `ui`를 부르지 않는다.
- `di`: 인터페이스와 구현을 연결하는 Hilt 모듈만 둔다.

## 확인
- 코드를 고친 뒤 `./gradlew testDebugUnitTest`를 돌리고 결과를 알린다. (Windows PowerShell은 `.\gradlew testDebugUnitTest`)
