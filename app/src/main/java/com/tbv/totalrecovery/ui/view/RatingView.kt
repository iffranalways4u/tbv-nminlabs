package com.tbv.totalrecovery.ui.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.tbv.totalrecovery.R

class RatingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : ConstraintLayout(context, attrs, defStyle) {

    init {
        LayoutInflater.from(context).inflate(R.layout.layout_rating, this, true)
        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.RatingView, 0, 0)
            val editable = typedArray.getBoolean(R.styleable.RatingView_rating_editable, true)

            if (editable) {
                setUpListeners()
            }

            typedArray.recycle()
        }
    }

    private var rateListener: () -> Unit = {}
    var rating: Int? = null
        set(value) {
            for (i in 0 until childCount) {
                setImageResource(value != null && i < value, getChildAt(i) as ImageView)
            }
        }

    fun setOnRateListener(listener: () -> Unit) {
        rateListener = listener
    }

    private fun setUpListeners() {
        for (i in 0 until childCount) {
            getChildAt(i).setOnClickListener {
                var position = 0
                for (j in 0 until childCount) {
                    if (it == getChildAt(j)) {
                        position = j
                        break
                    }
                }

                rating = position + 1
                rateListener()
            }
        }
    }

    private fun setImageResource(filled: Boolean, imageView: ImageView) {
        imageView.setImageResource(if (filled) R.drawable.ic_star_filled else R.drawable.ic_star_unfilled)
    }
}
