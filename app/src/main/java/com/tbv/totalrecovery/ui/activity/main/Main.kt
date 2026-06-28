package com.tbv.totalrecovery.ui.activity.main

import com.tbv.totalrecovery.domain.dto.NavigationItem
import com.tbv.totalrecovery.domain.model.Attendance

interface Main {
    interface View {
        fun changeCurrentScreen(navigationItem: NavigationItem)
        fun startCheckedInScreen(attendance: Attendance)
    }

    interface Presenter {
        fun init(firstLaunch: Boolean)
        fun onNavigationItemSelected(navigationItem: NavigationItem)
    }
}
