package com.example.arogyasahayalocal.userInterface.medication

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.arogyasahayalocal.utils.ReminderScheduler
import com.example.arogyasahayalocal.data.model.Medication
import com.example.arogyasahayalocal.databinding.FragmentAddMedicationBinding
import com.example.arogyasahayalocal.userInterface.profile.PatientViewModel
import java.util.Calendar

class AddMedicationFragment : Fragment() {

    private var _binding: FragmentAddMedicationBinding? = null
    private val binding get() = _binding!!
    private lateinit var medicationViewModel: MedicationViewModel
    private lateinit var patientViewModel: PatientViewModel
    private var currentPatientId = 1

    // Default times
    private var morningTime   = "08:00 AM"
    private var afternoonTime = "01:00 PM"
    private var eveningTime   = "06:00 PM"
    private var nightTime     = "09:00 PM"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddMedicationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        medicationViewModel = ViewModelProvider(this)[MedicationViewModel::class.java]
        patientViewModel    = ViewModelProvider(this)[PatientViewModel::class.java]

        patientViewModel.patient.observe(viewLifecycleOwner) { patient ->
            if (patient != null) currentPatientId = patient.id
        }

        // Time picker buttons
        binding.btnMorningTime.setOnClickListener {
            showTimePicker("Morning") { time ->
                morningTime = time
                binding.btnMorningTime.text = time
            }
        }
        binding.btnAfternoonTime.setOnClickListener {
            showTimePicker("Afternoon") { time ->
                afternoonTime = time
                binding.btnAfternoonTime.text = time
            }
        }
        binding.btnEveningTime.setOnClickListener {
            showTimePicker("Evening") { time ->
                eveningTime = time
                binding.btnEveningTime.text = time
            }
        }
        binding.btnNightTime.setOnClickListener {
            showTimePicker("Night") { time ->
                nightTime = time
                binding.btnNightTime.text = time
            }
        }

        // Save medicine
        binding.btnSaveMedication.setOnClickListener {
            saveMedication()
        }
    }

    private fun showTimePicker(label: String, onTimeSelected: (String) -> Unit) {
        val cal    = Calendar.getInstance()
        val hour   = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)

        TimePickerDialog(requireContext(), { _, h, m ->
            val amPm  = if (h < 12) "AM" else "PM"
            val hour12 = when {
                h == 0  -> 12
                h > 12  -> h - 12
                else    -> h
            }
            val formatted = String.format("%02d:%02d %s", hour12, m, amPm)
            onTimeSelected(formatted)
        }, hour, minute, false).show()
    }

    private fun saveMedication() {
        val name   = binding.etMedicineName.text.toString().trim()
        val dosage = binding.etDosage.text.toString().trim()

        if (name.isEmpty()) {
            binding.etMedicineName.error = "Medicine name is required"
            return
        }
        if (dosage.isEmpty()) {
            binding.etDosage.error = "Dosage is required"
            return
        }

        val mealInstruction = when (binding.rgMealInstruction.checkedRadioButtonId) {
            binding.rbBefore.id -> "BEFORE"
            binding.rbWith.id   -> "WITH"
            else                -> "AFTER"
        }

        // Collect selected reminder times
        val times = mutableListOf<String>()
        if (binding.cbMorning.isChecked)   times.add(morningTime)
        if (binding.cbAfternoon.isChecked) times.add(afternoonTime)
        if (binding.cbEvening.isChecked)   times.add(eveningTime)
        if (binding.cbNight.isChecked)     times.add(nightTime)

        if (times.isEmpty()) {
            Toast.makeText(requireContext(), "Please select at least one reminder time", Toast.LENGTH_SHORT).show()
            return
        }

        val medication = Medication(
            patientId       = currentPatientId,
            name            = name,
            dosage          = dosage,
            mealInstruction = mealInstruction,
            reminderTimes   = times.joinToString(","),
            isActive        = true
        )

        medicationViewModel.addMedication(medication)

        // Schedule WorkManager reminders
        // Get patient id then schedule
        patientViewModel.patient.observe(viewLifecycleOwner) { patient ->
            if (patient != null) {
                ReminderScheduler.scheduleMedicationReminders(
                    requireContext(),
                    medication,
                    patient.id
                )
            }
        }

        Toast.makeText(requireContext(), "✅ Medicine added! Reminders set.", Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}