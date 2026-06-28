package com.tbv.totalrecovery.ui.fragment.thankYou

import android.content.Context
import android.widget.ImageView
import com.tbv.totalrecovery.RxTrampolineSchedulerRule
import com.tbv.totalrecovery.infrastructure.manager.interfaces.ImageManager
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ThankYouPresenterTest {

    @get:Rule val testSchedulerRule = RxTrampolineSchedulerRule()

    @Mock lateinit var view: ThankYou.View
    @Mock lateinit var imageManager: ImageManager
    @InjectMocks lateinit var presenter: ThankYouPresenter

    @Test
    fun itShouldLoadProfilePhoto() {
        val context = mock(Context::class.java)
        val imageView = mock(ImageView::class.java)

        presenter.loadProfilePhoto(context, "url", imageView)
        verify(imageManager).loadImage(context, "url", imageView)
    }

    @Test
    fun itShouldStartOnboarding() {
        presenter.onFinishClicked()
        verify(view).startMainScreen()
        verify(view).finishScreen()
    }
}
