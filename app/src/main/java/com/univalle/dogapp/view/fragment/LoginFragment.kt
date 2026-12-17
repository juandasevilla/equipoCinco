package com.univalle.dogapp.view.fragment

import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.FragmentLoginBinding
import com.univalle.dogapp.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint

/** HU 1.0: Login y Registro. */
@AndroidEntryPoint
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

        // Criteria 10 and 11
        binding.btnLogin.setOnClickListener {
            loginViewModel.login(getEmail(), getPassword())
        }
        // Criteria 14 and 15
        binding.tvRegister.setOnClickListener {
            loginViewModel.register(getEmail(), getPassword())
        }
    }

    private fun getEmail(): String = binding.etEmail.text.toString()

    private fun getPassword(): String = binding.etPassword.text.toString()

    private fun notifyCredentialsChanged() {
        loginViewModel.onCredentialsChanged(getEmail(), getPassword())
    }

    private fun observeViewModel() {
        observeFormValid()
        observeLoading()
        observeNavigateToHome()
        observeErrorMessage()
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

    private fun observeLoading() {
        loginViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.pbLoading.isVisible = isLoading
        }
    }

    // Criteria 10 and 15: successful login or register goes to HU 2.0 Home
    private fun observeNavigateToHome() {
        loginViewModel.navigateToHome.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
            }
        }
    }

    // Criteria 11 and 14: "Login incorrecto" or "Error en el registro"
    private fun observeErrorMessage() {
        loginViewModel.errorMessage.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { messageRes ->
                Toast.makeText(requireContext(), messageRes, Toast.LENGTH_SHORT).show()
            }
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
