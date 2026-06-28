package com.tbv.totalrecovery.ui.activity.inviteSupportTeam

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.ContactsContract
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.model.SupportContact
import com.tbv.totalrecovery.ui.adapter.SupportContactsAdapter
import timber.log.Timber
import javax.inject.Inject

class InviteSupportTeamActivity : AppCompatActivity(), InviteSupportTeam.View {

    companion object {
        private const val PICK_CONTACTS_REQUEST_CODE = 2
        fun newInstance(context: Context): Intent = Intent(context, InviteSupportTeamActivity::class.java)
    }

    @Inject lateinit var presenter: InviteSupportTeamPresenter
    private lateinit var supportContactsAdapter: SupportContactsAdapter
    private var showDoneMenu = false

    private val toolbar: Toolbar by lazy { findViewById(R.id.toolbar) }
    private val toolbarTitleTextView: TextView by lazy { findViewById(R.id.toolbarTitleTextView) }
    private val inviteContactsButton: Button by lazy { findViewById(R.id.inviteContactsButton) }
    private val addSupportContactButton: FloatingActionButton by lazy { findViewById(R.id.addSupportContactButton) }
    private val supportContactsRecyclerView: RecyclerView by lazy { findViewById(R.id.supportContactsRecyclerView) }
    private val layoutSupportContacts: ConstraintLayout by lazy { findViewById(R.id.layoutSupportContacts) }
    private val layoutEmptySupportContacts: ConstraintLayout by lazy { findViewById(R.id.layoutEmptySupportContacts) }
    private val progressOverlay: FrameLayout by lazy { findViewById(R.id.progressOverlay) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invite_support_team)
        injectDependencies()

        presenter.init()

        setUpActionBar()
        setUpRecyclerView()
        // There are 2 buttons: one for empty state and the other when contacts are displayed
        inviteContactsButton.setOnClickListener { presenter.onInviteContactsClicked(this) }
        addSupportContactButton.setOnClickListener { presenter.onInviteContactsClicked(this) }
    }

    private fun setUpActionBar() {
        setSupportActionBar(toolbar)
        toolbarTitleTextView.text = getString(R.string.invite_support_team_toolbar_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    private fun setUpRecyclerView() {
        supportContactsRecyclerView.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
        supportContactsAdapter = SupportContactsAdapter { presenter.onContactRemoveClicked(it) }
        supportContactsRecyclerView.adapter = supportContactsAdapter
    }

    override fun showSupportContacts(supportContacts: List<SupportContact>) {
        supportContactsAdapter.addContacts(supportContacts)
    }

    override fun showSupportContact(supportContact: SupportContact) {
        supportContactsAdapter.addContact(supportContact)
    }

    override fun removeSupportContact(supportContactId: String) {
        supportContactsAdapter.removeContact(supportContactId)
    }

    override fun getContactsCount(): Int {
        return supportContactsAdapter.itemCount
    }

    override fun showEmptyView() {
        layoutSupportContacts.visibility = View.GONE
        layoutEmptySupportContacts.visibility = View.VISIBLE
    }

    override fun showContactsView() {
        layoutSupportContacts.visibility = View.VISIBLE
        layoutEmptySupportContacts.visibility = View.GONE
    }

    override fun showDoneMenu() {
        showDoneMenu = true
        invalidateOptionsMenu()
    }

    override fun startPickContactsScreen() {
        // Send intent to pick contacts from Contacts application
        val intent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
        intent.type = ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE /* Shows phone numbers for each contact */
        startActivityForResult(intent, PICK_CONTACTS_REQUEST_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        super.onActivityResult(requestCode, resultCode, intent)
        if (requestCode == PICK_CONTACTS_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            onContactSelected(intent)
        }
    }

    private fun onContactSelected(intent: Intent?) {
        var phoneNumber = ""
        var firstName = ""
        var lastName: String? = null

        // Query for Phone number
        val phoneCursor = contentResolver.query(intent?.data ?: return, null, null, null, null) ?: return

        if (phoneCursor.moveToFirst()) {
            phoneNumber = phoneCursor.getString(
                phoneCursor.getColumnIndex(
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                )
            )
            val id = phoneCursor.getString(
                phoneCursor.getColumnIndex(
                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID
                )
            )

            // Query for First Name and Last Name
            val whereName = ContactsContract.Data.MIMETYPE + " = ? AND " +
                ContactsContract.CommonDataKinds.StructuredName.CONTACT_ID + " = ?"
            val whereNameParams = arrayOf(ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE, id)
            val nameCursor = contentResolver.query(
                ContactsContract.Data.CONTENT_URI,
                null,
                whereName,
                whereNameParams,
                null
            ) ?: return
            if (nameCursor.moveToFirst()) {
                firstName = nameCursor.getString(
                    nameCursor.getColumnIndex(
                        ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME
                    )
                )
                lastName = nameCursor.getString(
                    nameCursor.getColumnIndex(
                        ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME
                    )
                )
            }

            Timber.d("Contact -> id: $id , phone : $phoneNumber, firstName: $firstName, lastName: $lastName")
            nameCursor.close()
        }
        phoneCursor.close()

        presenter.onContactPicked(firstName, lastName, phoneNumber)
    }

    override fun finishScreen() {
        setResult(Activity.RESULT_OK)
        finish()
    }

    override fun showProgressBar() {
        progressOverlay.visibility = View.VISIBLE
    }

    override fun hideProgressBar() {
        progressOverlay.visibility = View.GONE
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_done, menu)
        menu?.findItem(R.id.menu_item_done)?.isVisible = showDoneMenu
        return true
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        presenter.onRequestPermissionsResult(requestCode, grantResults)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }

            R.id.menu_item_done -> {
                presenter.onDoneClicked()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    private fun injectDependencies() {
        (application as TBVApplication).appComponent
            .plus(InviteSupportTeamModule(this))
            .inject(this)
    }

    override fun showTeamRequiredDialog() {
        Toast.makeText(this, getString(R.string.invite_support_team_required), Toast.LENGTH_LONG).show()
    }
}
