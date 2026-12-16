package com.univalle.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.univalle.dogapp.model.Appointment
import com.univalle.dogapp.repository.AppointmentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** ViewModel shared by the appointment screens (HU 2.0 to HU 5.0). */
@HiltViewModel
class AppointmentViewModel @Inject constructor(
    private val appointmentRepository: AppointmentRepository
) : ViewModel() {

    // HU 2.0: list of appointments
    private val _listAppointment = MutableLiveData<List<Appointment>>()
    val listAppointment: LiveData<List<Appointment>> = _listAppointment

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun getListAppointment() {
        viewModelScope.launch {
            _isLoading.value = true
            _listAppointment.value = appointmentRepository.getListAppointment()
            _isLoading.value = false
        }
    }
}
