package com.tbv.totalrecovery.ui.fragment.home

import android.content.Context
import android.widget.ImageView
import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.TestFactory.meeting
import com.tbv.totalrecovery.domain.model.Address
import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.domain.util.DateUtils
import com.tbv.totalrecovery.infrastructure.manager.interfaces.ImageManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.LocationManager
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import com.tbv.totalrecovery.infrastructure.repository.MeetingsRepository
import com.tbv.totalrecovery.infrastructure.repository.TaglineRepository
import io.reactivex.Maybe
import io.reactivex.Single
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class HomePresenterTest {

    @get:Rule
    val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock
    lateinit var view: Home.View
    @Mock
    lateinit var userService: UserService
    @Mock
    lateinit var imageManager: ImageManager
    @Mock
    lateinit var meetingsRepository: MeetingsRepository
    @Mock
    lateinit var dateUtils: DateUtils
    @Mock
    lateinit var locationManager: LocationManager
    @Mock
    lateinit var taglineRepository: TaglineRepository
    @InjectMocks
    lateinit var presenter: HomePresenter

    @Before
    fun setUp() {
        meeting.location.distance = 3.0

        given(taglineRepository.getTagline()).willReturn(Single.just("Easy does it."))
    }

    @Test
    fun itShouldRefreshData() {
        val user = User(
            "", "", "", "", Address("", "", "", ""), null, SobrietyDateType.SOBER, 0, 0, 0, 0,
            emptyList(), null, null
        )
        given(userService.getUser()).willReturn(Single.just(user))
        given(meetingsRepository.getNearestMeeting()).willReturn(Maybe.just(meeting))
        given(dateUtils.getTimeString(meeting.nextMeeting)).willReturn("11:15pm")
        given(dateUtils.getDateTimeString(meeting.nextMeeting, "America/New_York"))
            .willReturn("Wednesday, July 25, 11:15pm")
        given(locationManager.formatDistance(meeting.location.distance!!)).willReturn("1.0 ft")

        presenter.refresh()

        verify(view).showUserData(user)
        verify(view).showNearestMeeting(
            meeting.name,
            "11:15pm",
            "Wednesday, July 25, 11:15pm",
            meeting.address.street,
            meeting.address.city,
            meeting.address.state,
            "1.0 ft",
            meeting.program,
            false
        )
        verify(view).showTagline("Easy does it.")
    }

    @Test
    fun itShouldHideNearestMeeting() {
        val user = User(
            "", "", "", "", Address("", "", "", ""), null, SobrietyDateType.SOBER, 0, 0, 0, 0,
            emptyList(), null, null
        )
        given(userService.getUser()).willReturn(Single.just(user))
        given(meetingsRepository.getNearestMeeting()).willReturn(Maybe.empty())

        presenter.refresh()

        verify(view).hideNearestMeeting()
    }

    @Test
    fun itShouldStartMeetingDetail() {
        val user = User(
            "", "", "", "", Address("", "", "", ""), null, SobrietyDateType.SOBER, 0, 0, 0, 0,
            emptyList(), null, null
        )
        given(userService.getUser()).willReturn(Single.just(user))
        given(meetingsRepository.getNearestMeeting()).willReturn(Maybe.just(meeting))
        given(dateUtils.getTimeString(meeting.nextMeeting)).willReturn("11:15pm")
        given(dateUtils.getDateTimeString(meeting.nextMeeting, "America/New_York"))
            .willReturn("Wednesday, July 25, 11:15pm")
        given(locationManager.formatDistance(meeting.location.distance!!)).willReturn("1.0 mi")

        presenter.refresh()
        presenter.onNearestMeetingClicked()

        verify(view).startMeetingDetail(meeting)
    }

    @Test
    fun itShouldLoadImage() {
        val context = mock(Context::class.java)
        val imageView = mock(ImageView::class.java)
        presenter.loadImage(context, "url", imageView)
        verify(imageManager).loadImage(context, "url", imageView)
    }

    @Test
    fun itShouldStartVerifiedAttendedMeetings() {
        presenter.onMeetingsAttendedClicked()
        verify(view).startVerifiedAttendedMeetings()
    }
}
