package com.example.arogyasahayalocal.userInterface.medication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.arogyasahayalocal.utils.ReminderScheduler
import com.example.arogyasahayalocal.R
import com.example.arogyasahayalocal.databinding.FragmentMedicationBinding
import com.example.arogyasahayalocal.userInterface.profile.PatientViewModel

class MedicationFragment : Fragment() {

    private var _binding: FragmentMedicationBinding? = null
    private val binding get() = _binding!!
    private lateinit var medicationViewModel: MedicationViewModel
    private lateinit var patientViewModel: PatientViewModel
    private lateinit var adapter: MedicationAdapter
    private var currentPatientId = 1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMedicationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        medicationViewModel = ViewModelProvider(this)[MedicationViewModel::class.java]
        patientViewModel    = ViewModelProvider(this)[PatientViewModel::class.java]

        // Setup RecyclerView
        adapter = MedicationAdapter(
            onDelete = { medication ->
                medicationViewModel.deleteMedication(medication)
                ReminderScheduler.cancelMedicationReminders(
                    requireContext(),
                    medication.id
                )
            }
        )
        binding.rvMedications.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMedications.adapter       = adapter

        // Observe patient then load medicines
        patientViewModel.patient.observe(viewLifecycleOwner) { patient ->
            if (patient != null) {
                currentPatientId = patient.id
                medicationViewModel.getMedications(currentPatientId)
                    .observe(viewLifecycleOwner) { medications ->
                        adapter.submitList(medications)
                        binding.layoutEmpty.visibility =
                            if (medications.isEmpty()) View.VISIBLE else View.GONE
                        binding.rvMedications.visibility =
                            if (medications.isEmpty()) View.GONE else View.VISIBLE
                    }
            }
        }

        // FAB — go to Add Medication screen
        binding.fabAddMedication.setOnClickListener {
            findNavController().navigate(R.id.action_medication_to_addMedication)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}