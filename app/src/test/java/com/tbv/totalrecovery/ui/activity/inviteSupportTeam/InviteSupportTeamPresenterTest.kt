package com.tbv.totalrecovery.ui.activity.inviteSupportTeam

import android.app.Activity
import android.content.pm.PackageManager
import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.domain.model.SupportContact
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import com.tbv.totalrecovery.infrastructure.networking.request.SupportContactService
import com.tbv.totalrecovery.ui.activity.inviteSupportTeam.InviteSupportTeamPresenter.Companion.READ_CONTACTS_REQUEST_CODE
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.anyString
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class InviteSupportTeamPresenterTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock lateinit var view: InviteSupportTeam.View
    @Mock lateinit var permissionsManager: PermissionsManager
    @Mock lateinit var supportContactService: SupportContactService
    @InjectMocks lateinit var presenter: InviteSupportTeamPresenter

    @Test
    fun itShouldShowContacts() {
        val supportContacts = listOf(
            SupportContact("1", "first1", "last1", "phone1", false),
            SupportContact("2", "first2", "last2", "phone2", false)
        )
        given(supportContactService.getSupportContacts()).willReturn(Single.just(supportContacts))

        presenter.init()

        verify(view).showContactsView()
        verify(view).showSupportContacts(supportContacts)
    }

    @Test
    fun itShouldShowEmptyView() {
        given(supportContactService.getSupportContacts()).willReturn(Single.just(emptyList()))

        presenter.init()

        verify(view).showEmptyView()
    }

    @Test
    fun itShouldStartPickContactsScreen() {
        val activity = mock(Activity::class.java)
        given(permissionsManager.hasReadContactsPermission(activity)).willReturn(true)

        presenter.onInviteContactsClicked(activity)

        verify(view).startPickContactsScreen()
    }

    @Test
    fun itShouldRequestReadContactsPermission() {
        val activity = mock(Activity::class.java)
        given(permissionsManager.hasReadContactsPermission(activity)).willReturn(false)

        presenter.onInviteContactsClicked(activity)

        verify(permissionsManager).requestReadContactsPermission(activity, READ_CONTACTS_REQUEST_CODE)
    }

    @Test
    fun itShouldStartPickContactsScreenAfterPermissionIsGranted() {
        given(permissionsManager.isPermissionGranted(intArrayOf(PackageManager.PERMISSION_GRANTED))).willReturn(true)
        presenter.onRequestPermissionsResult(READ_CONTACTS_REQUEST_CODE, intArrayOf(PackageManager.PERMISSION_GRANTED))
        verify(view).startPickContactsScreen()
    }

    @Test
    fun itShouldStartPickContactsScreenAfterPermissionIsDenied() {
        given(permissionsManager.isPermissionGranted(intArrayOf(PackageManager.PERMISSION_DENIED))).willReturn(false)
        presenter.onRequestPermissionsResult(READ_CONTACTS_REQUEST_CODE, intArrayOf(PackageManager.PERMISSION_DENIED))
        verify(view, never()).startPickContactsScreen()
    }

    @Test
    fun itShouldCreateSupportContact() {
        val supportContact = SupportContact("id", "serverFirstName", "serverLastName", "serverPhone", false)
        given(supportContactService.createSupportContact("firstName", "lastName", "phone"))
            .willReturn(Single.just(supportContact))

        presenter.onContactPicked("firstName", "lastName", "phone")

        verify(view).showContactsView()
        verify(view).showSupportContact(supportContact)
        verify(view).showDoneMenu()
    }

    @Test
    fun itShouldNotCreateContactIfFirstNameIsEmpty() {
        presenter.onContactPicked("", "lastName", "phone")
        verify(supportContactService, never()).createSupportContact(anyString(), anyString(), anyString())
    }

    @Test
    fun itShouldNotCreateContactIfPhoneIsEmpty() {
        presenter.onContactPicked("firstName", "lastName", "")
        verify(supportContactService, never()).createSupportContact(anyString(), anyString(), anyString())
    }

    @Test
    fun itShouldRemoveContact() {
        given(view.getContactsCount()).willReturn(1)
        given(supportContactService.deleteSupportContact("id")).willReturn(Completable.complete())

        presenter.onContactRemoveClicked("id")

        verify(view).removeSupportContact("id")
        verify(view).showDoneMenu()
        verify(view, never()).showEmptyView()
    }

    @Test
    fun itShouldRemoveContactAndShowEmptyView() {
        given(view.getContactsCount()).willReturn(0)
        given(supportContactService.deleteSupportContact("id")).willReturn(Completable.complete())

        presenter.onContactRemoveClicked("id")

        verify(view).showDoneMenu()
        verify(view).removeSupportContact("id")
        verify(view).showEmptyView()
    }

    @Test
    fun itShouldFinishScreen() {
        val supportContact1 = SupportContact("id", "serverFirstName", "serverLastName", "serverPhone", false)
        val supportContact2 = SupportContact("id", "serverFirstName", "serverLastName", "serverPhone", false)

        presenter.onDoneClicked()
        verify(view).finishScreen()
    }
}
