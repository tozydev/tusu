# ZIP backup and import

Code: `data/backup/` — `BackupPayload` (the `tusu.json` model), `BackupMapper` (entity ↔ record),
`BackupExporter`, `BackupImporter`, `BackupArchive`, `EntryMarkdown` (Markdown copies for humans).
`BackupRepositoryImpl` wires them; errors are `BackupError`.

## Format

- The archive holds `tusu.json`, the media files, and Markdown renderings of entries.
- `tusu.json` contains **every row of every table, trashed ones included**, so an import can merge.
- Ids and times are text (UUID and ISO-8601) so the file reads without the app.
- Records are `@Serializable` with explicit `@SerialName`s; new fields get defaults so older
  backups still parse.
- `BackupPayload.SCHEMA_VERSION` rises only when older readers cannot follow the change. The
  importer rejects a payload newer than it supports with `BackupError.UnsupportedSchemaVersion`.
  This is independent of the Room schema version.

## Import merge

Rows merge by id: an incoming row replaces the local one only when its `updatedAt` is newer
(`newer(it.updatedAt, local?.updatedAt)`). Soft-deleted rows travel too, so a deletion wins over an
older edit. After import, rebuild FTS rows for imported entries.

## When the schema changes

- [ ] Add the field to the matching `XxxRecord` (with a default) or a new record list on
      `BackupPayload`
- [ ] Map it both ways in `BackupMapper`
- [ ] Merge it in `BackupImporter` (new tables need their own merge step)
- [ ] Bump `SCHEMA_VERSION` only if an older app would misread the file
- [ ] Extend the export → import round-trip test in `jvmTest/.../BackupRepositoryImplTest.kt`
      so the new field survives
