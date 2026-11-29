---
name: tusu-workflow
description: How work on Tusu moves from request to commit - Linear issue lifecycle (TOZY-n), definition of done, Conventional Commits, TODO ids, deferred work, the pre-commit verify script, and CalVer releases. Use when starting or finishing a Linear issue, before every commit, when cutting or deferring scope, or when asked to release.
---

# Tusu workflow

## Where the work comes from

| Source                                       | Linear                                                  | Commit suffix |
|----------------------------------------------|---------------------------------------------------------|---------------|
| A Linear issue (`TOZY-n`)                    | Follow the full lifecycle below                         | `(TOZY-n)`    |
| A direct request in chat with no issue named | Create no issue; just do the work                       | none          |

All work is committed straight to `main`; never create a branch, even when the issue has a
`gitBranchName`.

## Issue lifecycle

1. **Read everything first:** the issue, its parent, its sub-issues and all comments (`list_comments`
   — `get_issue` does not include them). The issue's **"Xong khi"** line is the definition of
   done; quote it back to yourself before coding.
2. Move the issue to **In Progress** when coding starts.
3. Work in small commits (see below). Run the verify script before each one.
4. When code is done and pushed, move to **In Review**. Move to **Done** only once CI is green.
5. Before reporting done, check every clause of "Xong khi" against what was built. Anything not met
   is either finished now or deferred (next section) — never silently dropped.

## Nothing gets lost

- **Deferred or cut work** → a new issue (or an existing later one) with the `Hoãn` label and a
  comment on the original issue saying what moved and why.
- **Deviation from the design** → `Lệch design` label plus a comment explaining the deviation.
- **New bugs or ideas found on the way** → a Backlog issue right away (check `list_issues` for a
  duplicate first).
- **TODOs always carry an issue id:** `// TODO(TOZY-123): description`. No bare `TODO`; if no
  issue fits, create a Backlog issue first.
- Hide unfinished features in the UI; never ship a control that does nothing.

Planning and progress live only in Linear. Never add progress files, plans or design docs to the
repo; documentation goes to Linear documents or Claude artifacts.

## Commits

Conventional Commits in English, scoped by feature, ending with the issue id when there is one:

```
feat(composer): auto-save after 500 ms (TOZY-123)
fix(search): fold đ before matching (TOZY-140)
refactor(backup): move export and import out of the repository (TOZY-155)
docs(agents): describe the skill set
```

Scopes in use: `composer`, `timeline`, `calendar`, `media`, `viewer`, `entry`, `search`, `labels`,
`trash`, `settings`, `lock`, `onboarding`, `pin`, `backup`, `db`, `ui`, `text`, `build`, `agents`.
One logical change per commit; a refactor and a feature go in separate commits.

## Before every commit

Run the verify script from the repo root (Git Bash on Windows):

```bash
bash .claude/skills/tusu-workflow/scripts/verify.sh            # static checks + format + compile + tests
bash .claude/skills/tusu-workflow/scripts/verify.sh --android  # also assembleDebug (androidMain touched)
bash .claude/skills/tusu-workflow/scripts/verify.sh --static   # static checks only, no Gradle
```

It runs `ktfmtFormat`, `:app:shared:compileKotlinJvm`, `:app:shared:allTests`, and greps for rule
violations (bare TODO, `!!`, `java.util.UUID`, kotlinx `Instant`/`Clock`, Android imports in
`commonMain`, cross-feature imports, `domain` importing `data`/`ui`, `runCatching`). CI runs
`ktfmtCheck allTests :server:test :app:androidApp:assembleDebug`, so the script mirrors it.

If the change renames, moves or replaces something AGENTS.md or a skill mentions, or adds a
convention, update the instructions too (`tusu-skill-maintenance`) and run its `check-skills.sh`.

Fix what it reports; do not commit around it. If a check is a false positive, say so in the
report rather than editing the script to hide it.

## Gradle

Prefer targeted tasks: `./gradlew -q --console=plain <task>` (drop the flags to debug a build).

| Task                            | Purpose                     |
|---------------------------------|-----------------------------|
| `:app:shared:compileKotlinJvm`  | Compile shared code quickly |
| `:app:shared:allTests`          | Run all shared tests        |
| `:app:shared:jvmTest --tests 'vn.id.tozydev.tusu.data.repository.LabelRepositoryImplTest'` | One test class |
| `:app:androidApp:assembleDebug` | Build the Android app       |
| `ktfmtFormat` / `ktfmtCheck`    | Format / check formatting   |

## Releases

Only when the user asks. See [references/release.md](references/release.md).
