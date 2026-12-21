# ZIP backup and import

Backup and restore are exposed through `BackupRepository` (`domain/repository/BackupRepository.kt`) and implemented by `BackupRepositoryImpl` (`data/repository/BackupRepositoryImpl.kt`).

## Format conventions

- The ZIP archive contains JSON **metadata** (schema version, export timestamp, summary counts), JSON **data** (all table rows), and the referenced media files.
- The data JSON stores **every row of every table, including soft-deleted rows**, so an import can merge deletions accurately.
- Ids and timestamps are serialized as text (UUID and ISO-8601) so backups remain readable outside the app.
- Payload records are `@Serializable` with explicit `@SerialName`s; new fields carry defaults so older backups continue to parse.
- Keep an explicit backup schema version in the metadata JSON independent of Room's database version; bump it only when older readers cannot interpret the change, and reject unsupported newer versions with a typed `Result` error.

## Import merge & legacy compatibility

- Merge rows by `id`: an incoming row replaces the local row only when its `updatedAt` is strictly newer. Because soft-deleted rows are included in the backup data JSON, a newer deletion wins over an older edit. After importing, rebuild any derived search index for affected entries.
- **Legacy pre-v1 archives:** the importer must continue supporting older pre-v1 backups (single `tusu.json` and Markdown entry format) by detecting the archive layout and converting them into the current models before merging.

## When the database schema changes

- [ ] Add the new field (with default) or table list to the backup payload model
- [ ] Map the field both ways between Room entities and backup records
- [ ] Merge the new table/field during import
- [ ] Bump backup `SCHEMA_VERSION` only if older app versions would misread the file
- [ ] Update the export → import round-trip test to verify the new data survives intact
