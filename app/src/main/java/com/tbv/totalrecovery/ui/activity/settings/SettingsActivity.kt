package com.tbv.totalrecovery.ui.activity.settings

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.ui.fragment.editProfile.EditProfileFragment
import javax.inject.Inject

class SettingsActivity : AppCompatActivity(), Settings.View {

    companion object {
        fun newInstance(context: Context): Intent = Intent(context, SettingsActivity::class.java)
    }

    @Inject lateinit var presenter: SettingsPresenter

    private val toolbar: Toolbar by lazy { findViewById(R.id.toolbar) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        injectDependencies()

        presenter.init()

        setUpActionBar()
    }

    private fun setUpActionBar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    override fun showEditProfile() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.settingsContent, EditProfileFragment.newInstance())
            .commit()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun injectDependencies() {
        (application as TBVApplication).appComponent
            .plus(SettingsModule(this))
            .inject(this)
    }
}
