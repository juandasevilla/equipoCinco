package com.univalle.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/** HU 1.0: login and register screen state. */
class LoginViewModel : ViewModel() {

    // Criteria 8, 9, 12 and 13: "Login" and "Regístrate" are enabled only when both fields are filled
    private val _isFormValid = MutableLiveData(false)
    val isFormValid: LiveData<Boolean> = _isFormValid

    fun onCredentialsChanged(email: String, password: String) {
        _isFormValid.value = email.isNotBlank() && password.isNotEmpty()
    }
}
