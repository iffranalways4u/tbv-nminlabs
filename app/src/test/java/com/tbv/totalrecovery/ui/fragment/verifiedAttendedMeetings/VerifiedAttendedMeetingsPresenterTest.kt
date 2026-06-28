package com.tbv.totalrecovery.ui.fragment.verifiedAttendedMeetings

import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.TestFactory.attendance
import com.tbv.totalrecovery.TestFactory.date
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import io.reactivex.Single
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class VerifiedAttendedMeetingsPresenterTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock lateinit var view: VerifiedAttendedMeetings.View
    @Mock lateinit var meetingsRepository: MeetingsRepository
    @Mock lateinit var dateUtils: DateUtils
    @InjectMocks lateinit var presenter: VerifiedAttendedMeetingsPresenter

    @Test
    fun itShouldShowVerifiedAttendedMeetings() {
        given(meetingsRepository.getVerifiedAttendedMeetings()).willReturn(Single.just(listOf(attendance)))

        presenter.refresh()
        verify(view).showVerifiedAttendedMeetings(listOf(attendance))
    }

    @Test
    fun itShouldFormatTime() {
        given(dateUtils.getTimeString(date)).willReturn("11:15pm")
        assertEquals("11:15pm", presenter.formatTime(date))
    }

    @Test
    fun itShouldFormatDate() {
        given(dateUtils.getDateTimeString(date, "America/New_York")).willReturn("Wednesday, July 25, 11:15pm")
        assertEquals("Wednesday, July 25, 11:15pm", presenter.formatDateTime(date, "America/New_York"))
    }

    @Test
    fun itShouldStartPastMeetingDetail() {
        presenter.onPastMeetingClicked(attendance)
        verify(view).startPastMeetingDetail(attendance)
    }

    @Test
    fun itShouldStartSearchScreen() {
        presenter.onSearchMeetingsClicked()
        verify(view).startSearchScreen()
    }
}
