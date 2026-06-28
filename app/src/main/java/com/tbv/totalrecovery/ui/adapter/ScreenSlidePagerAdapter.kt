package com.tbv.totalrecovery.ui.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.tbv.totalrecovery.domain.dto.LandingScreen
import com.tbv.totalrecovery.ui.fragment.landing.LandingFragment

class ScreenSlidePagerAdapter(
    fragmentManager: FragmentManager,
    private val screens: List<LandingScreen>
) : FragmentPagerAdapter(fragmentManager) {

    override fun getItem(position: Int): Fragment = LandingFragment.newInstance(screens[position])
    override fun getCount(): Int = screens.size
}
