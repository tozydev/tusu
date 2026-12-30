package vn.id.tozydev.tusu.core.util

import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** A new UUIDv7 stamped with this clock's time; ids of the same millisecond are unordered. */
@OptIn(ExperimentalUuidApi::class) fun Clock.newUuid(): Uuid = Uuid.generateV7NonMonotonicAt(now())
