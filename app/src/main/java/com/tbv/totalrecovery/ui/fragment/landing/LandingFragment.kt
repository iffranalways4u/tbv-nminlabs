package com.tbv.totalrecovery.ui.fragment.landing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.tbv.totalrecovery.R
import com.tbv.totalrecovery.domain.dto.LandingScreen

class LandingFragment : Fragment() {

    companion object {
        private const val EXTRA_SCREEN = "EXTRA_SCREEN"

        fun newInstance(screen: LandingScreen): Fragment {
            val fragment = LandingFragment()
            val bundle = Bundle()
            bundle.putParcelable(EXTRA_SCREEN, screen)
            fragment.arguments = bundle
            return fragment
        }
    }

    private val landingTitleTextView: TextView
        get() = requireView().findViewById(R.id.landingTitleTextView)
    private val landingDescriptionTextView: TextView
        get() = requireView().findViewById(R.id.landingDescriptionTextView)
    private val landingScreenImageView: ImageView
        get() = requireView().findViewById(R.id.landingScreenImageView)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_landing, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val screen = arguments?.getParcelable<LandingScreen>(EXTRA_SCREEN) ?: return
        landingTitleTextView.setText(screen.title)
        landingDescriptionTextView.setText(screen.description)
        landingScreenImageView.setImageResource(screen.image)
    }
}
