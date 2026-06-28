package com.tbv.totalrecovery.infrastructure.manager.implementation

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.util.Configuration.SHARED_PREFERENCES_NAME
import com.tbv.totalrecovery.domain.util.fromJson
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocalCheckInManager
import io.reactivex.Completable

class SharedPreferencesCheckInManager(context: Context) : LocalCheckInManager {

    companion object {
        private const val KEY_CHECK_IN = "KEY_CHECK_IN"
    }

    private var sharedPreferences: SharedPreferences =
        context.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE)

    /**
     * Check if user is checked in for specific meeting
     */
    override fun isCheckedIn(meetingId: String): Boolean {
        return getCheckedIn()?.meeting?.id == meetingId
    }

    /**
     * Check if user is checked in for any meeting
     */
    override fun isCheckedIn(): Boolean = sharedPreferences.contains(KEY_CHECK_IN)

    override fun getCheckedIn(): Attendance? {
        // TODO Handle IllegalArgumentException if a new non-null parameter is added
        val json = sharedPreferences.getString(KEY_CHECK_IN, null) ?: return null
        return Gson().fromJson<Attendance>(json)
    }

    override fun checkIn(attendance: Attendance) {
        val json = Gson().toJson(attendance)
        sharedPreferences.edit().putString(KEY_CHECK_IN, json).apply()
    }

    override fun checkOut(): Completable {
        return Completable.fromAction {
            sharedPreferences.edit().remove(KEY_CHECK_IN).apply()
        }
    }
}
