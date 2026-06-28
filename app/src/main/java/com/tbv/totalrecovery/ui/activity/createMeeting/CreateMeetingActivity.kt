package com.tbv.totalrecovery.ui.activity.createMeeting

import android.app.Activity
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class CreateMeetingActivity : AppCompatActivity(), CreateMeeting.View {

    companion object {
        const val EXTRA_MEETING = "EXTRA_MEETING"

        fun newInstance(context: Context): Intent {
            val intent = Intent(context, CreateMeetingActivity::class.java)
            return intent
        }
    }

    @Inject
    lateinit var presenter: CreateMeetingPresenter

    var selectedProgram: String? = null
    var startTime: String? = null
    var endTime: String? = null

    val displayTimeFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())
    val serverTimeFormatter = SimpleDateFormat("H:mm", Locale.getDefault())

    lateinit var fields: List<Pair<TextInputEditText, TextInputLayout>>

    private val toolbar: Toolbar by lazy { findViewById(R.id.toolbar) }
    private val toolbarTitleTextView: TextView by lazy { findViewById(R.id.toolbarTitleTextView) }
    private val nameTextInputEditText: TextInputEditText by lazy { findViewById(R.id.nameTextInputEditText) }
    private val nameTextInputLayout: TextInputLayout by lazy { findViewById(R.id.nameTextInputLayout) }
    private val startTimeTextInputEditText: TextInputEditText by lazy { findViewById(R.id.startTimeTextInputEditText) }
    private val startTimeTextInputLayout: TextInputLayout by lazy { findViewById(R.id.startTimeTextInputLayout) }
    private val endTimeTextInputEditText: TextInputEditText by lazy { findViewById(R.id.endTimeTextInputEditText) }
    private val endTimeTextInputLayout: TextInputLayout by lazy { findViewById(R.id.endTimeTextInputLayout) }
    private val streetTextInputEditText: TextInputEditText by lazy { findViewById(R.id.streetTextInputEditText) }
    private val streetTextInputLayout: TextInputLayout by lazy { findViewById(R.id.streetTextInputLayout) }
    private val cityTextInputEditText: TextInputEditText by lazy { findViewById(R.id.cityTextInputEditText) }
    private val cityTextInputLayout: TextInputLayout by lazy { findViewById(R.id.cityTextInputLayout) }
    private val stateTextInputEditText: TextInputEditText by lazy { findViewById(R.id.stateTextInputEditText) }
    private val stateTextInputLayout: TextInputLayout by lazy { findViewById(R.id.stateTextInputLayout) }
    private val zipTextInputEditText: TextInputEditText by lazy { findViewById(R.id.zipTextInputEditText) }
    private val zipTextInputLayout: TextInputLayout by lazy { findViewById(R.id.zipTextInputLayout) }
    private val programSpinner: Spinner by lazy { findViewById(R.id.programSpinner) }
    private val progressBar: FrameLayout by lazy { findViewById(R.id.progressBar) }
    private val orgOnlyLayout: LinearLayout by lazy { findViewById(R.id.orgOnlyLayout) }
    private val orgOnlyHint: TextView by lazy { findViewById(R.id.orgOnlyHint) }
    private val orgOnlyCheckbox: Switch by lazy { findViewById(R.id.orgOnlyCheckbox) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_meeting)
        injectDependencies()
        presenter.init()
        setUpActionBar()
        setUpPrograms()

        fields = listOf<Pair<TextInputEditText, TextInputLayout>>(
            Pair(nameTextInputEditText, nameTextInputLayout),
            Pair(startTimeTextInputEditText, startTimeTextInputLayout),
            Pair(endTimeTextInputEditText, endTimeTextInputLayout),
            Pair(streetTextInputEditText, streetTextInputLayout),
            Pair(cityTextInputEditText, cityTextInputLayout),
            Pair(stateTextInputEditText, stateTextInputLayout),
            Pair(zipTextInputEditText, zipTextInputLayout)
        )
        startTimeTextInputEditText.onFocusChangeListener = View.OnFocusChangeListener { v, hasFocus ->
            if (hasFocus) {
                showStartTimeDialog()
            }
        }

        endTimeTextInputEditText.onFocusChangeListener = View.OnFocusChangeListener { v, hasFocus ->
            if (hasFocus) {
                showEndTimeDialog()
            }
        }

        fields.forEach {
            it.first.addTextChangedListener(object : TextWatcher {

                override fun afterTextChanged(s: Editable) {}

                override fun beforeTextChanged(
                    s: CharSequence,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    it.second.error = null
                }
            })
        }

        presenter.fetchLocationAndAddress()
    }

    private fun setUpActionBar() {
        setSupportActionBar(toolbar)
        toolbarTitleTextView.text = getString(R.string.create_meeting_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    fun setUpPrograms() {
        val spinner = programSpinner
        ArrayAdapter.createFromResource(
            this,
            R.array.programs_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = adapter
        }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                selectedProgram = programPositionToTypeString(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                selectedProgram = null
            }
        }
    }

    fun showStartTimeDialog() {
        val rightNow = Calendar.getInstance()
        val currentHourIn24Format = rightNow.get(Calendar.HOUR_OF_DAY)
        val minute = rightNow.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(
            this@CreateMeetingActivity,
            TimePickerDialog.OnTimeSetListener { timePicker, hourOfDay, minutes ->
                val timeString = formatted12HourTime(hourOfDay, minutes)
                startTimeTextInputEditText.setText(timeString)
                startTime = formatted24HourTime(hourOfDay, minutes)
            },
            currentHourIn24Format, minute, false
        )

        timePickerDialog.show()
    }

    fun showEndTimeDialog() {
        val rightNow = Calendar.getInstance()
        val currentHourIn24Format = rightNow.get(Calendar.HOUR_OF_DAY)
        val minute = rightNow.get(Calendar.MINUTE)

        var hour = currentHourIn24Format + 1
        if (hour == 25) {
            hour = 0
        }

        val timePickerDialog = TimePickerDialog(
            this@CreateMeetingActivity,
            TimePickerDialog.OnTimeSetListener { timePicker, hourOfDay, minutes ->
                val timeString = formatted12HourTime(hourOfDay, minutes)
                endTimeTextInputEditText.setText(timeString)
                endTime = formatted24HourTime(hourOfDay, minutes)
            },
            hour, minute, false
        )

        timePickerDialog.show()
    }

    override fun showProgressBar() {
        progressBar.visibility = View.VISIBLE
    }

    override fun hideProgressBar() {
        progressBar.visibility = View.GONE
    }

    override fun showGenericError() {
        Toast.makeText(this, R.string.create_meeting_error, Toast.LENGTH_SHORT).show()
    }

    override fun setOrgOnlyVisible(visible: Boolean) {
        orgOnlyLayout.visibility = if (visible) View.VISIBLE else View.GONE
        orgOnlyHint.visibility = if (visible) View.VISIBLE else View.GONE
    }

    override fun prepopulateLocation(street: String?, city: String?, state: String?, zip: String?) {
        street?.let { streetTextInputEditText.setText(street) }
        city?.let { cityTextInputEditText.setText(city) }
        state?.let { stateTextInputEditText.setText(state) }
        zip?.let { zipTextInputEditText.setText(zip) }
    }

    override fun finish(meetingId: String) {
        val resultIntent = Intent()
        resultIntent.putExtra(CreateMeetingActivity.EXTRA_MEETING, meetingId)
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_save, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            R.id.menu_item_save -> {
                save()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    fun save() {
        var isValid = true
        fields.forEach {
            if (!validateFieldNotEmpty(it.first, it.second) && isValid) {
                isValid = false
            }
        }

        if (!isValid || selectedProgram == null) {
            return
        }

        presenter.save(
            nameTextInputEditText.text.toString(),
            selectedProgram!!,
            startTime!!,
            endTime!!,
            streetTextInputEditText.text.toString(),
            cityTextInputEditText.text.toString(),
            stateTextInputEditText.text.toString(),
            zipTextInputEditText.text.toString(),
            orgOnlyCheckbox.isChecked
        )
    }

    private fun validateFieldNotEmpty(editText: TextInputEditText, layout: TextInputLayout): Boolean {
        if (editText.text?.isBlank() ?: true) {
            layout.error = getString(R.string.change_basic_info_required_field)
            return false
        }

        return true
    }

    private fun formatted24HourTime(hours: Int, minutes: Int): String {
        val date = dateFrom(hours, minutes)
        return serverTimeFormatter.format(date)
    }

    private fun formatted12HourTime(hours: Int, minutes: Int): String {
        val date = dateFrom(hours, minutes)
        return displayTimeFormatter.format(date)
    }

    private fun dateFrom(hours: Int, minutes: Int): Date {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, hours)
        cal.set(Calendar.MINUTE, minutes)
        return cal.time
    }

    private fun programPositionToTypeString(index: Int): String? {
        return when (index) {
            0 -> null
            1 -> "AA"
            2 -> "NA"
            3 -> "SR"
            4 -> "Y12"
            5 -> "RR"
            6 -> "CR"
            else -> null
        }
    }

    private fun injectDependencies() {
        (application as TBVApplication).appComponent
            .plus(CreateMeetingModule(this))
            .inject(this)
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }
}
