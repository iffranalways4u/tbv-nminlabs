package com.tbv.totalrecovery.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.model.SupportContact

class SupportContactsAdapter(private val removeListener: (supportContactId: String) -> Unit) :
    RecyclerView.Adapter<SupportContactsAdapter.SupportContactViewHolder>() {

    private val supportContacts = ArrayList<SupportContact>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SupportContactViewHolder {
        val view: View = LayoutInflater.from(parent.context).inflate(R.layout.item_support_contact, parent, false)
        return SupportContactViewHolder(view, removeListener)
    }

    override fun getItemCount(): Int = supportContacts.size

    override fun onBindViewHolder(holder: SupportContactViewHolder, position: Int) {
        holder.bind(supportContacts[position])
    }

    fun addContact(supportContact: SupportContact) {
        supportContacts.add(supportContact)
        notifyDataSetChanged()
    }

    fun addContacts(supportContacts: List<SupportContact>) {
        this.supportContacts.addAll(supportContacts)
        notifyDataSetChanged()
    }

    fun removeContact(supportContactId: String) {
        val contact = supportContacts.find { it.id == supportContactId }
        supportContacts.remove(contact)
        notifyDataSetChanged()
    }

    class SupportContactViewHolder(itemView: View, val listener: (supportContactId: String) -> Unit) :
        RecyclerView.ViewHolder(itemView) {

        private val supportContactNameTextView: TextView = itemView.findViewById(R.id.supportContactNameTextView)
        private val supportContactPhoneTextView: TextView = itemView.findViewById(R.id.supportContactPhoneTextView)
        private val supportContactRemoveButton: ImageView = itemView.findViewById(R.id.supportContactRemoveButton)

        fun bind(supportContact: SupportContact) {
            supportContactNameTextView.text = itemView.context.getString(
                R.string.contact_full_name,
                supportContact.firstName,
                supportContact.lastName ?: ""
            )
            supportContactPhoneTextView.text = supportContact.phone
            if (supportContact.isEditable) {
                supportContactRemoveButton.visibility = View.VISIBLE
                supportContactRemoveButton.setOnClickListener { listener(supportContact.id) }
            } else {
                supportContactRemoveButton.visibility = View.INVISIBLE
                supportContactRemoveButton.setOnClickListener(null)
            }
        }
    }
}
