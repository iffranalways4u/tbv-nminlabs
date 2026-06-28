package com.tbv.totalrecovery.ui.fragment.eula

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.Button
import androidx.fragment.app.Fragment
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.ui.fragment.login.LoginFragment
import javax.inject.Inject

class EulaFragment : Fragment(), Eula.View {

    companion object {
        fun newInstance() = EulaFragment()
    }

    @Inject
    lateinit var presenter: EulaPresenter

    private val agreeButton: Button
        get() = requireView().findViewById(R.id.agreeButton)
    private val eulaWebView: WebView
        get() = requireView().findViewById(R.id.eulaWebView)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_eula, container, false)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        presenter.init()
        agreeButton.setOnClickListener { presenter.onAgreeClicked() }
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(EulaModule(this))
            .inject(this)
    }

    override fun showEula(i: String) {
        val filename = "eula.html"
        val html = activity?.application?.assets?.open(filename)?.bufferedReader().use {
            it?.readText()
        }

        eulaWebView.loadData(html!!, null, "utf8")
    }

    override fun showEulaUrl(url: String) {
        eulaWebView.loadUrl(url)
    }

    override fun startLogin() {
        fragmentManager
            ?.beginTransaction()
            ?.replace(R.id.frameContent, LoginFragment.newInstance())
            ?.addToBackStack(null)
            ?.commit()
    }
}
