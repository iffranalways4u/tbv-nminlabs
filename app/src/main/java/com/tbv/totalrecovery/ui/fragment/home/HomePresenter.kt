package com.tbv.totalrecovery.ui.fragment.home

import android.content.Context
import android.widget.ImageView
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.ImageManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import com.tbv.totalrecovery.infrastructure.repository.TaglineRepository
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import timber.log.Timber
import javax.inject.Inject

class HomePresenter @Inject constructor(
    private val view: Home.View,
    private val userService: UserService,
    private val imageManager: ImageManager,
    private val meetingsRepository: MeetingsRepository,
    private val dateUtils: DateUtils,
    private val locationManager: LocationManager,
    private val taglineRepository: TaglineRepository
) : Home.Presenter {

    private var nearestMeeting: Meeting? = null

    private val disposables = CompositeDisposable()

    override fun refresh() {
        loadTagline()
        loadUser()
        loadNearestMeeting()
    }

    private fun loadTagline() {
        taglineRepository.getTagline()
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({
                view.showTagline(it)
            }, { exception ->
                Timber.w(exception)
            })
            .addTo(disposables)
    }

    private fun loadUser() {
        userService.getUser()
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({ user ->
                view.showUserData(user)

                val orgName = user.orgName
                if (orgName != null) {
                    view.showOrganization(user.orgLogoUrl, orgName)
                }
            }, { _ -> /*TODO Should we show an error? */ })
            .addTo(disposables)
    }

    private fun loadNearestMeeting() {
        meetingsRepository.getNearestMeeting()
            .observeOn(AndroidSchedulers.mainThread())
            .filter({ !(it.temporarilySuspended ?: false) })
            .subscribe({ meeting ->
                nearestMeeting = meeting
                view.showNearestMeeting(
                    meeting.name,
                    dateUtils.getTimeString(meeting.nextMeeting),
                    dateUtils.getDateTimeString(meeting.nextMeeting, meeting.timezoneId),
                    meeting.address.street,
                    meeting.address.city,
                    meeting.address.state,
                    meeting.location.distance?.let { locationManager.formatDistance(it) },
                    meeting.program,
                    meeting.allowsVirtual
                )
            }, { exception ->
                Timber.w(exception)
            }, {
                nearestMeeting = null
                view.hideNearestMeeting()
            })
            .addTo(disposables)
    }

    override fun onNearestMeetingClicked() {
        if (nearestMeeting == null) {
            Timber.e("Nearest meeting layout clicked, but meeting is null")
            return
        }

        view.startMeetingDetail(nearestMeeting!!)
    }

    override fun onMeetingsAttendedClicked() {
        view.startVerifiedAttendedMeetings()
    }

    override fun onCreateMeetingClicked() {
        view.startCreateMeeting()
    }

    override fun loadImage(context: Context, photoUrl: String?, profileImageView: ImageView) {
        if (photoUrl != null) {
            imageManager.loadImage(context, photoUrl, profileImageView)
        } else {
            Timber.e(Throwable("Trying to load an empty profile picture"))
        }
    }

    override fun onCreatedMeeting(meetingId: String) {
        meetingsRepository.getMeetingById(meetingId)
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ meeting ->
                view.startMeetingDetail(meeting)
            }, { exception ->
                Timber.w(exception)
            })
            .addTo(disposables)
    }

    override fun onDestroy() {
        disposables.clear()
    }
}
