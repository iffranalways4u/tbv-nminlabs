package com.tbv.totalrecovery.ui.fragment.profilePhoto

import android.content.Context
import android.net.Uri
import android.widget.ImageView
import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.domain.dto.PhotoSource
import com.tbv.totalrecovery.domain.model.Address
import com.tbv.totalrecovery.domain.model.User
import com.tbv.totalrecovery.infrastructure.manager.interfaces.FileManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.ImageManager
import com.tbv.totalrecovery.infrastructure.manager.interfaces.StorageManager
import com.tbv.totalrecovery.infrastructure.networking.graphql.request.type.SobrietyDateType
import com.tbv.totalrecovery.infrastructure.networking.request.UserService
import io.reactivex.Single
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.never

@RunWith(MockitoJUnitRunner::class)
class ProfilePhotoPresenterTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock lateinit var view: ProfilePhoto.View
    @Mock lateinit var storageManager: StorageManager
    @Mock lateinit var userService: UserService
    @Mock lateinit var imageManager: ImageManager
    @Mock lateinit var fileManager: FileManager
    @InjectMocks lateinit var presenter: ProfilePhotoPresenter

    @Test
    fun itShouldShowProfilePhoto() {
        val user = User(
            "first", "last", "0123", "url", Address("street", "city", "state", "zip"), null,
            SobrietyDateType.SOBER, 0, 0, 0, 0,
            emptyList(), null, null
        )
        given(userService.getUser()).willReturn(Single.just(user))

        presenter.init(true)
        verify(view).showEditProfilePhotoText()
        verify(view).showProfilePhoto("url")
    }

    @Test
    fun itShouldNotShowProfilePhoto() {
        presenter.init(false)

        verify(view).showAddProfilePhotoText()
        verify(userService, never()).getUser()
    }

    @Test
    fun itShouldPhotoSourceSelectionDialog() {
        val context = mock(Context::class.java)
        val uri = mock(Uri::class.java)
        given(fileManager.createShareableFile(context)).willReturn(Single.just(uri))

        presenter.onAddProfilePhotoClicked(context)
        verify(view).startPhotoCapture(uri)
    }

    @Test
    fun itShouldStartPhotoCapture() {
        val context = mock(Context::class.java)
        val uri = mock(Uri::class.java)
        given(fileManager.createShareableFile(context)).willReturn(Single.just(uri))

        presenter.onPhotoSourceSelected(context, PhotoSource.PHOTO_CAPTURE)
        verify(view).startPhotoCapture(uri)
    }

    @Test
    fun itShouldStartGalleryPicker() {
        val context = mock(Context::class.java)

        presenter.onPhotoSourceSelected(context, PhotoSource.GALLERY_PICKER)

        verify(view).startGalleryPicker()
    }

    @Test
    fun itShouldStartThankYouScreenAfterPhotoIsCaptured() {
        val uri = mock(Uri::class.java)
        given(storageManager.saveProfileImage(uri)).willReturn(Single.just("path"))
        given(userService.updatePhotoUrl("path")).willReturn(Single.just("serverPath"))

        presenter.onProfilePhotoCaptured(uri)

        verify(view).startThankYouScreen("serverPath")
    }

    @Test
    fun itShouldStartThankYouScreenAfterPhotoIsPicked() {
        val uri = mock(Uri::class.java)
        given(storageManager.saveProfileImage(uri)).willReturn(Single.just("path"))
        given(userService.updatePhotoUrl("path")).willReturn(Single.just("serverPath"))

        presenter.onGalleryPhotoPicked(uri)
        verify(view).startThankYouScreen("serverPath")
    }

    @Test
    fun itShouldFinishScreenAfterPhotoIsCapturedIfIsInEditMode() {
        val uri = mock(Uri::class.java)
        given(storageManager.saveProfileImage(uri)).willReturn(Single.just("path"))
        given(userService.updatePhotoUrl("path")).willReturn(Single.just("serverPath"))

        val user = User(
            "first", "last", "0123", "url", Address("street", "city", "state", "zip"), null,
            SobrietyDateType.SOBER, 0, 0, 0, 0,
            emptyList(), null, null
        )
        given(userService.getUser()).willReturn(Single.just(user))

        presenter.init(true)
        presenter.onProfilePhotoCaptured(uri)
        verify(view).finishScreen()
    }

    @Test
    fun itShouldLoadImage() {
        val context = mock(Context::class.java)
        val imageView = mock(ImageView::class.java)
        presenter.loadImage(context, "url", imageView)
        verify(imageManager).loadImage(context, "url", imageView)
    }
}
