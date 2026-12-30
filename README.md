# 심화 과정 예제 코드: 내 폰 도우미

설치된 앱 목록에 검색, 즐겨찾기, 백그라운드 재생, 프로세스 간 통신을 차례로 더하는 앱입니다. 폴더 하나가 Android Studio에서 바로 열리는 프로젝트 하나이고, 앞 폴더의 완성 코드가 다음 폴더의 시작 코드입니다. `m02_layers`만 곁가지이고, `m03_navigation`은 `m02_practice_answer`에서 이어집니다.

| 날 | 모듈 | 폴더 | 더해진 것 |
|---|---|---|---|
| 1일차 | 시작 | `m00_start` | 사전 학습 자료의 예제와 같은 MVVM 앱 |
| 1일차 | M1 | `m01_mvi` | State, Event, Effect로 상태를 한 곳에 |
| 1일차 | M2 | `m02_hilt` | Hilt로 저장소 주입 |
| 1일차 | M1~M2 실습 | `m02_practice_start`, `m02_practice_answer` | `CLAUDE.md` 규칙, 정렬 방향 바꾸기 |
| 1일차 | 레이어 분리 | `m02_layers` | 같은 앱을 `ui`, `domain`, `data`, `di` 폴더로. 방향을 검사하는 `LayerTest` |
| 1일차 | M3 | `m03_navigation` | 앱 상세, 설정 화면 |
| 1~2일차 | M4 | `m04_room_datastore` | 즐겨찾기(Room), 설정(DataStore), 검색어 복구 |
| 2일차 | M5 | `m05_media3` | 백그라운드 재생, 미니 플레이어 |
| 2일차 | M5 실습 | `m05_practice_review`, `m05_practice_answer` | "다음" 버튼 코드 검토 |
| 2일차 | M6 | `m06_ipc` | AIDL 서비스, ContentProvider, 브로드캐스트. `app`과 `viewer` 두 앱 |
| 3일차 | M7 | `m07_debug_start`, `m07_debug_answer` | 멈춤, 누수, 불필요한 다시 그리기 |
| 3일차 | M8 | `m08_test`, `m08_harness` | 테스트, 검사 스크립트, 끝내기 훅 |
| 3일차 | M9 | `m09_final` | CI 구성, 리뷰 체크리스트 |

`m09_final/.github`의 CI 구성은 `m09_final` 폴더 하나를 저장소로 올렸을 때 돕니다. 하위 폴더로 들어 있으면 돌지 않습니다.

## 여는 법

1. 압축을 풀거나 저장소를 받아 짧은 경로(예: `C:\work`)에 둡니다. 경로가 길거나 한글이 섞이면 Windows에서 빌드가 실패할 수 있습니다.
2. Android Studio에서 File > Open으로 모듈 폴더 하나를 엽니다(이 README가 있는 폴더가 아니라 `m01_mvi` 같은 폴더).
3. Gradle Sync가 끝나면 Run을 누릅니다. 처음 여는 폴더는 라이브러리를 받느라 몇 분 걸립니다. 터미널과 Claude Code로만 쓸 폴더도 한 번은 Android Studio로 엽니다. 이때 SDK 위치를 적은 `local.properties`가 만들어집니다.
4. 터미널에서 돌릴 때는 그 폴더에서 `.\gradlew testDebugUnitTest`(Windows), `./gradlew testDebugUnitTest`(macOS)를 씁니다. `JAVA_HOME is not set`이 나오면 PowerShell에서 `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"`를 먼저 입력합니다.
5. Claude Code로 고치기 전에 Android Studio의 Project 창에서 `app` 폴더를 우클릭하고 Local History > Put Label로 표시를 남깁니다. 나중에 Local History > Show History에서 그 뒤에 바뀐 파일과 줄을 보고 되돌릴 수 있습니다.

모든 폴더의 앱 ID가 같아서, 다른 폴더를 Run 하면 앞에 설치한 앱을 덮어씁니다. 설치가 안 되거나 즐겨찾기 표가 맞지 않으면 에뮬레이터에서 앱을 지우고 다시 Run 합니다.

## Claude Code로 하는 것

- 수업에서 넣는 문장은 [`PROMPTS.md`](PROMPTS.md)에 시간별로 모아 두었습니다. 넣을 폴더와, 코드를 고치는 문장인지도 적혀 있습니다.
- 코드 규칙은 폴더마다 있는 `CLAUDE.md`에 있습니다. `m00_start`, `m01_mvi`, `m02_hilt`에는 일부러 넣지 않았습니다. 1일차 13시에 규칙이 없을 때와 있을 때를 비교합니다.
- 요구사항은 `m05_media3`부터 `docs/player-spec.md`에, 리뷰 기준은 `m09_final`의 `docs/review-checklist.md`에 있습니다.

## 버전

compileSdk 36, minSdk 26, AGP 8.13.2, Gradle 9.3.1, Kotlin 2.3.0, JDK 21(Android Studio에 든 것). 나머지 라이브러리 버전은 폴더마다 `gradle/libs.versions.toml`에 있습니다.

`m06_ipc`부터는 `app`과 `viewer`를 둘 다 설치합니다. 권한을 `app`이 만들기 때문에 `app`을 먼저 설치합니다.

`app/src/main/res/raw`의 음악 세 곡은 이 예제를 위해 직접 합성한 소리입니다.

## 하네스와 끝내기 훅 (`m08_harness`, `m09_final`)

- 하네스 실행: `powershell -ExecutionPolicy Bypass -File scripts/harness.ps1`(Windows), `bash scripts/harness.sh`(macOS). 뒤에 `ui`를 붙이면 에뮬레이터 테스트까지 돕니다.
- 하네스가 고장을 잡는지 시험할 때는 `docs/break-it.md`의 표를 씁니다.
- 끝내기 훅은 꺼져 있습니다. 켤 때는 `.claude` 폴더의 예시 파일을 `settings.json`으로 복사하고 Claude Code를 새로 켭니다. 끌 때는 `settings.json`의 이름을 바꿉니다.
  - Windows: `Copy-Item .claude\settings.windows-example.json .claude\settings.json`
  - macOS: `cp .claude/settings.mac-example.json .claude/settings.json`
- 훅은 마지막 `HARNESS PASS` 뒤에 `app/src`에서 바뀐 것이 있을 때만 검사합니다.
- 받은 프로젝트에 `.claude/settings.json`이 이미 있으면 훅이 어떤 명령을 실행하는지 먼저 읽습니다.

화면 테스트(`connectedDebugAndroidTest`)는 언어가 영어인 에뮬레이터 기준입니다.

## 외부 구성요소

- `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`는 Gradle 9.3.1의 공식 파일이고 Apache License 2.0을 따릅니다(https://www.apache.org/licenses/LICENSE-2.0).
- AndroidX, Hilt, Kotlin, LeakCanary, JUnit 같은 라이브러리는 이 저장소에 들어 있지 않습니다. 빌드할 때 Google Maven과 Maven Central에서 받고, 각 라이브러리의 라이선스를 따릅니다.

## 사용 조건

수강생의 학습용으로 공개한 코드입니다. 허락 없이 재배포하거나 다른 강의, 교재, 상업적 용도로 쓸 수 없습니다. 자세한 내용은 `LICENSE`에 있습니다.
