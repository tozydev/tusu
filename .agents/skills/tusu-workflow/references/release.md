# Releases

Versions are CalVer `YYYY.M.MICRO[-preview]`, stored as `version` in `gradle.properties`.

- `versionCode` is derived as `YY MM MICRO 00`, so **MICRO is at most 99** per month.
- Never edit `version` by hand; the release workflow bumps it and commits the change.

## Cutting a release

The `Release` workflow (`.github/workflows/release.yml`) is `workflow_dispatch` only. It runs
`tozydev/gh-actions/calver-release`, which bumps `gradle.properties`, tags, and then calls the shared
Gradle build to produce the APK.

```bash
gh workflow run release.yml                                    # stable release
gh workflow run release.yml -f modifier=-preview -f prerelease=true   # preview build
gh run watch                                                   # follow it
```

Before triggering:

1. `main` is green on the `Build` workflow (`gh run list --workflow build.yml --limit 1`).
2. Nothing uncommitted or unpushed.
3. The user confirmed the release and whether it is a preview — triggering publishes a tag and a
   GitHub release, which is outward-facing.

Afterwards, pull `main` so the local copy has the version-bump commit.
