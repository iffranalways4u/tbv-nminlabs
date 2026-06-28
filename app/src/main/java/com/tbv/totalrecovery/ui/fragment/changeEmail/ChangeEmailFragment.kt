package com.tbv.totalrecovery.ui.fragment.changeEmail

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

class ChangeEmailFragment : BaseFragment(), ChangeEmail.View {

    companion object {
        fun newInstance() = ChangeEmailFragment()
    }

    @Inject lateinit var presenter: ChangeEmailPresenter

    private val emailTextInputLayout: TextInputLayout
        get() = requireView().findViewById(R.id.emailTextInputLayout)
    private val emailTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.emailTextInputEditText)
    private val passwordTextInputLayout: TextInputLayout
        get() = requireView().findViewById(R.id.passwordTextInputLayout)
    private val passwordTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.passwordTextInputEditText)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_change_email, container, false)
        injectDependencies()
        setHasOptionsMenu(true)
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activity?.findViewById<TextView>(R.id.toolbarTitleTextView)?.text = getString(R.string.change_email_title)

        presenter.init()
        emailTextInputEditText.afterTextChanged { presenter.onEmailTextChanged() }
        passwordTextInputEditText.afterTextChanged { presenter.onPasswordTextChanged() }
    }

    override fun showEmail(email: String?) {
        emailTextInputEditText.setText(email)
    }

    override fun showInvalidEmail() {
        emailTextInputLayout.error = getString(R.string.change_email_invalid)
    }

    override fun showNetworkError() {
        emailTextInputLayout.error = getString(R.string.global_network_error)
    }

    override fun showTooManyRequestsError() {
        emailTextInputLayout.error = getString(R.string.global_too_many_requests)
    }

    override fun showWrongPassword() {
        passwordTextInputLayout.error = getString(R.string.login_password_incorrect)
    }

    override fun hideEmailErrors() {
        emailTextInputLayout.isErrorEnabled = false
    }

    override fun hidePasswordErrors() {
        passwordTextInputLayout.isErrorEnabled = false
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
                    emailTextInputEditText.text.toString(),
                    passwordTextInputEditText.text.toString()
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
            .plus(ChangeEmailModule(this))
            .inject(this)
    }
}
