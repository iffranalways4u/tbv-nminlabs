package com.tbv.totalrecovery.ui.activity.checkedIn

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.ui.activity.meetingNotes.MeetingNotesActivity
import com.tbv.totalrecovery.ui.fragment.dialog.PhotoAuthenticationDialog
import com.tbv.totalrecovery.ui.fragment.dialog.TooEarlyCheckoutDialog
import com.tbv.totalrecovery.ui.fragment.dialog.TooFarCheckoutDialog
import com.tbv.totalrecovery.ui.fragment.dialog.TooLateCheckoutDialog
import com.tbv.totalrecovery.ui.fragment.verifiedCheckOut.VerifiedCheckoutFragment
import com.tbv.totalrecovery.ui.view.FocusView
import org.threeten.bp.LocalDateTime
import javax.inject.Inject

class CheckedInActivity :
        AppCompatActivity(),
        CheckedIn.View,
        VerifiedCheckoutFragment.VerifiedCheckoutListener,
        TooLateCheckoutDialog.TooLateCheckoutDialogListener,
        TooEarlyCheckoutDialog.TooEarlyCheckoutDialogListener,
        TooFarCheckoutDialog.TooFarCheckoutDialogListener,
        PhotoAuthenticationDialog.PhotoAuthenticationDialogListener {

    companion object {
        private const val EXTRA_ATTENDANCE = "EXTRA_ATTENDANCE"

        fun newInstance(context: Context, attendance: Attendance): Intent {
            val intent = Intent(context, CheckedInActivity::class.java)
            intent.putExtra(EXTRA_ATTENDANCE, attendance)
            return intent
        }
    }

    @Inject
    lateinit var presenter: CheckedInPresenter
    private var map: GoogleMap? = null

    private val checkOutButton: Button by lazy { findViewById(R.id.checkOutButton) }
    private val goToMeetingButton: Button by lazy { findViewById(R.id.goToMeetingButton) }
    private val meetingStatusTextView: TextView by lazy { findViewById(R.id.meetingStatusTextView) }
    private val toolbar: Toolbar by lazy { findViewById(R.id.toolbar) }
    private val toolbarTitleTextView: TextView by lazy { findViewById(R.id.toolbarTitleTextView) }
    private val virtualImageView: ImageView by lazy { findViewById(R.id.virtualImageView) }
    private val mapFocusView: FocusView by lazy { findViewById(R.id.mapFocusView) }
    private val progressOverlay: FrameLayout by lazy { findViewById(R.id.progressOverlay) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checked_in)
        injectDependencies()

        presenter.init(this, intent?.getParcelableExtra(EXTRA_ATTENDANCE) ?: return)
        checkOutButton.setOnClickListener { presenter.onCheckOutClicked(this) }
        goToMeetingButton.setOnClickListener { presenter.onGoToVirtualMeeting() }
    }

    override fun onResume() {
        super.onResume()
        presenter.onResume()
    }

    override fun onPause() {
        super.onPause()
        presenter.onPause()
    }

    override fun enableCheckOutButton() {
        checkOutButton.isEnabled = true
    }

    override fun disableCheckOutButton() {
        checkOutButton.isEnabled = false
    }

    override fun showMeetingInProgressStatus() {
        meetingStatusTextView.setText(R.string.checked_in_meeting_in_progress)
    }

    override fun showMeetingInProgressStatusVirtual(password: String?) {
        var message = getString(R.string.checked_in_in_progress_virtual)
        password?.let {
            message += "\n\n"
            message += getString(R.string.check_in_virtual_dialog_password_note, password)
        }
        meetingStatusTextView.setText(message)

        goToMeetingButton.visibility = View.VISIBLE
    }

    override fun showMeetingIsOverStatus() {
        meetingStatusTextView.setText(R.string.checked_in_meeting_is_over)
    }

    override fun setUpActionBar(title: String) {
        // Do not show Up Button, this screen is modal
        setSupportActionBar(toolbar)
        toolbarTitleTextView.text = title
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    override fun showVirtualMeeting() {
        val mapFragment = supportFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment
        supportFragmentManager
                .beginTransaction()
                .hide(mapFragment)
                .commit()
        virtualImageView.visibility = View.VISIBLE
    }

    override fun loadMap() {
        mapFocusView.visibility = View.VISIBLE
        val mapFragment = supportFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync { googleMap ->
            map = googleMap
            presenter.onMapLoaded()
        }
    }

    override fun initMapUi() {
        map?.uiSettings?.isMapToolbarEnabled = false
        map?.uiSettings?.isCompassEnabled = false
        map?.uiSettings?.setAllGesturesEnabled(false) /* Map can't be scrolled */
    }

    override fun changeCameraPosition(latLng: LatLng, zoom: Float) {
        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, zoom))
    }

    override fun addMarker(latLng: LatLng) {
        map?.addMarker(
                MarkerOptions()
                        .position(latLng)
                        .icon(BitmapDescriptorFactory.fromResource(R.drawable.map_marker))
        )
    }

    @SuppressLint("MissingPermission")
    override fun showUserLocation() {
        map?.isMyLocationEnabled = true
        map?.uiSettings?.isMyLocationButtonEnabled = false
    }

    override fun showTooFarCheckoutDialog(meetingName: String, meetingDate: LocalDateTime, timeZoneId: String) {
        val dialog = TooFarCheckoutDialog.newInstance(resources, meetingName, meetingDate, timeZoneId)
        dialog.show(supportFragmentManager, TooFarCheckoutDialog::class.java.simpleName)
    }

    override fun onTooFarCheckoutDialogFinished(notes: String?) {
        presenter.onTooFarCheckoutDialogFinished(notes)
    }

    override fun showTooEarlyCheckoutDialog(meetingName: String, meetingDate: LocalDateTime, timeZoneId: String) {
        val dialog = TooEarlyCheckoutDialog.newInstance(resources, meetingName, meetingDate, timeZoneId)
        dialog.show(supportFragmentManager, TooFarCheckoutDialog::class.java.simpleName)
    }

    override fun onTooEarlyCheckoutDialogFinished(notes: String?) {
        presenter.onTooEarlyCheckoutDialogFinished(notes)
    }

    override fun showTooLateCheckOutDialog(meetingName: String, meetingDate: LocalDateTime, timeZoneId: String) {
        val dialog = TooLateCheckoutDialog.newInstance(resources, meetingName, meetingDate, timeZoneId)
        dialog.show(supportFragmentManager, TooLateCheckoutDialog::class.java.simpleName)
    }

    override fun onTooLateCheckoutDialogFinished(notes: String?) {
        presenter.onTooLateCheckoutDialogFinished(notes)
    }

    override fun showVerifiedCheckoutDialog(
            meetingId: String,
            meetingName: String,
            meetingDate: LocalDateTime,
            timeZoneId: String
    ) {
        val dialog = VerifiedCheckoutFragment.newInstance(meetingId, meetingName, meetingDate, timeZoneId)
        dialog.show(supportFragmentManager, VerifiedCheckoutFragment::class.java.simpleName)
    }

    override fun onVerifiedCheckoutFinished(notes: String?, rating: Int?) {
        presenter.onVerifiedCheckoutFinished(notes, rating)
    }

    override fun showPhotoAuthenticationDialog() {
        val dialog = PhotoAuthenticationDialog.newInstance(resources)
        dialog.show(supportFragmentManager, PhotoAuthenticationDialog::class.java.simpleName)
    }

    override fun onPhotoAuthenticationDialogFinished(imageUri: Uri) {
        presenter.onPhotoAuthenticationDialogFinished(this, imageUri)
    }

    override fun onPhotoAuthenticationDialogClosed() {
        presenter.onPhotoAuthenticationDialogClosed()
    }

    override fun showProgressBar() {
        progressOverlay.visibility = View.VISIBLE
    }

    override fun hideProgressBar() {
        progressOverlay.visibility = View.GONE
    }

    override fun showBiometricAuthenticationCancelledError() {
        Toast.makeText(this, R.string.global_biometrics_cancelled, Toast.LENGTH_SHORT).show()
    }

    override fun showCheckoutErrorToast() {
        Toast.makeText(this, R.string.checked_in_checkout_error, Toast.LENGTH_SHORT).show()
    }

    override fun goToVirtualMeeting(virtualUrl: String?) {
        Handler().postDelayed({
            virtualUrl?.let {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(it))
                startActivity(browserIntent)
            }
        }, 1000L)
    }

    override fun goToMeetingNotes(virtualUrl: String?, meetingNotes: String) {
        val intent = MeetingNotesActivity.newInstance(this, virtualUrl ?: "", meetingNotes)
        startActivity(intent)
    }

    override fun finishScreen() {
        finish()
    }

    override fun showWrongMeetingUrlMessage() {
        val builder: AlertDialog.Builder = AlertDialog.Builder(this)
        builder.setMessage(R.string.virtual_meeting_link_not_working)
                .setTitle(R.string.warning)
                .setCancelable(false)
                .setNegativeButton(R.string.dismiss) { dialog, _ ->
                    dialog.dismiss()
                    finish()
                }
        val dialog = builder.create()
        dialog.show()
    }

    override fun onBackPressed() {
        // Do nothing, modal screen
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        presenter.onRequestPermissionsResult(this, requestCode, grantResults)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        presenter.onActivityResult(this, requestCode, resultCode)
    }

    private fun injectDependencies() {
        (application as TBVApplication).appComponent
                .plus(CheckedInModule(this))
                .inject(this)
    }
}
