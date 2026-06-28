package com.tbv.totalrecovery.ui.fragment.meetings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.tabs.TabLayout
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.dto.NavigationItem
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.ui.activity.main.SelectNavigationItem
import com.tbv.totalrecovery.ui.activity.meetingDetails.MeetingDetailsActivity
import com.tbv.totalrecovery.ui.adapter.FavoriteMeetingsAdapter
import com.tbv.totalrecovery.ui.adapter.PastMeetingsAdapter
import com.tbv.totalrecovery.ui.fragment.base.BaseFragment
import org.threeten.bp.LocalDateTime
import javax.inject.Inject

class MeetingsFragment : BaseFragment(), Meetings.View {

    companion object {
        fun newInstance() = MeetingsFragment()
    }

    @Inject lateinit var presenter: MeetingsPresenter

    private val toolbarTitleTextView: TextView
        get() = requireView().findViewById(R.id.toolbarTitleTextView)
    private val meetingsTabLayout: TabLayout
        get() = requireView().findViewById(R.id.meetingsTabLayout)
    private val favoriteMeetingsSwipeRefreshLayout: SwipeRefreshLayout
        get() = requireView().findViewById(R.id.favoriteMeetingsSwipeRefreshLayout)
    private val pastMeetingsSwipeRefreshLayout: SwipeRefreshLayout
        get() = requireView().findViewById(R.id.pastMeetingsSwipeRefreshLayout)
    private val favoriteMeetingsRecyclerView: RecyclerView
        get() = requireView().findViewById(R.id.favoriteMeetingsRecyclerView)
    private val pastMeetingsRecyclerView: RecyclerView
        get() = requireView().findViewById(R.id.pastMeetingsRecyclerView)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_meetings, container, false)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        toolbarTitleTextView.text = getString(R.string.meetings_title)

        setUpRecyclerViews()
        setUpTabLayout()
        loadMeetings()
    }

    override fun onFragmentVisible() {
        super.onFragmentVisible()
        loadMeetings()
    }

    private fun loadMeetings() {
        when (meetingsTabLayout.selectedTabPosition) {
            0 -> presenter.loadFavoriteMeetings(this@MeetingsFragment)
            1 -> presenter.loadPastMeetings()
        }
    }

    private fun setUpRecyclerViews() {
        favoriteMeetingsSwipeRefreshLayout.setOnRefreshListener { presenter.loadFavoriteMeetings(this) }
        pastMeetingsSwipeRefreshLayout.setOnRefreshListener { presenter.loadPastMeetings() }

        favoriteMeetingsRecyclerView.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )
        pastMeetingsRecyclerView.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )
    }

    override fun showFavoriteMeetingsRefreshView() {
        favoriteMeetingsSwipeRefreshLayout.isRefreshing = true
        favoriteMeetingsSwipeRefreshLayout.visibility = View.VISIBLE
        pastMeetingsSwipeRefreshLayout.visibility = View.GONE
    }

    override fun hideFavoriteMeetingsRefreshView() {
        favoriteMeetingsSwipeRefreshLayout.isRefreshing = false
    }

    override fun showPastMeetingsRefreshView() {
        pastMeetingsSwipeRefreshLayout.isRefreshing = true
        favoriteMeetingsSwipeRefreshLayout.visibility = View.GONE
        pastMeetingsSwipeRefreshLayout.visibility = View.VISIBLE
    }

    override fun hidePastMeetingsRefreshView() {
        pastMeetingsSwipeRefreshLayout.isRefreshing = false
    }

    private fun setUpTabLayout() {
        meetingsTabLayout.addOnTabSelectedListener(object : TabLayout.BaseOnTabSelectedListener<TabLayout.Tab> {
            override fun onTabReselected(tab: TabLayout.Tab) {
                onTabSelected(tab)
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabSelected(tab: TabLayout.Tab) {
                loadMeetings()
            }
        })
    }

    override fun showFavoriteMeetings(meetings: List<Meeting>) {
        favoriteMeetingsRecyclerView.adapter = FavoriteMeetingsAdapter(
            meetings.toMutableList(),
            object : FavoriteMeetingsAdapter.MeetingsListener {
                // TODO Do not repeat the same implementation on past meetings
                override fun formatTime(date: LocalDateTime): String = presenter.formatTime(date)
                override fun formatDateTime(date: LocalDateTime, timeZoneId: String): String =
                    presenter.formatDateTime(date, timeZoneId)

                override fun formatDistance(distance: Double): String = presenter.formatDistance(distance)
                override fun onMeetingClicked(meeting: Meeting) = presenter.onFavoriteMeetingClicked(meeting)
                override fun onRemoveClicked(meetingId: String) = presenter.onRemoveClicked(meetingId)
            },
            object : FavoriteMeetingsAdapter.EmptyMeetingsListener {
                override fun onSearchMeetingsClicked() {
                    presenter.onSearchMeetingsClicked()
                }
            }
        )
    }

    override fun removeMeeting(meetingId: String) {
        (favoriteMeetingsRecyclerView.adapter as FavoriteMeetingsAdapter).removeMeeting(meetingId)
    }

    override fun showPastMeetings(attendance: List<Attendance>) {
        pastMeetingsRecyclerView.adapter = PastMeetingsAdapter(
            attendance,
            object : PastMeetingsAdapter.MeetingsListener {
                override fun formatTime(date: LocalDateTime): String = presenter.formatTime(date)
                override fun formatDateTime(date: LocalDateTime, timeZoneId: String): String =
                    presenter.formatDateTime(date, timeZoneId)

                override fun onMeetingClicked(attendance: Attendance) {
                    presenter.onPastMeetingClicked(attendance)
                }
            },
            object : PastMeetingsAdapter.EmptyMeetingsListener {
                override fun onSearchMeetingsClicked() {
                    presenter.onSearchMeetingsClicked()
                }
            }
        )
    }

    override fun startSearchScreen() {
        (activity as SelectNavigationItem).selectNavigationItem(NavigationItem.SEARCH)
    }

    override fun startFavoriteMeetingDetail(meeting: Meeting) {
        startActivity(MeetingDetailsActivity.newInstance(requireContext(), meeting))
    }

    override fun startPastMeetingDetail(attendance: Attendance) {
        startActivity(MeetingDetailsActivity.newInstance(requireContext(), attendance))
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        presenter.onRequestPermissionsResult(this, requestCode, grantResults)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        presenter.onActivityResult(this, requestCode, resultCode)
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(MeetingsModule(this))
            .inject(this)
    }
}
