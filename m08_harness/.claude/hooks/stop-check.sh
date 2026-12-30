#!/bin/bash
# Claude Code가 끝내려고 할 때 돕니다. exit 2면 끝내지 못하고, stderr에 쓴 글을 읽고 다시 일합니다
input=$(cat)
# 이미 한 번 돌려보낸 뒤라면 통과시킵니다(끝없이 도는 것 방지)
echo "$input" | grep -qE '"stop_hook_active": *true' && exit 0
# 코드를 안 고친 대화(질문만 한 경우)는 검사하지 않습니다
cd "$CLAUDE_PROJECT_DIR" || exit 0
changed="$(git diff --name-only -- app; git ls-files --others --exclude-standard -- app)"   # 마지막 git add 뒤에 바뀐 것
if git rev-parse --git-dir > /dev/null 2>&1 && [ -z "$changed" ]; then exit 0; fi

if ! result=$(bash scripts/harness.sh); then
  echo "$result" >&2
  echo "하네스 실패. 앱 코드를 고친 뒤 끝내세요. 테스트 파일은 고치지 마세요" >&2
  exit 2
fi
