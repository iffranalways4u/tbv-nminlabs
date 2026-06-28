package com.tbv.totalrecovery.ui.fragment.sos

import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.domain.model.SupportContact
import com.tbv.totalrecovery.infrastructure.networking.request.SupportContactService
import io.reactivex.Single
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.given
import org.mockito.kotlin.verify

@RunWith(MockitoJUnitRunner::class)
class SosPresenterTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock lateinit var view: Sos.View
    @Mock lateinit var supportContactService: SupportContactService
    @InjectMocks lateinit var presenter: SosPresenter

    @Test
    fun itShouldShowSupportContacts() {
        val supportContacts = listOf(SupportContact("id", "first", "last", "1234", false))
        given(supportContactService.getSupportContacts()).willReturn(Single.just(supportContacts))

        presenter.init()

        verify(view).showSupportContacts(supportContacts)
        verify(view).enableSosButton()
    }

    @Test
    fun itShouldStartInviteSupportContactsScreen() {
        given(supportContactService.getSupportContacts()).willReturn(Single.just(listOf()))

        presenter.init()

        verify(view).startInviteSupportTeam()
        verify(view).enableSosButton()
    }

    @Test
    fun itShouldSendSOS() {
        val contact = SupportContact("id", "first", "last", "1234", false)
        presenter.onContactClicked(contact)

        verify(view).sendSMS("first", "1234")
    }

    @Test
    fun itShouldSendSOSToAllContacts() {
        val contact = SupportContact("id", "first", "last", "1234", false)
        val contact1 = SupportContact("id1", "first1", "last1", "5678", false)
        presenter.onMessageAllContactsClicked(listOf(contact, contact1))

        verify(view).sendSMS(listOf("1234", "5678"))
    }

    @Test
    fun itShouldCall911() {
        presenter.onCall911Clicked()

        verify(view).call911()
        verify(view).finishScreen()
    }
}
