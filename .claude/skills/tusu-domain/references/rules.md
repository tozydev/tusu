# Domain rules by area

Source of truth is the code and its KDoc; this file indexes where each rule lives. Update it when
a rule changes.

## Entry (`domain/model/Entry.kt`, `EntryDraft.kt`, `EntryRepository`)

- Fields the user edits: `body`, `emoji`, `occurredAt`, `timeZone`, `location` (`EntryDraft`).
  Plain text, search text, local date and timestamps are derived on save; media and labels are
  written through their own repositories.
- `localDate = occurredAt.toLocalDateTime(timeZone).date`.
- `save(draft)` upserts and reindexes FTS in one transaction; `setLabels` replaces the label set.
- Timeline: paged, live entries, newest `occurredAt` first. Calendar: per-day entries and emojis
  of a `YearMonth`.
- Recent locations: distinct `EntryLocation`s from recent entries, for the location picker.

## Media (`Media.kt`, `MediaStatus`, `MediaQuality`, `AttachMediaUseCase`, `MediaJobRunner`)

- `localPath` is relative to the app's media folder; `remoteKey` stays null until v1.1 sync.
- Attaching: write the file, register the row at the end of the album; photos `PROCESSING` and a
  compression job is queued (same id twice keeps one job).
- `MediaQuality` HIGH / BALANCED (default) / COMPACT sets photo long edge, JPEG quality and audio
  bit rate; `keepOriginalMedia` keeps the uncompressed file too.
- Library: `READY` media of entries outside the trash, newest first, optionally by type.
- After an app kill, media still `PROCESSING` are re-queued (`getByStatus`).
- Voice notes carry a `waveform` (downsampled amplitudes 0..1).

## Labels (`Label.kt`, `LabelGroup.kt`, `LabelSelection`, `LabelRepository`, `text/Hashtags.kt`)

- Colour is the group's (ARGB); "Khác" is `groupId = null`.
- Default groups and labels are seeded on first run (`DefaultLabelSeedCallback`), localized, with
  `isDefault = true`.
- `showInComposer` controls whether a group's chips show in the composer.
- `sortOrder` is changed only by the reorder operations; updates ignore it.
- Renaming or deleting a label reindexes the entries that carry it.
- Switching a group to SINGLE when entries carry several of its labels: the UI first asks
  (`countEntriesWithSeveralLabels`).
- Hidden labels (`isHidden`) stay on entries but are not offered in the picker.
- `parseHashtags` ignores number-only tags (`#2026`) and URL fragments (`site.com/#top`).

## Places and location (`Place.kt`, `EntryLocation.kt`, `LocationMode`, `PlaceRepository`)

- `Place` = a saved location for quick picking; `EntryLocation` = the copy stored on an entry, so
  editing or deleting a `Place` never changes past entries.
- A free-typed location has no coordinates; a map snapshot is saved for offline viewing when
  available.
- `LocationMode`: ALWAYS attaches the current location to new entries, SUGGEST only offers it, OFF.

## Search (`EntryFilter.kt`, `text/DiacriticFolding.kt`, `text/SearchHighlight.kt`)

- FTS row per entry: folded body text, live label names, folded place name.
- Every set criterion must match; inside `labelIdsByGroup`, one of each group's selected labels.
- `RecentSearches`: last 5 queries, most recent first, de-duplicated.

## Trash (`Trash.kt`, `PurgeExpiredTrashUseCase`, `TrashPurgeScheduler`)

- `TrashRetention = 30.days`; `trashDaysLeft()` counts a started day as left, 0 once due.
- Purge runs at app start and daily in the background.
- Permanent delete removes rows first (media and label links cascade), then files; one failing
  file is reported but doesn't keep the rest.

## Settings (`AppSettings.kt`, `SettingsRepository`)

Theme mode, seed colour (null follows the wallpaper), language, time/date format, location mode,
media quality, keep originals, reminder, onboarding completed, recent emojis and searches.

## App lock (`AppLockConfig`, `AppLock`, `PinHasher`, `feature/lock`)

When enabled, the app asks for a 4-digit PIN (`PIN_LENGTH`, hashed with PBKDF2); `useBiometrics`
lets a fingerprint or face stand in for it. `AppLockGate` decides when the app is locked.
