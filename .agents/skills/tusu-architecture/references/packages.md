# Package map

Root package `vn.id.tozydev.tusu`, under `app/shared/src/<sourceSet>/kotlin/`.

```
app/
├── androidApp/              Entry point only: MainActivity, TusuApplication, AndroidAppGraph
└── shared/
    ├── schemas/             Exported Room 3 schemas (one JSON per version)
    └── src/
        ├── commonMain/kotlin/vn/id/tozydev/tusu/
        │   ├── App.kt, AppGraph.kt   Root composable and Metro graph (ViewModelGraph)
        │   ├── core/
        │   │   ├── di/               AppBindings, DataBindings, Qualifiers (@AppDir/@MediaDir/@CacheDir)
        │   │   ├── designsystem/     theme/ (AppTheme, Color), shared UI components, message/format helpers
        │   │   ├── util/             AutoSaver, SaveState and shared utilities
        │   │   └── <capability>/     Cross-cutting platform/infra interfaces (e.g. lock/, media/, text/)
        │   ├── domain/
        │   │   ├── model/            AppSettings, LabelSelection, MediaType, Entry, Label, Media…
        │   │   ├── repository/       Repository interfaces + MediaFileStore
        │   │   ├── error/            Sealed XxxError per area (added as features land)
        │   │   └── usecase/          Multi-repository or shared business logic only
        │   ├── data/
        │   │   ├── db/               TusuDatabase, TusuDatabaseFactory, Converters, TransactionScope,
        │   │   │                     migration/ (Migrations), entry/, label/, media/
        │   │   ├── repository/       XxxRepositoryImpl
        │   │   └── storage/          MediaFileStoreImpl (and backup/media storage helpers)
        │   └── ui/
        │       ├── navigation/       AppRoute, navigation setup and back-stack helpers
        │       └── <feature>/        Top-level feature packages (timeline/, composer/, calendar/, settings/…)
        ├── androidMain/              Mirrors commonMain packages (BaseAndroidAppGraph, core/di/AndroidBindings, data/db/DatabaseBuilder…)
        ├── jvmMain/                  Mirrors commonMain packages (JvmAppGraph, core/di/JvmBindings, data/db/DatabaseBuilder…)
        ├── commonTest/               Minimal Kotest specs for non-trivial pure logic
        └── jvmTest/                  Real in-memory Room tests (persistence, migrations, backup)
```

## Placing new code

| You are adding… | Put it in |
|---|---|
| DI bindings or qualifiers | `core/di/` |
| Theme tokens, shared UI components or UI platform composables | `core/designsystem/` |
| Shared non-UI utility | `core/util/` |
| Cross-cutting OS capability (no KMP lib) | `core/<capability>/` + matching package in `androidMain`/`jvmMain` |
| Data-specific OS capability (e.g. DB builder) | `data/<area>/` + matching package in `androidMain`/`jvmMain` |
| A business model | `domain/model/` |
| A typed failure for an area | `domain/error/` |
| A repository interface + impl | `domain/repository/` + `data/repository/` |
| A Room table (Entity, Dao, Mapper) | `data/db/<group>/` (see `tusu-data`) |
| File/storage implementation | `data/storage/` |
| Navigation routes & wiring | `ui/navigation/` |
| A feature screen (`XxxRoute`, `XxxScreen`, `XxxViewModel`) | `ui/<feature>/` (see `tusu-ui`) |
| A composable used by one feature only | `ui/<feature>/component/` |
