package com.univalle.dogapp.viewmodel

import com.univalle.dogapp.utils.Event
import com.univalle.dogapp.R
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

    // HU 3.0: breeds for the AutoCompleteTextView
    private val _listBreeds = MutableLiveData<List<String>>()
    val listBreeds: LiveData<List<String>> = _listBreeds

    // HU 3.0: one-shot event, the appointment was saved -> go to Home
    private val _appointmentSaved = MutableLiveData<Event<Unit>>()
    val appointmentSaved: LiveData<Event<Unit>> = _appointmentSaved

    // HU 4.0: the selected appointment, read from Firestore
    private val _appointment = MutableLiveData<Appointment>()
    val appointment: LiveData<Appointment> = _appointment

    // HU 4.0: one-shot event, the appointment was deleted -> go to Home
    private val _appointmentDeleted = MutableLiveData<Event<Unit>>()
    val appointmentDeleted: LiveData<Event<Unit>> = _appointmentDeleted

    // HU 5.0: one-shot event, the appointment was updated -> go to Home
    private val _appointmentUpdated = MutableLiveData<Event<Unit>>()
    val appointmentUpdated: LiveData<Event<Unit>> = _appointmentUpdated

    // One-shot error message (string resource id)
    private val _errorMessage = MutableLiveData<Event<Int>>()
    val errorMessage: LiveData<Event<Int>> = _errorMessage

    fun getListAppointment() {
        viewModelScope.launch {
            _isLoading.value = true
            _listAppointment.value = appointmentRepository.getListAppointment()
            _isLoading.value = false
        }
    }

    fun getBreeds() {
        viewModelScope.launch {
            val breeds = appointmentRepository.getBreeds()
            _listBreeds.value = breeds
            if (breeds.isEmpty()) {
                _errorMessage.value = Event(R.string.breeds_error)
            }
        }
    }

    /** HU 3.0: gets a random image of the chosen breed and then saves the appointment in Firestore. */
    fun saveAppointment(appointment: Appointment) {
        if (_isLoading.value == true) return
        viewModelScope.launch {
            _isLoading.value = true
            val imageUrl = appointmentRepository.getBreedImage(appointment.breed)
            val isSaved = appointmentRepository.saveAppointment(appointment.copy(imageUrl = imageUrl))
            _isLoading.value = false
            if (isSaved) {
                _appointmentSaved.value = Event(Unit)
            } else {
                _errorMessage.value = Event(R.string.save_appointment_error)
            }
        }
    }

    /** HU 4.0: loads the appointment from Firestore, so the detail always shows the saved data. */
    fun getAppointment(turn: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            val appointment = appointmentRepository.getAppointment(turn)
            _isLoading.value = false
            if (appointment != null) {
                _appointment.value = appointment
            } else {
                _errorMessage.value = Event(R.string.load_appointment_error)
            }
        }
    }

    /** HU 4.0: deletes the appointment from Firestore and then goes back to Home. */
    fun deleteAppointment(turn: Long) {
        if (_isLoading.value == true) return
        viewModelScope.launch {
            _isLoading.value = true
            val isDeleted = appointmentRepository.deleteAppointment(turn)
            _isLoading.value = false
            if (isDeleted) {
                _appointmentDeleted.value = Event(Unit)
            } else {
                _errorMessage.value = Event(R.string.delete_appointment_error)
            }
        }
    }

    /**
     * HU 5.0: updates the appointment in Firestore. It asks the Dog API for a new image only
     * when the breed changed (or the appointment had no image); otherwise it keeps the current one.
     */
    fun updateAppointment(original: Appointment, edited: Appointment) {
        if (_isLoading.value == true) return
        viewModelScope.launch {
            _isLoading.value = true
            val breedChanged = !edited.breed.equals(original.breed, ignoreCase = true)
            val imageUrl = if (breedChanged || original.imageUrl.isEmpty()) {
                appointmentRepository.getBreedImage(edited.breed)
            } else {
                original.imageUrl
            }
            val isUpdated = appointmentRepository.updateAppointment(edited.copy(imageUrl = imageUrl))
            _isLoading.value = false
            if (isUpdated) {
                _appointmentUpdated.value = Event(Unit)
            } else {
                _errorMessage.value = Event(R.string.update_appointment_error)
            }
        }
    }
}
