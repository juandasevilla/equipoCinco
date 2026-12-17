package com.univalle.dogapp.view.fragment

import com.univalle.dogapp.R
import androidx.navigation.fragment.findNavController
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.univalle.dogapp.databinding.FragmentHomeBinding
import com.univalle.dogapp.utils.Constants.ARG_APPOINTMENT_TURN
import com.univalle.dogapp.view.adapter.AppointmentAdapter
import com.univalle.dogapp.viewmodel.AppointmentViewModel
import dagger.hilt.android.AndroidEntryPoint

/** HU 2.0: Home Administrador de Citas. */
@AndroidEntryPoint
class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private val appointmentViewModel: AppointmentViewModel by viewModels()
    private lateinit var adapter: AppointmentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater)
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBackPressHandler()
        setupRecyclerView()
        setupListeners()
        observeViewModel()
        appointmentViewModel.getListAppointment()
    }

    // Criteria 3 and 5: list of appointments; the click opens the detail (HU 4.0) with the turn,
    // and the detail reads the appointment from Firestore
    private fun setupRecyclerView() {
        adapter = AppointmentAdapter(emptyList()) { appointment ->
            val bundle = Bundle().apply {
                putLong(ARG_APPOINTMENT_TURN, appointment.turn)
            }
            findNavController().navigate(R.id.action_homeFragment_to_detailFragment, bundle)
        }
        binding.rvCitas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCitas.adapter = adapter
    }

    // Criterion 4: the pink FAB opens Nueva Cita (HU 3.0)
    private fun setupListeners() {
        binding.fabNuevaCita.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_newAppointmentFragment)
        }
    }

    private fun observeViewModel() {
        observeListAppointment()
    }

    // Criterion 6: the list comes from Firestore through the ViewModel
    private fun observeListAppointment() {
        appointmentViewModel.listAppointment.observe(viewLifecycleOwner) { appointments ->
            adapter.updateData(appointments)
        }
    }

    /**
     * Criterion 1: "back" never returns to the login, it closes the app and shows the phone's
     * home screen. finish() instead of moveTaskToBack() so reopening the app shows the splash
     * again (since Android 12 "back" on the root screen only moves the app to the background).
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
