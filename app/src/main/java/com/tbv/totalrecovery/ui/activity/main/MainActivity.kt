package com.tbv.totalrecovery.ui.activity.main

import android.Manifest.permission.ACCESS_BACKGROUND_LOCATION
import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.Manifest.permission.POST_NOTIFICATIONS
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationItemView
import com.google.android.material.bottomnavigation.BottomNavigationMenuView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.dto.NavigationItem
import com.tbv.totalrecovery.domain.model.Attendance
import com.tbv.totalrecovery.ui.activity.checkedIn.CheckedInActivity
import com.tbv.totalrecovery.ui.adapter.MainFragmentPagerAdapter
import com.tbv.totalrecovery.ui.fragment.base.BaseFragment
import com.tbv.totalrecovery.ui.fragment.sos.SosDialog
import com.tbv.totalrecovery.ui.util.dialog
import com.tbv.totalrecovery.ui.util.permissions.getLocationPermissions
import com.tbv.totalrecovery.ui.util.permissions.hasBackgroundLocationPermission
import com.tbv.totalrecovery.ui.util.permissions.hasLocationPermissions
import com.tbv.totalrecovery.ui.util.permissions.hasNotificationPermission
import com.tbv.totalrecovery.ui.util.permissions.openAppSettings
import com.tbv.totalrecovery.ui.view.NonSwipeableViewPager
import java.util.Stack
import javax.inject.Inject

class MainActivity : AppCompatActivity(), Main.View, SelectNavigationItem {

    companion object {
        fun newInstance(context: Context): Intent = Intent(context, MainActivity::class.java)
    }

    @Inject
    lateinit var presenter: MainPresenter
    private val stack = Stack<Int>()

    private var isFirstLaunch = false

    private val bottomNavigationView: BottomNavigationView by lazy { findViewById(R.id.bottomNavigationView) }
    private val mainViewPager: NonSwipeableViewPager by lazy { findViewById(R.id.mainViewPager) }

    private val requestLocationPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[ACCESS_FINE_LOCATION] ?: false -> {
                // Precise location access granted, request background location permission.
                requestBackgroundLocationPermission()
            }

            permissions[ACCESS_COARSE_LOCATION] ?: false -> {
                // Only approximate location access granted, but we need precise location.
                requestPreciseBackgroundLocation.launch(getLocationPermissions())
            }

