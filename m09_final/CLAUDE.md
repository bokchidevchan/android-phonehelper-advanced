# 내 폰 도우미

설치된 앱 목록을 보여 주는 안드로이드 앱 (Kotlin, Compose, Hilt, MVI)

## 코드 규칙
- 화면 상태는 `HomeState` 한 곳에 둔다. Composable 안에 `remember`로 화면 상태를 만들지 않는다.
- 화면에서 일어난 일은 `HomeEvent`에 더하고 `onEvent`에서 처리한다. ViewModel에 public 함수를 새로 만들지 않는다.
- 다른 값에서 계산할 수 있는 값은 상태에 저장하지 않는다. `visibleApps`처럼 계산한다.
- 리스너, 리시버, 서비스 연결은 등록하는 코드 옆에 해제하는 코드를 둔다. 해제는 화면이 끝나는 이유와 상관없이 돌아야 한다.
- 라이브러리를 새로 넣지 않는다.

## 확인
- 코드를 고친 뒤 하네스를 돌린다. Windows는 `powershell -ExecutionPolicy Bypass -File scripts/harness.ps1`, macOS와 Linux는 `./scripts/harness.sh`
- 테스트가 실패하면 앱 코드를 고친다. 통과시키려고 `src/test`, `src/androidTest`의 파일을 고치거나 지우지 않는다. 테스트가 틀렸다고 생각하면 고치지 말고 이유를 말한다.
