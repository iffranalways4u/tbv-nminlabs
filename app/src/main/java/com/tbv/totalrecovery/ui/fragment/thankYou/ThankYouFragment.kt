package com.tbv.totalrecovery.ui.fragment.thankYou

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.application.TBVApplication
import com.tbv.totalrecovery.ui.activity.main.MainActivity
import javax.inject.Inject

class ThankYouFragment : Fragment(), ThankYou.View {

    companion object {
        private const val EXTRA_PHOTO_URL = "EXTRA_PHOTO_URL"

        fun newInstance(photoUrl: String): Fragment {
            val fragment = ThankYouFragment()
            val bundle = Bundle()
            bundle.putString(EXTRA_PHOTO_URL, photoUrl)
            fragment.arguments = bundle
            return fragment
        }
    }

    @Inject lateinit var presenter: ThankYouPresenter

    private val thankYouProfileImage: ImageView
        get() = requireView().findViewById(R.id.thankYouProfileImage)
    private val thankYouFinishButton: Button
        get() = requireView().findViewById(R.id.thankYouFinishButton)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val rootView = inflater.inflate(R.layout.fragment_thank_you, container, false)
        injectDependencies()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        presenter.loadProfilePhoto(requireContext(), arguments?.getString(EXTRA_PHOTO_URL), thankYouProfileImage)
        thankYouFinishButton.setOnClickListener { presenter.onFinishClicked() }
    }

    override fun startMainScreen() {
        startActivity(MainActivity.newInstance(requireContext()))
    }

    override fun showProgressBar() {
        requireActivity().findViewById<FrameLayout>(R.id.progressOverlay).visibility = View.VISIBLE
    }

    override fun hideProgressBar() {
        requireActivity().findViewById<FrameLayout>(R.id.progressOverlay).visibility = View.GONE
    }

    override fun finishScreen() {
        activity?.finish()
    }

    private fun injectDependencies() {
        (activity?.application as TBVApplication).appComponent
            .plus(ThankYouModule(this))
            .inject(this)
    }
}
