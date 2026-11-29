---
name: tusu-domain
description: Tusu's business domain and its rules - entries, rich text body and derived text, occurred-at with time zone and local date, media and its processing status, label groups (multi/single selection, the "Khác" group, default labels), #hashtag labels, places and entry locations, search filters, trash retention, settings, and the Vietnamese-English glossary. Use when working on any journal behaviour, naming a domain concept, writing business logic or its tests, or when a requirement in Vietnamese needs mapping to code.
---

# Tusu domain

A private, single-user, offline journal. An **entry** (bài viết / khoảnh khắc) is a moment: rich
text and/or media, at a time and place, tagged with labels and an optional emoji. Models live in
`domain/model/`; full rule list in [references/rules.md](references/rules.md).

## Glossary

| Vietnamese (UI / issues) | Code                                  | Notes                                  |
|--------------------------|---------------------------------------|----------------------------------------|
| Bài viết, khoảnh khắc    | `Entry`, `EntryDraft`                 | Draft = the fields the user edits      |
| Dòng thời gian           | timeline (`feature/timeline`)         | Paged, newest first                    |
| Soạn / trình soạn thảo   | composer (`feature/composer`)         | Create and edit, auto-saved            |
| Lịch                     | calendar, `CalendarDay`               | Day emojis per `LocalDate`             |
| Ảnh, video, ghi âm       | `Media`, `MediaType` PHOTO/VIDEO/AUDIO | Album order = `position`              |
| Thư viện                 | media library (`feature/media`)       | Ready media outside the trash          |
| Nhãn, nhóm nhãn          | `Label`, `LabelGroup`                 | Colour belongs to the group            |
| Khác                     | `groupId = null`                      | Built-in group for ungrouped labels    |
| Chọn một / nhiều         | `LabelSelection.SINGLE` / `MULTI`     |                                        |
| Địa điểm (đã lưu)        | `Place`                               | Saved for quick picking (Nhà, Công ty) |
| Vị trí của bài viết      | `EntryLocation`                       | Copied onto the entry, readable offline |
| Tìm kiếm, bộ lọc         | `EntryFilter`, `feature/search`       |                                        |
| Thùng rác                | trash, `TrashRetention` (30 days)     | Soft delete via `deleted_at`           |
| Khóa ứng dụng, mã PIN    | `AppLock`, `AppLockConfig`, `pin`     | Biometric or PIN                       |
| Sao lưu, khôi phục       | backup / import (`data/backup`)       | ZIP with `tusu.json`                   |
| Gợi ý viết               | `WritingPrompt`                       | Starts a composer                      |
| Cài đặt                  | `AppSettings`, `feature/settings`     | DataStore                              |

## Core rules (most often needed)

- **Entry text:** `body` is Compose Rich Editor JSON, stored untouched. `textPlain` (preview) and
  the search text are derived from it on save; a body that cannot be parsed is
  `EntryError.UnreadableBody`, never silently emptied.
- **Time:** an entry has `occurredAt: Instant` plus the `timeZone` it happened in; its
  `localDate` is computed in that zone, so it stays on the same calendar day after travelling.
  Dates for "today" use the injected `Clock` and current `TimeZone`.
- **Saving:** no Save button; drafts auto-save after ~500 ms and on leaving the app. Closing the
  composer on an entry left empty drops it (or trashes it, if it existed) with Undo for the whole
  session (`ComposerSessionEnd`).
- **Media:** photos start `PROCESSING` (background compression per `MediaQuality`) and become
  `READY` or `FAILED`; audio/video are `READY` at once. Failed jobs are retried from the status.
  Removing media soft-deletes it; the file stays until permanent deletion.
- **Labels:** a `SINGLE` group allows one label per entry — picking another replaces it. Deleting
  a group moves its labels to "Khác"; no entry loses a label. Names are unique ignoring case and
  diacritics. Hidden labels stay on old entries but are not offered.
- **Hashtags:** typing `#name` in the composer attaches the matching label (longest match, case-
  and diacritic-insensitive, `_` may stand for a space), once per session.
- **Search:** query and stored text are folded the same way (`foldDiacritics`, `đ` → `d`). Filter
  criteria combine with AND; within one label group any selected label matches; media types and
  "has location" together form one OR criterion.
- **Trash:** moving to trash sets `deletedAt` (trashing twice keeps the first time); restore
  clears it; after 30 days `PurgeExpiredTrashUseCase` deletes permanently, rows first, then files.
- **Privacy:** the journal never leaves the device in the MVP (no network, no analytics); entry
  content is never logged.

## Working with requirements

Issues are written in Vietnamese with a **"Xong khi"** line (definition of done). Map each term
through the glossary, keep the domain name used in code even if the issue paraphrases it, and add
new terms to this table when a concept is introduced.
