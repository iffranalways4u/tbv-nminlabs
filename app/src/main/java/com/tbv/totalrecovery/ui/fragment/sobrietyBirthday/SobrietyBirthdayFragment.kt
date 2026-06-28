package com.tbv.totalrecovery.ui.fragment.sobrietyBirthday

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputEditText
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType
import com.tbv.totalrecovery.ui.fragment.supportTeam.SupportTeamFragment
import javax.inject.Inject

class SobrietyBirthdayFragment : Fragment(), SobrietyBirthday.View {

    companion object {
        private const val EXTRA_EDIT_MODE = "EXTRA_EDIT_MODE"

        fun newInstance(editMode: Boolean = false): SobrietyBirthdayFragment {
            val fragment = SobrietyBirthdayFragment()
            val bundle = Bundle()
            bundle.putBoolean(EXTRA_EDIT_MODE, editMode)
            fragment.arguments = bundle
            return fragment
        }
    }

    @Inject lateinit var presenter: SobrietyBirthdayPresenter

    private val dateTextInputEditText: TextInputEditText
        get() = requireView().findViewById(R.id.dateTextInputEditText)
    private val sobrietyBirthdayNextButton: ImageView
        get() = requireView().findViewById(R.id.sobrietyBirthdayNextButton)
    private val sobrietyBirthdaySkipButton: Button
        get() = requireView().findViewById(R.id.sobrietyBirthdaySkipButton)
    private val soberRadioButton: RadioButton
        get() = requireView().findViewById(R.id.soberRadioButton)
    private val cleanRadioButton: RadioButton
        get() = requireView().findViewById(R.id.cleanRadioButton)
    private val cleanAndSoberRadioButton: RadioButton
        get() = requireView().findViewById(R.id.cleanAndSoberRadioButton)
    private val sobrietyTypeRadioGroup: RadioGroup
        get() = requireView().findViewById(R.id.sobrietyTypeRadioGroup)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_sobriety_birthday, container, false)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        presenter.init(arguments?.getBoolean(EXTRA_EDIT_MODE) ?: false)
        dateTextInputEditText.setOnClickListener { presenter.onDateEditTextClicked() }
        sobrietyBirthdayNextButton.setOnClickListener { presenter.onNextClicked() }
        sobrietyBirthdaySkipButton.setOnClickListener { presenter.onSkipClicked() }

        soberRadioButton.setOnClickListener { presenter.onSobrietyDateTypeChanged(SobrietyDateType.SOBER) }
        cleanRadioButton.setOnClickListener { presenter.onSobrietyDateTypeChanged(SobrietyDateType.CLEAN) }
        cleanAndSoberRadioButton.setOnClickListener {
            presenter.onSobrietyDateTypeChanged(
                SobrietyDateType.CLEAN_AND_SOBER
            )
        }
    }

    override fun showDatePicker(year: Int, month: Int, dayOfMonth: Int, maxDate: Long) {
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            DatePickerDialog.OnDateSetListener { _, y, m, d -> presenter.onDateSelected(y, m, d) },
            year,
            month,
            dayOfMonth
        )
        datePickerDialog.datePicker.maxDate = maxDate
        datePickerDialog.show()
    }

    override fun showSelectedDate(date: String) {
        dateTextInputEditText.setText(date)
    }

    override fun showSobrietyDateType(dateType: SobrietyDateType) {
        when (dateType) {
            SobrietyDateType.SOBER -> sobrietyTypeRadioGroup.check(R.id.soberRadioButton)
            SobrietyDateType.CLEAN -> sobrietyTypeRadioGroup.check(R.id.cleanRadioButton)
            SobrietyDateType.CLEAN_AND_SOBER -> sobrietyTypeRadioGroup.check(R.id.cleanAndSoberRadioButton)
            else -> return
        }
    }

    override fun enableNextButton() {
        sobrietyBirthdayNextButton.isEnabled = true
        sobrietyBirthdayNextButton.setImageResource(R.drawable.ic_next_enabled)
    }

    override fun disableNextButton() {
        sobrietyBirthdayNextButton.isEnabled = false
        sobrietyBirthdayNextButton.setImageResource(R.drawable.ic_next_disabled)
    }

    override fun hideSkipButton() {
        sobrietyBirthdaySkipButton.visibility = View.GONE
    }

    override fun startSupportTeamScreen() {
        fragmentManager
            ?.beginTransaction()
            ?.replace(R.id.frameContent, SupportTeamFragment.newInstance())
            ?.addToBackStack(null)
            ?.commit()
    }

    override fun showProgressBar() {
        requireActivity().findViewById<FrameLayout>(R.id.progressOverlay).visibility = View.VISIBLE
    }

    override fun hideProgressBar() {
        requireActivity().findViewById<FrameLayout>(R.id.progressOverlay).visibility = View.GONE
    }

    override fun finishScreen() {
        fragmentManager?.popBackStack()
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(SobrietyBirthdayModule(this))
            .inject(this)
    }
}
