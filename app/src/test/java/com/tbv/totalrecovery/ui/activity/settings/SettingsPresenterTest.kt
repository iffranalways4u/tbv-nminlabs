package com.tbv.totalrecovery.ui.activity.settings

import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@RunWith(MockitoJUnitRunner::class)
class SettingsPresenterTest {

    @Mock lateinit var view: Settings.View
    @InjectMocks lateinit var presenter: SettingsPresenter

    @Test
    fun itShouldShowSettingsOptions() {
        presenter.init()
        verify(view).showEditProfile()
    }
}
