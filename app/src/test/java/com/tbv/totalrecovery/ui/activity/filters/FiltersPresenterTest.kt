package com.tbv.totalrecovery.ui.activity.filters

import com.tbv.totalrecovery.domain.model.DayOfWeek
import com.tbv.totalrecovery.domain.model.DistanceFilter
import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.TimeOfDay
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.given
import org.mockito.kotlin.verify

@RunWith(MockitoJUnitRunner::class)
class FiltersPresenterTest {

    @Mock
    lateinit var view: Filters.View
    @InjectMocks
    lateinit var presenter: FiltersPresenter

    @Test
    fun itShouldShowInformation() {
        presenter.init(
            Filter(
                listOf(Program.AA),
                DayOfWeek.FRI,
                TimeOfDay.AFTERNOON,
                DistanceFilter.FIVE,
                false
            )
        )

        verify(view).showPrograms(Program.list())
        verify(view).selectPrograms(listOf(Program.AA))
        verify(view).showDaysOfWeek(DayOfWeek.list())
        verify(view).selectDayOfWeek(DayOfWeek.FRI)
        verify(view).showTimesOfDay(TimeOfDay.list())
        verify(view).selectTimeOfDay(TimeOfDay.AFTERNOON)
        verify(view).showDistances(DistanceFilter.list())
        verify(view).selectDistance(DistanceFilter.FIVE)
    }

    @Test
    fun itShouldResetFilters() {
        presenter.onResetClicked()

        verify(view).selectPrograms(Program.list())
        verify(view).selectDayOfWeek(DayOfWeek.ALL)
        verify(view).selectTimeOfDay(TimeOfDay.ALL)
        verify(view).selectDistance(DistanceFilter.TEN)
    }

    @Test
    fun itShouldApplyFilters() {
        given(view.getSelectedPrograms()).willReturn(listOf(Program.NA))
        given(view.getSelectedDayOfWeek()).willReturn(DayOfWeek.SUN)
        given(view.getSelectedTimeOfDay()).willReturn(TimeOfDay.MORNING)
        given(view.getSelectedDistance()).willReturn(DistanceFilter.ONE)

        presenter.onApplyFilterClicked()

        verify(view).finishScreen(
            Filter(
                listOf(Program.NA),
                DayOfWeek.SUN,
                TimeOfDay.MORNING,
                DistanceFilter.ONE,
                false
            )
        )
    }
}
