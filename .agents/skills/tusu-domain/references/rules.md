# Domain rules by area

Source of truth is the code and its KDoc; this file indexes the business rules by area. Update it when a rule changes.

## Entry (`EntryEntity`, `EntryRepository`)

- Editable fields: `body` (Compose Rich Editor JSON), `emoji`, `occurredAt`, `timezone`. `localDate` (`occurredAt.toLocalDateTime(timeZone).date`), derived plain/search text, and `updatedAt` are computed on save.
- Saving upserts the entry and updates any derived search index inside one write transaction; updating labels replaces the entry's label link set.
- The caller picks the id (`EntryDraft`), so auto-save can repeat; saving a trashed entry keeps it in the trash.
- Timeline: paged, non-deleted entries, newest `occurredAt` first. Calendar: per-day entries and emojis for a `YearMonth`.

## Media (`MediaEntity`, `MediaType`, `MediaRepository`, `MediaFileStore`)

- `localPath` is relative to `@MediaDir` (`core/di/Qualifiers.kt`), shaped `xx/yy/<uuid>.<ext>` (`xxyy` are the last four characters of the UUIDv7); files are copied byte for byte.
- Album order uses `sortOrder`; `takenAt` records when the photo/media was captured.
- Library lists non-deleted media of non-deleted entries, newest first, optionally filtered by `MediaType`.
- Soft-deleting media keeps the underlying file on disk until permanent purge.

## Labels (`LabelEntity`, `LabelGroupEntity`, `LabelSelection`, `LabelRepository`)

- Group colour is ARGB (`Int`); ungrouped labels ("Khác") have `groupId = null`.
- Names are unique among labels, and separately among groups, ignoring case and diacritics.
- `LabelSelection.Single` enforces at most one label from that group per entry (the last one passed to `setLabels` wins); switching a group from `Multi` to `Single` warns the user if entries already hold multiple labels from it.
- `isDefault` marks seeded built-in groups/labels; `isHidden` hides a label from pickers while preserving it on existing entries.
- `sortOrder` changes only via explicit reorder operations; regular edits leave it untouched.
- Renaming or deleting a label updates any derived search index for affected entries.
- Hashtag parsing ignores number-only tags (`#2026`) and URL fragments (`site.com/#top`).

## Search

- Search folds both query and indexed text identically (lowercase, diacritics removed, `đ` → `d`).
- Different filter criteria combine with AND; multiple selected labels within the same label group combine with OR.
- Recent searches keep the last 5 distinct queries, most recent first.

## Trash

- Retention window is 30 days; remaining days count a started day as left and reach 0 once due.
- Expired items are purged at app start and periodically in the background.
- Only a trashed entry can be deleted permanently.
- Permanent deletion removes database rows first (cascading media and label links), then deletes files; a single file deletion failure is reported without stopping the rest.

## Settings (`AppSettings`, `SettingsRepository`)

Currently tracks `themeMode` (`ThemeMode`: `System`, `Light`, `Dark`), `themeColor` (`ThemeColor`), and `isOnboardingCompleted`, with language, date/time format, reminder, media quality, and app lock added as their features land.

## Backup (`BackupRepository`)

Exports a ZIP archive with JSON metadata, JSON data (every table row including soft-deleted ones), and media files. Import merges rows by newest `updatedAt` and also supports legacy pre-v1 archives (`tusu.json` / Markdown format). See `tusu-data` (`references/backup.md`).
