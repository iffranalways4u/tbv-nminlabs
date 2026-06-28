package com.tbv.totalrecovery.ui.activity.createMeeting

import com.google.android.gms.maps.model.LatLng
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import timber.log.Timber
import javax.inject.Inject

class CreateMeetingPresenter @Inject constructor(
    private val view: CreateMeeting.View,
    private val dateUtils: DateUtils,
    private val locationManager: LocationManager,
    private val meetingsRepository: MeetingsRepository,
    private val userService: UserService
) : CreateMeeting.Presenter {

    private var compositeDisposable = CompositeDisposable()
    private var currentLocation: LatLng? = null

    override fun init() {
        userService.getUser()
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ user ->
                // Disable org add
//                    view.setOrgOnlyVisible(user.orgName != null)
                view.setOrgOnlyVisible(false)
            }, { exception ->
                Timber.w(exception)
            })
            .addTo(compositeDisposable)
    }

    override fun fetchLocationAndAddress() {
        locationManager.getLastLocation()
            .flatMap {
                currentLocation = it
                locationManager.getAddressFromLocation(it)
            }
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({ address ->
                var street = ""
                val line1 = address.getAddressLine(0)
                if (line1 != null) {
                    val parts = line1.split(",")
                    if (!parts.isEmpty()) {
                        street = parts.first()
                    }
                }

                view.prepopulateLocation(
                    street,
                    address.locality,
                    address.adminArea,
                    address.postalCode
                )
            }, { exception ->
                Timber.w(exception)
            })
            .addTo(compositeDisposable)
    }

    override fun save(
        name: String,
        program: String,
        startTime: String,
        endTime: String,
        street: String,
        city: String,
        state: String,
        zip: String,
        orgOnly: Boolean?
    ) {
        val location = currentLocation
        if (location == null) {
            return
        }
        meetingsRepository.createMeeting(name, program, startTime, endTime, street, city, state, zip, location, orgOnly)
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({ meetingID ->
                view.finish(meetingID)
            }, { exception ->
                Timber.w(exception)
                view.showGenericError()
            })
            .addTo(compositeDisposable)
    }

    override fun onDestroy() {
        compositeDisposable.clear()
    }
}
