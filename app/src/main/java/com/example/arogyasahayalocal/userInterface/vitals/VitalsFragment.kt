package com.example.arogyasahayalocal.userInterface.vitals

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.arogyasahayalocal.data.model.VitalLog
import com.example.arogyasahayalocal.databinding.FragmentVitalsBinding
import com.example.arogyasahayalocal.userInterface.profile.PatientViewModel
import com.github.mikephil.charting.components.LimitLine
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.text.SimpleDateFormat
import java.util.*

class VitalsFragment : Fragment() {

    private var _binding: FragmentVitalsBinding? = null
    private val binding get() = _binding!!
    private lateinit var vitalsViewModel: VitalsViewModel
    private lateinit var patientViewModel: PatientViewModel
    private var currentPatientId = 1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVitalsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        vitalsViewModel  = ViewModelProvider(this)[VitalsViewModel::class.java]
        patientViewModel = ViewModelProvider(this)[PatientViewModel::class.java]

        setupChart()

        // Get patient ID first
        patientViewModel.patient.observe(viewLifecycleOwner) { patient ->
            if (patient != null) {
                currentPatientId = patient.id

                // Observe 7-day vitals for chart
                vitalsViewModel.getLast7DaysVitals(currentPatientId)
                    .observe(viewLifecycleOwner) { vitals ->
                        updateChart(vitals)
                    }
            }
        }

        // Save vitals button
        binding.btnSaveVitals.setOnClickListener {
            saveVitals()
        }
    }

    private fun setupChart() {
        binding.lineChart.apply {
            description.isEnabled  = false
            setTouchEnabled(true)
            isDragEnabled           = true
            setScaleEnabled(true)
            setDrawGridBackground(false)
            legend.isEnabled        = true
            axisRight.isEnabled     = false

            // X axis
            xAxis.apply {
                setDrawGridLines(false)
                granularity = 1f
            }

            // Y axis — normal BP range line
            axisLeft.apply {
                val normalLine = LimitLine(120f, "Normal Systolic")
                normalLine.lineColor = Color.GREEN
                normalLine.lineWidth = 1f
                addLimitLine(normalLine)

                val highLine = LimitLine(140f, "High BP")
                highLine.lineColor = Color.RED
                highLine.lineWidth = 1f
                addLimitLine(highLine)
            }
        }
    }

    private fun updateChart(vitals: List<VitalLog>) {
        if (vitals.isEmpty()) {
            binding.lineChart.clear()
            binding.lineChart.invalidate()
            return
        }

        val systolicEntries  = mutableListOf<Entry>()
        val diastolicEntries = mutableListOf<Entry>()
        val sdf = SimpleDateFormat("dd/MM", Locale.getDefault())

        vitals.forEachIndexed { index, log ->
            systolicEntries.add(Entry(index.toFloat(), log.systolicBP.toFloat()))
            diastolicEntries.add(Entry(index.toFloat(), log.diastolicBP.toFloat()))
        }

        val systolicDataSet = LineDataSet(systolicEntries, "Systolic BP").apply {
            color           = Color.parseColor("#6650a4")
            valueTextColor  = Color.BLACK
            lineWidth       = 2f
            circleRadius    = 4f
            setCircleColor(Color.parseColor("#6650a4"))
        }

        val diastolicDataSet = LineDataSet(diastolicEntries, "Diastolic BP").apply {
            color           = Color.parseColor("#7D5260")
            valueTextColor  = Color.BLACK
            lineWidth       = 2f
            circleRadius    = 4f
            setCircleColor(Color.parseColor("#7D5260"))
        }

        binding.lineChart.data = LineData(systolicDataSet, diastolicDataSet)
        binding.lineChart.invalidate()
    }

    private fun saveVitals() {
        val systolicStr  = binding.etSystolic.text.toString().trim()
        val diastolicStr = binding.etDiastolic.text.toString().trim()
        val heartRateStr = binding.etHeartRate.text.toString().trim()
        val glucoseStr   = binding.etGlucose.text.toString().trim()

        if (systolicStr.isEmpty() || diastolicStr.isEmpty() ||
            heartRateStr.isEmpty() || glucoseStr.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val glucoseType = if (binding.rbFasting.isChecked) "FASTING" else "POST_MEAL"

        val vitalLog = VitalLog(
            patientId    = currentPatientId,
            timestamp    = System.currentTimeMillis(),
            systolicBP   = systolicStr.toInt(),
            diastolicBP  = diastolicStr.toInt(),
            heartRate    = heartRateStr.toInt(),
            bloodGlucose = glucoseStr.toFloat(),
            glucoseType  = glucoseType
        )

        vitalsViewModel.saveVitalLog(vitalLog)

        // Clear fields
        binding.etSystolic.text?.clear()
        binding.etDiastolic.text?.clear()
        binding.etHeartRate.text?.clear()
        binding.etGlucose.text?.clear()

        Toast.makeText(requireContext(), "✅ Vitals saved!", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}