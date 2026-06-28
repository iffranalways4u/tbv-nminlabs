package com.tbv.totalrecovery.ui.fragment.more

import android.content.Context
import android.widget.ImageView
import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.TestFactory.attendance
import com.tbv.totalrecovery.application.AppConstants
import com.tbv.totalrecovery.domain.model.Address
import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.infrastructure.manager.interfaces.AuthenticationManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.GeofencesManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.ImageManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.NotificationManager
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify

@RunWith(MockitoJUnitRunner::class)
class MorePresenterTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock lateinit var view: More.View
    @Mock lateinit var imageManager: ImageManager
    @Mock lateinit var userService: UserService
    @Mock lateinit var authenticationManager: AuthenticationManager
    @Mock lateinit var meetingsRepository: MeetingsRepository
    @Mock lateinit var geofencesManager: GeofencesManager
    @Mock lateinit var notificationManager: NotificationManager
    @InjectMocks lateinit var presenter: MorePresenter

    @Test
    fun itShouldShowUserData() {
        val user = User(
            "", "", "", "", Address("", "", "", ""), null, SobrietyDateType.SOBER, 0, 0, 0, 0,
            emptyList(), null, null
        )
        given(userService.getUser()).willReturn(Single.just(user))

        presenter.refresh()

        verify(view).showUserData(user)
    }

    @Test
    fun itShouldStartEditProfile() {
        presenter.onEditProfileClicked()
        verify(view).startEditProfileScreen()
    }

    @Test
    fun itShouldStartInviteSupportTeam() {
        presenter.onAddSupportClicked()
        verify(view).startInviteSupportTeamScreen()
    }

    @Test
    fun itShouldShareAppURL() {
        presenter.onInviteFriends()
        verify(view).shareUrl("http://onelink.to/76g7de")
    }

    @Test
    fun itShouldShowTermsOfService() {
        presenter.onTermsOfServiceClicked()
        verify(view).showBrowserUrl(AppConstants.TERMS_OF_SERVICE_URL)
    }

    @Test
    fun itShouldShowPrivacyPolicy() {
        presenter.onPrivacyPolicyClicked()
        verify(view).showBrowserUrl(AppConstants.PRIVACY_POLICY_URL)
    }

    @Test
    fun itShouldLogOut() {
        given(authenticationManager.logOut()).willReturn(Completable.complete())
        given(meetingsRepository.getCheckedIn()).willReturn(attendance)
        given(meetingsRepository.checkOut(attendance.id)).willReturn(Completable.complete())
        given(geofencesManager.removeGeofences()).willReturn(Completable.complete())

        presenter.onLogOutClicked()

        verify(notificationManager).cancelAll()
        verify(view).startLandingScreen()
    }

    @Test
    fun itShouldLoadImage() {
        val context = Mockito.mock(Context::class.java)
        val imageView = Mockito.mock(ImageView::class.java)
        presenter.loadImage(context, "url", imageView)
        verify(imageManager).loadImage(context, "url", imageView)
    }
}
