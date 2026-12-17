package com.univalle.dogapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.FragmentDetailBinding
import com.univalle.dogapp.model.Appointment
import com.univalle.dogapp.utils.Constants.ARG_APPOINTMENT_TURN
import com.univalle.dogapp.viewmodel.AppointmentViewModel
import dagger.hilt.android.AndroidEntryPoint

/** HU 4.0: Ventana Detalle de la Cita. */
@AndroidEntryPoint
class DetailFragment : Fragment() {

    private lateinit var binding: FragmentDetailBinding
    private val appointmentViewModel: AppointmentViewModel by viewModels()

    /** Turn of the selected appointment; it is also its document id in Firestore. */
    private var turn: Long = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentDetailBinding.inflate(inflater)
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        turn = requireArguments().getLong(ARG_APPOINTMENT_TURN)
        setupToolbar()
        setupListeners()
        observeViewModel()
        appointmentViewModel.getAppointment(turn)
    }

    // Criterion 1: pink back arrow that returns to Home (HU 2.0); the title is set when the data arrives
    private fun setupToolbar() {
        binding.toolbar.ibBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupListeners() {
        // Criterion 4: delete from Firestore right away (no confirmation dialog) and go to Home
        binding.fabDelete.setOnClickListener {
            appointmentViewModel.deleteAppointment(turn)
        }
        // Criterion 5: the edit FAB opens HU 5.0 Editar Cita with the same turn
        binding.fabEdit.setOnClickListener {
            val bundle = Bundle().apply {
                putLong(ARG_APPOINTMENT_TURN, turn)
            }
            findNavController().navigate(R.id.action_detailFragment_to_editAppointmentFragment, bundle)
        }
    }

    private fun observeViewModel() {
        observeAppointment()
        observeLoading()
        observeAppointmentDeleted()
        observeErrorMessage()
    }

    // Criterion 6: the data shown comes from Firestore through the ViewModel
    private fun observeAppointment() {
        appointmentViewModel.appointment.observe(viewLifecycleOwner) { appointment ->
            showAppointment(appointment)
        }
    }

    // Criteria 1, 2 and 3: pet name in the toolbar, image card and info card
    private fun showAppointment(appointment: Appointment) {
        binding.toolbar.tvToolbarTitle.text = appointment.petName

        Glide.with(this)
            .load(appointment.imageUrl)
            .placeholder(R.drawable.dog_head)
            .error(R.drawable.dog_head)
            .into(binding.ivFotoMascotaDetail)

        binding.tvTurnoDetail.text = getString(R.string.turn_format, appointment.turn)
        binding.tvBreedDetail.text = appointment.breed
        binding.tvSymptomDetail.text = appointment.symptom
        binding.tvOwnerNameDetail.text = appointment.ownerName
        binding.tvPhoneDetail.text = appointment.phone
    }

    // While deleting the delete button is disabled, so it is not sent twice
    private fun observeLoading() {
        appointmentViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.fabDelete.isEnabled = !isLoading
        }
    }

    // Criterion 4: once deleted, go to Home, where the appointment is no longer listed
    private fun observeAppointmentDeleted() {
        appointmentViewModel.appointmentDeleted.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {
                findNavController().navigate(R.id.action_detailFragment_to_homeFragment)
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
