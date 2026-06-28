package com.tbv.totalrecovery.infrastructure.manager.interfaces

import com.tbv.totalrecovery.domain.model.Attendance
import io.reactivex.Completable

interface LocalCheckInManager {
    fun isCheckedIn(meetingId: String): Boolean
    fun isCheckedIn(): Boolean
    fun getCheckedIn(): Attendance?
    fun checkIn(attendance: Attendance)
    fun checkOut(): Completable
}
