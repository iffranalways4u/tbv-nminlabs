package com.tbv.totalrecovery.ui.activity.onboarding

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.ui.fragment.eula.EulaFragment
import com.tbv.totalrecovery.ui.fragment.login.LoginFragment
import javax.inject.Inject

class OnboardingActivity : AppCompatActivity(), Onboarding.View {

    companion object {
        fun newInstance(context: Context): Intent = Intent(context, OnboardingActivity::class.java)
    }

    @Inject lateinit var presenter: OnboardingPresenter

    private val toolbar: Toolbar by lazy { findViewById(R.id.toolbar) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)
        injectDependencies()

        setSupportActionBar(toolbar)
        presenter.init()
    }

    override fun startEula() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frameContent, EulaFragment.newInstance())
            .commit()
    }

    override fun startLogin() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.frameContent, LoginFragment.newInstance())
            .commit()
    }

    private fun injectDependencies() {
        (application as TBVApplication).appComponent
            .plus(OnboardingModule(this))
            .inject(this)
    }
}
