package com.tbv.totalrecovery.ui.fragment.sobrietyBirthday

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Subcomponent

@ActivityScoped
@Subcomponent(modules = [SobrietyBirthdayModule::class])
interface SobrietyBirthdayComponent {
    fun inject(fragment: SobrietyBirthdayFragment)
}
