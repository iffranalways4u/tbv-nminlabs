package com.tbv.totalrecovery.ui.fragment.nearbyMeetings

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.clustering.ClusterManager
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.domain.maps.ClusterMarker
import com.tbv.totalrecovery.domain.maps.LocationClusterRenderer
import com.tbv.totalrecovery.domain.model.Filter
import com.tbv.totalrecovery.domain.model.Meeting
import com.tbv.totalrecovery.domain.model.Suggestion
import com.tbv.totalrecovery.ui.activity.filters.FiltersActivity
import com.tbv.totalrecovery.ui.activity.meetingDetails.MeetingDetailsActivity
import com.tbv.totalrecovery.ui.adapter.SearchMeetingsAdapter
import com.tbv.totalrecovery.ui.adapter.SuggestionsAdapter
import com.tbv.totalrecovery.ui.fragment.base.BaseFragment
import org.threeten.bp.LocalDateTime
import javax.inject.Inject

class NearbyMeetingsFragment : BaseFragment(), NearbyMeetings.View {

    companion object {
        private const val FILTERS_REQUEST_CODE = 1
        private const val CAMERA_ZOOM = 17.5f
        private const val CAMERA_PADDING = 100

        fun newInstance() = NearbyMeetingsFragment()
    }

    @Inject lateinit var presenter: NearbyMeetingsPresenter

    private var map: GoogleMap? = null
    private var clusterManager: ClusterManager<ClusterMarker>? = null

    private val filterButton: TextView
        get() = requireView().findViewById(R.id.filterButton)
    private val searchView: SearchView
        get() = requireView().findViewById(R.id.searchView)
    private val searchViewCancelButton: TextView
        get() = requireView().findViewById(R.id.searchViewCancelButton)
    private val mapButton: TextView
        get() = requireView().findViewById(R.id.mapButton)
    private val listButton: TextView
        get() = requireView().findViewById(R.id.listButton)
    private val filterActiveView: View
        get() = requireView().findViewById(R.id.filterActiveView)
    private val mapRoot: ConstraintLayout
        get() = requireView().findViewById(R.id.mapRoot)
    private val meetingOverlayRecyclerView: RecyclerView
        get() = requireView().findViewById(R.id.meetingOverlayRecyclerView)
    private val overlayCloseButton: ImageView
        get() = requireView().findViewById(R.id.overlayCloseButton)
    private val swipeRefreshLayout: SwipeRefreshLayout
        get() = requireView().findViewById(R.id.swipeRefreshLayout)
    private val nearbyMeetingsRecyclerView: RecyclerView
        get() = requireView().findViewById(R.id.nearbyMeetingsRecyclerView)
    private val suggestionsRecyclerView: RecyclerView
        get() = requireView().findViewById(R.id.suggestionsRecyclerView)

    private val queryTextListener = object : SearchView.OnQueryTextListener {
        override fun onQueryTextSubmit(query: String?): Boolean {
            // Do nothing - The Search icon on keyboard is hidden and this method should never be called
            return true
        }

        override fun onQueryTextChange(newText: String?): Boolean {
            presenter.onQueryTextChanged(newText ?: "")
            return true
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_nearby_meetings, container, false)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        presenter.init()

        setUpMeetingsRecyclerView()
        setUpSuggestionsRecyclerView()
        setUpSearchView()
        filterButton.setOnClickListener { presenter.onFilterClicked() }
        mapButton.setOnClickListener { presenter.onMapMenuClicked() }
        listButton.setOnClickListener { presenter.onListMenuClicked() }
        overlayCloseButton.setOnClickListener { presenter.onOverlayCloseClicked() }

        loadMap()
    }

    override fun onFragmentVisible() {
        super.onFragmentVisible()
        presenter.refreshMeetings()
    }

