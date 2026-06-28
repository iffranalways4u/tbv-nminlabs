package com.tbv.totalrecovery.domain.util

import android.content.Context
import com.tbv.totalrecovery.R
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.Clock
import org.threeten.bp.Duration
import org.threeten.bp.Instant
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId

@RunWith(MockitoJUnitRunner::class)
class DateUtilsTest {

    @Mock lateinit var context: Context
    private lateinit var dateUtils: DateUtils

    @Before
    fun setUp() {
        given(context.getString(R.string.date_today)).willReturn("Today")
        given(context.getString(R.string.date_every)).willReturn("Every")
        given(context.getString(R.string.date_at)).willReturn("at")

        dateUtils = DateUtils(
            context,
            Clock.fixed(Instant.parse("2018-07-25T08:05:00.000Z"), ZoneId.of("UTC"))
        )
    }

    @Test
    fun itShouldCreateDate() {
        val date = dateUtils.createDate(2018, 7, 15)
        assertEquals(2018, date.year)
        assertEquals(7, date.month.value)
        assertEquals(15, date.dayOfMonth)
    }

    @Test
    fun itShouldReturnDateString() {
        val date = LocalDate.of(2018, 7, 15)
        assertEquals("July 15, 2018", dateUtils.getDateString(date))
    }

    @Test
    fun itShouldReturnDateTimeString() {
        val date = LocalDateTime.of(2018, 7, 26, 11, 15)
        assertEquals("Thursday, July 26, 7:15am EDT", dateUtils.getDateTimeString(date, "America/New_York"))
    }

    @Test
    fun itShouldNotShowTimeZoneIfSameAsCurrent() {
        val date = LocalDateTime.of(2018, 7, 26, 11, 15)
        assertEquals("Thursday, July 26, 11:15am", dateUtils.getDateTimeString(date, "UTC"))
    }

    @Test
    fun itShouldReturnCurrentTimeZoneIfCantBeParsed() {
        val date = LocalDateTime.of(2018, 7, 26, 11, 15)
        assertEquals("Thursday, July 26, 11:15am", dateUtils.getDateTimeString(date, "Error"))
    }

    @Test
    fun itShouldShowTodayInTimeString() {
        val date = LocalDateTime.of(2018, 7, 25, 23, 15)
        assertEquals("Today, 7:15pm EDT", dateUtils.getDateTimeString(date, "America/New_York"))
    }

    @Test
    fun itShouldNotShowTodayInTimeStringIfTimezoneIfInPreviousDay() {
        val date = LocalDateTime.of(2018, 7, 25, 1, 15)
        assertEquals("Tuesday, July 24, 9:15pm EDT", dateUtils.getDateTimeString(date, "America/New_York"))
    }

    @Test
    fun itShouldShowRecurringDateTime() {
        val date = LocalDateTime.of(2018, 7, 26, 11, 15)
        assertEquals("Every Thursday at 7:15am EDT", dateUtils.getDateTimeRecurringString(date, "America/New_York"))
    }

    @Test
    fun itShouldNotShowTimeZoneIfSameAsCurrentRecurring() {
        val date = LocalDateTime.of(2018, 7, 26, 11, 15)
        assertEquals("Every Thursday at 11:15am", dateUtils.getDateTimeRecurringString(date, "UTC"))
    }

    @Test
    fun itShouldReturnCurrentTimeZoneIfCantBeParsedRecurring() {
        val date = LocalDateTime.of(2018, 7, 26, 11, 15)
        assertEquals("Every Thursday at 11:15am", dateUtils.getDateTimeRecurringString(date, "Error"))
    }

    @Test
    fun itShouldReturnTimeDifference() {
        assertEquals(Duration.ofMinutes(5), dateUtils.timeDifference(LocalDateTime.of(2018, 7, 25, 8, 10)))
    }

    @Test
    fun itShouldFormatTime() {
        val date = LocalDateTime.of(2018, 7, 26, 11, 15)
        assertEquals("11:15am", dateUtils.getTimeString(date))
    }

    @Test
    fun itShouldFormat12Hours() {
        val date = LocalDateTime.of(2018, 7, 26, 0, 15)
        assertEquals("12:15am", dateUtils.getTimeString(date))
    }

    @Test
    fun itShouldFormatDuration() {
        val duration = Duration.ofDays(7).plusHours(1).plusMinutes(10)
        assertEquals("7 days, 1 hr, 10 min", dateUtils.getTimeString(duration))
    }

    @Test
    fun itShouldFormatDurationWithoutDays() {
        val duration = Duration.ofHours(1).plusMinutes(10)
        assertEquals("1 hr, 10 min", dateUtils.getTimeString(duration))
    }

    @Test
    fun itShouldFormatDurationWithoutHours() {
        val duration = Duration.ofMinutes(15)
        assertEquals("15 min", dateUtils.getTimeString(duration))
    }

    @Test
    fun itShouldReturnEpochMillis() {
        assertEquals(1532603700000, dateUtils.toEpochMillis(LocalDateTime.of(2018, 7, 26, 11, 15)))
    }

    @Test
    fun itShouldReturnCurrentDateTime() {
        assertEquals(LocalDateTime.of(2018, 7, 25, 8, 5, 0), dateUtils.getCurrentDateTime())
    }

    @Test
    fun itShouldReturnCurrentDate() {
        assertEquals(LocalDate.of(2018, 7, 25), dateUtils.getCurrentDate())
    }

    @Test
    fun itShouldReturnCurrentTimezoneId() {
        assertEquals("UTC", dateUtils.getCurrentTimeZoneId())
    }

    @Test
    fun itShouldReturnCurrentTimezoneOffset() {
        assertEquals(0, dateUtils.getCurrentTimeZoneOffset())
    }

    @Test
    fun itShouldReturnCurrentMillis() {
        assertEquals(1532505900000, dateUtils.getCurrentMillis())
    }

    @Test
    fun itShouldReturnFirstDayOfMonth() {
        assertEquals(LocalDateTime.of(2018, 7, 1, 0, 0), dateUtils.getFirstDayOfMonth())
    }
}
