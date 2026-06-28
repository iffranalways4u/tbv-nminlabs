package com.tbv.totalrecovery.ui.fragment.locationPermissions

import android.content.Context
import androidx.fragment.app.Fragment
import com.tbv.totalrecovery.infrastructure.manager.interfaces.PermissionsManager
import com.tbv.totalrecovery.ui.fragment.locationPermissions.LocationPermissionsPresenter.Companion.LOCATION_PERMISSION_REQUEST_CODE
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class LocationPermissionsPresenterTest {

    @Mock lateinit var view: LocationPermissions.View
    @Mock lateinit var permissionsManager: PermissionsManager
    @InjectMocks lateinit var presenter: LocationPermissionsPresenter

    @Test
    fun itShouldStartProfilePhotoScreenIfPermissionsAreGranted() {
        val context = mock(Context::class.java)
        given(permissionsManager.hasLocationPermission(context)).willReturn(true)

        presenter.init(context)
        verify(view).finishScreen()
        verify(view).startProfilePhotoScreen()
    }

    @Test
    fun itShouldNotStartProfilePhotoScreenIfPermissionsAreDenied() {
        val context = mock(Context::class.java)
        given(permissionsManager.hasLocationPermission(context)).willReturn(false)

        presenter.init(context)
        verify(view, never()).startProfilePhotoScreen()
    }

    @Test
    fun itShouldStartProfilePhotoScreenAfterPermissionDialogIsDismissed() {
        presenter.onRequestPermissionsResult()
        verify(view).finishScreen()
        verify(view).startProfilePhotoScreen()
    }

    @Test
    fun itShouldRequestLocationPermissions() {
        val fragment = mock(Fragment::class.java)

        presenter.onAllowClicked(fragment)
        verify(permissionsManager).requestLocationPermission(fragment, LOCATION_PERMISSION_REQUEST_CODE)
    }
}
