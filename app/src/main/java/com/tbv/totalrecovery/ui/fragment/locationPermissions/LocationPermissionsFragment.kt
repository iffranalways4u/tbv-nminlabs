package com.tbv.totalrecovery.ui.fragment.locationPermissions

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.ui.fragment.profilePhoto.ProfilePhotoFragment
import javax.inject.Inject

class LocationPermissionsFragment : Fragment(), LocationPermissions.View {

    companion object {
        fun newInstance() = LocationPermissionsFragment()
    }

    @Inject lateinit var presenter: LocationPermissionsPresenter

    private val locationPermissionsAllowButton: Button
        get() = requireView().findViewById(R.id.locationPermissionsAllowButton)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_location_permissions, container, false)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        presenter.init(requireContext())
        locationPermissionsAllowButton.setOnClickListener { presenter.onAllowClicked(this) }
    }

    override fun finishScreen() {
        parentFragmentManager.popBackStack()
    }

    override fun startProfilePhotoScreen() {
        parentFragmentManager
            .beginTransaction()
            .replace(R.id.frameContent, ProfilePhotoFragment.newInstance())
            .addToBackStack(null)
            .commit()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        presenter.onRequestPermissionsResult()
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(LocationPermissionsModule(this))
            .inject(this)
    }
}
