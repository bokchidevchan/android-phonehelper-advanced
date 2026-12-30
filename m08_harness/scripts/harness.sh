#!/bin/bash
# 사용: ./scripts/harness.sh        단위 테스트와 빌드
#       ./scripts/harness.sh ui     에뮬레이터 테스트까지
cd "$(dirname "$0")/.." || exit 1
if [ -z "$JAVA_HOME" ] && [ -d "/Applications/Android Studio.app/Contents/jbr/Contents/Home" ]; then
  export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
fi
mkdir -p build
log="build/harness.log"
tasks="testDebugUnitTest assembleDebug"
[ "$1" = "ui" ] && tasks="$tasks connectedDebugAndroidTest"

if bash ./gradlew $tasks --console=plain > "$log" 2>&1; then
  echo "HARNESS PASS ($tasks)"
else
  echo "HARNESS FAIL. log: $log"
  grep -E "^e: |FAILED|Error: |Exception: |expected:|went wrong|SDK location|JAVA_HOME|Could not |No connected devices" "$log" | head -20
  exit 1
fi
