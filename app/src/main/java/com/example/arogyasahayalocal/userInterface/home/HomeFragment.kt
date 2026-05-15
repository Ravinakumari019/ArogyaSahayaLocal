package com.example.arogyasahayalocal.userInterface.home

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.arogyasahayalocal.databinding.FragmentHomeBinding
import com.example.arogyasahayalocal.userInterface.profile.PatientViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var patientViewModel: PatientViewModel
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var todayAdapter: TodayMedicineAdapter
    private var currentPatientId = 1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        patientViewModel = ViewModelProvider(this)[PatientViewModel::class.java]
        homeViewModel    = ViewModelProvider(this)[HomeViewModel::class.java]

        setupRecyclerView()
        setGreeting()
        setDate()

        patientViewModel.patient.observe(viewLifecycleOwner) { patient ->
            if (patient != null) {
                currentPatientId           = patient.id
                binding.tvPatientName.text = patient.name
                binding.tvConditions.text  =
                    if (patient.conditions.isNotEmpty())
                        patient.conditions.replace(",", " • ")
                    else "No conditions added"

                // Observe today's medicine logs
                homeViewModel.getTodaysLogs(currentPatientId)
                    .observe(viewLifecycleOwner) { logs ->
                        todayAdapter.submitList(logs)
                    }

                // Observe counts
                homeViewModel.countTaken(currentPatientId)
                    .observe(viewLifecycleOwner) { count ->
                        binding.tvTakenCount.text = (count ?: 0).toString()
                    }

                homeViewModel.countPending(currentPatientId)
                    .observe(viewLifecycleOwner) { count ->
                        binding.tvPendingCount.text = (count ?: 0).toString()
                    }

                homeViewModel.countSkipped(currentPatientId)
                    .observe(viewLifecycleOwner) { count ->
                        binding.tvMissedCount.text = (count ?: 0).toString()
                    }

                // Observe latest vitals
                homeViewModel.getLatestVitals(currentPatientId)
                    .observe(viewLifecycleOwner) { vitals ->
                        if (vitals != null) {
                            binding.tvBP.text = "${vitals.systolicBP} / ${vitals.diastolicBP} mmHg"
                            binding.tvHeartRate.text = "${vitals.heartRate} bpm"
                            binding.tvGlucose.text = "${vitals.bloodGlucose} mg/dL (${vitals.glucoseType.lowercase()})"
                        } else {
                            binding.tvBP.text = "-- / -- mmHg"
                            binding.tvHeartRate.text = "-- bpm"
                            binding.tvGlucose.text = "-- mg/dL"
                        }
                    }

            } else {
                binding.tvPatientName.text = "Welcome!"
                binding.tvConditions.text  = "Please set up your profile"
            }
        }

        binding.btnSOS.setOnClickListener { showSOSDialog() }
    }

    private fun setupRecyclerView() {
        todayAdapter = TodayMedicineAdapter()
        binding.rvTodayMedicines.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTodayMedicines.adapter       = todayAdapter
    }

    private fun setGreeting() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        binding.tvGreeting.text = when {
            hour < 12 -> "Good Morning 🌅"
            hour < 17 -> "Good Afternoon ☀️"
            hour < 21 -> "Good Evening 🌆"
            else      -> "Good Night 🌙"
        }
    }

    private fun setDate() {
        val sdf = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
        binding.tvDate.text = sdf.format(Date())
    }

    private fun showSOSDialog() {
        val patient = patientViewModel.patient.value
        val phone   = patient?.emergencyContacts?.split("|")?.getOrNull(1) ?: ""
        val name    = patient?.emergencyContacts?.split("|")?.getOrNull(0) ?: "Emergency Contact"

        if (phone.isEmpty()) {
            AlertDialog.Builder(requireContext())
                .setTitle("⚠️ No Emergency Contact")
                .setMessage("Please add an emergency contact in your Profile first.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        AlertDialog.Builder(requireContext())
            .setTitle("🆘 SOS Emergency")
            .setMessage("Calling $name\n$phone\n\nTap CALL to confirm.")
            .setPositiveButton("📞 CALL NOW") { _, _ ->
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}