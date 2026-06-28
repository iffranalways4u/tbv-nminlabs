package com.tbv.totalrecovery.ui.fragment.verifiedCheckOut

import android.app.Activity.RESULT_OK
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.FileProvider.getUriForFile
import androidx.fragment.app.DialogFragment
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.ui.activity.addNotes.AddNotesActivity
import com.tbv.totalrecovery.ui.activity.addNotes.AddNotesActivity.Companion.EXTRA_NOTES
import com.tbv.totalrecovery.ui.view.RatingView
import org.threeten.bp.LocalDateTime
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject

class VerifiedCheckoutFragment : DialogFragment(), VerifiedCheckOut.View {
    companion object {
        private const val NOTES_REQUEST_CODE = 1
        private const val EXTRA_MEETING_ID = "EXTRA_MEETING_ID"
        private const val EXTRA_MEETING_NAME = "EXTRA_MEETING_NAME"
        private const val EXTRA_MEETING_DATE = "EXTRA_MEETING_DATE"
        private const val EXTRA_MEETING_TIME_ZONE_ID = "EXTRA_MEETING_TIME_ZONE_ID"

        fun newInstance(
            meetingId: String,
            meetingName: String,
            meetingDate: LocalDateTime,
            timeZoneId: String
        ): DialogFragment {
            val fragment = VerifiedCheckoutFragment()
            val bundle = Bundle()
            bundle.putString(EXTRA_MEETING_ID, meetingId)
            bundle.putString(EXTRA_MEETING_NAME, meetingName)
            bundle.putSerializable(EXTRA_MEETING_DATE, meetingDate)
            bundle.putString(EXTRA_MEETING_TIME_ZONE_ID, timeZoneId)
            fragment.arguments = bundle
            return fragment
        }
    }

    @Inject lateinit var presenter: VerifiedCheckOutPresenter
    private lateinit var callback: VerifiedCheckoutListener
    private var notes: String? = null

