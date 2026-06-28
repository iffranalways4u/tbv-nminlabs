package com.tbv.totalrecovery.ui.activity.main

import com.tbv.totalrecovery.domain.dto.NavigationItem
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import javax.inject.Inject

class MainPresenter @Inject constructor(
    private val view: Main.View,
    private val meetingsRepository: MeetingsRepository
) : Main.Presenter {

    override fun init(firstLaunch: Boolean) {
        if (firstLaunch) {
            view.changeCurrentScreen(NavigationItem.HOME)
        }

        if (meetingsRepository.isCheckedIn()) {
            // Redirect to Checked In modal screen
            view.startCheckedInScreen(meetingsRepository.getCheckedIn()!!)
        }
    }

    override fun onNavigationItemSelected(navigationItem: NavigationItem) {
        view.changeCurrentScreen(navigationItem)
    }
}
