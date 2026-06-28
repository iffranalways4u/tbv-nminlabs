package com.tbv.totalrecovery.ui.activity.meetingNotes

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.tbv.totalrecovery.R

class MeetingNotesActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NOTES = "EXTRA_NOTES"
        const val EXTRA_MEETING_URL = "EXTRA_MEETIONG_URL"

        fun newInstance(context: Context, meetingUrl: String, notes: String): Intent {
            val intent = Intent(context, MeetingNotesActivity::class.java)
            intent.putExtra(EXTRA_NOTES, notes)
            intent.putExtra(EXTRA_MEETING_URL, meetingUrl)
            return intent
        }
    }

    private val toolbar: Toolbar by lazy { findViewById(R.id.toolbar) }
    private val toolbarTitleTextView: TextView by lazy { findViewById(R.id.toolbarTitleTextView) }
    private val meetingNotesContent: TextView by lazy { findViewById(R.id.meetingNotesContent) }
    private val continueBUtton: Button by lazy { findViewById(R.id.continueBUtton) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meeting_notes)

        setUpActionBar()
        setUpEditText()
    }

    private fun setUpEditText() {
        intent.getStringExtra(EXTRA_NOTES)?.let {
            meetingNotesContent.setText(it)
        }

        intent.getStringExtra(EXTRA_MEETING_URL)?.let { url ->
            continueBUtton.setOnClickListener {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(browserIntent)
                finish()
            }
        }
    }

    fun setUpActionBar() {
        setSupportActionBar(toolbar)
        toolbarTitleTextView.text = getString(R.string.meeting_notes_title)
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }
}
