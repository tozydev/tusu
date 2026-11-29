# Package map

Root package `vn.id.tozydev.tusu`, under `app/shared/src/<sourceSet>/kotlin/`.

```
app/
├── androidApp/            Entry point only: MainActivity, TusuApplication, AndroidAppGraph
└── shared/
    ├── schemas/           Exported Room schemas (one JSON per version)
    └── src/
        ├── commonMain/kotlin/vn/id/tozydev/tusu/
        │   ├── di/            AppGraph, AppBindings, DataBindings, Qualifiers
        │   ├── domain/
        │   │   ├── model/     Entry, EntryDraft, Media, Label, LabelGroup, Place, EntryFilter,
        │   │   │              AppSettings, Trash (retention), …
        │   │   ├── error/     Outcome, Raise, one sealed error per area
        │   │   ├── repository/ Repository interfaces (+ MediaFileStore)
        │   │   └── usecase/   Shared business logic only
        │   ├── data/
        │   │   ├── db/        TusuDatabase, TusuDatabaseFactory, Converters, TransactionScope,
        │   │   │              migration/, and one folder per table group
        │   │   │              (entry/, media/, label/, place/): Entity, Dao, Mapper, query rows
        │   │   ├── repository/ XxxRepositoryImpl
        │   │   ├── media/     MediaStore, MediaJobRunner
        │   │   ├── backup/    BackupPayload, BackupArchive, BackupExporter, BackupImporter,
        │   │   │              BackupMapper, EntryMarkdown
        │   │   └── sample/    Debug-only sample journal seeding
        │   ├── platform/      Interfaces: AudioRecorder, ImageCompressor, AppLock, LocationProvider,
        │   │                  MediaJobQueue, TrashPurgeScheduler, ZipArchiver, PinHasher…
        │   ├── text/          Rich text JSON ↔ plain text/markdown, diacritic folding, hashtags,
        │   │                  search highlight
        │   ├── util/          AutoSaver, SaveState, AudioLevels
        │   └── ui/
        │       ├── navigation/ AppRoute, AppNavigation, AppFrame, back-stack helpers, nav bar
        │       ├── theme/     AppTheme, Color, Shape, Typography, ThemePreview
        │       ├── format/    UiText, ErrorMessages (error → UiText), date/time formatting
        │       ├── message/   AppMessages, UiMessage, UiMessageAction, MessageHost
        │       ├── component/ Shared primitives at the root; sub-packages per area:
        │       │              datetime/ emoji/ label/ media/ pin/ place/
        │       ├── platform/  Composable expects: CameraLauncher, PhotoPickerLauncher,
        │       │              PermissionRequester, AppImageLoader (Coil), AppLocale…
        │       └── feature/   timeline/ composer/ calendar/ media/ viewer/ entry/ search/
        │                      labels/ trash/ settings/ lock/ onboarding/
        ├── androidMain/       Actuals (WorkManager, biometric, Compass…), data/db database builder
        ├── jvmMain/           Mock/no-op actuals
        ├── commonTest/        Mirrors commonMain packages; ViewModel tests, fakes, text tests
        └── jvmTest/           Room-backed tests (repositories, backup), TestDatabase, TestClock
core/                      Models and sync protocol shared by app and server (v1.1)
server/                    Ktor E2E sync server (v1.1)
```

## Placing new code

| You are adding…                         | Put it in                                         |
|-----------------------------------------|---------------------------------------------------|
| A new business type                     | `domain/model/`                                   |
| A failure the user can see              | a case in `domain/error/XxxError.kt` + `ui/format/ErrorMessages.kt` |
| A table                                 | `data/db/<group>/` (see `tusu-data`)              |
| Pure text processing                    | `text/`                                           |
| A screen                                | `ui/feature/<name>/` (see `tusu-ui`)              |
| A composable used by one feature        | `ui/feature/<name>/component/`                    |
| A composable used by two features       | `ui/component/` (or its area sub-package)         |
| A ViewModel part (when a VM does a lot) | `ui/feature/<name>/session/`                      |
| OS access                               | `platform/` interface + `androidMain`/`jvmMain`   |
