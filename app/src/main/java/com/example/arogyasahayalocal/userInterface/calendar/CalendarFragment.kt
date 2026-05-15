package com.example.arogyasahayalocal.userInterface.calendar

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.arogyasahayalocal.R
import com.example.arogyasahayalocal.data.model.CheckupEvent
import com.example.arogyasahayalocal.databinding.FragmentCalendarBinding
import com.example.arogyasahayalocal.userInterface.profile.PatientViewModel
import com.example.arogyasahayalocal.utils.ReminderScheduler
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!
    private lateinit var checkupViewModel: CheckupViewModel
    private lateinit var patientViewModel: PatientViewModel
    private lateinit var upcomingAdapter: CheckupAdapter
    private lateinit var pastAdapter: CheckupAdapter
    private var currentPatientId = 1

    // Selected date/time for new event
    private var selectedDateMillis = System.currentTimeMillis()
    private var selectedTimeMillis = System.currentTimeMillis()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        checkupViewModel = ViewModelProvider(this)[CheckupViewModel::class.java]
        patientViewModel = ViewModelProvider(this)[PatientViewModel::class.java]

        setupRecyclerViews()

        patientViewModel.patient.observe(viewLifecycleOwner) { patient ->
            if (patient != null) {
                currentPatientId = patient.id
                loadEvents()
            }
        }

        binding.fabAddCheckup.setOnClickListener {
            showAddCheckupDialog()
        }
    }

    private fun setupRecyclerViews() {
        upcomingAdapter = CheckupAdapter(
            onDelete = { event ->
                checkupViewModel.deleteEvent(event)
                ReminderScheduler.cancelCheckupReminder(requireContext(), event.id)
                Toast.makeText(requireContext(), "Checkup deleted", Toast.LENGTH_SHORT).show()
            },
            onMarkAttended = { event ->
                checkupViewModel.markAttended(event)
                Toast.makeText(requireContext(), "✅ Marked as attended!", Toast.LENGTH_SHORT).show()
            }
        )

        pastAdapter = CheckupAdapter(
            onDelete = { event ->
                checkupViewModel.deleteEvent(event)
            },
            onMarkAttended = { event ->
                checkupViewModel.markAttended(event)
            }
        )

        binding.rvUpcomingEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUpcomingEvents.adapter        = upcomingAdapter

        binding.rvPastEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPastEvents.adapter        = pastAdapter
    }

    private fun loadEvents() {
        checkupViewModel.getUpcomingEvents(currentPatientId)
            .observe(viewLifecycleOwner) { events ->
                upcomingAdapter.submitList(events)
                binding.layoutEmptyUpcoming.visibility =
                    if (events.isEmpty()) View.VISIBLE else View.GONE
            }

        checkupViewModel.getPastEvents(currentPatientId)
            .observe(viewLifecycleOwner) { events ->
                pastAdapter.submitList(events)
            }
    }

    private fun showAddCheckupDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_checkup, null)

        val etTitle    = dialogView.findViewById<EditText>(R.id.etCheckupTitle)
        val etLocation = dialogView.findViewById<EditText>(R.id.etCheckupLocation)
        val etNotes    = dialogView.findViewById<EditText>(R.id.etCheckupNotes)
        val btnDate    = dialogView.findViewById<android.widget.Button>(R.id.btnPickDate)
        val btnTime    = dialogView.findViewById<android.widget.Button>(R.id.btnPickTime)

        // Date picker
        btnDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    cal.set(year, month, day)
                    selectedDateMillis = cal.timeInMillis
                    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    btnDate.text = sdf.format(Date(selectedDateMillis))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).also { it.datePicker.minDate = System.currentTimeMillis() }
                .show()
        }

        // Time picker
        btnTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(
                requireContext(),
                { _, hour, minute ->
                    val timeCal = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                    }
                    selectedTimeMillis = timeCal.timeInMillis
                    val amPm   = if (hour < 12) "AM" else "PM"
                    val hour12 = when { hour == 0 -> 12; hour > 12 -> hour - 12; else -> hour }
                    btnTime.text = String.format("%02d:%02d %s", hour12, minute, amPm)
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false
            ).show()
        }

        AlertDialog.Builder(requireContext())
            .setTitle("📅 Add Checkup Reminder")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val title    = etTitle.text.toString().trim()
                val location = etLocation.text.toString().trim()
                val notes    = etNotes.text.toString().trim()

                if (title.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter a title", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val event = CheckupEvent(
                    patientId  = currentPatientId,
                    title      = title,
                    location   = location,
                    dateMillis = selectedDateMillis,
                    timeMillis = selectedTimeMillis,
                    notes      = notes
                )

                checkupViewModel.addEvent(event)

                // Schedule reminder 1 day before
                ReminderScheduler.scheduleCheckupReminder(requireContext(), event)

                Toast.makeText(requireContext(), "✅ Checkup reminder added!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}