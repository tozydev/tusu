---
name: tusu-workflow
description: How work on Tusu moves from request to commit - Linear issue lifecycle (TZ-n), Conventional Commits, TODO ids, deferred work, the pre-commit verify script, and CalVer releases. Use when starting or finishing a Linear issue, before every commit, when cutting or deferring scope, or when asked to release.
---

# Tusu workflow

## Where work comes from

| Source | Linear | Commit suffix |
|---|---|---|
| Linear issue (`TZ-n`) | Follow the lifecycle below | `(TZ-n)` |
| Direct chat request (no issue) | Create no issue; just do the work | none |

Commit small changes straight to `main`. For large features or multi-step refactors, create a branch (use the issue's `gitBranchName` when available) and merge back to `main` when ready.

## Issue lifecycle

1. **Read context first:** the issue, parent, sub-issues and all comments before coding.
2. Move the issue to **In Progress** when coding starts.
3. Commit small logical changes after running `verify.sh`.
4. Push and move to **In Review**; move to **Done** only once CI is green.
5. Verify the issue requirements are met before reporting done — defer anything cut to a follow-up issue, never silently drop it.

## Tracking & documentation

- **Deferred or cut work:** create or link a follow-up issue and comment on the original issue explaining what moved and why.
- **New bugs or ideas:** open a Backlog issue right away (check for duplicates first).
- **TODOs:** `// TODO(TZ-123): description` only — no bare `TODO`.
- **Unfinished UI:** hide unfinished features; never ship a control that does nothing.
- **Where things live:** tasks and planning live in Linear (`TZ-n`); project documentation lives directly in `AGENTS.md` and `.agents/skills/` — never add standalone progress or plan files to the repo.

## Commits

Conventional Commits in English, scoped by feature, ending with `(TZ-n)` when tied to an issue:

```
feat(composer): auto-save after 500 ms (TZ-123)
fix(search): fold đ before matching (TZ-140)
refactor(backup): extract export and import from repository (TZ-155)
docs(agents): rewrite workflow skill
```

Scopes: `composer`, `timeline`, `calendar`, `media`, `viewer`, `entry`, `search`, `labels`, `trash`, `settings`, `lock`, `onboarding`, `pin`, `backup`, `db`, `ui`, `text`, `build`, `agents`.
One logical change per commit; keep refactors and features in separate commits.

## Before every commit

Run from the repo root (Git Bash on Windows):

```bash
bash .agents/skills/tusu-workflow/scripts/verify.sh            # static checks + format + compile + tests
bash .agents/skills/tusu-workflow/scripts/verify.sh --android  # also assembleDebug (when androidMain touched)
bash .agents/skills/tusu-workflow/scripts/verify.sh --static   # static checks only, no Gradle
```

It runs `ktfmtFormat`, `:app:shared:compileKotlinJvm`, `:app:shared:allTests`, and static rule greps (bare `TODO`, `!!`, `java.util.UUID`, kotlinx `Instant`/`Clock`, Android imports in `commonMain`, cross-feature imports, `domain` importing `data`/`ui`, `runCatching`). CI (`.github/workflows/build.yml`) runs `ktfmtCheck allTests :app:androidApp:assembleDebug`.

If the change renames, moves or replaces anything `AGENTS.md` or a skill mentions, or adds a convention, update the instructions (`tusu-skill-maintenance`) and run `check-skills.sh`.

Fix what the script reports; do not commit around it. If a check is a false positive, report it rather than editing the script to hide it.

## Gradle

Prefer targeted tasks with `./gradlew -q --console=plain <task>` (drop flags to debug):

| Task | Purpose |
|---|---|
| `:app:shared:compileKotlinJvm` | Compile shared code quickly |
| `:app:shared:allTests` | Run all shared tests |
| `:app:shared:jvmTest --tests '<fqcn>'` | Run one JVM test class |
| `:app:androidApp:assembleDebug` | Build the Android debug APK |
| `ktfmtFormat` / `ktfmtCheck` | Format / check formatting |

## Releases

Only when the user asks. See [references/release.md](references/release.md).
