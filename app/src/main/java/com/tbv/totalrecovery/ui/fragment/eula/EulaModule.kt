package com.tbv.totalrecovery.ui.fragment.eula

import com.tbv.totalrecovery.ui.util.di.ActivityScoped
import dagger.Module
import dagger.Provides

@Module
class EulaModule(val view: Eula.View) {

    @Provides
    @ActivityScoped
    fun provideView(): Eula.View = view
}
