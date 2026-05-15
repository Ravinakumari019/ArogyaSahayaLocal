package com.example.arogyasahayalocal.userInterface.home

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.arogyasahayalocal.data.model.MedicationLog
import com.example.arogyasahayalocal.databinding.ItemTodayMedicineBinding

class TodayMedicineAdapter :
    ListAdapter<MedicationLog, TodayMedicineAdapter.ViewHolder>(DiffCallback) {

    inner class ViewHolder(
        private val binding: ItemTodayMedicineBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(log: MedicationLog) {
            binding.tvMedName.text = log.medicationName
            binding.tvMedTime.text = "⏰ ${log.scheduledTime}  •  ${log.dosage}"

            when (log.status) {
                "TAKEN" -> {
                    binding.tvMedStatus.text = "✅ Taken"
                    binding.tvMedStatus.setTextColor(Color.parseColor("#1F7A4D"))
                    binding.tvMedStatus.setBackgroundColor(Color.parseColor("#E8F5EE"))
                    binding.viewStatusDot.setBackgroundColor(Color.parseColor("#1F7A4D"))
                }
                "SKIPPED" -> {
                    binding.tvMedStatus.text = "❌ Skipped"
                    binding.tvMedStatus.setTextColor(Color.parseColor("#C62828"))
                    binding.tvMedStatus.setBackgroundColor(Color.parseColor("#FFEBEE"))
                    binding.viewStatusDot.setBackgroundColor(Color.parseColor("#C62828"))
                }
                else -> {
                    binding.tvMedStatus.text = "⏳ Pending"
                    binding.tvMedStatus.setTextColor(Color.parseColor("#F57F17"))
                    binding.tvMedStatus.setBackgroundColor(Color.parseColor("#FFF8E1"))
                    binding.viewStatusDot.setBackgroundColor(Color.parseColor("#F57F17"))
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTodayMedicineBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<MedicationLog>() {
        override fun areItemsTheSame(a: MedicationLog, b: MedicationLog) = a.id == b.id
        override fun areContentsTheSame(a: MedicationLog, b: MedicationLog) = a == b
    }
}