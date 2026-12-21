#!/usr/bin/env bash
# Pre-commit checks for Tusu: static rule greps, then format, compile and tests.
# Usage: verify.sh [--static] [--android]
set -uo pipefail

cd "$(git rev-parse --show-toplevel)" || exit 2

static_only=false
android=false
for arg in "$@"; do
  case "$arg" in
    --static) static_only=true ;;
    --android) android=true ;;
    *) echo "unknown option: $arg" >&2; exit 2 ;;
  esac
done

SRC=app/shared/src
PKG=kotlin/vn/id/tozydev/tusu
MAIN_DIRS=("$SRC/commonMain" "$SRC/androidMain" "$SRC/jvmMain" app/androidApp/src)
failed=0

report() { # title, matches
  if [[ -n "$2" ]]; then
    echo "✗ $1"
    echo "$2" | sed 's/^/    /'
    failed=1
  fi
}

existing_main_dirs=()
for d in "${MAIN_DIRS[@]}"; do [[ -d "$d" ]] && existing_main_dirs+=("$d"); done

# grep Kotlin files, dropping matches on comment lines (`//`, `*`, `/**`).
kt() { grep -rn --include='*.kt' "$@" 2>/dev/null | grep -vE '^[^:]+:[0-9]+:\s*(//|\*|/\*)'; }
# The TODO check must look inside comments, so it greps without that filter.
kt_all() { grep -rn --include='*.kt' "$@" 2>/dev/null; }

report "TODO without an issue id (use // TODO(TZ-n): ...)" \
  "$(kt_all -E '\bTODO\b' "$SRC" app/androidApp/src | grep -v 'TODO(TZ-[0-9]\+)')"

report "!! in production code" \
  "$(kt -F '!!' "${existing_main_dirs[@]}")"

report "java.util.UUID (use kotlin.uuid.Uuid)" \
  "$(kt -E 'java\.util\.UUID' "$SRC" app/androidApp/src)"

report "kotlinx-datetime Instant/Clock (use kotlin.time)" \
  "$(kt -E 'import kotlinx\.datetime\.(Instant|Clock)\b' "$SRC" app/androidApp/src)"

report "Android API in commonMain" \
  "$(kt -E '^import (android\.|androidx\.(core|activity|work|appcompat|fragment)\.)' "$SRC/commonMain")"

report "bare runCatching (catch specific exceptions at the boundary and map to Result)" \
  "$(kt -E '\brunCatching\b' "${existing_main_dirs[@]}")"

domain_dir="$SRC/commonMain/$PKG/domain"
if [[ -d "$domain_dir" ]]; then
  report "domain imports data or ui" \
    "$(kt -E '^import vn\.id\.tozydev\.tusu\.(data|ui)\.' "$domain_dir")"
fi

cross=""
ui_root="$SRC/commonMain/$PKG/ui"
if [[ -d "$ui_root" ]]; then
  for dir in "$ui_root"/*/; do
    [[ -d "$dir" ]] || continue
    name=$(basename "$dir")
    [[ "$name" == "navigation" ]] && continue
    hits=$(kt -E '^import vn\.id\.tozydev\.tusu\.ui\.' "$dir" \
      | grep -vE "ui\.(navigation|$name)\.")
    [[ -n "$hits" ]] && cross+="$hits"$'\n'
  done
fi
report "ui feature packages importing each other (navigate through AppRoute)" "${cross%$'\n'}"

if [[ $failed -eq 0 ]]; then
  echo "✓ static checks"
else
  echo
  echo "Static checks failed."
fi

$static_only && exit $failed

tasks=(ktfmtFormat :app:shared:compileKotlinJvm :app:shared:allTests)
$android && tasks+=(:app:androidApp:assembleDebug)

echo "→ ./gradlew ${tasks[*]}"
if ./gradlew -q --console=plain "${tasks[@]}"; then
  echo "✓ gradle"
else
  echo "✗ gradle failed (rerun the failing task without -q to debug)"
  failed=1
fi

if ! git diff --quiet; then
  echo "note: ktfmtFormat or the build changed files; review 'git diff' before committing."
fi

exit $failed
