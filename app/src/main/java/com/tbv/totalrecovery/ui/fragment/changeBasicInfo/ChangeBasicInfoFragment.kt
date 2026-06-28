package com.tbv.totalrecovery.ui.fragment.changeBasicInfo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.ui.fragment.base.BaseFragment
import com.tbv.totalrecovery.ui.util.afterTextChanged
import javax.inject.Inject

class ChangeBasicInfoFragment : BaseFragment(), ChangeBasicInfo.View {

    companion object {
        fun newInstance() = ChangeBasicInfoFragment()
    }

    @Inject lateinit var presenter: ChangeBasicInfoPresenter

    private val firstNameTextInputLayout: TextInputLayout
        get() = requireView().findViewById(R.id.firstNameTextInputLayout)
    private val firstNameTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.firstNameTextInputEditText)
    private val lastNameTextInputLayout: TextInputLayout
        get() = requireView().findViewById(R.id.lastNameTextInputLayout)
    private val lastNameTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.lastNameTextInputEditText)
    private val phoneTextInputLayout: TextInputLayout
        get() = requireView().findViewById(R.id.phoneTextInputLayout)
    private val phoneTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.phoneTextInputEditText)
    private val streetTextInputLayout: TextInputLayout
        get() = requireView().findViewById(R.id.streetTextInputLayout)
    private val streetTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.streetTextInputEditText)
    private val cityTextInputLayout: TextInputLayout
        get() = requireView().findViewById(R.id.cityTextInputLayout)
    private val cityTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.cityTextInputEditText)
    private val stateTextInputLayout: TextInputLayout
        get() = requireView().findViewById(R.id.stateTextInputLayout)
    private val stateTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.stateTextInputEditText)
    private val zipTextInputLayout: TextInputLayout
        get() = requireView().findViewById(R.id.zipTextInputLayout)
    private val zipTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.zipTextInputEditText)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_change_basic_info, container, false)
        injectDependencies()
        setHasOptionsMenu(true)
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activity?.findViewById<TextView>(R.id.toolbarTitleTextView)?.text = getString(R.string.change_basic_info_title)

        presenter.init()

        firstNameTextInputEditText.afterTextChanged { presenter.onFirstNameTextChanged() }
        lastNameTextInputEditText.afterTextChanged { presenter.onLastNameTextChanged() }
        phoneTextInputEditText.afterTextChanged { presenter.onPhoneTextChanged() }
        streetTextInputEditText.afterTextChanged { presenter.onStreetTextChanged() }
        cityTextInputEditText.afterTextChanged { presenter.onCityTextChanged() }
        stateTextInputEditText.afterTextChanged { presenter.onStateTextChanged() }
        zipTextInputEditText.afterTextChanged { presenter.onZipTextChanged() }
    }

    override fun showUserInformation(user: User) {
        firstNameTextInputEditText.setText(user.firstName)
        lastNameTextInputEditText.setText(user.lastName)
        phoneTextInputEditText.setText(user.phone)
        streetTextInputEditText.setText(user.address.street)
        cityTextInputEditText.setText(user.address.city)
        stateTextInputEditText.setText(user.address.state)
        zipTextInputEditText.setText(user.address.postalCode)
    }

    override fun showFirstNameRequired() {
        firstNameTextInputLayout.error = getString(R.string.change_basic_info_required_field)
        firstNameTextInputLayout.requestFocus()
    }

    override fun showLastNameRequired() {
        lastNameTextInputLayout.error = getString(R.string.change_basic_info_required_field)
        lastNameTextInputLayout.requestFocus()
    }

    override fun showPhoneRequired() {
        phoneTextInputLayout.error = getString(R.string.change_basic_info_required_field)
        phoneTextInputLayout.requestFocus()
    }

    override fun showStreetRequired() {
        streetTextInputLayout.error = getString(R.string.change_basic_info_required_field)
        streetTextInputLayout.requestFocus()
    }

    override fun showCityRequired() {
        cityTextInputLayout.error = getString(R.string.change_basic_info_required_field)
        cityTextInputLayout.requestFocus()
    }

    override fun showStateRequired() {
        stateTextInputLayout.error = getString(R.string.change_basic_info_required_field)
        stateTextInputLayout.requestFocus()
    }

    override fun showZipRequired() {
        zipTextInputLayout.error = getString(R.string.change_basic_info_required_field)
        zipTextInputLayout.requestFocus()
    }

    override fun hideFirstNameErrors() {
        firstNameTextInputLayout.isErrorEnabled = false
    }

    override fun hideLastNameErrors() {
        lastNameTextInputLayout.isErrorEnabled = false
    }

    override fun hidePhoneErrors() {
        phoneTextInputLayout.isErrorEnabled = false
    }

    override fun hideStreetErrors() {
        streetTextInputLayout.isErrorEnabled = false
    }

    override fun hideCityErrors() {
        cityTextInputLayout.isErrorEnabled = false
    }

    override fun hideStateErrors() {
        stateTextInputLayout.isErrorEnabled = false
    }

    override fun hideZipErrors() {
        zipTextInputLayout.isErrorEnabled = false
    }

    override fun finishScreen() {
        fragmentManager?.popBackStack()
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.menu_save, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_item_save -> {
                presenter.onSaveClicked(
                    firstNameTextInputEditText.text.toString(),
                    lastNameTextInputEditText.text.toString(),
                    phoneTextInputEditText.text.toString(),
                    streetTextInputEditText.text.toString(),
                    cityTextInputEditText.text.toString(),
                    stateTextInputEditText.text.toString(),
                    zipTextInputEditText.text.toString()
                )
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(ChangeBasicInfoModule(this))
            .inject(this)
    }
}
