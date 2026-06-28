package com.tbv.totalrecovery.ui.activity.checkIn

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.CheckInMode
import com.tbv.totalrecovery.ui.activity.checkedIn.CheckedInActivity
import com.tbv.totalrecovery.ui.fragment.dialog.PhotoAuthenticationDialog
import javax.inject.Inject

class CheckInActivity :
    AppCompatActivity(),
    CheckIn.View,
    PhotoAuthenticationDialog.PhotoAuthenticationDialogListener {

    companion object {
        private const val EXTRA_MEETING_ID = "EXTRA_MEETING_ID"
        private const val EXTRA_OVERRIDE_LOCATION_LAT = "EXTRA_OVERRIDE_LOCATION_LAT"
        private const val EXTRA_OVERRIDE_LOCATION_LNG = "EXTRA_OVERRIDE_LOCATION_LNG"
        private const val EXTRA_CHECK_IN_MODE = "CHECK_IN_MODE"

        fun newInstance(
            context: Context,
            meetingId: String,
            overrideLocationLat: Double?,
            overrideLocationLng: Double?,
            checkInMode: CheckInMode
        ): Intent {
            val intent = Intent(context, CheckInActivity::class.java)
            intent.putExtra(EXTRA_MEETING_ID, meetingId)
            if (overrideLocationLat != null && overrideLocationLng != null) {
                intent.putExtra(EXTRA_OVERRIDE_LOCATION_LAT, overrideLocationLat)
                intent.putExtra(EXTRA_OVERRIDE_LOCATION_LNG, overrideLocationLng)
            }
            intent.putExtra(EXTRA_CHECK_IN_MODE, checkInMode.toString())

            return intent
        }
    }

    @Inject lateinit var presenter: CheckInPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_check_in)
        injectDependencies()

        val modeString = intent.getStringExtra(EXTRA_CHECK_IN_MODE)
        presenter.init(
            this, intent?.getStringExtra(EXTRA_MEETING_ID) ?: return,
            intent?.getDoubleExtra(EXTRA_OVERRIDE_LOCATION_LAT, 0.0) ?: 0.0,
            intent?.getDoubleExtra(EXTRA_OVERRIDE_LOCATION_LNG, 0.0) ?: 0.0,
            CheckInMode.valueOf(modeString!!)
        )
    }

    override fun showPhotoAuthenticationDialog() {
        val dialog = PhotoAuthenticationDialog.newInstance(resources)
        dialog.show(supportFragmentManager, PhotoAuthenticationDialog::class.java.simpleName)
    }

    override fun onPhotoAuthenticationDialogFinished(imageUri: Uri) {
        presenter.onPhotoVerificationDialogFinished(imageUri)
    }

    override fun onPhotoAuthenticationDialogClosed() {
        presenter.onPhotoVerificationDialogClosed()
    }

    override fun startAnimation() {
        presenter.loadGif(this, R.raw.check_in_animation, findViewById<ImageView>(R.id.checkInAnimation))
    }

    override fun startCheckedInScreen(attendance: Attendance) {
        startActivity(CheckedInActivity.newInstance(this, attendance))
    }

    override fun showBiometricAuthenticationCancelledError() {
        Toast.makeText(this, R.string.global_biometrics_cancelled, Toast.LENGTH_SHORT).show()
    }

    override fun showCheckInError() {
        Toast.makeText(this, R.string.check_in_error, Toast.LENGTH_SHORT).show()
    }

    override fun finishScreen() {
        finish()
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    private fun injectDependencies() {
        (application as TBVApplication).appComponent
            .plus(CheckInModule(this))
            .inject(this)
    }
}
