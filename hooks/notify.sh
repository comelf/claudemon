#!/usr/bin/env bash
# claudemon hook notifier
# Superset SUPERSET_HOME_DIR 패턴과 동일하게 CLAUDEMON_HOME_DIR 기반으로 동작
#
# 호출 예시 (settings.json):
#   [ -n "$CLAUDEMON_HOME_DIR" ] && [ -x "$CLAUDEMON_HOME_DIR/hooks/notify.sh" ] \
#     && "$CLAUDEMON_HOME_DIR/hooks/notify.sh" PreToolUse || true

set -euo pipefail

EVENT_TYPE="${1:-unknown}"

# $CLAUDEMON_HOME_DIR/config 에 CLAUDEMON_URL 이 있으면 우선 사용
# 없으면 환경변수 → 기본값 순으로 fallback
_config="${CLAUDEMON_HOME_DIR:-}/config"
if [ -f "$_config" ]; then
  # shellcheck source=/dev/null
  source "$_config"
fi
CLAUDEMON_URL="${CLAUDEMON_URL:-http://localhost:8080}"

# stdin 이 터미널(대화형)이면 빈 JSON, 파이프면 그대로 읽음
if [ -t 0 ]; then
  PAYLOAD='{}'
else
  PAYLOAD=$(cat)
fi

curl -sf \
  -X POST "${CLAUDEMON_URL}/hooks/${EVENT_TYPE}" \
  -H "Content-Type: application/json" \
  --connect-timeout 1 \
  --max-time 2 \
  -d "${PAYLOAD}" \
  > /dev/null 2>&1 || true
