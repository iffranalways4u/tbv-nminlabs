package com.tbv.totalrecovery.ui.util

import android.app.Activity
import androidx.fragment.app.Fragment

fun Activity.dialog(setup: DialogBuilder.() -> Unit) =
    DialogBuilder(this, setup = setup).build().show()

fun Fragment.dialog(setup: DialogBuilder.() -> Unit) =
    DialogBuilder(requireContext(), setup = setup).build().show()
