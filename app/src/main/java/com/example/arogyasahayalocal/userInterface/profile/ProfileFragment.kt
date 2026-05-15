package com.example.arogyasahayalocal.userInterface.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.arogyasahayalocal.data.model.Patient
import com.example.arogyasahayalocal.databinding.FragmentProfileBinding
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.work.WorkManager
import com.example.arogyasahayalocal.data.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.arogyasahayalocal.utils.FontHelper
import com.example.arogyasahayalocal.utils.LanguageHelper
import com.example.arogyasahayalocal.LanguageSelectActivity
import com.example.arogyasahayalocal.worker.ReminderSoundService

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: PatientViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[PatientViewModel::class.java]

        // Load existing profile if available
        viewModel.patient.observe(viewLifecycleOwner) { patient ->
            patient?.let { loadProfileData(it) }
        }

        // Save profile button
        binding.btnSaveProfile.setOnClickListener {
            saveProfile()
        }

        // Save emergency contact button
        binding.btnSaveEmergency.setOnClickListener {
            saveEmergencyContact()
        }

        // Clear all data button
        binding.btnClearAllData.setOnClickListener {
            showClearDataDialog()
        }

        // Show current font size
        val currentScale = FontHelper.getSavedFontScale(requireContext())
        binding.tvCurrentFontSize.text =
            "Current: ${FontHelper.getFontScaleLabel(currentScale)}"

