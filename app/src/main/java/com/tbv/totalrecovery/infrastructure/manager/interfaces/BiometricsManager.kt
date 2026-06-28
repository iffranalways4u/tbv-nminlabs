package com.tbv.totalrecovery.infrastructure.manager.interfaces

import androidx.fragment.app.FragmentActivity
import io.reactivex.Completable

interface BiometricsManager {
    fun authenticate(activity: FragmentActivity): Completable
}
