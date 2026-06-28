package com.tbv.totalrecovery.ui.activity.addNotes

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.databinding.ActivityAddNotesBinding
import com.tbv.totalrecovery.databinding.ToolbarColoredBinding

class AddNotesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddNotesBinding
    private lateinit var toolbarBinding: ToolbarColoredBinding

    companion object {
        const val EXTRA_NOTES = "EXTRA_NOTES"

        fun newInstance(context: Context, notes: String? = null): Intent {
            val intent = Intent(context, AddNotesActivity::class.java)
            intent.putExtra(EXTRA_NOTES, notes)
            return intent
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddNotesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        toolbarBinding = ToolbarColoredBinding.bind(binding.root)

        setUpActionBar()
        setUpEditText()
    }

    private fun setUpEditText() {
        intent.getStringExtra(EXTRA_NOTES)?.let {
            binding.notesEditText.setText(it)
            binding.notesEditText.setSelection(it.length)
        }
    }

    private fun setUpActionBar() {
        setSupportActionBar(toolbarBinding.toolbar)
        toolbarBinding.toolbarTitleTextView.text = getString(R.string.add_notes_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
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
                val intent = Intent()
                intent.putExtra(EXTRA_NOTES, binding.notesEditText.text.toString())
                setResult(RESULT_OK, intent)
                finish()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }
}
