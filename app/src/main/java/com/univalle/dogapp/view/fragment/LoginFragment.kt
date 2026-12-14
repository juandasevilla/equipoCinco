package com.univalle.dogapp.view.fragment

import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.univalle.dogapp.databinding.FragmentLoginBinding
import com.univalle.dogapp.viewmodel.LoginViewModel

/** HU 1.0: Login y Registro. */
class LoginFragment : Fragment() {

    private lateinit var binding: FragmentLoginBinding
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLoginBinding.inflate(inflater)
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBackPressHandler()
        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        // Every change in the fields is sent to the ViewModel, which decides if the form is complete
        binding.etEmail.addTextChangedListener { notifyCredentialsChanged() }
        binding.etPassword.addTextChangedListener { notifyCredentialsChanged() }
    }

    private fun notifyCredentialsChanged() {
        loginViewModel.onCredentialsChanged(
            binding.etEmail.text.toString(),
            binding.etPassword.text.toString()
        )
    }

    private fun observeViewModel() {
        observeFormValid()
    }

    // Criteria 8, 9, 12 and 13: both buttons enabled only with both fields filled;
    // when enabled, the "Login" text is white bold
    private fun observeFormValid() {
        loginViewModel.isFormValid.observe(viewLifecycleOwner) { isValid ->
            binding.btnLogin.isEnabled = isValid
            binding.btnLogin.setTypeface(null, if (isValid) Typeface.BOLD else Typeface.NORMAL)
            binding.tvRegister.isEnabled = isValid
        }
    }

    /**
     * HU 0.1 criterion 5: "back" closes the app and shows the phone's home screen.
     * finish() is needed because since Android 12 "back" on the root screen only moves the
     * app to the background, and reopening it would skip the splash.
     */
    private fun setupBackPressHandler() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    requireActivity().finish()
                }
            }
        )
    }
}
