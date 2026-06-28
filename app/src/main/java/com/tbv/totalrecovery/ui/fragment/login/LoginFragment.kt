package com.tbv.totalrecovery.ui.fragment.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ImageView
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.ui.activity.main.MainActivity
import com.tbv.totalrecovery.ui.fragment.forgotPassword.ForgotPasswordDialog
import com.tbv.totalrecovery.ui.fragment.sobrietyBirthday.SobrietyBirthdayFragment
import com.tbv.totalrecovery.ui.util.afterTextChanged
import javax.inject.Inject

class LoginFragment : Fragment(), Login.View {

    companion object {
        fun newInstance() = LoginFragment()
    }

    @Inject lateinit var presenter: LoginPresenter

    private val emailTextInputLayout: TextInputLayout
        get() = requireView().findViewById(R.id.emailTextInputLayout)
    private val emailTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.emailTextInputEditText)
    private val passwordTextInputLayout: TextInputLayout
        get() = requireView().findViewById(R.id.passwordTextInputLayout)
    private val passwordTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.passwordTextInputEditText)
    private val forgotPasswordButton: View
        get() = requireView().findViewById(R.id.forgotPasswordButton)
    private val loginNextButton: ImageView
        get() = requireView().findViewById(R.id.loginNextButton)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_login, container, false)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        presenter.init()
        // ANDROID BUG: When you set android:inputType="textPassword" in a TextInputEditText the fontFamily is not used
        passwordTextInputLayout.typeface = ResourcesCompat.getFont(requireContext(), R.font.assistant_regular)
        passwordTextInputEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) presenter.onDoneClicked()
            false
        }
        forgotPasswordButton.setOnClickListener { presenter.onForgotPasswordClicked() }
        loginNextButton.setOnClickListener { presenter.onNextClicked() }
        setUpTextListeners()
    }

    override fun enableNextButton() {
        loginNextButton.isEnabled = true
        loginNextButton.setImageResource(R.drawable.ic_next_enabled)
    }

    override fun disableNextButton() {
        loginNextButton.isEnabled = false
        loginNextButton.setImageResource(R.drawable.ic_next_disabled)
    }

    override fun getEmail(): String = emailTextInputEditText.text.toString()
    override fun showEmailError(string: Int) {
        emailTextInputLayout.error = getString(string)
    }

    override fun hideEmailError() {
        emailTextInputLayout.isErrorEnabled = false
    }

    override fun getPassword(): String = passwordTextInputEditText.text.toString()
    override fun showPasswordError(string: Int) {
        passwordTextInputLayout.error = getString(string)
    }

    override fun hidePasswordError() {
        passwordTextInputLayout.isErrorEnabled = false
    }

    override fun startSobrietyBirthdayScreen() {
        fragmentManager
            ?.beginTransaction()
            ?.replace(R.id.frameContent, SobrietyBirthdayFragment.newInstance())
            ?.addToBackStack(null)
            ?.commit()
    }

    override fun startMainScreen() {
        startActivity(MainActivity.newInstance(requireContext()))
    }

    override fun showForgotPasswordDialog() {
        val dialog = ForgotPasswordDialog.newInstance(resources)
        dialog.show(fragmentManager!!, ForgotPasswordDialog::class.java.simpleName)
    }

    private fun setUpTextListeners() {
        emailTextInputEditText.afterTextChanged { presenter.onEmailTextChanged() }
        passwordTextInputEditText.afterTextChanged { presenter.onPasswordTextChanged() }
    }

    override fun showProgressBar() {
        requireActivity().findViewById<View>(R.id.progressOverlay).visibility = View.VISIBLE
    }

    override fun hideProgressBar() {
        requireActivity().findViewById<View>(R.id.progressOverlay).visibility = View.GONE
    }

    override fun finishScreen() {
        activity?.finish()
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(LoginModule(this))
            .inject(this)
    }
}