    private val dialogCheckoutRatingView: RatingView
        get() = requireView().findViewById(R.id.dialogCheckoutRatingView)
    private val dialogCheckoutClose: ImageView
        get() = requireView().findViewById(R.id.dialogCheckoutClose)
    private val dialogCheckoutAddNoteButton: Button
        get() = requireView().findViewById(R.id.dialogCheckoutAddNoteButton)
    private val dialogCheckoutDoneButton: Button
        get() = requireView().findViewById(R.id.dialogCheckoutDoneButton)
    private val addToFavoritesButton: Button
        get() = requireView().findViewById(R.id.addToFavoritesButton)
    private val removeFromFavoritesButton: Button
        get() = requireView().findViewById(R.id.removeFromFavoritesButton)
    private val shareButton: Button
        get() = requireView().findViewById(R.id.shareButton)
    private val dialogCheckoutMeetingName: TextView
        get() = requireView().findViewById(R.id.dialogCheckoutMeetingName)
    private val dialogCheckoutMeetingDate: TextView
        get() = requireView().findViewById(R.id.dialogCheckoutMeetingDate)

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        // If we don't change the style it will show a white margin in API 21 and older
//        setStyle(STYLE_NORMAL, R.style.TbvDialog)
        return super.onCreateDialog(savedInstanceState)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        callback = context as VerifiedCheckoutListener
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_verified_check_out, container)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        presenter.init(
            arguments?.getString(EXTRA_MEETING_ID) ?: "",
            arguments?.getString(EXTRA_MEETING_NAME) ?: "",
            arguments?.getSerializable(EXTRA_MEETING_DATE) as LocalDateTime,
            arguments?.getString(EXTRA_MEETING_TIME_ZONE_ID) ?: ""
        )

        dialogCheckoutRatingView.setOnRateListener { presenter.onRatingSelected() }
        dialogCheckoutClose.setOnClickListener { presenter.onCloseClicked() }
        dialogCheckoutAddNoteButton.setOnClickListener { presenter.onAddNoteClicked() }
        dialogCheckoutDoneButton.setOnClickListener { presenter.onDoneClicked() }
        addToFavoritesButton.setOnClickListener { presenter.onAddToFavoritesClicked() }
        removeFromFavoritesButton.setOnClickListener { presenter.onRemoveFromFavoritesClicked() }
        shareButton.setOnClickListener { presenter.onShareClicked() }
    }

    override fun showMeetingInformation(meetingName: String, meetingDate: String) {
        dialogCheckoutMeetingName.text = meetingName
        dialogCheckoutMeetingDate.text = meetingDate
    }

    override fun enableDoneButton() {
        dialogCheckoutDoneButton.isEnabled = true
    }

    override fun disableDoneButton() {
        dialogCheckoutDoneButton.isEnabled = false
    }

    override fun startAddNoteScreen() {
        startActivityForResult(AddNotesActivity.newInstance(requireContext(), notes), NOTES_REQUEST_CODE)
    }

    override fun changeToAddNoteButton() {
        dialogCheckoutAddNoteButton.text = getString(R.string.global_add_note)
    }

    override fun changeToEditNoteButton() {
        dialogCheckoutAddNoteButton.text = getString(R.string.check_out_feedback_edit_note)
    }

    override fun getRating(): Int? = dialogCheckoutRatingView.rating
    override fun getNotes(): String? = notes

    override fun showMeetingAddedToFavorites() {
        addToFavoritesButton.visibility = View.GONE
        removeFromFavoritesButton.visibility = View.VISIBLE
    }

    override fun showMeetingRemovedFromFavorites() {
        addToFavoritesButton.visibility = View.VISIBLE
        removeFromFavoritesButton.visibility = View.GONE
    }

    override fun showAddToFavoritesError() {
    }

    override fun showRemoveFromFavoritesError() {
    }

    override fun share() {
        // Solution from: https://stackoverflow.com/questions/9049143/android-share-intent-for-a-bitmap-is-it-possible-not-to-save-it-prior-sharing
        val context = this.context ?: return

        val bitmap = getBitmapFromAsset(context, "img_share.png")
        if (bitmap == null) {
            return
        }

        val filename = "share_image_${System.currentTimeMillis()}.png"

        try {
            val cachePath = File(context.getCacheDir(), "images")
            cachePath.mkdirs()
            val stream = FileOutputStream("$cachePath/$filename")
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.close()
        } catch (e: IOException) {
        }

        val imagePath = File(context.cacheDir, "images")
        val newFile = File(imagePath, filename)
        val contentUri = getUriForFile(context, "com.tbv.totalrecovery.fileprovider", newFile)

        if (contentUri != null) {
            val shareIntent = Intent()
            shareIntent.action = Intent.ACTION_SEND
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            shareIntent.setDataAndType(contentUri, context.getContentResolver().getType(contentUri))
            shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri)
            startActivity(Intent.createChooser(shareIntent, "Share with..."))
        }
    }

    private fun getBitmapFromAsset(context: Context, filePath: String): Bitmap? {
        val assetManager = context.assets

        val istr: InputStream
        var bitmap: Bitmap? = null
        try {
            istr = assetManager.open(filePath)
            bitmap = BitmapFactory.decodeStream(istr)
        } catch (e: IOException) {
            // handle exception
        }

        return bitmap
    }

    override fun finishScreen(notes: String?, rating: Int?) {
        callback.onVerifiedCheckoutFinished(notes, rating)
        finishScreen()
    }

    override fun finishScreen() {
        dismiss()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == NOTES_REQUEST_CODE && resultCode == RESULT_OK) {
            notes = data?.getStringExtra(EXTRA_NOTES)
            presenter.onNotesAdded(notes)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.onDestroy()
    }

    interface VerifiedCheckoutListener {
        fun onVerifiedCheckoutFinished(notes: String?, rating: Int?)
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(VerifiedCheckOutModule(this))
            .inject(this)
    }
}
