#!/usr/bin/env bash
# claudemon 훅 설치 스크립트
# CLAUDEMON_HOME_DIR 기반으로 notify.sh 배포 및 ~/.claude/settings.json 등록

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SETTINGS="${HOME}/.claude/settings.json"

# ── 1. CLAUDEMON_HOME_DIR 결정 ────────────────────────────────────────────────

_workspace="${CLAUDEMON_WORKSPACE_NAME:-}"
if [ -z "$_workspace" ] || [ "$_workspace" = "claudemon" ]; then
  _dir_name=".claudemon"
else
  _dir_name=".claudemon-$(echo "$_workspace" | tr '[:upper:]' '[:lower:]' \
    | tr -cs 'a-z0-9-' '-' | sed 's/-$//' | cut -c1-32)"
fi

CLAUDEMON_HOME="${CLAUDEMON_HOME_DIR:-${HOME}/${_dir_name}}"
HOOKS_DEST="${CLAUDEMON_HOME}/hooks"

echo "CLAUDEMON_HOME_DIR : ${CLAUDEMON_HOME}"
echo "hooks 설치 위치    : ${HOOKS_DEST}"
echo ""

# ── 2. 의존성 확인 ───────────────────────────────────────────────────────────

if ! command -v jq &> /dev/null; then
  echo "❌ jq 가 필요합니다: brew install jq"
  exit 1
fi

# ── 3. notify.sh 배포 ────────────────────────────────────────────────────────

mkdir -p "${HOOKS_DEST}"
cp "${SCRIPT_DIR}/notify.sh" "${HOOKS_DEST}/notify.sh"
chmod +x "${HOOKS_DEST}/notify.sh"
echo "✅ notify.sh → ${HOOKS_DEST}/notify.sh"

# ── 4. settings.json 훅 등록 ─────────────────────────────────────────────────
# - 기존 훅 보존: HOOKS_DEST 경로 포함 항목만 claudemon 것으로 식별·교체
# - 다른 도구 훅은 건드리지 않음

EVENTS='["PreToolUse","PostToolUse","PostToolUseFailure","UserPromptSubmit",
         "Stop","StopFailure","SubagentStart","SubagentStop","PreCompact","PostCompact",
         "PermissionRequest","PermissionDenied","Notification",
         "Elicitation","ElicitationResult","InstructionsLoaded",
         "TeammateIdle","WorktreeCreate","WorktreeRemove","CwdChanged","FileChanged"]'

NOTIFY_CMD='[ -n "$CLAUDEMON_HOME_DIR" ] && [ -x "$CLAUDEMON_HOME_DIR/hooks/notify.sh" ]'\
' && "$CLAUDEMON_HOME_DIR/hooks/notify.sh"'

[ -f "${SETTINGS}" ] || { mkdir -p "$(dirname "${SETTINGS}")"; echo '{}' > "${SETTINGS}"; }

jq --arg cmd "${NOTIFY_CMD}" \
   --argjson events "${EVENTS}" '
  reduce $events[] as $e (
    .;
    .hooks[$e] = (
      [(.hooks[$e] // [])[] |
        select((.hooks // [])[0].command | contains("CLAUDEMON_HOME_DIR") | not)
      ] +
      [{"matcher":"","hooks":[{"type":"command","command":($cmd + " " + $e + " || true")}]}]
    )
  )
' "${SETTINGS}" > "${SETTINGS}.tmp"
mv "${SETTINGS}.tmp" "${SETTINGS}"
echo "✅ settings.json → ${SETTINGS}"

# ── 5. shell profile 에 CLAUDEMON_HOME_DIR export 등록 ───────────────────────
# .zshrc  → interactive shell (터미널)
# .zshenv → 모든 zsh 호출 포함 (Claude Code hooks 등 non-interactive shell)
# 두 곳 모두 등록해야 hooks 에서 환경변수가 확장됨

EXPORT_LINE="export CLAUDEMON_HOME_DIR=\"${CLAUDEMON_HOME}\""
EXPORT_MARKER="# claudemon: CLAUDEMON_HOME_DIR"

_register_profile() {
  local profile="$1"
  if grep -q "${EXPORT_MARKER}" "${profile}" 2>/dev/null; then
    sed -i '' "s|^export CLAUDEMON_HOME_DIR=.*|${EXPORT_LINE}|" "${profile}"
    echo "✅ ${profile} (업데이트)"
  else
    printf '\n%s\n%s\n' "${EXPORT_MARKER}" "${EXPORT_LINE}" >> "${profile}"
    echo "✅ ${profile} (신규 추가)"
  fi
}

# zshenv — non-interactive shell (hooks) 용
_register_profile "${HOME}/.zshenv"

# zshrc / bashrc — interactive terminal 용
if   [ -f "${HOME}/.zshrc" ];  then _register_profile "${HOME}/.zshrc"
elif [ -f "${HOME}/.bashrc" ]; then _register_profile "${HOME}/.bashrc"
fi

echo ""
echo "──────────────────────────────────────────────"
echo "  source ~/.zshenv   # 즉시 적용"
echo "  mvn spring-boot:run"
echo "  claude"
echo "──────────────────────────────────────────────"
