package com.tbv.totalrecovery.ui.activity.filters

import com.tbv.totalrecovery.domain.model.DayOfWeek
import com.tbv.totalrecovery.domain.model.DistanceFilter
import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.TimeOfDay
import javax.inject.Inject

class FiltersPresenter @Inject constructor(
    private val view: Filters.View
) : Filters.Presenter {

    override fun init(filter: Filter) {
        view.showPrograms(Program.list())
        view.selectPrograms(filter.programs)

        view.showDaysOfWeek(DayOfWeek.list())
        view.selectDayOfWeek(filter.dayOfWeek)

        view.showTimesOfDay(TimeOfDay.list())
        view.selectTimeOfDay(filter.timeOfDay)

        view.showDistances(DistanceFilter.list())
        view.selectDistance(filter.distance)

        view.selectVirtualOnly(filter.virtualOnly)
    }

    override fun onResetClicked() {
        view.selectPrograms(Filter.default.programs)
        view.selectDayOfWeek(Filter.default.dayOfWeek)
        view.selectTimeOfDay(Filter.default.timeOfDay)
        view.selectDistance(Filter.default.distance)
    }

    override fun onApplyFilterClicked() {
        val filter = Filter(
            view.getSelectedPrograms(),
            view.getSelectedDayOfWeek(),
            view.getSelectedTimeOfDay(),
            view.getSelectedDistance(),
            view.getVirtualOnly()
        )
        view.finishScreen(filter)
    }
}