// Font size buttons
        binding.btnFontNormal.setOnClickListener {
            applyFontSize(FontHelper.SCALE_NORMAL, "Normal")
        }
        binding.btnFontLarge.setOnClickListener {
            applyFontSize(FontHelper.SCALE_LARGE, "Large")
        }
        binding.btnFontXLarge.setOnClickListener {
            applyFontSize(FontHelper.SCALE_XLARGE, "Extra Large")
            }

        binding.btnChangeLanguage.setOnClickListener {
            // Clear saved language and go to language picker
            LanguageHelper.saveLanguage(requireContext(), "")
            val intent = Intent(requireContext(), LanguageSelectActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            requireActivity().finish()
        }
        // Test voice button
        binding.btnTestVoice.setOnClickListener {
            val lang = LanguageHelper.getSavedLanguage(requireContext())

            val ttsIntent = Intent(
                requireContext(),
                ReminderSoundService::class.java
            ).apply {
                putExtra(ReminderSoundService.EXTRA_MED_NAME, "Metformin")
                putExtra(ReminderSoundService.EXTRA_DOSAGE,   "500mg")
                putExtra(ReminderSoundService.EXTRA_MEAL,     "AFTER")
            }
            requireContext().startService(ttsIntent)

            Toast.makeText(
                requireContext(),
                "🔊 Playing reminder in your language...",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun loadProfileData(patient: Patient) {
        binding.etName.setText(patient.name)
        binding.etAge.setText(patient.age.toString())
        binding.etAllergies.setText(patient.allergies)

        // Load gender
        when (patient.gender) {
            "Male"   -> binding.rbMale.isChecked = true
            "Female" -> binding.rbFemale.isChecked = true
            else     -> binding.rbOther.isChecked = true
        }

        // Load conditions
        val conditions = patient.conditions.split(",")
        binding.cbDiabetes.isChecked     = conditions.contains("Diabetes")
        binding.cbHypertension.isChecked = conditions.contains("Hypertension")
        binding.cbHeartDisease.isChecked = conditions.contains("Heart Disease")
        binding.cbAsthma.isChecked       = conditions.contains("Asthma")

        // Load emergency contact
        if (patient.emergencyContacts.isNotEmpty()) {
            val parts = patient.emergencyContacts.split("|")
            if (parts.size >= 2) {
                binding.etEmergencyName.setText(parts[0])
                binding.etEmergencyPhone.setText(parts[1])
            }
        }
    }

    private fun saveProfile() {
        val name = binding.etName.text.toString().trim()
        val ageStr = binding.etAge.text.toString().trim()

        if (name.isEmpty()) {
            binding.etName.error = "Name is required"
            return
        }
        if (ageStr.isEmpty()) {
            binding.etAge.error = "Age is required"
            return
        }

        val gender = when (binding.rgGender.checkedRadioButtonId) {
            binding.rbMale.id   -> "Male"
            binding.rbFemale.id -> "Female"
            else                -> "Other"
        }

        val conditionsList = mutableListOf<String>()
        if (binding.cbDiabetes.isChecked)     conditionsList.add("Diabetes")
        if (binding.cbHypertension.isChecked) conditionsList.add("Hypertension")
        if (binding.cbHeartDisease.isChecked) conditionsList.add("Heart Disease")
        if (binding.cbAsthma.isChecked)       conditionsList.add("Asthma")

        val existingContacts = viewModel.patient.value?.emergencyContacts ?: ""

        val patient = Patient(
            name               = name,
            age                = ageStr.toInt(),
            gender             = gender,
            conditions         = conditionsList.joinToString(","),
            allergies          = binding.etAllergies.text.toString().trim(),
            emergencyContacts  = existingContacts
        )

        viewModel.savePatient(patient)
        Toast.makeText(requireContext(), "✅ Profile saved!", Toast.LENGTH_SHORT).show()
    }

    private fun saveEmergencyContact() {
        val name  = binding.etEmergencyName.text.toString().trim()
        val phone = binding.etEmergencyPhone.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter both name and phone", Toast.LENGTH_SHORT).show()
            return
        }

        val currentPatient = viewModel.patient.value
        if (currentPatient == null) {
            Toast.makeText(requireContext(), "Please save your profile first", Toast.LENGTH_SHORT).show()
            return
        }

        val updatedPatient = currentPatient.copy(
            emergencyContacts = "$name|$phone"
        )
        viewModel.savePatient(updatedPatient)
        Toast.makeText(requireContext(), "✅ Emergency contact saved!", Toast.LENGTH_SHORT).show()
    }

    private fun showClearDataDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("🗑️ Clear All Data?")
            .setMessage("This will permanently delete:\n\n• Your patient profile\n• All medicines & reminders\n• All vitals history\n\nThis CANNOT be undone!")
            .setPositiveButton("Yes, Delete Everything") { _, _ ->
                clearAllData()
            }
            .setNegativeButton("Cancel", null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }

    private fun clearAllData() {
        // Clear everything on background thread
        lifecycleScope.launch(Dispatchers.IO) {
            // Cancel all WorkManager reminders
            WorkManager.getInstance(requireContext()).cancelAllWork()

            // Clear Room DB
            val db = AppDatabase.getDatabase(requireContext())
            db.clearAllTables()

            // Clear SharedPreferences
            requireContext().getSharedPreferences("arogya_prefs", Context.MODE_PRIVATE)
                .edit().clear().apply()

            withContext(Dispatchers.Main) {
                val currentContext = context ?: return@withContext
                Toast.makeText(currentContext, "✅ All data cleared!", Toast.LENGTH_SHORT).show()

                // Restart app fresh
                val intent = currentContext.packageManager
                    .getLaunchIntentForPackage(currentContext.packageName)
                
                intent?.let {
                    it.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(it)
                    activity?.finish()
                }
            }
        }
    }
    private fun applyFontSize(scale: Float, label: String) {
        FontHelper.saveFontScale(requireContext(), scale)

        Toast.makeText(
            requireContext(),
            "✅ Font size set to $label — restarting app",
            Toast.LENGTH_SHORT
        ).show()

        // Restart app to apply
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            val currentContext = context ?: return@postDelayed
            val intent = currentContext.packageManager
                .getLaunchIntentForPackage(currentContext.packageName)

            intent?.let {
                it.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_NEW_TASK
                )
                startActivity(it)
                activity?.finish()
            }
        }, 800)
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}