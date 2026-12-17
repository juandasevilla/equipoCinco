package com.univalle.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.dogapp.utils.Constants.SPLASH_DURATION_MS
import com.univalle.dogapp.utils.Event
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * HU 0.1: controls how long the splash is shown. It has no data source, so it needs
 * no Repository. The timer lives in the ViewModel so it survives rotation and only runs once.
 */
class SplashViewModel : ViewModel() {

    // One-shot event: the splash time is over, go to HU 1.0 (Login y Registro)
    private val _navigateToLogin = MutableLiveData<Event<Unit>>()
    val navigateToLogin: LiveData<Event<Unit>> = _navigateToLogin

    init {
        startSplashTimer()
    }

    // Criterion 4: show the splash for 5 seconds
    private fun startSplashTimer() {
        viewModelScope.launch {
            delay(SPLASH_DURATION_MS)
            _navigateToLogin.value = Event(Unit)
        }
    }
}
