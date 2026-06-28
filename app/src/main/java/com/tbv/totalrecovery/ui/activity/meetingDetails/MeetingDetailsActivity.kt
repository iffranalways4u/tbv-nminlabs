package com.tbv.totalrecovery.ui.activity.meetingDetails

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.constraintlayout.widget.Group
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.domain.model.CheckInMode
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.Validation
import com.tbv.totalrecovery.ui.activity.checkIn.CheckInActivity
import com.tbv.totalrecovery.ui.activity.checkedIn.CheckedInActivity
import com.tbv.totalrecovery.ui.fragment.dialog.InformationDialog
import com.tbv.totalrecovery.ui.fragment.dialog.OutOfMeetingRangeDialog
import com.tbv.totalrecovery.ui.fragment.dialog.VirtualCheckInDialog
import com.tbv.totalrecovery.ui.view.RatingView
import com.tbv.totalrecovery.ui.view.ScrollableMapFragment
import timber.log.Timber
import javax.inject.Inject

class MeetingDetailsActivity :
    AppCompatActivity(),
    MeetingDetails.View,
    OutOfMeetingRangeDialog.OutOfMeetingRangeDialogListener,
    VirtualCheckInDialog.VirtualCheckInDialogListener {

    companion object {
        private const val EXTRA_MEETING = "EXTRA_MEETING"
        private const val EXTRA_ATTENDANCE = "EXTRA_ATTENDANCE"

        fun newInstance(context: Context, attendance: Attendance): Intent {
            val intent = Intent(context, MeetingDetailsActivity::class.java)
            intent.putExtra(EXTRA_ATTENDANCE, attendance)
            return intent
        }

        fun newInstance(context: Context, meeting: Meeting): Intent {
            val intent = Intent(context, MeetingDetailsActivity::class.java)
            intent.putExtra(EXTRA_MEETING, meeting)
            return intent
        }
    }

    @Inject lateinit var presenter: MeetingDetailsPresenter
    private var map: GoogleMap? = null

    private val toolbar: Toolbar by lazy { findViewById(R.id.toolbar) }
    private val toolbarTitleTextView: TextView by lazy { findViewById(R.id.toolbarTitleTextView) }
    private val scrollView: ScrollView by lazy { findViewById(R.id.scrollView) }
    private val progressOverlay: FrameLayout by lazy { findViewById(R.id.progressOverlay) }
    private val getDirectionsButton: Button by lazy { findViewById(R.id.getDirectionsButton) }
    private val checkInButton: Button by lazy { findViewById(R.id.checkInButton) }
    private val addToCalendarButton: Button by lazy { findViewById(R.id.addToCalendarButton) }
    private val addToFavoritesButton: Button by lazy { findViewById(R.id.addToFavoritesButton) }
    private val removeFromFavoritesButton: Button by lazy { findViewById(R.id.removeFromFavoritesButton) }
    private val reportProblemButton: Button by lazy { findViewById(R.id.reportProblemButton) }
    private val buttonHintTextView: TextView by lazy { findViewById(R.id.buttonHintTextView) }
    private val meetingMoreDetailsTextView: TextView by lazy { findViewById(R.id.meetingMoreDetailsTextView) }
    private val meetingNameTextView: TextView by lazy { findViewById(R.id.meetingNameTextView) }
    private val meetingDateTextView: TextView by lazy { findViewById(R.id.meetingDateTextView) }
    private val meetingAddressTextView: TextView by lazy { findViewById(R.id.meetingAddressTextView) }
    private val meetingHourTextView: TextView by lazy { findViewById(R.id.meetingHourTextView) }
    private val meetingProgramTextView: TextView by lazy { findViewById(R.id.meetingProgramTextView) }
    private val meetingDetailProgramTextView: TextView by lazy { findViewById(R.id.meetingDetailProgramTextView) }
    private val meetingDistanceTextView: TextView by lazy { findViewById(R.id.meetingDistanceTextView) }
    private val meetingVirtualTextView: TextView by lazy { findViewById(R.id.meetingVirtualTextView) }
    private val meetingStatusHintTextView: TextView by lazy { findViewById(R.id.meetingStatusHintTextView) }
    private val meetingStatusTextView: TextView by lazy { findViewById(R.id.meetingStatusTextView) }
    private val attendanceStatusTextView: TextView by lazy { findViewById(R.id.attendanceStatusTextView) }
    private val attendanceStatusReasonTextView: TextView by lazy { findViewById(R.id.attendanceStatusReasonTextView) }
    private val notesTextView: TextView by lazy { findViewById(R.id.notesTextView) }
    private val notesGroup: Group by lazy { findViewById(R.id.notesGroup) }
    private val ratingGroup: Group by lazy { findViewById(R.id.ratingGroup) }
    private val statusGroup: Group by lazy { findViewById(R.id.statusGroup) }
    private val ratingView: RatingView by lazy { findViewById(R.id.ratingView) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meeting_details)
        injectDependencies()

        intent?.getParcelableExtra<Attendance>(EXTRA_ATTENDANCE)?.let {
            presenter.init(it)
        }

        intent?.getParcelableExtra<Meeting>(EXTRA_MEETING)?.let {
            presenter.init(it)
        }

        setUpActionBar()
        getDirectionsButton.setOnClickListener { presenter.onGetDirectionsClicked() }
        checkInButton.setOnClickListener { presenter.onCheckInClicked() }
        addToCalendarButton.setOnClickListener { presenter.onAddToCalendarClicked(this) }
        addToFavoritesButton.setOnClickListener { presenter.onAddToFavoritesClicked() }
        removeFromFavoritesButton.setOnClickListener { presenter.onRemoveFromFavoritesClicked() }
        reportProblemButton.setOnClickListener { presenter.onReportProblemClicked() }
        meetingMoreDetailsTextView.visibility = View.GONE
    }

    private fun setUpActionBar() {
        setSupportActionBar(toolbar)
        toolbarTitleTextView.text = getString(R.string.meeting_details_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    override fun hideButtons() {
        getDirectionsButton.visibility = View.GONE
        checkInButton.visibility = View.GONE
        buttonHintTextView.visibility = View.GONE
        addToCalendarButton.visibility = View.GONE
        addToFavoritesButton.visibility = View.GONE
    }

    override fun showAttendanceInformation(validation: Validation, notes: String?, rating: Int?) {
        // Notes
        notesGroup.visibility = if (notes == null) View.GONE else View.VISIBLE
        notesTextView.text = notes

        // Rating
        ratingGroup.visibility = if (rating == null) View.GONE else View.VISIBLE
        ratingView.rating = rating

        // Top Status
        meetingStatusHintTextView.visibility = View.VISIBLE
        meetingStatusTextView.visibility = View.VISIBLE
        meetingStatusTextView.setText(validation.title)
        meetingStatusTextView.setTextColor(ContextCompat.getColor(this, validation.titleColor))

        // Bottom Status
        statusGroup.visibility = View.VISIBLE
        attendanceStatusTextView.setText(validation.title)
        attendanceStatusTextView.setTextColor(ContextCompat.getColor(this, validation.titleColor))
        attendanceStatusReasonTextView.setText(validation.reason)
    }

    override fun showMeetingInformation(
        name: String,
        time: String,
        dateTime: String,
        street: String,
        city: String,
        state: String,
        distance: String?,
        program: Program,
        allowsVirtual: Boolean
    ) {
        meetingNameTextView.text = name
        meetingDateTextView.text = dateTime
        meetingAddressTextView.text = getString(
            R.string.meetings_address,
            street,
            city,
            state
        )

        meetingHourTextView.text = time
        meetingProgramTextView.text = program.name
        meetingProgramTextView.setTextColor(program.getColor(this))
        meetingDetailProgramTextView.text = program.getText(this)
        updateDistance(distance)
        meetingVirtualTextView.visibility = if (allowsVirtual) View.VISIBLE else View.GONE
    }

    override fun updateDistance(distance: String?) {
        meetingDistanceTextView.text = distance ?: ""
    }

    override fun loadMap() {
        val mapFragment = supportFragmentManager.findFragmentById(R.id.mapFragment) as ScrollableMapFragment
        mapFragment.getMapAsync { googleMap ->
            map = googleMap
            presenter.onMapLoaded()
        }
        mapFragment.setOnMapTouchListener { scrollView.requestDisallowInterceptTouchEvent(true) }
    }

    override fun initMapUi() {
        map?.setOnMapClickListener { presenter.onMapClicked() }
        map?.uiSettings?.isMapToolbarEnabled = false
        map?.uiSettings?.isCompassEnabled = false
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

    override fun startNavigationScreen(latLng: LatLng) {
        val gmmIntentUri = Uri.parse("google.navigation:q=${latLng.latitude},${latLng.longitude}")
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
        mapIntent.setPackage("com.google.android.apps.maps") /* Always open Google Maps */
        if (mapIntent.resolveActivity(packageManager) != null) {
            Timber.d("Sending navigation query to Google Maps: $gmmIntentUri")
            startActivity(mapIntent)
        }
    }

    override fun startCheckInScreen(meetingId: String, overrideLocation: LatLng?, checkInMode: CheckInMode) {
        startActivity(
            CheckInActivity.newInstance(
                this, meetingId,
                overrideLocation?.latitude, overrideLocation?.longitude, checkInMode
            )
        )
    }

    override fun startCheckedInScreen(attendance: Attendance) {
        startActivity(CheckedInActivity.newInstance(this, attendance))
    }

    override fun showMeetingAddedToFavorites() {
        addToFavoritesButton.visibility = View.GONE
        removeFromFavoritesButton.visibility = View.VISIBLE
    }

    override fun showMeetingRemovedFromFavorites() {
        addToFavoritesButton.visibility = View.VISIBLE
        removeFromFavoritesButton.visibility = View.GONE
    }

    override fun showAddToFavoritesError() {
        Toast.makeText(this, R.string.meeting_details_add_to_favorites_error, Toast.LENGTH_SHORT).show()
    }

    override fun showRemoveFromFavoritesError() {
        Toast.makeText(this, R.string.meeting_details_remove_from_favorites_error, Toast.LENGTH_SHORT).show()
    }

    override fun showAlreadyCheckedInHint() {
        buttonHintTextView.text = getString(R.string.meeting_details_already_checked_in_hint)
    }

    override fun showTooFarAwayHint() {
        buttonHintTextView.text = getString(R.string.meeting_details_too_far_away_hint)
    }

    override fun showTooEarlyHint(timeRemaining: String) {
        buttonHintTextView.text = getString(R.string.meeting_details_too_early_hint, timeRemaining)
    }

    override fun showTooLateHint() {
        buttonHintTextView.text = getString(R.string.meeting_details_too_late_hint)
    }

    override fun showCheckInHint(meetingName: String) {
        buttonHintTextView.text = getString(R.string.meeting_details_check_in_hint, meetingName)
    }

    override fun showAlreadyCheckedInDialog() {
        val dialog = InformationDialog.newInstance(
            resources,
            getString(R.string.meeting_details_you_cant_check_in_title),
            getString(R.string.meeting_details_already_checked_in_hint)
        )
        dialog.show(supportFragmentManager, InformationDialog::class.java.simpleName)
    }

    override fun showTooFarAwayDialog() {
        val dialog = OutOfMeetingRangeDialog.newInstance(resources)
        dialog.show(supportFragmentManager, InformationDialog::class.java.simpleName)
    }

    override fun onOverrideMeetingLocation() {
        presenter.onCheckInWithOverriddenLocation()
    }

    override fun showVirtualMeetingDialog(password: String?) {
        val dialog = VirtualCheckInDialog.newInstance(resources, password)
        dialog.show(supportFragmentManager, InformationDialog::class.java.simpleName)
    }

    override fun onVirtualCheckIn() {
        presenter.onCheckInVirtual()
    }

    override fun showTooEarlyDialog(timeRemaining: String) {
        val dialog = InformationDialog.newInstance(
            resources,
            getString(R.string.meeting_details_you_cant_check_in_title),
            getString(R.string.meeting_details_too_early_hint, timeRemaining)
        )
        dialog.show(supportFragmentManager, InformationDialog::class.java.simpleName)
    }

    override fun finishScreen() {
        finish()
    }

    override fun showProgressBar() {
        progressOverlay.visibility = View.VISIBLE
    }

    override fun hideProgressBar() {
        progressOverlay.visibility = View.GONE
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        presenter.onActivityResult(this, requestCode, resultCode)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        presenter.onRequestPermissionsResult(this, requestCode, grantResults)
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

    override fun onResume() {
        super.onResume()
        presenter.onResume(this)
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    private fun injectDependencies() {
        (application as TBVApplication).appComponent
            .plus(MeetingDetailsModule(this))
            .inject(this)
    }

    override fun sendEmail(recipient: String, subject: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "message/rfc822"
        intent.putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
        intent.putExtra(Intent.EXTRA_SUBJECT, subject)
        intent.putExtra(Intent.EXTRA_TEXT, body)
        try {
            startActivity(Intent.createChooser(intent, getString(R.string.send_email_title)))
        } catch (ex: android.content.ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.send_email_error), Toast.LENGTH_SHORT).show()
        }
    }
}
