package com.tbv.totalrecovery.ui.fragment.forgotPassword

import android.content.res.Resources
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.ui.fragment.dialog.TbvDialogFragment
import javax.inject.Inject

class ForgotPasswordDialog : TbvDialogFragment(), ForgotPassword.View {

    companion object {
        fun newInstance(resources: Resources): DialogFragment {
            val fragment = ForgotPasswordDialog()
            fragment.arguments = getArguments(
                resources.getString(R.string.forgot_password_title),
                resources.getString(R.string.forgot_password_description),
                resources.getString(R.string.forgot_password_button)
            )
            return fragment
        }
    }

    @Inject lateinit var presenter: ForgotPasswordPresenter

    private val dialogEditText: EditText
        get() = requireView().findViewById(R.id.dialogEditText)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        injectDependencies()
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        presenter.init()

        setUpEditText()
        dialogButton.setOnClickListener {
            presenter.onSubmitClicked(dialogEditText.text.toString())
        }
    }

    private fun setUpEditText() {
        dialogEditText.visibility = View.VISIBLE
        dialogEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                presenter.onEmailTextChanged(s.toString())
            }
        })
        dialogEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) presenter.onSubmitClicked(dialogEditText.text.toString())
            false
        }
    }

    override fun showEmailError() {
        Toast.makeText(requireContext(), R.string.forgot_password_email_error, Toast.LENGTH_SHORT).show()
    }

    override fun showNetworkError() {
        Toast.makeText(requireContext(), R.string.global_network_error, Toast.LENGTH_SHORT).show()
    }

    override fun showTooManyRequestsError() {
        Toast.makeText(requireContext(), R.string.global_too_many_requests, Toast.LENGTH_SHORT).show()
    }

    override fun finishScreen() {
        dismiss()
    }

    override fun disableSubmitButton() {
        dialogButton.isEnabled = false
    }

    override fun enableSubmitButton() {
        dialogButton.isEnabled = true
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    override fun closeCallback() {
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(ForgotPasswordModule(this))
            .inject(this)
    }
}
