package com.tbv.totalrecovery.ui.fragment.supportTeam

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.ui.activity.inviteSupportTeam.InviteSupportTeamActivity
import com.tbv.totalrecovery.ui.fragment.locationPermissions.LocationPermissionsFragment
import javax.inject.Inject

class SupportTeamFragment : Fragment(), SupportTeam.View {

    companion object {
        private const val INVITE_SUPPORT_TEAM_REQUEST_CODE = 3
        fun newInstance() = SupportTeamFragment()
    }

    @Inject lateinit var presenter: SupportTeamPresenter

    private val supportTeamAddSupportButton: Button
        get() = requireView().findViewById(R.id.supportTeamAddSupportButton)
    private val supportTeamSkipButton: Button
        get() = requireView().findViewById(R.id.supportTeamSkipButton)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_support_team, container, false)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportTeamAddSupportButton.setOnClickListener { presenter.onAddSupportClicked() }
        supportTeamSkipButton.setOnClickListener { presenter.onSkipClicked() }
    }

    override fun startLocationPermissionsScreen() {
        fragmentManager
            ?.beginTransaction()
            ?.replace(R.id.frameContent, LocationPermissionsFragment.newInstance())
            ?.addToBackStack(null)
            ?.commit()
    }

    override fun startInviteSupportTeamScreen() {
        startActivityForResult(
            InviteSupportTeamActivity.newInstance(requireContext()),
            INVITE_SUPPORT_TEAM_REQUEST_CODE
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == INVITE_SUPPORT_TEAM_REQUEST_CODE && resultCode == RESULT_OK) {
            presenter.onInviteSupportTeamScreenFinished()
        }
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(SupportTeamModule(this))
            .inject(this)
    }
}
