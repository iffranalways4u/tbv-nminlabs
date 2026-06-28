package com.tbv.totalrecovery.ui.activity.filters

import com.tbv.totalrecovery.domain.model.DayOfWeek
import com.tbv.totalrecovery.domain.model.DistanceFilter
import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.TimeOfDay

interface Filters {
    interface View {
        fun showPrograms(programs: List<Program>)
        fun selectPrograms(selectedPrograms: List<Program>)
        fun getSelectedPrograms(): List<Program>

        fun showDaysOfWeek(days: List<DayOfWeek>)
        fun selectDayOfWeek(selectedDayOfWeek: DayOfWeek)
        fun getSelectedDayOfWeek(): DayOfWeek

        fun showTimesOfDay(times: List<TimeOfDay>)
        fun selectTimeOfDay(selectedTimeOfDay: TimeOfDay)
        fun getSelectedTimeOfDay(): TimeOfDay

        fun showDistances(distances: List<DistanceFilter>)
        fun selectDistance(selectedDistance: DistanceFilter)
        fun getSelectedDistance(): DistanceFilter

        fun selectVirtualOnly(selected: Boolean)
        fun getVirtualOnly(): Boolean

        fun finishScreen(filter: Filter)
    }

    interface Presenter {
        fun init(filter: Filter)
        fun onResetClicked()
        fun onApplyFilterClicked()
    }
}
