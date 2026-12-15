package com.univalle.dogapp.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.dogapp.R
import com.univalle.dogapp.repository.AuthRepository
import com.univalle.dogapp.utils.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** HU 1.0: login and register screen state. */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    // Criteria 8, 9, 12 and 13: "Login" and "Regístrate" are enabled only when both fields are filled
    private val _isFormValid = MutableLiveData(false)
    val isFormValid: LiveData<Boolean> = _isFormValid

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // Criteria 10 and 15: one-shot navigation to HU 2.0 Home
    private val _navigateToHome = MutableLiveData<Event<Unit>>()
    val navigateToHome: LiveData<Event<Unit>> = _navigateToHome

    // Criteria 11 and 14: one-shot error message (string resource id)
    private val _errorMessage = MutableLiveData<Event<Int>>()
    val errorMessage: LiveData<Event<Int>> = _errorMessage

    fun onCredentialsChanged(email: String, password: String) {
        _isFormValid.value = email.isNotBlank() && password.isNotEmpty()
    }

    fun login(email: String, password: String) {
        authenticate(R.string.login_error) { authRepository.login(email.trim(), password) }
    }

    fun register(email: String, password: String) {
        authenticate(R.string.register_error) { authRepository.register(email.trim(), password) }
    }

    private fun authenticate(@StringRes errorRes: Int, request: suspend () -> Boolean) {
        if (_isLoading.value == true) return
        viewModelScope.launch {
            _isLoading.value = true
            val isSuccessful = request()
            _isLoading.value = false
            if (isSuccessful) {
                _navigateToHome.value = Event(Unit)
            } else {
                _errorMessage.value = Event(errorRes)
            }
        }
    }
}
