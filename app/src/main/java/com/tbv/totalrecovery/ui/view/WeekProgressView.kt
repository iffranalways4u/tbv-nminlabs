package com.tbv.totalrecovery.ui.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.model.User

class WeekProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : ConstraintLayout(context, attrs, defStyle) {

    private val mondayImageView: ImageView
    private val tuesdayImageView: ImageView
    private val wednesdayImageView: ImageView
    private val thursdayImageView: ImageView
    private val fridayImageView: ImageView
    private val saturdayImageView: ImageView
    private val sundayImageView: ImageView

    init {
        LayoutInflater.from(context).inflate(R.layout.layout_week_progress, this, true)
        mondayImageView = findViewById(R.id.mondayImageView)
        tuesdayImageView = findViewById(R.id.tuesdayImageView)
        wednesdayImageView = findViewById(R.id.wednesdayImageView)
        thursdayImageView = findViewById(R.id.thursdayImageView)
        fridayImageView = findViewById(R.id.fridayImageView)
        saturdayImageView = findViewById(R.id.saturdayImageView)
        sundayImageView = findViewById(R.id.sundayImageView)
    }

    fun setProgress(attendance: List<User.WeekdayAttendance>) {
        if (attendance.size != 7) {
            throw Exception("Passed less or more than 7 days for week progress")
        }

        setImageResource(attendance[0], mondayImageView)
        setImageResource(attendance[1], tuesdayImageView)
        setImageResource(attendance[2], wednesdayImageView)
        setImageResource(attendance[3], thursdayImageView)
        setImageResource(attendance[4], fridayImageView)
        setImageResource(attendance[5], saturdayImageView)
        setImageResource(attendance[6], sundayImageView)
    }

    private fun setImageResource(attendance: User.WeekdayAttendance, imageView: ImageView) {
        val res: Int = when (attendance) {
            User.WeekdayAttendance.EMPTY -> R.drawable.ic_unchecked
            User.WeekdayAttendance.UNVERIFIED -> R.drawable.ic_home_day_unverified
            User.WeekdayAttendance.PENDING -> R.drawable.ic_home_day_pending
            User.WeekdayAttendance.VERIFIED -> R.drawable.ic_home_day_verified
            User.WeekdayAttendance.EXCEEDED -> R.drawable.ic_home_day_exceeded
        }

        imageView.setImageResource(res)
    }
}
