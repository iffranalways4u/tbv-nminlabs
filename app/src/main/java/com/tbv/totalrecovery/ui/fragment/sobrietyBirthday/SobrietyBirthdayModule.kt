package com.tbv.totalrecovery.ui.fragment.sobrietyBirthday

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class SobrietyBirthdayModule(val view: SobrietyBirthday.View) {

    @Provides
    @ActivityScoped
    fun provideView(): SobrietyBirthday.View = view
}
