package com.tbv.totalrecovery.ui.fragment.verifiedCheckOut

import com.tbv.totalrecovery.TestFactory.date
import com.tbv.totalrecovery.TestFactory.meeting
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class VerifiedCheckOutPresenterTest {

    @Mock lateinit var view: VerifiedCheckOut.View
    @Mock lateinit var dateUtils: DateUtils
    @Mock lateinit var meetingsRepository: MeetingsRepository
    @InjectMocks lateinit var presenter: VerifiedCheckOutPresenter

    @Before
    fun setUp() {
        given(meetingsRepository.isFavorite(meeting.id)).willReturn(Single.just(true))
    }

    @Test
    fun itShouldShowMeetingInformation() {
        given(dateUtils.getDateTimeString(date, "America/New_York")).willReturn("Today, 11:15am")

        presenter.init("id", "name", date, "America/New_York")
        verify(view).showMeetingAddedToFavorites()
        verify(view).showMeetingInformation("name", "Today, 11:15am")
    }

    @Test
    fun itShouldShowRemovedFromFavorites() {
        given(meetingsRepository.isFavorite(meeting.id)).willReturn(Single.just(false))

        presenter.init("id", "name", date, "America/New_York")

        verify(view).showMeetingRemovedFromFavorites()
    }

    @Test
    fun itShouldEnableDoneButton() {
        presenter.onRatingSelected()
        verify(view).enableDoneButton()
    }

    @Test
    fun itShouldStartAddNoteScreen() {
        presenter.onAddNoteClicked()
        verify(view).startAddNoteScreen()
    }

    @Test
    fun itShouldChangeToEditNoteButton() {
        presenter.onNotesAdded("notes")
        verify(view).enableDoneButton()
        verify(view).changeToEditNoteButton()
    }

    @Test
    fun itShouldChangeToAddNoteButton() {
        presenter.onNotesAdded("")
        verify(view, never()).disableDoneButton()
        verify(view).changeToAddNoteButton()
    }

    @Test
    fun itShouldChangeToAddNoteButtonAndDisableDoneButton() {
        presenter.onNotesAdded("")
        verify(view).changeToAddNoteButton()
    }

    @Test
    fun itShouldAddMeetingToFavorites() {
        given(meetingsRepository.addMeeting("id")).willReturn(Single.just(meeting))

        presenter.init("id", "name", date, "America/New_York")
        presenter.onAddToFavoritesClicked()

        verify(view, times(2)).showMeetingAddedToFavorites()
    }

    @Test
    fun itShouldRemoveMeetingFromFavorites() {
        given(meetingsRepository.removeMeeting("id")).willReturn(Completable.complete())

        presenter.init("id", "name", date, "America/New_York")
        presenter.onRemoveFromFavoritesClicked()

        verify(view).showMeetingRemovedFromFavorites()
    }

    @Test
    fun itShouldFinishScreenWithDate() {
        given(view.getRating()).willReturn(5)
        given(view.getNotes()).willReturn("notes")

        presenter.onDoneClicked()
        verify(view).finishScreen("notes", 5)
    }

    @Test
    fun itShouldFinishScreen() {
        presenter.onCloseClicked()
        verify(view).finishScreen()
    }
}
