package com.tbv.totalrecovery.ui.fragment.editProfile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.ui.fragment.changeBasicInfo.ChangeBasicInfoFragment
import com.tbv.totalrecovery.ui.fragment.changeEmail.ChangeEmailFragment
import com.tbv.totalrecovery.ui.fragment.changePassword.ChangePasswordFragment
import com.tbv.totalrecovery.ui.fragment.profilePhoto.ProfilePhotoFragment
import com.tbv.totalrecovery.ui.fragment.sobrietyBirthday.SobrietyBirthdayFragment
import javax.inject.Inject

class EditProfileFragment : Fragment(), EditProfile.View {

    companion object {
        fun newInstance() = EditProfileFragment()
    }

    @Inject lateinit var presenter: EditProfilePresenter

    private val emailLayout: ConstraintLayout
        get() = requireView().findViewById(R.id.emailLayout)
    private val passwordLayout: ConstraintLayout
        get() = requireView().findViewById(R.id.passwordLayout)
    private val basicInfoLayout: ConstraintLayout
        get() = requireView().findViewById(R.id.basicInfoLayout)
    private val profilePhotoLayout: ConstraintLayout
        get() = requireView().findViewById(R.id.profilePhotoLayout)
    private val profileSobrietyDateLayout: ConstraintLayout
        get() = requireView().findViewById(R.id.profileSobrietyDateLayout)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_edit_profile, container, false)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activity?.findViewById<TextView>(R.id.toolbarTitleTextView)?.text = getString(R.string.edit_profile_title)

        emailLayout.setOnClickListener { presenter.onEmailClicked() }
        passwordLayout.setOnClickListener { presenter.onPasswordClicked() }
        basicInfoLayout.setOnClickListener { presenter.onBasicInfoClicked() }
        profilePhotoLayout.setOnClickListener { presenter.onProfilePhotoClicked() }
        profileSobrietyDateLayout.setOnClickListener { presenter.onSobrietyDateClicked() }
    }

    override fun startEditEmailScreen() {
        replaceFragment(ChangeEmailFragment.newInstance())
    }

    override fun startEditPasswordScreen() {
        replaceFragment(ChangePasswordFragment.newInstance())
    }

    override fun startEditBasicInfoScreen() {
        replaceFragment(ChangeBasicInfoFragment.newInstance())
    }

    override fun startEditProfilePhotoScreen() {
        replaceFragment(ProfilePhotoFragment.newInstance(true))
    }

    override fun startEditSobrietyDateScreen() {
        replaceFragment(SobrietyBirthdayFragment.newInstance(true))
    }

    private fun replaceFragment(fragment: Fragment) {
        fragmentManager
            ?.beginTransaction()
            ?.replace(R.id.settingsContent, fragment)
            ?.addToBackStack(null)
            ?.commit()
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(EditProfileModule(this))
            .inject(this)
    }
}