    private fun setUpMeetingsRecyclerView() {
        swipeRefreshLayout.setOnRefreshListener {
            presenter.refreshMeetings()
        }

        nearbyMeetingsRecyclerView.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )
    }

    private fun setUpSuggestionsRecyclerView() {
        suggestionsRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    presenter.onSuggestionsScrolled()
                }
            }
        })
    }

    private fun setUpSearchView() {
        // Do not show Search icon on keyboard
        searchView.imeOptions = EditorInfo.IME_ACTION_NONE

        searchView.setOnQueryTextListener(queryTextListener)
        searchView.setOnQueryTextFocusChangeListener { _, hasFocus ->
            presenter.onSearchViewFocusChanged(hasFocus, searchView.query.toString())
        }
        searchViewCancelButton.setOnClickListener { presenter.onSearchViewClosed() }
    }

    override fun loadMap() {
        val mapFragment = childFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync { googleMap ->
            map = googleMap
            presenter.onMapLoaded()
        }
    }

    override fun showSuggestions(suggestions: List<Any>) {
        suggestionsRecyclerView.visibility = View.VISIBLE
        searchViewCancelButton.visibility = View.VISIBLE

        suggestionsRecyclerView.adapter = SuggestionsAdapter(
            suggestions,
            object : SuggestionsAdapter.SuggestionsListener {
                override fun onSuggestionClicked(suggestion: Suggestion) {
                    presenter.onSuggestionSelected(suggestion)
                }
            }
        )
    }

    override fun dismissSuggestions() {
        suggestionsRecyclerView.visibility = View.GONE
        searchViewCancelButton.visibility = View.GONE
    }

    override fun hideKeyboard() {
        searchView.clearFocus()
    }

    override fun changeQuery(term: String) {
        // Do not trigger onQueryTextChange
        searchView.setOnQueryTextListener(null)
        searchView.setQuery(term, false)
        searchView.setOnQueryTextListener(queryTextListener)
    }

    override fun showRefreshView() {
        swipeRefreshLayout.isRefreshing = true
    }

    override fun hideRefreshView() {
        swipeRefreshLayout.isRefreshing = false
    }

    override fun showMeetingsList(meetings: List<Meeting>, showNearest: Boolean, filtersActive: Boolean) {
        filterActiveView.visibility = if (filtersActive) View.VISIBLE else View.GONE

        nearbyMeetingsRecyclerView.adapter = SearchMeetingsAdapter(
            meetings,
            showNearest,
            false,
            object : SearchMeetingsAdapter.MeetingsListener {
                override fun formatTime(date: LocalDateTime): String = presenter.formatTime(date)
                override fun formatDateTime(date: LocalDateTime, timeZoneId: String): String =
                    presenter.formatDateTime(date, timeZoneId)

                override fun formatDistance(distance: Double): String = presenter.formatDistance(distance)
                override fun onMeetingClicked(meeting: Meeting) = presenter.onMeetingClicked(meeting)
                override fun onChangeFiltersClicked() = presenter.onFilterClicked()
            }
        )
    }

    override fun showSearchError() {
        Toast.makeText(requireContext(), R.string.nearby_meetings_search_error, Toast.LENGTH_SHORT).show()
    }

    override fun startMeetingDetail(meeting: Meeting) {
        startActivity(MeetingDetailsActivity.newInstance(requireContext(), meeting))
    }

    override fun startFiltersScreen(filter: Filter) {
        startActivityForResult(FiltersActivity.newInstance(requireContext(), filter), FILTERS_REQUEST_CODE)
    }

    override fun showMapView() {
        swipeRefreshLayout.visibility = View.GONE
        mapRoot.visibility = View.VISIBLE
    }

    override fun showListView() {
        swipeRefreshLayout.visibility = View.VISIBLE
        mapRoot.visibility = View.GONE
    }

    override fun showListMenuButton() {
        listButton.visibility = View.VISIBLE
        mapButton.visibility = View.GONE
    }

    override fun showMapMenuButton() {
        listButton.visibility = View.GONE
        mapButton.visibility = View.VISIBLE
    }

    override fun initMapUi() {
        map?.uiSettings?.isMapToolbarEnabled = false
        map?.uiSettings?.isCompassEnabled = false

        clusterManager = ClusterManager(activity, map)
        map?.setOnCameraIdleListener(clusterManager)
        map?.setOnMarkerClickListener(clusterManager)
    }

    override fun centerCamera(locations: List<LatLng>) {
        if (locations.isEmpty()) return

        val builder = LatLngBounds.Builder()
        for (location in locations) {
            builder.include(location)
        }

        map?.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), CAMERA_PADDING))
    }

    override fun centerCamera(latLng: LatLng) {
        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, CAMERA_ZOOM))
    }

    override fun setClusters(meetings: List<Meeting>) {
        val localClusterManager = clusterManager ?: return

        localClusterManager.clearItems()
        localClusterManager.addItems(meetings.map { ClusterMarker(it) })

        localClusterManager.renderer = LocationClusterRenderer(context, map, localClusterManager)
        localClusterManager.setOnClusterClickListener {
            presenter.onClusterClicked(it)
            true
        }
        localClusterManager.setOnClusterItemClickListener {
            presenter.onMarkerClicked(it)
            true
        }

        localClusterManager.cluster()
    }

    override fun getCurrentMapZoomLevel() = map?.cameraPosition?.zoom
    override fun getMaxMapZoomLevel() = map?.maxZoomLevel

    @SuppressLint("MissingPermission")
    override fun showUserLocation() {
        map?.isMyLocationEnabled = true
    }

    override fun showMeetingMapOverlay(meetings: List<Meeting>) {
        meetingOverlayRecyclerView.visibility = View.VISIBLE

        meetingOverlayRecyclerView.adapter = SearchMeetingsAdapter(
            meetings,
            false,
            false,
            object : SearchMeetingsAdapter.MeetingsListener {
                override fun formatTime(date: LocalDateTime): String = presenter.formatTime(date)
                override fun formatDateTime(date: LocalDateTime, timeZoneId: String): String =
                    presenter.formatDateTime(date, timeZoneId)

                override fun formatDistance(distance: Double): String = presenter.formatDistance(distance)
                override fun onMeetingClicked(meeting: Meeting) = presenter.onMeetingClicked(meeting)
                override fun onChangeFiltersClicked() = presenter.onFilterClicked()
            }
        )
    }

    override fun hideMeetingMapOverlay() {
        meetingOverlayRecyclerView.visibility = View.GONE
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FILTERS_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            presenter.onFilterSelected(data?.getParcelableExtra(FiltersActivity.EXTRA_FILTER) ?: return)
        }
    }

    override fun onDestroy() {
        presenter.onDestroy()
        super.onDestroy()
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(NearbyMeetingsModule(this))
            .inject(this)
    }
}
