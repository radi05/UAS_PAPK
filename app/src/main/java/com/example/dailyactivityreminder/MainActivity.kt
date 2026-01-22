package com.example.dailyactivityreminder

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.dailyactivityreminder.data.Activity
import com.example.dailyactivityreminder.ui.ActivityAdapter
import com.example.dailyactivityreminder.ui.AddActivityDialog
import com.example.dailyactivityreminder.viewmodel.ActivityViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {
    
    private lateinit var viewModel: ActivityViewModel
    private lateinit var adapter: ActivityAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Request permissions
        requestNotificationPermissions()
        
        // Setup ViewModel
        viewModel = ViewModelProvider(this)[ActivityViewModel::class.java]
        
        // Setup RecyclerView
        setupRecyclerView()
        
        // Observe data
        observeViewModel()
        
        // Setup FAB
        findViewById<FloatingActionButton>(R.id.fab_add).setOnClickListener {
            showAddActivityDialog()
        }
        
        // Handle notification tap
        handleNotificationIntent(intent)
    }
    
    private fun requestNotificationPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
            }
        }
        
        // Request SCHEDULE_EXACT_ALARM permission untuk Android 12+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent)
            }
        }
    }
    
    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.recycler_view_activities)
        adapter = ActivityAdapter(
            onDeleteClick = { activity ->
                viewModel.deleteActivity(activity)
            },
            onEditClick = { activity ->
                showEditActivityDialog(activity)
            }
        )
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)
    }
    
    private fun observeViewModel() {
        viewModel.allActivities.observe(this) { activities ->
            if (activities.isEmpty()) {
                findViewById<TextView>(R.id.text_empty_state).visibility = View.VISIBLE
                findViewById<RecyclerView>(R.id.recycler_view_activities).visibility = View.GONE
            } else {
                findViewById<TextView>(R.id.text_empty_state).visibility = View.GONE
                findViewById<RecyclerView>(R.id.recycler_view_activities).visibility = View.VISIBLE
                adapter.submitList(activities)
            }
        }
        
        viewModel.validationError.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                viewModel.clearValidationError()
            }
        }
    }
    
    private fun showAddActivityDialog() {
        val dialog = AddActivityDialog(
            onActivityAdded = { description, dateTime ->
                viewModel.addActivity(description, dateTime)
            },
            existingActivity = null
        )
        dialog.show(supportFragmentManager, "AddActivityDialog")
    }
    
    private fun showEditActivityDialog(activity: Activity) {
        val dialog = AddActivityDialog(
            onActivityAdded = { description, dateTime ->
                viewModel.updateActivity(activity, description, dateTime)
            },
            existingActivity = activity
        )
        dialog.show(supportFragmentManager, "EditActivityDialog")
    }
    
    private fun handleNotificationIntent(intent: Intent?) {
        intent?.getLongExtra("ACTIVITY_ID", -1)?.let { activityId ->
            if (activityId != -1L) {
                // Scroll ke activity yang di-tap dari notifikasi
                // atau tampilkan detail
            }
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && 
                grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(
                    this,
                    "Izin notifikasi diperlukan untuk pengingat kegiatan",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    
    companion object {
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 100
    }
}
