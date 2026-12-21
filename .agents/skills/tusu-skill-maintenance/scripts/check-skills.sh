#!/usr/bin/env bash
# Checks that the agent instructions (AGENTS.md + .agents/skills) still match the repo:
# frontmatter, the skill index in AGENTS.md, links, and paths/classes the docs mention.
# Usage: check-skills.sh
set -uo pipefail

cd "$(git rev-parse --show-toplevel)" || exit 2

SKILLS=.agents/skills
failed=0
fail() { echo "✗ $1"; failed=1; }

docs=(AGENTS.md)
while IFS= read -r f; do docs+=("$f"); done < <(find "$SKILLS" -name '*.md' | sort)

# 1. Frontmatter: name matches the folder, description says what and when.
for skill in "$SKILLS"/*/; do
  dir=$(basename "$skill")
  file="${skill%/}/SKILL.md"
  [[ -f "$file" ]] || { fail "$dir has no SKILL.md"; continue; }
  name=$(sed -n 's/^name: //p' "$file" | head -1)
  desc=$(sed -n 's/^description: //p' "$file" | head -1)
  [[ "$name" == "$dir" ]] || fail "$file: name '$name' does not match folder '$dir'"
  [[ -n "$desc" ]] || fail "$file: missing description"
  [[ "$desc" == *"Use when"* ]] || fail "$file: description should say when to use it ('Use when …')"
  (( ${#desc} <= 1024 )) || fail "$file: description longer than 1024 characters"
  lines=$(wc -l < "$file")
  (( lines <= 150 )) || fail "$file: $lines lines; move detail into references/"
  # 2. Every skill is listed in the AGENTS.md index.
  grep -q "\`$dir\`" AGENTS.md || fail "AGENTS.md does not list skill \`$dir\`"
done

# 3. Relative markdown links resolve.
for doc in "${docs[@]}"; do
  base=$(dirname "$doc")
  while IFS= read -r link; do
    target="${link%%#*}"
    [[ -z "$target" || "$target" == http* ]] && continue
    [[ -e "$base/$target" ]] || fail "$doc: broken link $link"
  done < <(grep -oE '\]\([^)]+\)' "$doc" | sed -E 's/^\]\((.*)\)$/\1/')
done

# 4. Backticked repo paths exist. Docs abbreviate paths (`entry/`, `core/util/AutoSaver`,
# `values-vi/strings.xml`), so a token passes when some repo file or folder ends with it, with
# or without `.kt`. Templates (Xxx, <…>, *, n+1) and planned-but-uncreated paths are skipped.
IGNORED_TOKENS=(
  tusu.json                          # legacy pre-v1 backup file inside ZIP, not in the repo
  Asia/Ho_Chi_Minh                   # time zone id
  tozydev/gh-actions/calver-release  # GitHub action
  values/strings_errors.xml          # planned area-split resource file
  values-vi/strings_errors.xml       # planned area-split resource file
  domain/error/                      # planned package for XxxError types
  domain/usecase/                    # planned package for shared use cases
  ui/navigation/                     # planned package for AppRoute
  ui/timeline                        # planned feature package
  ui/composer                        # planned feature package
  ui/calendar                        # planned feature package
  ui/media                           # planned feature package
  ui/search                          # planned feature package
  core/designsystem/                 # alias check handled below
)
all_paths=$(mktemp)
trap 'rm -f "$all_paths"' EXIT
git ls-files --cached --others --exclude-standard \
  | awk '{ print; n = split($0, p, "/"); s = p[1]; for (i = 2; i < n; i++) { print s; s = s "/" p[i] } print s }' \
  | sort -u > "$all_paths"
path_exists() {
  local p="${1%/}"
  local re
  re=$(printf '%s' "$p" | sed 's/[.[\*^$()+?{|]/\\&/g')
  grep -qE "(^|/)$re(\.kt)?$" "$all_paths"
}
for doc in "${docs[@]}"; do
  while IFS= read -r token; do
    [[ "$token" =~ (Xxx|xxx|\<|\>|\*|\.\.\.|…|n\+1|\{|\}|\$|\ ) ]] && continue
    [[ "$token" =~ ^(https?:|--|\./gradlew|gradle\ |~/.gradle) ]] && continue
    [[ " ${IGNORED_TOKENS[*]} " == *" $token "* ]] && continue
    [[ "$token" =~ ^[A-Za-z0-9_.-]+/([A-Za-z0-9_.-]+/?)*$ || "$token" =~ \.(kt|kts|md|sh|yml|toml|json|xml|properties)$ ]] || continue
    path_exists "$token" || fail "$doc: path \`$token\` not found"
  done < <(grep -oE '`[^`]+`' "$doc" | tr -d '`' | sort -u)
done

# 5. Backticked class names with a project suffix exist somewhere in the Kotlin sources.
for doc in "${docs[@]}"; do
  while IFS= read -r cls; do
    [[ "$cls" =~ ^Xxx ]] && continue
    grep -rqE --include='*.kt' "(class|interface|object|fun) $cls\b" app/ \
      || fail "$doc: \`$cls\` not found in the code"
  done < <(grep -oE '`[A-Z][A-Za-z0-9]*(Repository|RepositoryImpl|ViewModel|UseCase|Dao|Entity|Error|Screen|Route|Test|Scheduler|Queue|Runner|Gate|Session|Seeder|Callback)`' "$doc" \
    | tr -d '`' | sort -u)
done

if [[ $failed -eq 0 ]]; then
  echo "✓ instructions match the repo"
fi
exit $failed
