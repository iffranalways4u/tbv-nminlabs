package com.tbv.totalrecovery.ui.fragment.sobrietyBirthday

import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.TestFactory.user
import com.tbv.totalrecovery.domain.model.Address
import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.anyString
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDate

@RunWith(MockitoJUnitRunner::class)
class SobrietyBirthdayPresenterTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock lateinit var view: SobrietyBirthday.View
    @Mock lateinit var dateUtils: DateUtils
    @Mock lateinit var userService: UserService
    @InjectMocks lateinit var presenter: SobrietyBirthdayPresenter

    @Test
    fun itShouldDisableNextButtonOnStart() {
        presenter.init(false)

        verify(view).disableNextButton()
        verify(view, never()).hideSkipButton()
        verify(userService, never()).getUser()
    }

    @Test
    fun itShouldShowUserSobrietyDateIfInEditMode() {
        given(userService.getUser()).willReturn(Single.just(user))
        val date = LocalDate.of(2018, 7, 25)
        given(dateUtils.createDate(2018, 7, 25)).willReturn(date)
        given(dateUtils.getDateString(date)).willReturn("July 25, 2018")

        presenter.init(true)

        verify(view).disableNextButton()
        verify(view).hideSkipButton()
        verify(view).showSelectedDate("July 25, 2018")
        verify(view).enableNextButton()
    }

    @Test
    fun itShouldNotShowSobrietyDateIfItIsNotAvailable() {
        val user = User(
            "", "", "", "", Address("", "", "", ""), null, SobrietyDateType.SOBER, 0, 0, 0, 0,
            emptyList(), null, null
        )
        given(userService.getUser()).willReturn(Single.just(user))

        presenter.init(true)

        verify(view).disableNextButton()
        verify(view).hideSkipButton()
        verify(view, never()).showSelectedDate(anyString())
        verify(view, never()).enableNextButton()
    }

    @Test
    fun itShouldShowDatePickerWithCurrentDate() {
        given(dateUtils.getCurrentDate()).willReturn(LocalDate.of(2018, 7, 15))
        given(dateUtils.getCurrentMillis()).willReturn(1)

        presenter.onDateEditTextClicked()
        verify(view).showDatePicker(2018, 6, 15, 1)
    }

    @Test
    fun itShouldShowDatePickerWithSelectedDate() {
        val date = LocalDate.of(2018, 7, 15)
        given(dateUtils.createDate(2018, 7, 15)).willReturn(date)
        given(dateUtils.getCurrentMillis()).willReturn(1)

        presenter.onDateSelected(2018, 6 /* 0 based*/, 15)

        presenter.onDateEditTextClicked()
        verify(view).showDatePicker(2018, 6, 15, 1)
    }

    @Test
    fun itShouldShowSelectedDate() {
        val date = LocalDate.of(2018, 7, 15)
        given(dateUtils.createDate(2018, 7, 15)).willReturn(date)
        given(dateUtils.getDateString(date)).willReturn("July 15, 2018")

        presenter.onDateSelected(2018, 6 /* 0 based*/, 15)
        verify(view).showSelectedDate("July 15, 2018")
        verify(view).enableNextButton()
    }

    @Test
    fun itShouldSaveSobrietyBirthdayAndStartSupportTeamScreen() {
        val date = LocalDate.of(2018, 7, 15)
        given(dateUtils.createDate(2018, 7, 15)).willReturn(date)
        given(userService.updateSobrietyBirthday(date, SobrietyDateType.SOBER)).willReturn(Completable.complete())

        presenter.onDateSelected(2018, 6 /* 0 based*/, 15)

        presenter.onNextClicked()
        verify(view).startSupportTeamScreen()
    }

    @Test
    fun itShouldFinishScreenInEditMode() {
        given(userService.getUser()).willReturn(Single.just(user))
        val date = LocalDate.of(2018, 7, 25)
        given(dateUtils.createDate(2018, 7, 25)).willReturn(date)
        given(userService.updateSobrietyBirthday(date, SobrietyDateType.SOBER)).willReturn(Completable.complete())

        presenter.init(true)

        presenter.onNextClicked()
        verify(view).finishScreen()
    }

    @Test
    fun itShouldNotStartNextScreenIfServiceReturnsError() {
        val date = LocalDate.of(2018, 7, 15)
        given(dateUtils.createDate(2018, 7, 15)).willReturn(date)
        given(userService.updateSobrietyBirthday(date, SobrietyDateType.SOBER))
            .willReturn(Completable.error(Throwable()))

        presenter.onDateSelected(2018, 6 /* 0 based*/, 15)

        presenter.onNextClicked()
        verify(view, never()).startSupportTeamScreen()
    }

    @Test
    fun itShouldSkipStep() {
        presenter.onSkipClicked()
        verify(view).startSupportTeamScreen()
    }
}
