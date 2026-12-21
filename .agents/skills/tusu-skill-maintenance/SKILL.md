---
name: tusu-skill-maintenance
description: Keeps Tusu's agent instructions (AGENTS.md and the tusu-* skills in .agents/skills) true to the code - which skill owns which area, what to update after a rename, move, new pattern or changed rule, how AGENTS.md and skills split the content, writing rules for skills, and the check-skills.sh audit. Use when a change renames or moves code, adds or changes a convention, library, workflow or domain rule, when a skill gave wrong or stale guidance, when the user states a new project-wide rule, or when asked to review or audit the skills.
---

# Maintaining Tusu's agent instructions

The instructions are part of the code: a change that makes them wrong is not finished until they are fixed, in the same commit or the one right after it.

## Who owns what

| Area changed | Update |
|---|---|
| Linear workflow (`TZ-n`), commits, branches, CI, `verify.sh`, release | `tusu-workflow` |
| Packages, layers, DI, navigation, `core/` platform code, libraries | `tusu-architecture` (+ `references/packages.md`) |
| Naming, style, strings, KDoc, logging, context parameters, enums | `tusu-conventions` |
| Models, business rules, Vietnamese terms | `tusu-domain` (+ `references/rules.md`) |
| Tables, DAOs, SQL, migrations, settings storage, backup | `tusu-data` (+ `references/`) |
| `kotlin-result` (`Result`, `binding`), error types, error display | `tusu-errors` |
| Screens, MVVM/MVI, composables, previews, dialogs/modals, theme | `tusu-ui` |
| Test strategy (minimal, no mocks/UI tests), Kotest, Room tests | `tusu-testing` |
| The skills themselves | this skill |

## AGENTS.md vs skills

- **AGENTS.md** is read by every agent on every task: stack, commands, IDE tools, layout, hard rules in one line each, and the skill index. No long examples or step-by-step procedures.
- **A skill** holds the detail for one area: why, patterns, real code snippets, checklists. `SKILL.md` stays under ~150 lines; longer material goes in `references/*.md`, scripts in `scripts/`.
- A rule lives in one owning skill. `AGENTS.md` may summarize it in one line; other skills point to the owner ("see `tusu-errors`") instead of restating it.
- New project-wide rules the user states in chat go here (`AGENTS.md` + owning skill), not only in personal memory.

## After a code change

1. List what the change touched: `git diff --stat HEAD~1` (or the commit range) and any renamed or deleted files.
2. Find stale mentions:
   ```bash
   grep -rn "OldName\|old/path" AGENTS.md .agents/skills
   ```
3. Update the owning skill: names, paths, snippets copied from real code, checklists. When a new pattern replaces an old one, replace the example — never keep both.
4. Add a line to the right map when adding a new feature folder, table group, error type or capability.
5. Run the audit (below) and fix everything it reports.

## When a skill was wrong

If an agent followed a skill and produced something the user rejected, or the skill contradicted the code: fix the skill first (the code is the source of truth unless the user says the code is wrong), then the work. Note the correction in the commit message.

## Writing rules for skills

- English, imperative, short. Say *why* for rules that look arbitrary.
- `description` (≤ 1024 chars) says **what** the skill covers and **"Use when …"** — name concrete triggers (file types, tasks, words in requests).
- Snippets come from real files in the repo and name them; mark anything planned or unverified as such.
- No progress notes, plans, issue status or dates in skills — tasks and tracking live in Linear (`TZ-n`).
- Adding a skill: folder `.agents/skills/tusu-<area>/`, `name` equal to the folder, a row in `AGENTS.md` and in the table above.
- Removing or merging a skill: move its content first, then delete, then update both indexes.

## Audit

```bash
bash .agents/skills/tusu-skill-maintenance/scripts/check-skills.sh
```

It checks frontmatter (`name`, `"Use when"`, length), that every skill is listed in `AGENTS.md`, that relative markdown links resolve, that backticked repo paths exist (abbreviated suffixes count), and that backticked class names with a project suffix exist in `app/`. Non-path tokens mistaken for paths go in `IGNORED_TOKENS` in the script.

The script cannot judge meaning. On a full review, also read each skill against the code it describes: rules still enforced, snippets accurate, checklists complete, nothing in `AGENTS.md` missing from its skill.

## Commit

`docs(agents): …` for `AGENTS.md` or skills, ending with the issue id when tied to one:
`docs(agents): update tusu-data for the media table split (TZ-170)`.
