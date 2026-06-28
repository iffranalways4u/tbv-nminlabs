package com.tbv.totalrecovery.ui.fragment.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.ui.activity.createMeeting.CreateMeetingActivity
import com.tbv.totalrecovery.ui.activity.meetingDetails.MeetingDetailsActivity
import com.tbv.totalrecovery.ui.fragment.base.BaseFragment
import com.tbv.totalrecovery.ui.fragment.verifiedAttendedMeetings.VerifiedAttendedMeetingsFragment
import com.tbv.totalrecovery.ui.view.WeekProgressView
import javax.inject.Inject

class HomeFragment : BaseFragment(), Home.View {

    companion object {
        fun newInstance() = HomeFragment()

        val RESULT_CODE_CREATE_MEETING = 1151
    }

    @Inject lateinit var presenter: HomePresenter

    private val taglineTextView: TextView
        get() = requireView().findViewById(R.id.taglineTextView)
    private val welcomeTextView: TextView
        get() = requireView().findViewById(R.id.welcomeTextView)
    private val mainProfileImage: ImageView
        get() = requireView().findViewById(R.id.mainProfileImage)
    private val organizationlayout: LinearLayout
        get() = requireView().findViewById(R.id.organizationlayout)
    private val orgTextView: TextView
        get() = requireView().findViewById(R.id.orgTextView)
    private val orgImageView: ImageView
        get() = requireView().findViewById(R.id.orgImageView)
    private val layoutNearestMeeting: View
        get() = requireView().findViewById(R.id.layoutNearestMeeting)
    private val createMeetingTextView: TextView
        get() = requireView().findViewById(R.id.createMeetingTextView)
    private val meetingsRequiredTextView: TextView
        get() = requireView().findViewById(R.id.meetingsRequiredTextView)
    private val unverifiedMeetingsTextView: TextView
        get() = requireView().findViewById(R.id.unverifiedMeetingsTextView)
    private val meetingsAttendedTextView: TextView
        get() = requireView().findViewById(R.id.meetingsAttendedTextView)
    private val meetingsAttendedRoot: ConstraintLayout
        get() = requireView().findViewById(R.id.meetingsAttendedRoot)
    private val weekProgressView: WeekProgressView
        get() = requireView().findViewById(R.id.weekProgressView)
    private val meetingNameTextView: TextView
        get() = requireView().findViewById(R.id.meetingNameTextView)
    private val meetingDateTextView: TextView
        get() = requireView().findViewById(R.id.meetingDateTextView)
    private val meetingAddressTextView: TextView
        get() = requireView().findViewById(R.id.meetingAddressTextView)
    private val meetingHourTextView: TextView
        get() = requireView().findViewById(R.id.meetingHourTextView)
    private val meetingProgramTextView: TextView
        get() = requireView().findViewById(R.id.meetingProgramTextView)
    private val meetingDistanceTextView: TextView
        get() = requireView().findViewById(R.id.meetingDistanceTextView)
    private val meetingVirtualTextView: TextView
        get() = requireView().findViewById(R.id.meetingVirtualTextView)
    private val meetingMoreDetailsTextView: TextView
        get() = requireView().findViewById(R.id.meetingMoreDetailsTextView)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_home, container, false)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        presenter.refresh()

        meetingMoreDetailsTextView.visibility = View.GONE
        layoutNearestMeeting.setOnClickListener { presenter.onNearestMeetingClicked() }
        meetingsAttendedRoot.setOnClickListener { presenter.onMeetingsAttendedClicked() }
        createMeetingTextView.setOnClickListener { presenter.onCreateMeetingClicked() }
    }

    override fun onFragmentVisible() {
        super.onFragmentVisible()
        for (fragment in childFragmentManager.fragments) {
            if (fragment.isVisible) {
                (fragment as? BaseFragment)?.onFragmentVisible()
            }
        }

        presenter.refresh()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            RESULT_CODE_CREATE_MEETING -> {
                val meetingId = data?.getStringExtra(CreateMeetingActivity.EXTRA_MEETING)
                if (meetingId != null) {
                    presenter.onCreatedMeeting(meetingId)
                }
            }
        }
    }

    override fun showTagline(tagline: String) {
        taglineTextView.text = tagline
    }

    override fun showOrganization(logoUrl: String?, orgName: String) {
        organizationlayout.visibility = View.VISIBLE
        orgTextView.text = getString(R.string.home_org_name_format, orgName)
        if (logoUrl != null) {
            orgImageView.visibility = View.VISIBLE
            presenter.loadImage(requireContext(), logoUrl, orgImageView)
        } else {
            orgImageView.visibility = View.GONE
        }
    }

    override fun showUserData(user: User) {
        welcomeTextView.text = getString(R.string.home_welcome, user.firstName)
        meetingsRequiredTextView.text = user.meetingsRequiredPerMonth.toString()
        unverifiedMeetingsTextView.text = user.unverifiedMeetings.toString()
        meetingsAttendedTextView.text = user.meetingsAttended.toString()
        weekProgressView.setProgress(user.weeklyAttendance)
        presenter.loadImage(requireContext(), user.photoUrl, mainProfileImage)
    }

    override fun showNearestMeeting(
        name: String,
        time: String,
        dateTime: String,
        street: String,
        city: String,
        state: String,
        distance: String?,
        program: Program,
        allowsVirtual: Boolean
    ) {
        layoutNearestMeeting.visibility = View.VISIBLE

        meetingNameTextView.text = name
        meetingDateTextView.text = dateTime
        meetingAddressTextView.text = getString(
            R.string.meetings_address,
            street,
            city,
            state
        )

        meetingHourTextView.text = time
        meetingProgramTextView.text = program.name
        meetingProgramTextView.setTextColor(program.getColor(requireContext()))
        meetingDistanceTextView.text = distance ?: ""
        meetingVirtualTextView.visibility = if (allowsVirtual) View.VISIBLE else View.GONE
    }

    override fun hideNearestMeeting() {
        layoutNearestMeeting.visibility = View.GONE
    }

    override fun startMeetingDetail(meeting: Meeting) {
        startActivity(MeetingDetailsActivity.newInstance(requireContext(), meeting))
    }

    override fun startVerifiedAttendedMeetings() {
        childFragmentManager.beginTransaction().apply {
            add(R.id.attendedMeetingsContent, VerifiedAttendedMeetingsFragment.newInstance())
            addToBackStack(null)
            commit()
        }
    }

    override fun startCreateMeeting() {
        startActivityForResult(CreateMeetingActivity.newInstance(context!!), RESULT_CODE_CREATE_MEETING)
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(HomeModule(this))
            .inject(this)
    }
}
