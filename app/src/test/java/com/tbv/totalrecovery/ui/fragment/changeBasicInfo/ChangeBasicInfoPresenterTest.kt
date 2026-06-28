package com.tbv.totalrecovery.ui.fragment.changeBasicInfo

import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.domain.model.Address
import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@RunWith(MockitoJUnitRunner::class)
class ChangeBasicInfoPresenterTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock lateinit var view: ChangeBasicInfo.View
    @Mock lateinit var userService: UserService
    @InjectMocks lateinit var presenter: ChangeBasicInfoPresenter

    @Test
    fun itShouldShowUserInformation() {
        val user = User(
            "first", "last", "0123", "url", Address("street", "city", "state", "zip"), null,
            SobrietyDateType.SOBER, 0, 0, 0, 0,
            emptyList(), null, null
        )
        given(userService.getUser()).willReturn(Single.just(user))

        presenter.init()

        verify(view).showUserInformation(user)
    }

    @Test
    fun itShouldShowErrors() {
        // Empty fields
        presenter.onSaveClicked("", "", "", "", "", "", "")

        verify(view).showFirstNameRequired()
        verify(view).showLastNameRequired()
        verify(view).showPhoneRequired()
        verify(view).showStateRequired()
        verify(view).showCityRequired()
        verify(view).showStateRequired()
        verify(view).showZipRequired()
    }

    @Test
    fun itShouldUpdateBasicInfo() {
        given(userService.updateBasicInfo("first", "last", "0123", "street", "city", "state", "zip"))
            .willReturn(Completable.complete())

        presenter.onSaveClicked("first", "last", "0123", "street", "city", "state", "zip")

        verify(view).finishScreen()
    }

    @Test
    fun itShouldHideFirstNameErrors() {
        presenter.onFirstNameTextChanged()
        verify(view).hideFirstNameErrors()
    }

    @Test
    fun itShouldHideLastNameErrors() {
        presenter.onLastNameTextChanged()
        verify(view).hideLastNameErrors()
    }

    @Test
    fun itShouldHidePhoneErrors() {
        presenter.onPhoneTextChanged()
        verify(view).hidePhoneErrors()
    }

    @Test
    fun itShouldHideStreetErrors() {
        presenter.onStreetTextChanged()
        verify(view).hideStreetErrors()
    }

    @Test
    fun itShouldHideCityErrors() {
        presenter.onCityTextChanged()
        verify(view).hideCityErrors()
    }

    @Test
    fun itShouldHideStateErrors() {
        presenter.onStateTextChanged()
        verify(view).hideStateErrors()
    }

    @Test
    fun itShouldHideZipErrors() {
        presenter.onZipTextChanged()
        verify(view).hideZipErrors()
    }
}
