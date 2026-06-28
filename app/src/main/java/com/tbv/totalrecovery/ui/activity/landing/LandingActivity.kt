package com.tbv.totalrecovery.ui.activity.landing

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.AppConstants
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.dto.LandingScreen
import com.tbv.totalrecovery.ui.activity.main.MainActivity
import com.tbv.totalrecovery.ui.activity.onboarding.OnboardingActivity
import com.tbv.totalrecovery.ui.adapter.ScreenSlidePagerAdapter
import javax.inject.Inject

class LandingActivity : AppCompatActivity(), Landing.View {

    companion object {
        fun newInstance(context: Context): Intent = Intent(context, LandingActivity::class.java)
    }

    @Inject lateinit var presenter: LandingPresenter

    private val loginButton: Button by lazy { findViewById(R.id.loginButton) }
    private val requestAccessButton: Button by lazy { findViewById(R.id.requestAccessButton) }
    private val landingViewPager: ViewPager by lazy { findViewById(R.id.landingViewPager) }
    private val tabDots: TabLayout by lazy { findViewById(R.id.tabDots) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_landing)
        injectDependencies()

        presenter.init()
        loginButton.setOnClickListener { presenter.onLoginClicked() }
        requestAccessButton.setOnClickListener { presenter.onRequestAccessClicked() }
    }

    override fun showLandingScreens(screens: List<LandingScreen>) {
        landingViewPager.adapter = ScreenSlidePagerAdapter(supportFragmentManager, screens)
        tabDots.setupWithViewPager(landingViewPager)
    }

    override fun startOnboarding() {
        startActivity(OnboardingActivity.newInstance(this))
    }

    override fun startMainScreen() {
        startActivity(MainActivity.newInstance(this))
    }

    override fun startPhotoScreen() {
        startActivity(OnboardingActivity.newInstance(this))
    }

    override fun finishScreen() {
        finish()
    }

    override fun sendRequestAccessEmail(receipient: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(AppConstants.CONTACT_URL))
        startActivity(intent)
    }

    private fun injectDependencies() {
        (application as TBVApplication).appComponent
            .plus(LandingModule(this))
            .inject(this)
    }
}
