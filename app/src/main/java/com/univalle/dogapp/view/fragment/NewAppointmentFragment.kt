package com.univalle.dogapp.view.fragment

import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.FragmentNewAppointmentBinding
import com.univalle.dogapp.model.Appointment
import com.univalle.dogapp.viewmodel.AppointmentViewModel
import dagger.hilt.android.AndroidEntryPoint

/** HU 3.0: Nueva Cita. */
@AndroidEntryPoint
class NewAppointmentFragment : Fragment() {

    private lateinit var binding: FragmentNewAppointmentBinding
    private val appointmentViewModel: AppointmentViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentNewAppointmentBinding.inflate(inflater)
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupListeners()
        observeViewModel()
        appointmentViewModel.getBreeds()
    }

    // Criterion 1: title "Nueva Cita" and pink back arrow that returns to Home (HU 2.0)
    private fun setupToolbar() {
        binding.toolbar.tvToolbarTitle.text = getString(R.string.new_appointment_title)
        binding.toolbar.ibBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupListeners() {
        setupFormValidation()
        binding.btnSaveAppointment.setOnClickListener {
            // Criterion 8: the 4 fields are filled but no symptom was chosen
            // (position 0 is the default "Síntomas" item)
            if (binding.spSymptoms.selectedItemPosition == 0) {
                Toast.makeText(requireContext(), R.string.select_symptom, Toast.LENGTH_SHORT).show()
            } else {
                saveAppointment()
            }
        }
    }

    // Criterion 10: the turn and the breed image are filled by the ViewModel/Repository
    private fun saveAppointment() {
        val appointment = Appointment(
            petName = binding.etPetName.text.toString().trim(),
            breed = binding.actvBreed.text.toString().trim(),
            ownerName = binding.etOwnerName.text.toString().trim(),
            phone = binding.etPhone.text.toString().trim(),
            symptom = binding.spSymptoms.selectedItem.toString()
        )
        appointmentViewModel.saveAppointment(appointment)
    }

    /**
     * Criteria 7 and 9: the button is enabled only when pet name, breed, owner name and phone
     * are filled. When enabled, its text is white (color selector) and bold.
     */
    private fun setupFormValidation() {
        for (field in requiredFields()) {
            field.addTextChangedListener { updateSaveButton() }
        }
    }

    private fun requiredFields(): List<EditText> = listOf(
        binding.etPetName,
        binding.actvBreed,
        binding.etOwnerName,
        binding.etPhone
    )

    private fun updateSaveButton() {
        val isFormFilled = requiredFields().all { it.text.toString().isNotBlank() }
        // Also disabled while saving, so the appointment is not saved twice
        val isEnabled = isFormFilled && appointmentViewModel.isLoading.value != true
        binding.btnSaveAppointment.isEnabled = isEnabled
        binding.btnSaveAppointment.setTypeface(null, if (isEnabled) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun observeViewModel() {
        observeListBreeds()
        observeLoading()
        observeAppointmentSaved()
        observeErrorMessage()
    }

    /**
     * Criterion 3: breeds come from the Dog API. The AutoCompleteTextView shows the breeds
     * that start with the first 2 letters typed.
     */
    private fun observeListBreeds() {
        appointmentViewModel.listBreeds.observe(viewLifecycleOwner) { breeds ->
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                breeds
            )
            binding.actvBreed.setAdapter(adapter)
        }
    }

    // While saving: progress visible and the button disabled; if saving fails it is enabled again
    private fun observeLoading() {
        appointmentViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progress.isVisible = isLoading
            updateSaveButton()
        }
    }

    // Criterion 10: once saved in Firestore, go to Home, where the new appointment is listed
    private fun observeAppointmentSaved() {
        appointmentViewModel.appointmentSaved.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                findNavController().navigate(R.id.action_newAppointmentFragment_to_homeFragment)
            }
        }
    }

    private fun observeErrorMessage() {
        appointmentViewModel.errorMessage.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { messageRes ->
                Toast.makeText(requireContext(), messageRes, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
