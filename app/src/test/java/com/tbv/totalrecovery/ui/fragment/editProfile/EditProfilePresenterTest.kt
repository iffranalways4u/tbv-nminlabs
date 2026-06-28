package com.tbv.totalrecovery.ui.fragment.editProfile

import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@RunWith(MockitoJUnitRunner::class)
class EditProfilePresenterTest {

    @Mock lateinit var view: EditProfile.View
    @InjectMocks lateinit var presenter: EditProfilePresenter

    @Test
    fun itShouldStartEditEmailScreen() {
        presenter.onEmailClicked()
        verify(view).startEditEmailScreen()
    }

    @Test
    fun itShouldStartEditPasswordScreen() {
        presenter.onPasswordClicked()
        verify(view).startEditPasswordScreen()
    }

    @Test
    fun itShouldStartEditBasicInfoScreen() {
        presenter.onBasicInfoClicked()
        verify(view).startEditBasicInfoScreen()
    }

    @Test
    fun itShouldStartEditPhotoScreen() {
        presenter.onProfilePhotoClicked()
        verify(view).startEditProfilePhotoScreen()
    }

    @Test
    fun itShouldStartEditSobrietyDateScreen() {
        presenter.onSobrietyDateClicked()
        verify(view).startEditSobrietyDateScreen()
    }
}
