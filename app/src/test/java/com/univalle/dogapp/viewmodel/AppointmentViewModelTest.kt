package com.univalle.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.univalle.dogapp.R
import com.univalle.dogapp.model.Appointment
import com.univalle.dogapp.repository.AppointmentRepository
import com.univalle.dogapp.utils.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.anyString
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class AppointmentViewModelTest {

    // LiveData updates run instantly on the test thread
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    // viewModelScope runs on a test dispatcher (restored after each test)
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    lateinit var appointmentRepository: AppointmentRepository

    private lateinit var appointmentViewModel: AppointmentViewModel

    private val akitaImage = "https://images.dog.ceo/breeds/akita/1.jpg"
    private val pugImage = "https://images.dog.ceo/breeds/pug/1.jpg"

    private val appointment = Appointment(
        turn = 3,
        petName = "Toby",
        breed = "Akita",
        ownerName = "Pedro",
        phone = "3001234567",
        symptom = "No come",
        imageUrl = akitaImage
    )

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        appointmentViewModel = AppointmentViewModel(appointmentRepository)
    }

    // ---------- getListAppointment (HU 2.0) ----------

    @Test
    fun `getListAppointment publishes the appointments from the repository`() = runTest {
        // given
        val appointments = listOf(appointment, appointment.copy(turn = 4, petName = "Luna"))
        `when`(appointmentRepository.getListAppointment()).thenReturn(appointments)

        // when
        appointmentViewModel.getListAppointment()

        // then
        assertEquals(appointments, appointmentViewModel.listAppointment.value)
        assertEquals(false, appointmentViewModel.isLoading.value)
    }

    // ---------- getBreeds (HU 3.0 / HU 5.0) ----------

    @Test
    fun `getBreeds publishes the breeds without error`() = runTest {
        val breeds = listOf("Akita", "Pug")
        `when`(appointmentRepository.getBreeds()).thenReturn(breeds)

        appointmentViewModel.getBreeds()

        assertEquals(breeds, appointmentViewModel.listBreeds.value)
        assertNull(appointmentViewModel.errorMessage.value)
    }

    @Test
    fun `getBreeds shows an error when there are no breeds`() = runTest {
        `when`(appointmentRepository.getBreeds()).thenReturn(emptyList())

        appointmentViewModel.getBreeds()

        assertEquals(R.string.breeds_error, appointmentViewModel.errorMessage.value?.getContentIfNotHandled())
    }

    // ---------- saveAppointment (HU 3.0) ----------

    @Test
    fun `saveAppointment saves with the breed image and navigates to home`() = runTest {
        // given: the form sends the appointment without image
        val newAppointment = appointment.copy(turn = 0, imageUrl = "")
        `when`(appointmentRepository.getBreedImage("Akita")).thenReturn(akitaImage)
        `when`(appointmentRepository.saveAppointment(newAppointment.copy(imageUrl = akitaImage)))
            .thenReturn(true)

        // when
        appointmentViewModel.saveAppointment(newAppointment)

        // then: it is saved with the image of the breed
        verify(appointmentRepository).saveAppointment(newAppointment.copy(imageUrl = akitaImage))
        assertEquals(Unit, appointmentViewModel.appointmentSaved.value?.getContentIfNotHandled())
        assertEquals(false, appointmentViewModel.isLoading.value)
    }

    @Test
    fun `saveAppointment shows an error when it could not be saved`() = runTest {
        val newAppointment = appointment.copy(turn = 0, imageUrl = "")
        `when`(appointmentRepository.getBreedImage("Akita")).thenReturn(akitaImage)
        `when`(appointmentRepository.saveAppointment(newAppointment.copy(imageUrl = akitaImage)))
            .thenReturn(false)

        appointmentViewModel.saveAppointment(newAppointment)

        assertEquals(
            R.string.save_appointment_error,
            appointmentViewModel.errorMessage.value?.getContentIfNotHandled()
        )
        assertNull(appointmentViewModel.appointmentSaved.value)
    }

    // ---------- getAppointment (HU 4.0 / HU 5.0) ----------

    @Test
    fun `getAppointment publishes the appointment of that turn`() = runTest {
        `when`(appointmentRepository.getAppointment(3)).thenReturn(appointment)

        appointmentViewModel.getAppointment(3)

        assertEquals(appointment, appointmentViewModel.appointment.value)
        assertEquals(false, appointmentViewModel.isLoading.value)
    }

    @Test
    fun `getAppointment shows an error when the appointment could not be loaded`() = runTest {
        `when`(appointmentRepository.getAppointment(3)).thenReturn(null)

        appointmentViewModel.getAppointment(3)

        assertNull(appointmentViewModel.appointment.value)
        assertEquals(
            R.string.load_appointment_error,
            appointmentViewModel.errorMessage.value?.getContentIfNotHandled()
        )
    }

    // ---------- deleteAppointment (HU 4.0) ----------

    @Test
    fun `deleteAppointment deletes that turn and navigates to home`() = runTest {
        `when`(appointmentRepository.deleteAppointment(3)).thenReturn(true)

        appointmentViewModel.deleteAppointment(3)

        verify(appointmentRepository).deleteAppointment(3)
        assertEquals(Unit, appointmentViewModel.appointmentDeleted.value?.getContentIfNotHandled())
    }

    @Test
    fun `deleteAppointment shows an error when it could not be deleted`() = runTest {
        `when`(appointmentRepository.deleteAppointment(3)).thenReturn(false)

        appointmentViewModel.deleteAppointment(3)

        assertNull(appointmentViewModel.appointmentDeleted.value)
        assertEquals(
            R.string.delete_appointment_error,
            appointmentViewModel.errorMessage.value?.getContentIfNotHandled()
        )
    }

    // ---------- updateAppointment (HU 5.0) ----------

    @Test
    fun `updateAppointment asks for a new image when the breed changed`() = runTest {
        // given: the breed changes from Akita to Pug
        val edited = appointment.copy(breed = "Pug")
        `when`(appointmentRepository.getBreedImage("Pug")).thenReturn(pugImage)
        `when`(appointmentRepository.updateAppointment(edited.copy(imageUrl = pugImage))).thenReturn(true)

        // when
        appointmentViewModel.updateAppointment(appointment, edited)

        // then: it is saved with the Pug image
        verify(appointmentRepository).updateAppointment(edited.copy(imageUrl = pugImage))
        assertEquals(Unit, appointmentViewModel.appointmentUpdated.value?.getContentIfNotHandled())
    }

    @Test
    fun `updateAppointment keeps the image when the breed did not change`() = runTest {
        // given: only the pet name changes
        val edited = appointment.copy(petName = "Max")
        `when`(appointmentRepository.updateAppointment(edited)).thenReturn(true)

        // when
        appointmentViewModel.updateAppointment(appointment, edited)

        // then: the Dog API is not called and the same image is kept
        verify(appointmentRepository, never()).getBreedImage(anyString())
        verify(appointmentRepository).updateAppointment(edited)
        assertEquals(Unit, appointmentViewModel.appointmentUpdated.value?.getContentIfNotHandled())
    }

    @Test
    fun `updateAppointment asks for an image when the appointment had none`() = runTest {
        // given: same breed, but the appointment was saved without image (the API had failed)
        val original = appointment.copy(imageUrl = "")
        val edited = original.copy(petName = "Max")
        `when`(appointmentRepository.getBreedImage("Akita")).thenReturn(akitaImage)
        `when`(appointmentRepository.updateAppointment(edited.copy(imageUrl = akitaImage))).thenReturn(true)

        appointmentViewModel.updateAppointment(original, edited)

        verify(appointmentRepository).updateAppointment(edited.copy(imageUrl = akitaImage))
    }

    @Test
    fun `updateAppointment shows an error when it could not be updated`() = runTest {
        val edited = appointment.copy(petName = "Max")
        `when`(appointmentRepository.updateAppointment(edited)).thenReturn(false)

        appointmentViewModel.updateAppointment(appointment, edited)

        assertNull(appointmentViewModel.appointmentUpdated.value)
        assertEquals(
            R.string.update_appointment_error,
            appointmentViewModel.errorMessage.value?.getContentIfNotHandled()
        )
        assertEquals(false, appointmentViewModel.isLoading.value)
    }
}
