package com.tbv.totalrecovery.ui.fragment.dialog

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.util.DateUtils
import org.threeten.bp.LocalDateTime
import javax.inject.Inject

abstract class TbvDialogFragment : DialogFragment() {

    companion object {
        private const val EXTRA_TITLE = "EXTRA_TITLE"
        private const val EXTRA_DESCRIPTION = "EXTRA_DESCRIPTION"
        private const val EXTRA_BUTTON = "EXTRA_BUTTON"
        private const val EXTRA_MEETING_NAME = "EXTRA_MEETING_NAME"
        private const val EXTRA_MEETING_DATE = "EXTRA_MEETING_DATE"
        private const val EXTRA_MEETING_TIME_ZONE_ID = "EXTRA_MEETING_TIME_ZONE_ID"

        fun getArguments(
            title: String,
            description: String,
            button: String,
            meetingName: String? = null,
            meetingDate: LocalDateTime? = null,
            timeZoneId: String = ""
        ): Bundle {
            return Bundle().apply {
                putString(EXTRA_TITLE, title)
                putString(EXTRA_DESCRIPTION, description)
                putString(EXTRA_BUTTON, button)
                putString(EXTRA_MEETING_NAME, meetingName)
                putSerializable(EXTRA_MEETING_DATE, meetingDate)
                putString(EXTRA_MEETING_TIME_ZONE_ID, timeZoneId)
            }
        }
    }

    @Inject lateinit var dateUtils: DateUtils

    protected val dialogTitle: TextView
        get() = requireView().findViewById(R.id.dialogTitle)
    protected val dialogDescription: TextView
        get() = requireView().findViewById(R.id.dialogDescription)
    protected val dialogButton: Button
        get() = requireView().findViewById(R.id.dialogButton)
    protected val dialogMeetingName: TextView
        get() = requireView().findViewById(R.id.dialogMeetingName)
    protected val dialogMeetingDate: TextView
        get() = requireView().findViewById(R.id.dialogMeetingDate)
    protected val dialogCloseButton: ImageView
        get() = requireView().findViewById(R.id.dialogCloseButton)

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        // If we don't change the style it will show a white margin in API 21 and older
        setStyle(STYLE_NORMAL, R.style.TbvDialog)
        return super.onCreateDialog(savedInstanceState)
    }

    // TODO Use different layouts instead of hiding components
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.layout_dialog, container)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        dialogTitle.text = arguments?.getString(EXTRA_TITLE)
        dialogDescription.text = arguments?.getString(EXTRA_DESCRIPTION)
        dialogButton.text = arguments?.getString(EXTRA_BUTTON)
        dialogMeetingName.text = arguments?.getString(EXTRA_MEETING_NAME)

        val date = arguments?.getSerializable(EXTRA_MEETING_DATE) as? LocalDateTime
        val timeZoneId = arguments?.getString(EXTRA_MEETING_TIME_ZONE_ID)
        if (date != null && timeZoneId != null) {
            dialogMeetingDate.text = dateUtils.getDateTimeString(date, timeZoneId)
        }

        dialogCloseButton.setOnClickListener {
            closeCallback()
            dismiss()
        }
    }

    override fun onCancel(dialog: DialogInterface) {
        super.onCancel(dialog)
        closeCallback()
    }

    abstract fun closeCallback()

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .inject(this)
    }
}
