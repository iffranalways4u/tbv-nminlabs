package com.tbv.totalrecovery.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.dto.PhotoSource

class PhotoSourceAdapter(
    private val items: List<PhotoSource>,
    private val clickListener: (PhotoSource) -> Unit
) : RecyclerView.Adapter<PhotoSourceAdapter.PhotoSourceViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoSourceAdapter.PhotoSourceViewHolder {
        val view: View = LayoutInflater.from(parent.context).inflate(R.layout.item_photo_source, parent, false)
        return PhotoSourceAdapter.PhotoSourceViewHolder(view, clickListener)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: PhotoSourceViewHolder, position: Int) {
        holder.bind(items[position])
    }

    class PhotoSourceViewHolder(itemView: View, private val listener: (PhotoSource) -> Unit) :
        RecyclerView.ViewHolder(itemView) {

        private val photoSourceTextView: TextView = itemView.findViewById(R.id.photoSourceTextView)
        private val photoSourceImage: ImageView = itemView.findViewById(R.id.photoSourceImage)

        fun bind(photoSource: PhotoSource) {
            photoSourceTextView.setText(photoSource.text)
            photoSourceImage.setImageResource(photoSource.image)
            itemView.setOnClickListener { listener(photoSource) }
        }
    }
}
