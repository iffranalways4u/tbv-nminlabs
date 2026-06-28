package com.tbv.totalrecovery.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.model.SupportContact

class SimpleTextAdapter(
    private val items: List<SupportContact>,
    private val listener: ContactListener
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val CONTACT_HOLDER = 1
        private const val MESSAGE_ALL_CONTACTS_HOLDER = 2
    }

    override fun getItemCount(): Int = if (items.isEmpty()) 0 else items.size + 1 // Message All Contacts
    override fun getItemViewType(position: Int): Int =
        if (position == items.size) MESSAGE_ALL_CONTACTS_HOLDER else CONTACT_HOLDER

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            CONTACT_HOLDER ->
                SimpleTextViewHolder(inflater.inflate(R.layout.item_simple_contact, parent, false), listener)
            MESSAGE_ALL_CONTACTS_HOLDER ->
                MessageAllContactsViewHolder(inflater.inflate(R.layout.item_simple_contact, parent, false), listener)
            else -> SimpleTextViewHolder(inflater.inflate(R.layout.item_simple_contact, parent, false), listener)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is SimpleTextViewHolder -> holder.bind(items[position])
            is MessageAllContactsViewHolder -> holder.bind(items)
        }
    }

    class SimpleTextViewHolder(itemView: View, val listener: ContactListener) :
        RecyclerView.ViewHolder(itemView) {

        private val simpleContactRoot: FrameLayout = itemView.findViewById(R.id.simpleContactRoot)
        private val simpleContactTextView: TextView = itemView.findViewById(R.id.simpleContactTextView)

        fun bind(contact: SupportContact) {
            val context = itemView.context

            simpleContactRoot.setOnClickListener { listener.onContactClicked(contact) }
            simpleContactTextView.text =
                context.getString(R.string.contact_full_name, contact.firstName, contact.lastName ?: "")
        }
    }

    class MessageAllContactsViewHolder(itemView: View, val listener: ContactListener) :
        RecyclerView.ViewHolder(itemView) {

        private val simpleContactRoot: FrameLayout = itemView.findViewById(R.id.simpleContactRoot)
        private val simpleContactTextView: TextView = itemView.findViewById(R.id.simpleContactTextView)

        fun bind(contacts: List<SupportContact>) {
            val context = itemView.context

            simpleContactRoot.setOnClickListener { listener.onMessageAllContactsClicked(contacts) }
            simpleContactTextView.text = context.getString(R.string.sos_message_all_contacts)
        }
    }

    interface ContactListener {
        fun onContactClicked(contact: SupportContact)
        fun onMessageAllContactsClicked(contacts: List<SupportContact>)
    }
}
