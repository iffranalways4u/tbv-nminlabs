package com.tbv.totalrecovery.ui.fragment.supportTeam

interface SupportTeam {
    interface View {
        fun startLocationPermissionsScreen()
        fun startInviteSupportTeamScreen()
    }

    interface Presenter {
        fun onAddSupportClicked()
        fun onSkipClicked()
        fun onInviteSupportTeamScreenFinished()
    }
}
