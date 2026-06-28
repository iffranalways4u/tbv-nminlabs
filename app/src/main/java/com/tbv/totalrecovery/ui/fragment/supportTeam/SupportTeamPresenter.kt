package com.tbv.totalrecovery.ui.fragment.supportTeam

import javax.inject.Inject

class SupportTeamPresenter @Inject constructor(private val view: SupportTeam.View) : SupportTeam.Presenter {

    override fun onAddSupportClicked() {
        view.startInviteSupportTeamScreen()
    }

    override fun onSkipClicked() {
        view.startLocationPermissionsScreen()
    }

    override fun onInviteSupportTeamScreenFinished() {
        view.startLocationPermissionsScreen()
    }
}
