package com.tbv.totalrecovery.ui.fragment.supportTeam

import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class SupportTeamPresenterTest {

    @Mock lateinit var view: SupportTeam.View
    @InjectMocks lateinit var presenter: SupportTeamPresenter

    @Test
    fun itShouldStartContactSelection() {
        presenter.onAddSupportClicked()
        verify(view).startInviteSupportTeamScreen()
    }

    @Test
    fun itShouldSkipContactsSelection() {
        presenter.onSkipClicked()
        verify(view).startLocationPermissionsScreen()
    }

    @Test
    fun itShouldNextScreenWhenInviteSupportTeamScreenFinished() {
        presenter.onInviteSupportTeamScreenFinished()
        verify(view).startLocationPermissionsScreen()
    }
}
