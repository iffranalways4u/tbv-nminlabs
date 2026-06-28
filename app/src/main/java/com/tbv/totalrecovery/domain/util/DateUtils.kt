package com.tbv.totalrecovery.domain.util

import android.content.Context
import com.tbv.totalrecovery.R
import io.reactivex.Observable
import org.threeten.bp.Clock
import org.threeten.bp.Duration
import org.threeten.bp.Instant
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.OffsetDateTime
import org.threeten.bp.YearMonth
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.format.DateTimeFormatterBuilder
import org.threeten.bp.temporal.ChronoField
import java.util.concurrent.TimeUnit

class DateUtils(
    private val context: Context,
    private val clock: Clock = Clock.systemDefaultZone()
) {

    companion object {
        private val ampm = hashMapOf(0L to "am", 1L to "pm")
    }

    fun getCurrentDateTime(): LocalDateTime = LocalDateTime.now(clock)
    fun getCurrentDate(): LocalDate = getCurrentDateTime().toLocalDate()
    fun getCurrentTimeZoneId(): String = ZonedDateTime.now(clock).zone.id
    fun getCurrentTimeZoneOffset(): Int = OffsetDateTime.now(clock).offset.totalSeconds
    fun getCurrentMillis() = Instant.now(clock).toEpochMilli()

    fun getFirstDayOfMonth(): LocalDateTime = YearMonth.now(clock).atDay(1).atStartOfDay()
    fun toEpochMillis(date: LocalDateTime) = date.atZone(clock.zone).toInstant().toEpochMilli()

    fun createDate(year: Int, month: Int, dayOfMonth: Int): LocalDate = LocalDate.of(year, month, dayOfMonth)
    fun getDateString(date: LocalDate): String = date.format(DateTimeFormatter.ofPattern("MMMM d, YYYY"))

    fun getDateTimeString(date: LocalDateTime, timeZoneId: String): String {
        val zoneId = try {
            ZoneId.of(timeZoneId)
        } catch (exception: Exception) {
            clock.zone
        }

        val targetZonedDateTime = ZonedDateTime.of(date, clock.zone).withZoneSameInstant(zoneId)

        val today = context.getString(R.string.date_today)
        val dateTimeFormatter = DateTimeFormatterBuilder()
            .appendPattern(
                if (targetZonedDateTime.toLocalDate() == ZonedDateTime.now(clock.withZone(zoneId)).toLocalDate())
                    "'$today'"
                else
                    "EEEE, MMMM d"
            )
            .appendLiteral(", ")
            .appendPattern("h:mm")
            .appendText(ChronoField.AMPM_OF_DAY, ampm)
            .appendPattern(if (zoneId == clock.zone) "" else " z")
            .toFormatter()

        return targetZonedDateTime.format(dateTimeFormatter)
    }

    fun getDateTimeRecurringString(date: LocalDateTime, timeZoneId: String): String {
        val zoneId = try {
            ZoneId.of(timeZoneId)
        } catch (exception: Exception) {
            clock.zone
        }
        val targetZonedDateTime = ZonedDateTime.of(date, clock.zone).withZoneSameInstant(zoneId)

        val every = context.getString(R.string.date_every)
        val at = context.getString(R.string.date_at)
        val dateTimeFormatter = DateTimeFormatterBuilder()
            .appendPattern("'$every' EEEE '$at' h:mm")
            .appendText(ChronoField.AMPM_OF_DAY, ampm)
            .appendPattern(if (zoneId == clock.zone) "" else " z")
            .toFormatter()

        return targetZonedDateTime.format(dateTimeFormatter)
    }

    fun getTimeString(date: LocalDateTime): String {
        val dateTimeFormatter = DateTimeFormatterBuilder()
            .appendPattern("h:mm")
            .appendText(ChronoField.AMPM_OF_DAY, ampm)
            .toFormatter()

        return date.format(dateTimeFormatter)
    }

    fun getTimeString(duration: Duration): String {
        val builder = StringBuilder()
        if (duration.toDays() > 0) {
            builder.append("${duration.toDays()} days")
            builder.append(", ")
        }

        if (duration.toHours() % 24 > 0) {
            builder.append("${duration.toHours() % 24} hr")
            builder.append(", ")
        }

        builder.append("${duration.toMinutes() % 60} min")
        return builder.toString()
    }

    /**
     * Time difference between date and now()
     */
    fun timeDifference(date: LocalDateTime): Duration = Duration.between(getCurrentDateTime(), date)

    /**
     * Returns an Observable that emits a sequential number every 5 minutes.
     * @return an Observable that emits a sequential number every 5 minuts.
     */
    fun timer(): Observable<Long> {
        return Observable.interval(0, 5, TimeUnit.MINUTES)
    }
}
