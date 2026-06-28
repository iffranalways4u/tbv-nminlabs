package com.tbv.totalrecovery.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.dto.HeaderItem
import com.tbv.totalrecovery.domain.model.Suggestion

class SuggestionsAdapter(
    private val suggestions: List<Any>,
    private val listener: SuggestionsListener
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 1
        private const val TYPE_SUGGESTION = 2
    }

    override fun getItemCount(): Int = suggestions.size
    override fun getItemViewType(position: Int): Int {
        return when {
            suggestions[position] is HeaderItem -> TYPE_HEADER
            suggestions[position] is Suggestion -> TYPE_SUGGESTION
            else -> throw RuntimeException("There is no ViewHolder that matches the type")
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER ->
                HeaderViewHolder(inflater.inflate(R.layout.item_suggestion_header, parent, false))
            TYPE_SUGGESTION ->
                SuggestionViewHolder(inflater.inflate(R.layout.item_suggestion, parent, false), listener)
            else -> SuggestionViewHolder(inflater.inflate(R.layout.item_suggestion, parent, false), listener)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeaderViewHolder -> holder.bind(suggestions[position] as HeaderItem)
            is SuggestionViewHolder -> holder.bind(suggestions[position] as Suggestion)
        }
    }

    private class HeaderViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        private val headerTextView: TextView = itemView.findViewById(R.id.headerTextView)

        fun bind(headerItem: HeaderItem) {
            headerTextView.setText(headerItem.localizedText)
        }
    }

    private class SuggestionViewHolder(itemView: View, val listener: SuggestionsListener) :
        RecyclerView.ViewHolder(itemView) {

        private val suggestionRoot: ConstraintLayout = itemView.findViewById(R.id.suggestionRoot)
        private val suggestionTextView: TextView = itemView.findViewById(R.id.suggestionTextView)

        fun bind(suggestion: Suggestion) {
            suggestionRoot.setOnClickListener { listener.onSuggestionClicked(suggestion) }
            suggestionTextView.text = suggestion.term
        }
    }

    interface SuggestionsListener {
        fun onSuggestionClicked(suggestion: Suggestion)
    }
}
