package com.example.dailyactivityreminder.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.dailyactivityreminder.R
import com.example.dailyactivityreminder.data.Activity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ActivityAdapter(
    private val onDeleteClick: (Activity) -> Unit,
    private val onEditClick: (Activity) -> Unit
) : ListAdapter<Activity, ActivityAdapter.ActivityViewHolder>(ActivityDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_activity, parent, false)
        return ActivityViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class ActivityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textDescription: TextView = itemView.findViewById(R.id.text_description)
        private val textDateTime: TextView = itemView.findViewById(R.id.text_date_time)
        private val buttonDelete: ImageButton = itemView.findViewById(R.id.button_delete)
        
        fun bind(activity: Activity) {
            textDescription.text = activity.description
            
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            textDateTime.text = dateFormat.format(Date(activity.dateTime))
            
            buttonDelete.setOnClickListener {
                onDeleteClick(activity)
            }
            
            // Add click listener for edit
            itemView.setOnClickListener {
                onEditClick(activity)
            }
        }
    }
    
    class ActivityDiffCallback : DiffUtil.ItemCallback<Activity>() {
        override fun areItemsTheSame(oldItem: Activity, newItem: Activity): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Activity, newItem: Activity): Boolean {
            return oldItem == newItem
        }
    }
}
