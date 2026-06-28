package com.tbv.totalrecovery.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.model.Meeting
import org.threeten.bp.LocalDateTime

class FavoriteMeetingsAdapter(
    private val meetings: MutableList<Meeting>,
    private val listener: MeetingsListener,
    private val emptyListener: EmptyMeetingsListener
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val EMPTY_HOLDER = 1
        private const val MEETING_HOLDER = 2
    }

    fun removeMeeting(meetingId: String) {
        meetings.find { it.id == meetingId }?.let {
            meetings.remove(it)
            notifyDataSetChanged()
        }
    }

    override fun getItemCount(): Int = if (meetings.isEmpty()) 1 else meetings.size
    override fun getItemViewType(position: Int): Int = if (meetings.isEmpty()) EMPTY_HOLDER else MEETING_HOLDER

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            EMPTY_HOLDER -> EmptyViewHolder(
                inflater.inflate(R.layout.item_empty_meetings, parent, false),
                emptyListener
            )
            MEETING_HOLDER -> MeetingViewHolder(
                inflater.inflate(R.layout.item_favorite_meeting, parent, false),
                listener
            )
            else -> EmptyViewHolder(
                inflater.inflate(R.layout.item_empty_meetings, parent, false),
                emptyListener
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is EmptyViewHolder -> holder.bind()
            is MeetingViewHolder -> holder.bind(meetings[position])
        }
    }

    private class MeetingViewHolder(itemView: View, val listener: MeetingsListener) :
        RecyclerView.ViewHolder(itemView) {

        private val meetingRoot: ConstraintLayout = itemView.findViewById(R.id.meetingRoot)
        private val disabledOverlay: FrameLayout = itemView.findViewById(R.id.disabledOverlay)
        private val meetingNameTextView: TextView = itemView.findViewById(R.id.meetingNameTextView)
        private val meetingDateTextView: TextView = itemView.findViewById(R.id.meetingDateTextView)
        private val meetingAddressTextView: TextView = itemView.findViewById(R.id.meetingAddressTextView)
        private val meetingHourTextView: TextView = itemView.findViewById(R.id.meetingHourTextView)
        private val meetingProgramTextView: TextView = itemView.findViewById(R.id.meetingProgramTextView)
        private val meetingDistanceTextView: TextView = itemView.findViewById(R.id.meetingDistanceTextView)
        private val meetingRemoveButton: ImageView = itemView.findViewById(R.id.meetingRemoveButton)
        private val meetingVirtualTextView: TextView = itemView.findViewById(R.id.meetingVirtualTextView)

        fun bind(meeting: Meeting) {
            val context = itemView.context

            if ((meeting.temporarilySuspended ?: false)) {
                disabledOverlay.visibility = View.VISIBLE
                meetingNameTextView.setText(R.string.meeting_suspended)
            } else {
                disabledOverlay.visibility = View.GONE
                meetingRoot.setOnClickListener { listener.onMeetingClicked(meeting) }
                meetingNameTextView.text = meeting.name
            }

            meetingDateTextView.text = listener.formatDateTime(meeting.nextMeeting, meeting.timezoneId)
            meetingAddressTextView.text = context.getString(
                R.string.meetings_address,
                meeting.address.street,
                meeting.address.city,
                meeting.address.state
            )

            meetingHourTextView.text = listener.formatTime(meeting.nextMeeting)
            meetingProgramTextView.text = meeting.program.name
            meetingProgramTextView.setTextColor(meeting.program.getColor(context))
            meetingDistanceTextView.text = if (meeting.location.distance == null) ""
            else listener.formatDistance(meeting.location.distance!!)

            meetingRemoveButton.setOnClickListener { listener.onRemoveClicked(meeting.id) }

            meetingVirtualTextView.visibility = if (meeting.allowsVirtual) View.VISIBLE else View.GONE
        }
    }

    private class EmptyViewHolder(
        itemView: View,
        private val listener: EmptyMeetingsListener
    ) : RecyclerView.ViewHolder(itemView) {

        private val noMeetingsTitle: TextView = itemView.findViewById(R.id.noMeetingsTitle)
        private val noMeetingsDescription: TextView = itemView.findViewById(R.id.noMeetingsDescription)
        private val searchMeetingsButton: Button = itemView.findViewById(R.id.searchMeetingsButton)

        fun bind() {
            val context = itemView.context
            noMeetingsTitle.text = context.getString(R.string.meetings_empty_favorites_meetings_title)
            noMeetingsDescription.text = context.getString(R.string.meetings_empty_favorite_meetings_description)
            searchMeetingsButton.setOnClickListener { listener.onSearchMeetingsClicked() }
        }
    }

    interface MeetingsListener {
        fun formatTime(date: LocalDateTime): String
        fun formatDateTime(date: LocalDateTime, timeZoneId: String): String
        fun formatDistance(distance: Double): String
        fun onMeetingClicked(meeting: Meeting)
        fun onRemoveClicked(meetingId: String)
    }

    interface EmptyMeetingsListener {
        fun onSearchMeetingsClicked()
    }
}
