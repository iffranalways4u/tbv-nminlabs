package com.tbv.totalrecovery.ui.fragment.more

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ShareCompat
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.ui.activity.inviteSupportTeam.InviteSupportTeamActivity
import com.tbv.totalrecovery.ui.activity.landing.LandingActivity
import com.tbv.totalrecovery.ui.activity.settings.SettingsActivity
import com.tbv.totalrecovery.ui.fragment.base.BaseFragment
import javax.inject.Inject

class MoreFragment : BaseFragment(), More.View {

    companion object {
        fun newInstance() = MoreFragment()
    }

    @Inject lateinit var presenter: MorePresenter

    private val moreNameTextView: TextView
        get() = requireView().findViewById(R.id.moreNameTextView)
    private val moreEditProfileTextView: TextView
        get() = requireView().findViewById(R.id.moreEditProfileTextView)
    private val moreProfileImage: ImageView
        get() = requireView().findViewById(R.id.moreProfileImage)
    private val addSupportLayout: ConstraintLayout
        get() = requireView().findViewById(R.id.addSupportLayout)
    private val inviteFriendsLayout: ConstraintLayout
        get() = requireView().findViewById(R.id.inviteFriendsLayout)
    private val termsOfServiceLayout: ConstraintLayout
        get() = requireView().findViewById(R.id.termsOfServiceLayout)
    private val privacyPolicyLayout: ConstraintLayout
        get() = requireView().findViewById(R.id.privacyPolicyLayout)
    private val contactUsLayout: ConstraintLayout
        get() = requireView().findViewById(R.id.contactUsLayout)
    private val logOutLayout: ConstraintLayout
        get() = requireView().findViewById(R.id.logOutLayout)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_more, container, false)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        presenter.refresh()

        moreEditProfileTextView.setOnClickListener { presenter.onEditProfileClicked() }
        addSupportLayout.setOnClickListener { presenter.onAddSupportClicked() }
        inviteFriendsLayout.setOnClickListener { presenter.onInviteFriends() }
        termsOfServiceLayout.setOnClickListener { presenter.onTermsOfServiceClicked() }
        privacyPolicyLayout.setOnClickListener { presenter.onPrivacyPolicyClicked() }
        contactUsLayout.setOnClickListener { presenter.onContactUsClicked() }
        logOutLayout.setOnClickListener { presenter.onLogOutClicked() }
    }

    override fun showUserData(user: User) {
        moreNameTextView.text = getString(R.string.contact_full_name, user.firstName, user.lastName)
        presenter.loadImage(requireContext(), user.photoUrl, moreProfileImage)
    }

    override fun startEditProfileScreen() {
        startActivity(SettingsActivity.newInstance(requireContext()))
    }

    override fun startInviteSupportTeamScreen() {
        startActivity(InviteSupportTeamActivity.newInstance(requireContext()))
    }

    override fun shareUrl(url: String) {
        ShareCompat.IntentBuilder.from(requireActivity())
            .setType("text/plain")
            .setText(url)
            .startChooser()
    }

    override fun showBrowserUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }

    override fun startLandingScreen() {
        val intent = Intent(LandingActivity.newInstance(requireContext()))
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    override fun showLogoutErrorToast() {
        Toast.makeText(requireContext(), R.string.more_log_out_error, Toast.LENGTH_SHORT).show()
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
            .plus(MoreModule(this))
            .inject(this)
    }
}
