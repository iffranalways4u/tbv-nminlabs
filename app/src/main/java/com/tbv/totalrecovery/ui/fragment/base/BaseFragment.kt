package com.tbv.totalrecovery.ui.fragment.base

import android.os.Build
import android.view.View
import androidx.annotation.ColorRes
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.tbv.totalrecovery.R

abstract class BaseFragment : Fragment(), LoadingView {

    @ColorRes
    protected open fun getStatusBarColor(): Int = android.R.color.white

    override fun showProgressBar() {
        requireActivity().findViewById<View>(R.id.progressOverlay).visibility = View.VISIBLE
    }

    override fun hideProgressBar() {
        requireActivity().findViewById<View>(R.id.progressOverlay).visibility = View.GONE
    }

    override fun setUserVisibleHint(isVisibleToUser: Boolean) {
        super.setUserVisibleHint(isVisibleToUser)
        if (isVisibleToUser && view != null) {
            onFragmentVisible()
        }
    }

    private fun changeStatusBarColor() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Older versions do not support windowLightStatusBar attribute.
            // Without that attribute the status bar icons are invisible if background is white.
            requireActivity().window.statusBarColor = ResourcesCompat.getColor(resources, getStatusBarColor(), null)
        }
    }

    /**
     * Refresh contents by implementing this method
     */
    open fun onFragmentVisible() {
        changeStatusBarColor()
    }
}
