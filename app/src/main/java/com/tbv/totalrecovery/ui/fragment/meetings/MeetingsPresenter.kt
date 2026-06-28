package com.tbv.totalrecovery.ui.fragment.meetings

import android.app.Activity
import androidx.fragment.app.Fragment
import com.google.android.gms.common.api.ResolvableApiException
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.Geofence
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.GeofencesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import org.threeten.bp.LocalDateTime
import timber.log.Timber
import javax.inject.Inject

class MeetingsPresenter @Inject constructor(
    private val view: Meetings.View,
    private val meetingsRepository: MeetingsRepository,
    private val dateUtils: DateUtils,
    private val geofencesManager: GeofencesManager,
    private val permissionsManager: PermissionsManager,
    private val locationManager: LocationManager
) : Meetings.Presenter {

    companion object {
        const val GEOFENCE_LOCATION_PERMISSIONS_REQUEST_CODE = 1
        const val GEOFENCE_START_RESOLUTION_REQUEST_CODE = 2
    }

    private val disposables = CompositeDisposable()

    private var favoriteMeetings: List<Meeting> = emptyList()

    override fun loadFavoriteMeetings(fragment: Fragment) {
        meetingsRepository.getFavoriteMeetings()
            .flatMap { meetings ->
                if (!meetingsRepository.isCheckedIn()) {
                    Timber.w("User not checked in, adding ENTER geofences")
                    addGeofences(meetings)
                        .andThen(Single.just(meetings))
                        .doOnError { exception -> handlePermissionExceptions(exception, fragment) }
                        .onErrorReturn { meetings } /* Show meetings and add the geofences later */
                } else {
                    Timber.w("User checked in, don't add ENTER geofences")
                    Single.just(meetings)
                }
            }
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showFavoriteMeetingsRefreshView() }
            .doAfterTerminate { view.hideFavoriteMeetingsRefreshView() }
            .subscribe({ meetings ->
                favoriteMeetings = meetings
                view.showFavoriteMeetings(meetings)
            }, { _ -> /* TODO Should we show an error? */ })
            .addTo(disposables)
    }

    override fun loadPastMeetings() {
        meetingsRepository.getPastMeetings()
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showPastMeetingsRefreshView() }
            .doFinally { view.hidePastMeetingsRefreshView() }
            .subscribe({ attendance ->
                view.showPastMeetings(attendance)
            }, { _ -> /* TODO Should we show an error? */ })
            .addTo(disposables)
    }

    private fun addGeofences(meetings: List<Meeting>): Completable {
        val geofences = meetings.map {
            Geofence(
                it.id,
                it.name,
                it.nextMeeting,
                it.location.lat,
                it.location.lng,
                it.location.radius
            )
        }
        return geofencesManager.addGeofences(geofences, GeofencesManager.TransitionType.ENTER)
    }

    override fun formatTime(date: LocalDateTime): String = dateUtils.getTimeString(date)
    override fun formatDateTime(date: LocalDateTime, timeZoneId: String): String =
        dateUtils.getDateTimeString(date, timeZoneId)

    override fun formatDistance(distance: Double): String = locationManager.formatDistance(distance)

    override fun onRemoveClicked(meetingId: String) {
        meetingsRepository.removeMeeting(meetingId)
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({
                // Do we need to update the list again?
                view.removeMeeting(meetingId)
            }, { /* TODO Should we show an error? */ })
            .addTo(disposables)
    }

    override fun onFavoriteMeetingClicked(meeting: Meeting) {
        view.startFavoriteMeetingDetail(meeting)
    }

    override fun onPastMeetingClicked(attendance: Attendance) {
        view.startPastMeetingDetail(attendance)
    }

    override fun onSearchMeetingsClicked() {
        view.startSearchScreen()
    }

    override fun onRequestPermissionsResult(fragment: Fragment, requestCode: Int, grantResults: IntArray) {
        if (requestCode == GEOFENCE_LOCATION_PERMISSIONS_REQUEST_CODE &&
            permissionsManager.isPermissionGranted(grantResults)
        ) {
            addGeofences(favoriteMeetings)
                .subscribe({
                    /* Nothing changes in the UI */
                }, { exception ->
                    handlePermissionExceptions(exception, fragment)
                })
                .addTo(disposables)
        }
    }

    override fun onActivityResult(fragment: Fragment, requestCode: Int, resultCode: Int) {
        if (requestCode == GEOFENCE_START_RESOLUTION_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            addGeofences(favoriteMeetings)
                .subscribe({
                    /* Nothing changes in the UI */
                }, { exception ->
                    handlePermissionExceptions(exception, fragment)
                })
                .addTo(disposables)
        }
    }

    private fun handlePermissionExceptions(exception: Throwable, fragment: Fragment) {
        when (exception) {
            is SecurityException -> permissionsManager.requestLocationPermission(
                fragment,
                GEOFENCE_LOCATION_PERMISSIONS_REQUEST_CODE
            )
            is ResolvableApiException -> exception.startResolutionForResult(
                fragment.requireActivity(),
                GEOFENCE_START_RESOLUTION_REQUEST_CODE
            )
            else -> Timber.e(exception)
        }
    }

    override fun onDestroy() {
        disposables.clear()
    }
}
