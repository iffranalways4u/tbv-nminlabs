package com.tbv.totalrecovery.ui.activity.main

import com.tbv.totalrecovery.domain.dto.NavigationItem
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class MainPresenterTest {

    @Mock lateinit var view: Main.View
    @Mock lateinit var meetingsRepository: MeetingsRepository
    @InjectMocks lateinit var presenter: MainPresenter

    @Test
    fun itShouldSelectInitialNavigationItem() {
        presenter.init(true)
        verify(view).changeCurrentScreen(NavigationItem.HOME)
    }

    @Test
    fun itShouldNotSelectInitialNavigationItemWhenActivityIsRecreated() {
        presenter.init(false)
        verify(view, never()).changeCurrentScreen(NavigationItem.HOME)
    }

    @Test
    fun itShouldLoadNavigationItem() {
        presenter.onNavigationItemSelected(NavigationItem.MEETINGS)
        verify(view).changeCurrentScreen(NavigationItem.MEETINGS)
    }

    @Test
    fun itShouldStartCheckedInScreenIfMeetingIsCheckedIn() {
        val attendance = Mockito.mock(Attendance::class.java)
        given(meetingsRepository.isCheckedIn()).willReturn(true)
        given(meetingsRepository.getCheckedIn()).willReturn(attendance)

        presenter.init(true)

        verify(view).startCheckedInScreen(attendance)
    }
}
