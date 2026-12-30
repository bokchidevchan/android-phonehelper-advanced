#!/bin/bash
# 사용: ./scripts/harness.sh        단위 테스트와 빌드
#       ./scripts/harness.sh ui     에뮬레이터 테스트까지
cd "$(dirname "$0")/.." || exit 1
if [ -z "$JAVA_HOME" ] && [ -d "/Applications/Android Studio.app/Contents/jbr/Contents/Home" ]; then
  export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
fi
mkdir -p build
touch build/harness.started   # 검사를 시작한 시각
log="build/harness.log"
tasks="testDebugUnitTest assembleDebug"
[ "$1" = "ui" ] && tasks="$tasks connectedDebugAndroidTest"

if bash ./gradlew $tasks --console=plain > "$log" 2>&1; then
  mv build/harness.started build/harness.pass   # 끝내기 훅이 이 시각 뒤에 바뀐 파일을 찾습니다
  echo "HARNESS PASS ($tasks)"
else
  echo "HARNESS FAIL. log: $log"
  grep -E "^e: |FAILED|Error: |Exception: |expected:|went wrong|SDK location|JAVA_HOME|Could not |No connected devices" "$log" | head -20
  exit 1
fi
