package com.tbv.totalrecovery.ui.fragment.changePassword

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
import com.tbv.totalrecovery.ui.fragment.base.BaseFragment
import com.tbv.totalrecovery.ui.util.afterTextChanged
import javax.inject.Inject

class ChangePasswordFragment : BaseFragment(), ChangePassword.View {

    companion object {
        fun newInstance() = ChangePasswordFragment()
    }

    @Inject lateinit var presenter: ChangePasswordPresenter

    private val newPasswordTextInputLayout: TextInputLayout
        get() = requireView().findViewById(R.id.newPasswordTextInputLayout)
    private val newPasswordTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.newPasswordTextInputEditText)
    private val oldPasswordTextInputLayout: TextInputLayout
        get() = requireView().findViewById(R.id.oldPasswordTextInputLayout)
    private val oldPasswordTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.oldPasswordTextInputEditText)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_change_password, container, false)
        injectDependencies()
        setHasOptionsMenu(true)
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activity?.findViewById<TextView>(R.id.toolbarTitleTextView)?.text = getString(R.string.change_password_title)

        oldPasswordTextInputEditText.afterTextChanged { presenter.onOldPasswordTextChanged() }
        newPasswordTextInputEditText.afterTextChanged { presenter.onNewPasswordTextChanged() }
    }

    override fun showWrongOldPassword() {
        oldPasswordTextInputLayout.error = getString(R.string.login_password_incorrect)
    }

    override fun showInvalidPassword() {
        newPasswordTextInputLayout.error = getString(R.string.change_password_invalid)
    }

    override fun showNetworkError() {
        newPasswordTextInputLayout.error = getString(R.string.global_network_error)
    }

    override fun showTooManyRequestsError() {
        newPasswordTextInputLayout.error = getString(R.string.global_too_many_requests)
    }

    override fun hideOldPasswordErrors() {
        oldPasswordTextInputLayout.isErrorEnabled = false
    }

    override fun hideNewPasswordErrors() {
        newPasswordTextInputLayout.isErrorEnabled = false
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
                    newPasswordTextInputEditText.text.toString(),
                    oldPasswordTextInputEditText.text.toString()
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
            .plus(ChangePasswordModule(this))
            .inject(this)
    }
}
