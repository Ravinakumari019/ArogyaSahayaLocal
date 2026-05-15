package com.example.arogyasahayalocal.userInterface.medication

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.arogyasahayalocal.data.model.Medication
import com.example.arogyasahayalocal.databinding.ItemMedicationBinding

class MedicationAdapter(
    private val onDelete: (Medication) -> Unit
) : ListAdapter<Medication, MedicationAdapter.MedicationViewHolder>(DiffCallback) {

    inner class MedicationViewHolder(
        private val binding: ItemMedicationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(medication: Medication) {
            binding.tvMedicineName.text  = medication.name
            binding.tvDosage.text        = medication.dosage
            binding.tvMealInstruction.text = when (medication.mealInstruction) {
                "BEFORE" -> "🍽️ Before Food"
                "AFTER"  -> "🍽️ After Food"
                else     -> "🍽️ With Food"
            }

            // Parse reminder times
            val times = medication.reminderTimes
                .replace("[", "")
                .replace("]", "")
                .replace("\"", "")
            binding.tvReminderTimes.text = "⏰ $times"

            binding.btnDelete.setOnClickListener {
                onDelete(medication)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicationViewHolder {
        val binding = ItemMedicationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MedicationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MedicationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Medication>() {
        override fun areItemsTheSame(oldItem: Medication, newItem: Medication) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Medication, newItem: Medication) =
            oldItem == newItem
    }
}