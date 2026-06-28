package com.tbv.totalrecovery.domain.model

import android.content.Context
import android.os.Parcel
import android.os.Parcelable
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import com.tbv.totalrecovery.R

enum class Program(
    @StringRes private val textRes: Int,
    @ColorRes val colorRes: Int
) : Parcelable {
    AA(R.string.alcoholics_anonymous, R.color.color_aa_program),
    NA(R.string.narcotics_anonymous, R.color.color_na_program),
    SR(R.string.smart_recovery, R.color.color_sr_program),
    Y12(R.string.y12, R.color.color_sr_program),
    RR(R.string.refuge_recovery, R.color.color_sr_program),
    CR(R.string.celebrate_recovery, R.color.color_sr_program),
    UNKNOWN(R.string.unknown, R.color.accent);

    fun getText(context: Context): String = context.getString(textRes)
    fun getColor(context: Context): Int = ContextCompat.getColor(context, colorRes)

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(ordinal)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<Program> {
        override fun createFromParcel(parcel: Parcel): Program {
            return Program.values()[parcel.readInt()]
        }

        override fun newArray(size: Int): Array<Program?> {
            return arrayOfNulls(size)
        }

        fun fromString(name: String): Program {
            return Program.values().find { it.name == name } ?: Program.UNKNOWN
        }

        fun list(): List<Program> {
            return values().filter { it != Program.UNKNOWN }.toList()
        }
    }
}
