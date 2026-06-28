package com.tbv.totalrecovery.ui.fragment.verifiedCheckOut

import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import org.threeten.bp.LocalDateTime
import timber.log.Timber
import javax.inject.Inject

class VerifiedCheckOutPresenter @Inject constructor(
    private val view: VerifiedCheckOut.View,
    private val dateUtils: DateUtils,
    private val meetingsRepository: MeetingsRepository
) : VerifiedCheckOut.Presenter {

    private var compositeDisposable = CompositeDisposable()
    private lateinit var meetingId: String

    override fun init(meetingId: String, meetingName: String, meetingDate: LocalDateTime, timeZoneId: String) {
        this.meetingId = meetingId

        showFavoriteState(meetingId)
        view.showMeetingInformation(meetingName, dateUtils.getDateTimeString(meetingDate, timeZoneId))
    }

    private fun showFavoriteState(meetingId: String) {
        meetingsRepository.isFavorite(meetingId)
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({
                if (it) view.showMeetingAddedToFavorites() else view.showMeetingRemovedFromFavorites()
            }, { exception ->
                Timber.w(exception)
            })
            .addTo(compositeDisposable)
    }

    override fun onRatingSelected() {
        view.enableDoneButton()
    }

    override fun onAddNoteClicked() {
        view.startAddNoteScreen()
    }

    override fun onNotesAdded(notes: String?) {
        if (!notes.isNullOrBlank()) {
            view.changeToEditNoteButton()
            view.enableDoneButton()
            return
        }

        view.changeToAddNoteButton()
    }

    override fun onAddToFavoritesClicked() {
        meetingsRepository.addMeeting(meetingId)
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showMeetingAddedToFavorites() }
            .subscribe({
            }, { exception ->
                Timber.w(exception)
            })
            .addTo(compositeDisposable)
    }

    override fun onRemoveFromFavoritesClicked() {
        meetingsRepository.removeMeeting(meetingId)
            .observeOn(AndroidSchedulers.mainThread())
            .doOnSubscribe { view.showMeetingRemovedFromFavorites() }
            .subscribe({
            }, { exception ->
                Timber.w(exception)
            })
            .addTo(compositeDisposable)
    }

    override fun onDoneClicked() {
        view.finishScreen(view.getNotes(), view.getRating())
    }

    override fun onCloseClicked() {
        view.finishScreen()
    }

    override fun onDestroy() {
        compositeDisposable.clear()
    }

    override fun onShareClicked() {
        view.share()
    }
}
