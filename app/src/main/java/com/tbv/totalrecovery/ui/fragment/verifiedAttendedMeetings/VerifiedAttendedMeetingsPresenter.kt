package com.tbv.totalrecovery.ui.fragment.verifiedAttendedMeetings

import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import org.threeten.bp.LocalDateTime
import javax.inject.Inject

class VerifiedAttendedMeetingsPresenter @Inject constructor(
    private val view: VerifiedAttendedMeetings.View,
    private val meetingsRepository: MeetingsRepository,
    private val dateUtils: DateUtils
) : VerifiedAttendedMeetings.Presenter {

    private val disposables = CompositeDisposable()

    override fun refresh() {
        meetingsRepository.getVerifiedAttendedMeetings()
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showProgressBar() }
            .doFinally { view.hideProgressBar() }
            .subscribe({ attendance ->
                view.showVerifiedAttendedMeetings(attendance)
            }, { _ -> /* TODO Should we show an error? */ })
            .addTo(disposables)
    }

    override fun formatTime(date: LocalDateTime): String = dateUtils.getTimeString(date)
    override fun formatDateTime(date: LocalDateTime, timeZoneId: String): String =
        dateUtils.getDateTimeString(date, timeZoneId)

    override fun onPastMeetingClicked(attendance: Attendance) {
        view.startPastMeetingDetail(attendance)
    }

    override fun onSearchMeetingsClicked() {
        view.startSearchScreen()
    }

    override fun onDestroy() {
        disposables.clear()
    }
}
