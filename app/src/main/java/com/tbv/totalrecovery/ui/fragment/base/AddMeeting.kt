package com.tbv.totalrecovery.ui.fragment.base

interface AddMeeting {
    interface View {
        fun showMeetingAddedToFavorites()
        fun showMeetingRemovedFromFavorites()

        fun showAddToFavoritesError()
        fun showRemoveFromFavoritesError()
    }

    interface Presenter {
        fun onAddToFavoritesClicked()
        fun onRemoveFromFavoritesClicked()
    }
}