            else -> {
                // No location access granted.
                openAppSettings()
            }
        }
    }

    private val requestPreciseBackgroundLocation = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[ACCESS_FINE_LOCATION] ?: false -> {
                // Precise location access granted, request background location permission.
                requestBackgroundLocationPermission()
            }

            else -> {
                // No location access granted.
                openAppSettings()
            }
        }
    }

    private val requestBackgroundLocation = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (!isGranted) {
            return@registerForActivityResult
        }

        if (!hasNotificationPermission()) {
            requestNotificationPermission.launch(POST_NOTIFICATIONS)
            return@registerForActivityResult
        }

        setup(isFirstLaunch)
    }

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Permission granted or denied, proceed with setup regardless
        setup(isFirstLaunch)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        injectDependencies()

        isFirstLaunch = savedInstanceState == null

        if (!hasLocationPermissions()) {
            requestLocationPermissions.launch(getLocationPermissions())
            return
        }

        if (!hasNotificationPermission()) {
            requestNotificationPermission.launch(POST_NOTIFICATIONS)
            return
        }

        setup(isFirstLaunch)
    }

    private fun setup(isFirstLaunch: Boolean) {
        presenter.init(isFirstLaunch)
        setUpBottomNavigationView()
        setUpViewPager()
    }

    override fun startCheckedInScreen(attendance: Attendance) {
        startActivity(CheckedInActivity.newInstance(this, attendance))
    }

    @SuppressLint("RestrictedApi")
    private fun setUpBottomNavigationView() {
        // Change middle button background
        val menuView = bottomNavigationView.getChildAt(0) as BottomNavigationMenuView
        val item = menuView.getChildAt(menuView.childCount / 2) as BottomNavigationItemView
        item.setItemBackground(R.drawable.sos_item_background)

        bottomNavigationView.setOnNavigationItemSelectedListener { navItem ->
            presenter.onNavigationItemSelected(
                when (navItem.itemId) {
                    R.id.action_home -> NavigationItem.HOME
                    R.id.action_search -> NavigationItem.SEARCH
                    R.id.action_sos -> NavigationItem.SOS
                    R.id.action_meetings -> NavigationItem.MEETINGS
                    R.id.action_more -> NavigationItem.MORE
                    else -> throw Exception("Action ${navItem.itemId} is not handled")
                }
            )

            true
        }
    }

    private fun setUpViewPager() {
        mainViewPager.adapter = MainFragmentPagerAdapter(supportFragmentManager)
        mainViewPager.offscreenPageLimit = 3
    }

    override fun selectNavigationItem(navigationItem: NavigationItem) {
        bottomNavigationView.selectedItemId = when (navigationItem) {
            NavigationItem.HOME -> R.id.action_home
            NavigationItem.SEARCH -> R.id.action_search
            NavigationItem.SOS -> R.id.action_sos
            NavigationItem.MEETINGS -> R.id.action_meetings
            NavigationItem.MORE -> R.id.action_more
        }
    }

    override fun changeCurrentScreen(navigationItem: NavigationItem) {
        val itemPosition = when (navigationItem) {
            NavigationItem.HOME -> MainFragmentPagerAdapter.POSITION_HOME
            NavigationItem.MORE -> MainFragmentPagerAdapter.POSITION_MORE
            NavigationItem.SOS -> {
                val dialog = SosDialog.newInstance(resources)
                dialog.show(supportFragmentManager, SosDialog::class.java.simpleName)
                return
            }

            NavigationItem.MEETINGS -> MainFragmentPagerAdapter.POSITION_MEETINGS
            NavigationItem.SEARCH -> MainFragmentPagerAdapter.POSITION_NEARBY_MEETINGS
        }

        mainViewPager.currentItem = itemPosition

        if (stack.contains(itemPosition)) {
            stack.remove(itemPosition)
        }
        stack.push(mainViewPager.currentItem)
    }

    private fun getVisibleFragment() = supportFragmentManager.findFragmentByTag(
        "android:switcher:${R.id.mainViewPager}:${mainViewPager.currentItem}"
    )

    override fun onResume() {
        super.onResume()
        (getVisibleFragment() as? BaseFragment)?.onFragmentVisible()
    }

    override fun onBackPressed() {
        val visibleFragment = getVisibleFragment()
        if (visibleFragment != null && visibleFragment.childFragmentManager.backStackEntryCount > 0) {
            // If it has nested fragments pop them from back stack
            visibleFragment.childFragmentManager.popBackStack()
            return
        }

        if (stack.size <= 1) {
            super.onBackPressed()
            return
        }

        stack.pop()
        val itemPosition = stack.lastElement()

        mainViewPager.currentItem = itemPosition

        val menu = bottomNavigationView.menu
        // Do not call bottomNavigationView.selectedItemId because it will trigger onNavigationItemSelected
        when (itemPosition) {
            MainFragmentPagerAdapter.POSITION_HOME -> menu.findItem(R.id.action_home)
            MainFragmentPagerAdapter.POSITION_NEARBY_MEETINGS -> menu.findItem(R.id.action_search)
            MainFragmentPagerAdapter.POSITION_MEETINGS -> menu.findItem(R.id.action_meetings)
            MainFragmentPagerAdapter.POSITION_MORE -> menu.findItem(R.id.action_more)
            else -> menu.findItem(R.id.action_home)
        }.isChecked = true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        getVisibleFragment()?.onActivityResult(requestCode, resultCode, data)
    }

    private fun injectDependencies() {
        (application as TBVApplication).appComponent
            .plus(MainModule(this))
            .inject(this)
    }

    private fun requestBackgroundLocationPermission() {
        if (!hasBackgroundLocationPermission()) {
            if (shouldShowRequestPermissionRationale(ACCESS_BACKGROUND_LOCATION)) {
                showBackgroundPermissionRationale()
            } else {
                // go to app settings because launching again won't ask for permission
                openAppSettings()
            }
            return
        }

        if (!hasNotificationPermission()) {
            requestNotificationPermission.launch(POST_NOTIFICATIONS)
            return
        }

        setup(isFirstLaunch)
    }

    @SuppressLint("InlinedApi")
    private fun showBackgroundPermissionRationale() {
        dialog {
            titleRes = R.string.background_permission_rationale_title
            contentRes = R.string.background_permission_rationale_message
            positiveTextRes = R.string.location_permissions_allow_positive
            positiveAction = {
                requestBackgroundLocation.launch(ACCESS_BACKGROUND_LOCATION)
            }
        }
    }
}
