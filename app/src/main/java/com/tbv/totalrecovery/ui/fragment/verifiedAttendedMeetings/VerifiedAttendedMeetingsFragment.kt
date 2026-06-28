package com.tbv.totalrecovery.ui.fragment.verifiedAttendedMeetings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.dto.NavigationItem
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.ui.activity.main.SelectNavigationItem
import com.tbv.totalrecovery.ui.activity.meetingDetails.MeetingDetailsActivity
import com.tbv.totalrecovery.ui.adapter.PastMeetingsAdapter
import com.tbv.totalrecovery.ui.fragment.base.BaseFragment
import org.threeten.bp.LocalDateTime
import javax.inject.Inject

class VerifiedAttendedMeetingsFragment : BaseFragment(), VerifiedAttendedMeetings.View {

    companion object {
        fun newInstance() = VerifiedAttendedMeetingsFragment()
    }

    @Inject lateinit var presenter: VerifiedAttendedMeetingsPresenter

    private val attendedMeetingsRecyclerView: RecyclerView
        get() = requireView().findViewById(R.id.attendedMeetingsRecyclerView)
    private val toolbar: Toolbar
        get() = requireView().findViewById(R.id.toolbar)
    private val toolbarTitleTextView: TextView
        get() = requireView().findViewById(R.id.toolbarTitleTextView)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_verified_attended_meetings, container, false)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        presenter.refresh()

        setUpActionBar()

        attendedMeetingsRecyclerView.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )
    }

    private fun setUpActionBar() {
        val appCompatActivity = activity as AppCompatActivity?
        appCompatActivity?.setSupportActionBar(toolbar)
        toolbarTitleTextView.text = getString(R.string.verified_attended_meetings_title)
        appCompatActivity?.supportActionBar?.setDisplayHomeAsUpEnabled(true)
        appCompatActivity?.supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    override fun showVerifiedAttendedMeetings(attendance: List<Attendance>) {
        attendedMeetingsRecyclerView.adapter = PastMeetingsAdapter(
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

    override fun startPastMeetingDetail(attendance: Attendance) {
        startActivity(MeetingDetailsActivity.newInstance(requireContext(), attendance))
    }

    override fun startSearchScreen() {
        (activity as SelectNavigationItem).selectNavigationItem(NavigationItem.SEARCH)
    }

    override fun onFragmentVisible() {
        super.onFragmentVisible()
        presenter.refresh()
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(VerifiedAttendedMeetingsModule(this))
            .inject(this)
    }
}
