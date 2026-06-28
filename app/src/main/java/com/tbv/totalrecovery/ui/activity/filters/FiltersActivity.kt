package com.tbv.totalrecovery.ui.activity.filters

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.tabs.TabLayout
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.model.DayOfWeek
import com.tbv.totalrecovery.domain.model.DistanceFilter
import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Program
import com.tbv.totalrecovery.domain.model.TimeOfDay
import javax.inject.Inject

class FiltersActivity : AppCompatActivity(), Filters.View {

    companion object {
        const val EXTRA_FILTER = "EXTRA_FILTER"

        fun newInstance(context: Context, filter: Filter): Intent {
            val intent = Intent(context, FiltersActivity::class.java)
            intent.putExtra(EXTRA_FILTER, filter)
            return intent
        }
    }

    @Inject lateinit var presenter: FiltersPresenter

    private val toolbar: Toolbar by lazy { findViewById(R.id.toolbar) }
    private val toolbarTitleTextView: TextView by lazy { findViewById(R.id.toolbarTitleTextView) }
    private val applyFilterButton: Button by lazy { findViewById(R.id.applyFilterButton) }
    private val programsLayout: LinearLayout by lazy { findViewById(R.id.programsLayout) }
    private val dayOfWeekTabLayout: TabLayout by lazy { findViewById(R.id.dayOfWeekTabLayout) }
    private val timeOfDayTabLayout: TabLayout by lazy { findViewById(R.id.timeOfDayTabLayout) }
    private val distanceTabLayout: TabLayout by lazy { findViewById(R.id.distanceTabLayout) }
    private val includeVirtualCheckbox: CheckBox by lazy { findViewById(R.id.includeVirtualCheckbox) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_filters)
        injectDependencies()

        presenter.init(intent.getParcelableExtra(EXTRA_FILTER)!!)

        setUpActionBar()
        applyFilterButton.setOnClickListener { presenter.onApplyFilterClicked() }
    }

    private fun setUpActionBar() {
        setSupportActionBar(toolbar)
        toolbarTitleTextView.text = getString(R.string.filters_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    override fun showPrograms(programs: List<Program>) {
        for (program in programs) {
            val checkBox = CheckBox(this)
            checkBox.text = program.getText(this)
            checkBox.tag = program
            programsLayout.addView(checkBox)
        }
    }

    override fun selectPrograms(selectedPrograms: List<Program>) {
        for (i in 0 until programsLayout.childCount) {
            val checkBox = programsLayout.getChildAt(i) as CheckBox
            if (selectedPrograms.contains(checkBox.tag as Program)) {
                checkBox.isChecked = true
            }
        }
    }

    override fun getSelectedPrograms(): List<Program> {
        val programs = mutableListOf<Program>()
        for (i in 0 until programsLayout.childCount) {
            val checkBox = programsLayout.getChildAt(i) as CheckBox
            if (checkBox.isChecked) {
                programs.add(checkBox.tag as Program)
            }
        }

        return programs
    }

    override fun showDaysOfWeek(days: List<DayOfWeek>) {
        for (day in days) {
            val tab = dayOfWeekTabLayout.newTab().setText(day.text).setTag(day)
            dayOfWeekTabLayout.addTab(tab)
        }
    }

    override fun selectDayOfWeek(selectedDayOfWeek: DayOfWeek) {
        for (i in 0 until dayOfWeekTabLayout.tabCount) {
            val tab = dayOfWeekTabLayout.getTabAt(i)
            if (tab?.tag as DayOfWeek == selectedDayOfWeek) {
                tab.select()
                return
            }
        }
    }

    override fun getSelectedDayOfWeek(): DayOfWeek {
        val selectedTab = dayOfWeekTabLayout.getTabAt(dayOfWeekTabLayout.selectedTabPosition)
        return selectedTab?.tag as DayOfWeek
    }

    override fun showTimesOfDay(times: List<TimeOfDay>) {
        for (time in times) {
            val tab = timeOfDayTabLayout.newTab().setText(time.text).setTag(time)
            timeOfDayTabLayout.addTab(tab)
        }
    }

    override fun selectTimeOfDay(selectedTimeOfDay: TimeOfDay) {
        for (i in 0 until timeOfDayTabLayout.tabCount) {
            val tab = timeOfDayTabLayout.getTabAt(i)
            if (tab?.tag as TimeOfDay == selectedTimeOfDay) {
                tab.select()
                return
            }
        }
    }

    override fun getSelectedTimeOfDay(): TimeOfDay {
        val selectedTab = timeOfDayTabLayout.getTabAt(timeOfDayTabLayout.selectedTabPosition)
        return selectedTab?.tag as TimeOfDay
    }

    override fun showDistances(distances: List<DistanceFilter>) {
        for (distance in distances) {
            val tab = distanceTabLayout.newTab().setText(distance.text).setTag(distance)
            distanceTabLayout.addTab(tab)
        }
    }

    override fun selectDistance(selectedDistance: DistanceFilter) {
        for (i in 0 until distanceTabLayout.tabCount) {
            val tab = distanceTabLayout.getTabAt(i)
            if (tab?.tag as DistanceFilter == selectedDistance) {
                tab.select()
                return
            }
        }
    }

    override fun getSelectedDistance(): DistanceFilter {
        val selectedTab = distanceTabLayout.getTabAt(distanceTabLayout.selectedTabPosition)
        return selectedTab?.tag as DistanceFilter
    }

    override fun selectVirtualOnly(selected: Boolean) {
        includeVirtualCheckbox.isChecked = selected
    }

    override fun getVirtualOnly(): Boolean {
        return includeVirtualCheckbox.isChecked
    }

    override fun finishScreen(filter: Filter) {
        val intent = Intent()
        intent.putExtra(EXTRA_FILTER, filter)
        setResult(RESULT_OK, intent)
        finish()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_reset, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }

            R.id.menu_item_reset -> {
                presenter.onResetClicked()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun injectDependencies() {
        (application as TBVApplication).appComponent
            .plus(FiltersModule(this))
            .inject(this)
    }
}
