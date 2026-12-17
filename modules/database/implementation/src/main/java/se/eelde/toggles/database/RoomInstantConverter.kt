package se.eelde.toggles.database

import androidx.room.TypeConverter
import kotlin.time.Instant

class RoomInstantConverter {
    @TypeConverter
    fun fromTimestamp(value: Long?): Instant? = if (value == null) null else Instant.fromEpochMilliseconds(value)

    @TypeConverter
    fun instantToTimestamp(instant: Instant?): Long? = instant?.toEpochMilliseconds()
}
