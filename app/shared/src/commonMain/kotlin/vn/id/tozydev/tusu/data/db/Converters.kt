package vn.id.tozydev.tusu.data.db

import androidx.room3.ColumnTypeConverter
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate

object Converters {
    @ColumnTypeConverter
    fun instantToEpochMillis(value: Instant?): Long? = value?.toEpochMilliseconds()

    @ColumnTypeConverter
    fun epochMillisToInstant(value: Long?): Instant? = value?.let(Instant::fromEpochMilliseconds)

    @ColumnTypeConverter fun localDateToIso(value: LocalDate?): String? = value?.toString()

    @ColumnTypeConverter
    fun isoToLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @ColumnTypeConverter fun uuidToText(value: Uuid?): String? = value?.toString()

    @ColumnTypeConverter fun textToUuid(value: String?): Uuid? = value?.let(Uuid::parse)
}
