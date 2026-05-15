package com.example.arogyasahayalocal.userInterface.calendar

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.arogyasahayalocal.data.model.CheckupEvent
import com.example.arogyasahayalocal.databinding.ItemCheckupEventBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CheckupAdapter(
    private val onDelete: (CheckupEvent) -> Unit,
    private val onMarkAttended: (CheckupEvent) -> Unit
) : ListAdapter<CheckupEvent, CheckupAdapter.CheckupViewHolder>(DiffCallback) {

    inner class CheckupViewHolder(
        private val binding: ItemCheckupEventBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(event: CheckupEvent) {
            // Format date
            val date  = Date(event.dateMillis)
            val day   = SimpleDateFormat("dd", Locale.getDefault()).format(date)
            val month = SimpleDateFormat("MMM", Locale.getDefault()).format(date).uppercase()
            val time  = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(event.timeMillis))

            binding.tvDay.text        = day
            binding.tvMonth.text      = month
            binding.tvEventTitle.text = event.title
            binding.tvLocation.text   = if (event.location.isNotEmpty()) "📍 ${event.location}" else ""
            binding.tvTime.text       = "🕐 $time"
            binding.tvNotes.text      = if (event.notes.isNotEmpty()) "📝 ${event.notes}" else ""

            // Status
            if (event.isAttended) {
                binding.tvStatus.text            = "✅ Attended"
                binding.tvStatus.setTextColor(Color.parseColor("#1F7A4D"))
                binding.tvStatus.setBackgroundColor(Color.parseColor("#E8F5EE"))
                binding.layoutDateBox.setBackgroundResource(android.R.color.darker_gray)
            } else {
                val isPast = event.dateMillis < System.currentTimeMillis()
                if (isPast) {
                    binding.tvStatus.text = "⚠️ Missed"
                    binding.tvStatus.setTextColor(Color.parseColor("#C62828"))
                    binding.tvStatus.setBackgroundColor(Color.parseColor("#FFEBEE"))
                } else {
                    binding.tvStatus.text = "📅 Upcoming"
                    binding.tvStatus.setTextColor(Color.parseColor("#1F7A4D"))
                    binding.tvStatus.setBackgroundColor(Color.parseColor("#E8F5EE"))
                }
            }

            // Long press to mark attended
            binding.root.setOnLongClickListener {
                if (!event.isAttended) onMarkAttended(event)
                true
            }

            binding.btnDeleteEvent.setOnClickListener {
                onDelete(event)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CheckupViewHolder {
        val binding = ItemCheckupEventBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CheckupViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CheckupViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<CheckupEvent>() {
        override fun areItemsTheSame(a: CheckupEvent, b: CheckupEvent) = a.id == b.id
        override fun areContentsTheSame(a: CheckupEvent, b: CheckupEvent) = a == b
    }
}