package com.tbv.totalrecovery.ui.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.tbv.totalrecovery.ui.fragment.home.HomeFragment
import com.tbv.totalrecovery.ui.fragment.meetings.MeetingsFragment
import com.tbv.totalrecovery.ui.fragment.more.MoreFragment
import com.tbv.totalrecovery.ui.fragment.nearbyMeetings.NearbyMeetingsFragment

class MainFragmentPagerAdapter(
    fragmentManager: FragmentManager
) : FragmentPagerAdapter(fragmentManager) {

    companion object {
        private const val ITEMS_COUNT = 4
        const val POSITION_HOME = 0
        const val POSITION_NEARBY_MEETINGS = 1
        const val POSITION_MEETINGS = 2
        const val POSITION_MORE = 3
    }

    override fun getItem(position: Int): Fragment {
        return when (position) {
            POSITION_HOME -> HomeFragment.newInstance()
            POSITION_NEARBY_MEETINGS -> NearbyMeetingsFragment.newInstance()
            POSITION_MEETINGS -> MeetingsFragment.newInstance()
            POSITION_MORE -> MoreFragment.newInstance()
            else -> HomeFragment.newInstance()
        }
    }

    override fun getCount(): Int = ITEMS_COUNT
}
