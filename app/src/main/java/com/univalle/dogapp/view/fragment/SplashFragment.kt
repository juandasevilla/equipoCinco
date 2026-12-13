package com.univalle.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.FragmentSplashBinding
import com.univalle.dogapp.viewmodel.SplashViewModel

/** HU 0.1: splash screen shown every time the app starts. */
class SplashFragment : Fragment() {

    private lateinit var binding: FragmentSplashBinding
    private val splashViewModel: SplashViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSplashBinding.inflate(inflater)
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        hideSystemBars()
        startIconAnimation()
        observeViewModel()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.ivSplashIcon.clearAnimation()
        showSystemBars()
    }

    // Criterion 1: no top or bottom bar while the splash is visible
    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(requireActivity().window, requireView())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun showSystemBars() {
        WindowCompat.getInsetsController(requireActivity().window, requireActivity().window.decorView)
            .show(WindowInsetsCompat.Type.systemBars())
    }

    // Criterion 2: animated icon in the center
    private fun startIconAnimation() {
        val pulse = AnimationUtils.loadAnimation(requireContext(), R.anim.splash_icon_pulse)
        binding.ivSplashIcon.startAnimation(pulse)
    }

    private fun observeViewModel() {
        observeNavigateToLogin()
    }

    // Criteria 4 and 5: after 5 seconds go to HU 1.0; the action pops the splash off the
    // back stack, so "back" on the login closes the app instead of returning here
    private fun observeNavigateToLogin() {
        splashViewModel.navigateToLogin.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                findNavController().navigate(R.id.action_splashFragment_to_loginFragment)
            }
        }
    }
}
