---
name: tusu-domain
description: Tusu's business domain and its rules - entries, rich text body and derived text, occurred-at with time zone and local date, media, label groups (Single/Multi selection, the "Khác" group, default labels), #hashtag labels, search filters, trash retention, settings, backup, and the Vietnamese-English glossary. Use when working on any journal behaviour, naming a domain concept, writing business logic, or mapping a Vietnamese requirement to code.
---

# Tusu domain

A private, single-user, offline journal. An **entry** (trang nhật ký / khoảnh khắc) is a moment: rich text and/or media, at a time and date, tagged with labels and an optional emoji. Models live in `domain/model/`; detailed rules by area live in [references/rules.md](references/rules.md).

## Glossary

| Vietnamese (UI / issues) | Code | Notes |
|---|---|---|
| Trang nhật ký (UI: "trang" khi đã rõ ngữ cảnh), khoảnh khắc; issue cũ ghi "bài viết" | `EntryEntity`, `EntryRepository` | Rich text body + optional emoji, media, labels |
| Dòng thời gian | `ui/timeline` | Paged, newest first |
| Soạn / trình soạn thảo | `ui/composer` | Create and edit, auto-saved via `AutoSaver` |
| Màn chi tiết | `ui/entry` | Placeholder between the list and the composer; the reading view is not built yet. Opening it never writes |
| Lịch | `ui/calendar` | Per-day entries and emojis by `LocalDate` |
| Ảnh (và media khác) | `MediaEntity`, `MediaType` (`Photo`…) | Album order = `sortOrder` |
| Thư viện | `ui/media` | Non-trashed media, newest first |
| Nhãn, nhóm nhãn | `LabelEntity`, `LabelGroupEntity` | Colour (ARGB) belongs to the group |
| Khác | `groupId = null` | Built-in bucket for ungrouped labels |
| Chọn một / nhiều | `LabelSelection.Single` / `Multi` | `Single` replaces previous label in the same group |
| Tìm kiếm, bộ lọc | `ui/search` | Diacritic-folded text + label/media filters |
| Thùng rác | trash (30-day retention) | Soft delete via `deleted_at` |
| Khóa ứng dụng, mã PIN | app lock / PIN | Biometric or PIN |
| Sao lưu, khôi phục | `BackupRepository` | ZIP with JSON data + metadata (legacy pre-v1 import supported) |
| Cài đặt | `AppSettings`, `SettingsRepository` | DataStore Preferences |

## Core rules

- **Entry text:** `body` is Compose Rich Editor JSON, stored untouched. Plain/search text is derived from it; an unreadable body returns a typed `Result` error, never silently emptied.
- **Time:** an entry stores `occurredAt: Instant`, `timezone: String` and `localDate: LocalDate` computed in that zone, so it stays on the same calendar day after travelling. "Today" uses the injected `Clock` and `TimeZoneContext`.
- **Saving:** no Save button; edits debounce ~500 ms via `core/util/AutoSaver` and flush on leaving the app. Closing the composer removes an empty page only if it was created in that editing session (permanently, without a notice); an existing page is never trashed or deleted for being empty, and its cleared content is saved like any edit.
- **Media:** `localPath` is relative to `@MediaDir`; removing media soft-deletes it and keeps the file until permanent deletion.
- **Labels:** a `LabelSelection.Single` group allows one label per entry (picking another replaces it). Deleting a group sets `groupId = null` ("Khác") so no entry loses a label. Names are unique ignoring case and diacritics. Hidden labels stay on old entries but are not offered in pickers.
- **Hashtags:** typing `#name` in the composer attaches the matching label (longest match, case- and diacritic-insensitive, `_` may stand for a space), once per session.
- **Search:** query and stored text fold diacritics the same way (lowercase, diacritics stripped, `đ` → `d`). Filter criteria combine with AND; within one label group, any selected label matches.
- **Trash:** moving to trash sets `deleted_at` (trashing twice keeps the original timestamp); restore clears it; after 30 days expired rows are hard-deleted first, then their media files.
- **Privacy:** the journal never leaves the device in MVP (no network, no analytics); entry content is never logged.

## Working with requirements

Linear issues (`TZ-n`) are written in Vietnamese. Map domain concepts through the glossary above, keep code names consistent even when an issue paraphrases them, and add new concepts to the glossary as they are introduced.
