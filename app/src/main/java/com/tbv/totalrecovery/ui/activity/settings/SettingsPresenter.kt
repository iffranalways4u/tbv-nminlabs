package com.tbv.totalrecovery.ui.activity.settings

import javax.inject.Inject

class SettingsPresenter @Inject constructor(
    private val view: Settings.View
) : Settings.Presenter {

    override fun init() {
        view.showEditProfile()
    }
}
