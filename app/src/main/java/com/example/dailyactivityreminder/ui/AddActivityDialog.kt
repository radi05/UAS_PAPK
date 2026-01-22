package com.example.dailyactivityreminder.ui

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.Dialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.example.dailyactivityreminder.R
import com.example.dailyactivityreminder.data.Activity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddActivityDialog(
    private val onActivityAdded: (description: String, dateTime: Long) -> Unit,
    private val existingActivity: Activity? = null
) : DialogFragment() {
    
    private var selectedDateTime: Long = existingActivity?.dateTime ?: 0
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.dialog_add_activity, null)
        
        val editTextDescription = view.findViewById<EditText>(R.id.edit_text_description)
        val buttonSelectDate = view.findViewById<Button>(R.id.button_select_date)
        val textSelectedDateTime = view.findViewById<TextView>(R.id.text_selected_date_time)
        
        // Pre-fill if editing
        existingActivity?.let { activity ->
            editTextDescription.setText(activity.description)
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            textSelectedDateTime.text = dateFormat.format(Date(activity.dateTime))
        }
        
        buttonSelectDate.setOnClickListener {
            showDatePicker { year, month, day ->
                showTimePicker { hour, minute ->
                    val calendar = Calendar.getInstance().apply {
                        set(year, month, day, hour, minute, 0)
                    }
                    selectedDateTime = calendar.timeInMillis
                    
                    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    textSelectedDateTime.text = dateFormat.format(Date(selectedDateTime))
                }
            }
        }
        
        val dialogTitle = if (existingActivity != null) "Edit Kegiatan" else "Tambah Kegiatan"
        val positiveButtonText = if (existingActivity != null) "Update" else "Simpan"
        
        return AlertDialog.Builder(requireContext())
            .setTitle(dialogTitle)
            .setView(view)
            .setPositiveButton(positiveButtonText) { _, _ ->
                val description = editTextDescription.text.toString()
                if (selectedDateTime > 0) {
                    onActivityAdded(description, selectedDateTime)
                }
            }
            .setNegativeButton("Batal", null)
            .create()
    }
    
    private fun showDatePicker(onDateSelected: (year: Int, month: Int, day: Int) -> Unit) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                onDateSelected(year, month, day)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
    
    private fun showTimePicker(onTimeSelected: (hour: Int, minute: Int) -> Unit) {
        val calendar = Calendar.getInstance()
        TimePickerDialog(
            requireContext(),
            { _, hour, minute ->
                onTimeSelected(hour, minute)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }
}
