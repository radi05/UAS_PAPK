# Dokumen Design: Aplikasi Pengingat Kegiatan Harian

## Overview

Aplikasi Pengingat Kegiatan Harian adalah aplikasi Android native yang dibangun menggunakan Kotlin dan Android Studio. Aplikasi ini menggunakan arsitektur MVVM (Model-View-ViewModel) dengan komponen Android Jetpack untuk memastikan kode yang maintainable dan testable.

Aplikasi ini menyediakan fitur inti untuk:
- Menambahkan kegiatan dengan deskripsi, tanggal, dan waktu
- Menampilkan daftar kegiatan yang tersimpan
- Menghapus kegiatan
- Mengirim notifikasi Android pada waktu yang dijadwalkan
- Menyimpan data secara persisten menggunakan Room Database

## Architecture

### Arsitektur MVVM

Aplikasi menggunakan pola MVVM (Model-View-ViewModel) dengan komponen berikut:

```
┌─────────────────────────────────────────────────────────┐
│                        View Layer                        │
│  (Activities, Fragments, Composables, XML Layouts)      │
└────────────────────┬────────────────────────────────────┘
                     │ observes LiveData/StateFlow
                     ↓
┌─────────────────────────────────────────────────────────┐
│                    ViewModel Layer                       │
│        (ActivityViewModel, business logic)              │
└────────────────────┬────────────────────────────────────┘
                     │ calls repository methods
                     ↓
┌─────────────────────────────────────────────────────────┐
│                   Repository Layer                       │
│         (ActivityRepository, data operations)           │
└────────────────────┬────────────────────────────────────┘
                     │ uses DAO and AlarmManager
                     ↓
┌─────────────────────────────────────────────────────────┐
│                     Data Layer                           │
│  (Room Database, DAO, AlarmManager, NotificationManager)│
└─────────────────────────────────────────────────────────┘
```

### Komponen Utama

1. **View Layer**: MainActivity, AddActivityFragment/Dialog
2. **ViewModel Layer**: ActivityViewModel
3. **Repository Layer**: ActivityRepository
4. **Data Layer**: 
   - Room Database (ActivityDatabase)
   - DAO (ActivityDao)
   - AlarmManager (untuk scheduling notifikasi)
   - NotificationManager (untuk menampilkan notifikasi)

## Components and Interfaces

### 1. Data Models

#### Activity Entity
```kotlin
@Entity(tableName = "activities")
data class Activity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "description")
    val description: String,
    
    @ColumnInfo(name = "date_time")
    val dateTime: Long, // timestamp dalam milliseconds
    
    @ColumnInfo(name = "is_notified")
    val isNotified: Boolean = false,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
```

#### ActivityDao Interface
```kotlin
@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities ORDER BY date_time ASC")
    fun getAllActivities(): Flow<List<Activity>>
    
    @Insert
    suspend fun insertActivity(activity: Activity): Long
    
    @Delete
    suspend fun deleteActivity(activity: Activity)
    
    @Query("SELECT * FROM activities WHERE id = :activityId")
    suspend fun getActivityById(activityId: Long): Activity?
    
    @Query("DELETE FROM activities WHERE id = :activityId")
    suspend fun deleteActivityById(activityId: Long)
}
```

#### ActivityDatabase
```kotlin
@Database(entities = [Activity::class], version = 1, exportSchema = false)
abstract class ActivityDatabase : RoomDatabase() {
    abstract fun activityDao(): ActivityDao
    
    companion object {
        @Volatile
        private var INSTANCE: ActivityDatabase? = null
        
        fun getDatabase(context: Context): ActivityDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ActivityDatabase::class.java,
                    "activity_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
```

### 2. Repository Layer

#### ActivityRepository
```kotlin
class ActivityRepository(private val activityDao: ActivityDao) {
    
    val allActivities: Flow<List<Activity>> = activityDao.getAllActivities()
    
    suspend fun insertActivity(activity: Activity): Long {
        return activityDao.insertActivity(activity)
    }
    
    suspend fun deleteActivity(activity: Activity) {
        activityDao.deleteActivity(activity)
    }
    
    suspend fun getActivityById(activityId: Long): Activity? {
        return activityDao.getActivityById(activityId)
    }
    
    suspend fun deleteActivityById(activityId: Long) {
        activityDao.deleteActivityById(activityId)
    }
}
```

### 3. ViewModel Layer

#### ActivityViewModel
```kotlin
class ActivityViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: ActivityRepository
    val allActivities: LiveData<List<Activity>>
    
    private val _validationError = MutableLiveData<String?>()
    val validationError: LiveData<String?> = _validationError
    
    init {
        val activityDao = ActivityDatabase.getDatabase(application).activityDao()
        repository = ActivityRepository(activityDao)
        allActivities = repository.allActivities.asLiveData()
    }
    
    fun addActivity(description: String, dateTime: Long): Boolean {
        // Validasi input
        val validationResult = validateActivity(description, dateTime)
        if (!validationResult.isValid) {
            _validationError.value = validationResult.errorMessage
            return false
        }
        
        // Insert ke database
        viewModelScope.launch {
            val activity = Activity(
                description = description.trim(),
                dateTime = dateTime
            )
            val activityId = repository.insertActivity(activity)
            
            // Schedule notifikasi
            scheduleNotification(activityId, description, dateTime)
        }
        
        _validationError.value = null
        return true
    }
    
    fun deleteActivity(activity: Activity) {
        viewModelScope.launch {
            repository.deleteActivity(activity)
            cancelNotification(activity.id)
        }
    }
    
    private fun validateActivity(description: String, dateTime: Long): ValidationResult {
        // Validasi deskripsi kosong atau hanya spasi
        if (description.isBlank()) {
            return ValidationResult(false, "Deskripsi tidak boleh kosong")
        }
        
        // Validasi panjang deskripsi
        if (description.length > 200) {
            return ValidationResult(false, "Deskripsi maksimal 200 karakter")
        }
        
        // Validasi tanggal dan waktu tidak di masa lampau
        if (dateTime <= System.currentTimeMillis()) {
            return ValidationResult(false, "Tanggal dan waktu harus di masa depan")
        }
        
        return ValidationResult(true, null)
    }
    
    private fun scheduleNotification(activityId: Long, description: String, dateTime: Long) {
        val alarmManager = getApplication<Application>()
            .getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val intent = Intent(getApplication(), NotificationReceiver::class.java).apply {
            putExtra("ACTIVITY_ID", activityId)
            putExtra("ACTIVITY_DESCRIPTION", description)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            getApplication(),
            activityId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Gunakan setExactAndAllowWhileIdle untuk Android 12+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    dateTime,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                dateTime,
                pendingIntent
            )
        }
    }
    
    private fun cancelNotification(activityId: Long) {
        val alarmManager = getApplication<Application>()
            .getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val intent = Intent(getApplication(), NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            getApplication(),
            activityId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        alarmManager.cancel(pendingIntent)
    }
    
    fun clearValidationError() {
        _validationError.value = null
    }
}

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String?
)
```

### 4. Notification System

#### NotificationReceiver (BroadcastReceiver)
```kotlin
class NotificationReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        val activityId = intent.getLongExtra("ACTIVITY_ID", -1)
        val description = intent.getStringExtra("ACTIVITY_DESCRIPTION") ?: ""
        
        showNotification(context, activityId, description)
    }
    
    private fun showNotification(context: Context, activityId: Long, description: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) 
            as NotificationManager
        
        // Buat notification channel untuk Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pengingat Kegiatan",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                enableVibration(true)
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        // Intent untuk membuka aplikasi ketika notifikasi di-tap
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("ACTIVITY_ID", activityId)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            activityId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Buat notifikasi
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Pengingat Kegiatan")
            .setContentText(description)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        
        notificationManager.notify(activityId.toInt(), notification)
    }
    
    companion object {
        private const val CHANNEL_ID = "activity_reminder_channel"
    }
}
```

#### BootReceiver (untuk restore alarm setelah reboot)
```kotlin
class BootReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Reschedule semua notifikasi yang belum lewat
            rescheduleNotifications(context)
        }
    }
    
    private fun rescheduleNotifications(context: Context) {
        // Implementasi akan mengambil semua activity dari database
        // dan menjadwalkan ulang notifikasi yang belum lewat
        CoroutineScope(Dispatchers.IO).launch {
            val database = ActivityDatabase.getDatabase(context)
            val activities = database.activityDao().getAllActivities().first()
            
            val currentTime = System.currentTimeMillis()
            activities.filter { it.dateTime > currentTime }.forEach { activity ->
                scheduleNotificationForActivity(context, activity)
            }
        }
    }
    
    private fun scheduleNotificationForActivity(context: Context, activity: Activity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("ACTIVITY_ID", activity.id)
            putExtra("ACTIVITY_DESCRIPTION", activity.description)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            activity.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    activity.dateTime,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                activity.dateTime,
                pendingIntent
            )
        }
    }
}
```

### 5. View Layer

#### MainActivity
```kotlin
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
        val dialog = AddActivityDialog { description, dateTime ->
            viewModel.addActivity(description, dateTime)
        }
        dialog.show(supportFragmentManager, "AddActivityDialog")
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
```

#### AddActivityDialog
```kotlin
class AddActivityDialog(
    private val onActivityAdded: (description: String, dateTime: Long) -> Unit
) : DialogFragment() {
    
    private var selectedDateTime: Long = 0
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = layoutInflater.inflate(R.layout.dialog_add_activity, null)
        
        val editTextDescription = view.findViewById<EditText>(R.id.edit_text_description)
        val buttonSelectDate = view.findViewById<Button>(R.id.button_select_date)
        val buttonSelectTime = view.findViewById<Button>(R.id.button_select_time)
        val textSelectedDateTime = view.findViewById<TextView>(R.id.text_selected_date_time)
        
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
        
        return AlertDialog.Builder(requireContext())
            .setTitle("Tambah Kegiatan")
            .setView(view)
            .setPositiveButton("Simpan") { _, _ ->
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
```

#### ActivityAdapter
```kotlin
class ActivityAdapter(
    private val onDeleteClick: (Activity) -> Unit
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
```

## Data Models

### Activity Entity Schema

| Field | Type | Description | Constraints |
|-------|------|-------------|-------------|
| id | Long | Primary key | Auto-generated |
| description | String | Deskripsi kegiatan | Not null, max 200 chars |
| dateTime | Long | Timestamp dalam milliseconds | Not null, must be future |
| isNotified | Boolean | Status notifikasi sudah dikirim | Default false |
| createdAt | Long | Timestamp pembuatan | Auto-generated |

### Database Schema

```sql
CREATE TABLE activities (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    description TEXT NOT NULL,
    date_time INTEGER NOT NULL,
    is_notified INTEGER NOT NULL DEFAULT 0,
    created_at INTEGER NOT NULL
);

CREATE INDEX idx_date_time ON activities(date_time);
```


## Correctness Properties

*Property adalah karakteristik atau perilaku yang harus berlaku benar di semua eksekusi sistem yang valid - pada dasarnya, pernyataan formal tentang apa yang harus dilakukan sistem. Property berfungsi sebagai jembatan antara spesifikasi yang dapat dibaca manusia dan jaminan kebenaran yang dapat diverifikasi mesin.*

### Property 1: Round-trip persistence untuk kegiatan
*For any* kegiatan dengan deskripsi valid, tanggal, dan waktu di masa depan, jika kegiatan tersebut disimpan ke database, maka query untuk semua kegiatan harus mengembalikan kegiatan tersebut dengan data yang identik (deskripsi, dateTime).

**Validates: Requirements 1.1, 1.4, 5.1, 5.2**

### Property 2: Unique ID generation
*For any* set of kegiatan yang ditambahkan ke sistem, setiap kegiatan harus memiliki ID yang unik dan tidak ada duplikasi ID.

**Validates: Requirements 1.5**

### Property 3: Validasi timestamp masa depan
*For any* timestamp yang kurang dari atau sama dengan waktu saat ini (System.currentTimeMillis()), sistem harus menolak input dan mengembalikan validation error dengan pesan "Tanggal dan waktu harus di masa depan".

**Validates: Requirements 1.3, 6.2**

### Property 4: Penghapusan kegiatan menghapus dari database
*For any* kegiatan yang ada di database, setelah operasi delete, query untuk kegiatan tersebut berdasarkan ID harus mengembalikan null atau empty result.

**Validates: Requirements 3.1**

### Property 5: Penghapusan membatalkan notifikasi
*For any* kegiatan dengan notifikasi terjadwal, setelah kegiatan dihapus, alarm untuk kegiatan tersebut harus dibatalkan dari AlarmManager.

**Validates: Requirements 3.2**

### Property 6: Daftar kegiatan diupdate setelah penghapusan
*For any* daftar kegiatan dengan N items, setelah menghapus satu kegiatan, daftar yang diobserve harus mengandung N-1 items dan tidak mengandung kegiatan yang dihapus.

**Validates: Requirements 3.3**

### Property 7: Urutan kegiatan berdasarkan waktu
*For any* set of kegiatan dengan berbagai timestamp, ketika ditampilkan dalam daftar, kegiatan harus terurut ascending berdasarkan dateTime (kegiatan paling awal di atas).

**Validates: Requirements 2.4**

### Property 8: Rendering kegiatan mengandung semua field
*For any* kegiatan, ketika di-render ke UI, output harus mengandung deskripsi kegiatan dan formatted date-time string.

**Validates: Requirements 2.2**

### Property 9: Scheduling notifikasi untuk kegiatan baru
*For any* kegiatan yang dibuat dengan dateTime di masa depan, sistem harus menjadwalkan alarm dengan AlarmManager untuk waktu yang tepat sama dengan activity.dateTime.

**Validates: Requirements 4.1**

### Property 10: Format notifikasi
*For any* kegiatan yang memicu notifikasi, notifikasi yang ditampilkan harus memiliki title "Pengingat Kegiatan" dan content text yang sama dengan activity.description.

**Validates: Requirements 4.2, 4.3**

### Property 11: Intent notifikasi mengandung activity ID
*For any* notifikasi yang dibuat, PendingIntent yang terkait harus mengandung extra "ACTIVITY_ID" dengan nilai yang sama dengan activity.id.

**Validates: Requirements 4.4**

### Property 12: Persistence notifikasi setelah reboot
*For any* set of kegiatan dengan scheduled notifications yang dateTime-nya belum lewat, setelah BOOT_COMPLETED broadcast, semua notifikasi tersebut harus di-reschedule dengan waktu yang sama.

**Validates: Requirements 4.5**

### Property 13: Validasi deskripsi tidak boleh kosong atau whitespace
*For any* string yang blank (kosong atau hanya whitespace), sistem harus menolak input dan mengembalikan validation error dengan pesan "Deskripsi tidak boleh kosong".

**Validates: Requirements 1.2, 6.1**

### Property 14: Validasi panjang deskripsi maksimal
*For any* string dengan panjang lebih dari 200 karakter, sistem harus menolak input dan mengembalikan validation error dengan pesan "Deskripsi maksimal 200 karakter".

**Validates: Requirements 6.3**

### Property 15: Form mempertahankan input saat validasi gagal
*For any* input yang gagal validasi, form UI harus tetap menampilkan input yang dimasukkan pengguna (tidak clear/reset).

**Validates: Requirements 6.4**

### Property 16: Cancel action tidak menyimpan data
*For any* form state dengan input yang diisi, ketika pengguna melakukan cancel action, tidak ada kegiatan baru yang tersimpan di database.

**Validates: Requirements 7.5**

### Property 17: App berfungsi tanpa permission notifikasi
*For any* state dimana permission POST_NOTIFICATIONS ditolak, pengguna harus tetap bisa menambahkan kegiatan ke database, tetapi sistem harus menampilkan warning bahwa notifikasi tidak akan berfungsi.

**Validates: Requirements 8.2**

### Property 18: Notification scheduling aktif dengan permission
*For any* kegiatan yang dibuat ketika permission SCHEDULE_EXACT_ALARM granted, sistem harus berhasil menjadwalkan exact alarm tanpa error.

**Validates: Requirements 8.4**

## Error Handling

### Validation Errors
- **Empty Description**: Menampilkan Toast dengan pesan "Deskripsi tidak boleh kosong"
- **Past DateTime**: Menampilkan Toast dengan pesan "Tanggal dan waktu harus di masa depan"
- **Description Too Long**: Menampilkan Toast dengan pesan "Deskripsi maksimal 200 karakter"

### Database Errors
- **Insert Failure**: Menampilkan Toast "Gagal menyimpan kegiatan. Silakan coba lagi."
- **Delete Failure**: Menampilkan Toast "Gagal menghapus kegiatan. Silakan coba lagi."
- **Query Failure**: Menampilkan empty state dengan pesan "Tidak dapat memuat kegiatan"

### Permission Errors
- **Notification Permission Denied**: Menampilkan Toast "Izin notifikasi diperlukan untuk pengingat kegiatan"
- **Exact Alarm Permission Denied**: Menampilkan dialog mengarahkan user ke Settings untuk mengaktifkan permission

### Notification Scheduling Errors
- **AlarmManager Unavailable**: Log error dan skip scheduling, tampilkan warning ke user
- **PendingIntent Creation Failed**: Log error dan tampilkan Toast "Gagal menjadwalkan pengingat"

### Error Recovery Strategies
1. **Database Errors**: Retry operation sekali, jika gagal tampilkan error ke user
2. **Permission Errors**: Arahkan user ke Settings untuk grant permission
3. **Scheduling Errors**: Log untuk debugging, tampilkan user-friendly message

## Testing Strategy

### Dual Testing Approach

Aplikasi ini akan menggunakan kombinasi unit testing dan property-based testing untuk memastikan correctness yang komprehensif:

- **Unit Tests**: Memverifikasi contoh spesifik, edge cases, dan kondisi error
- **Property Tests**: Memverifikasi property universal di semua input yang mungkin

Kedua pendekatan ini saling melengkapi dan diperlukan untuk coverage yang komprehensif.

### Property-Based Testing

**Library**: Kotest Property Testing untuk Kotlin
- Minimum 100 iterasi per property test
- Setiap test harus reference design property dengan tag comment
- Tag format: `// Feature: daily-activity-reminder, Property {number}: {property_text}`

**Property Test Coverage**:
- Property 1-18 harus diimplementasikan sebagai property-based tests
- Gunakan Kotest Arb generators untuk generate random test data:
  - `Arb.string()` untuk deskripsi
  - `Arb.long()` untuk timestamps
  - Custom generators untuk Activity objects

**Example Property Test Structure**:
```kotlin
class ActivityPropertyTest : StringSpec({
    "Property 1: Round-trip persistence untuk kegiatan" {
        // Feature: daily-activity-reminder, Property 1: Round-trip persistence
        checkAll(100, Arb.activityWithValidData()) { activity ->
            // Insert activity
            val id = repository.insertActivity(activity)
            
            // Query back
            val retrieved = repository.getActivityById(id)
            
            // Verify data identical
            retrieved shouldNotBe null
            retrieved?.description shouldBe activity.description
            retrieved?.dateTime shouldBe activity.dateTime
        }
    }
})
```

### Unit Testing

**Framework**: JUnit 4 + MockK untuk mocking

**Unit Test Focus Areas**:
1. **ViewModel Logic**:
   - Test validation logic dengan specific examples
   - Test error handling scenarios
   - Test LiveData updates

2. **Repository Operations**:
   - Test CRUD operations dengan mock DAO
   - Test error scenarios (database failures)

3. **Notification System**:
   - Test NotificationReceiver dengan specific activity data
   - Test BootReceiver rescheduling logic
   - Test permission handling

4. **UI Components**:
   - Test RecyclerView adapter dengan specific data sets
   - Test dialog interactions
   - Test empty state display

**Example Unit Test**:
```kotlin
class ActivityViewModelTest {
    @Test
    fun `addActivity with empty description returns validation error`() {
        // Given
        val viewModel = ActivityViewModel(application)
        
        // When
        val result = viewModel.addActivity("", System.currentTimeMillis() + 10000)
        
        // Then
        assertFalse(result)
        assertEquals("Deskripsi tidak boleh kosong", viewModel.validationError.value)
    }
    
    @Test
    fun `addActivity with past datetime returns validation error`() {
        // Given
        val viewModel = ActivityViewModel(application)
        val pastTime = System.currentTimeMillis() - 10000
        
        // When
        val result = viewModel.addActivity("Valid description", pastTime)
        
        // Then
        assertFalse(result)
        assertEquals("Tanggal dan waktu harus di masa depan", viewModel.validationError.value)
    }
}
```

### Integration Testing

**Focus**: Test interaksi antar komponen
- ViewModel + Repository + Database
- Notification scheduling end-to-end
- Permission flow end-to-end

### UI Testing (Instrumented Tests)

**Framework**: Espresso

**Test Scenarios**:
- User flow: Add activity → View in list → Delete activity
- Empty state display
- Dialog interactions
- Permission request flows

### Test Configuration

**build.gradle.kts dependencies**:
```kotlin
dependencies {
    // Unit Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("io.mockk:mockk:1.13.8")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    
    // Property-Based Testing
    testImplementation("io.kotest:kotest-runner-junit5:5.8.0")
    testImplementation("io.kotest:kotest-assertions-core:5.8.0")
    testImplementation("io.kotest:kotest-property:5.8.0")
    
    // Instrumented Testing
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.test:runner:1.5.2")
    androidTestImplementation("androidx.test:rules:1.5.0")
}
```

### Test Execution Strategy

1. **Development**: Run unit tests dan property tests setiap kali ada perubahan code
2. **Pre-commit**: Run semua unit tests dan property tests
3. **CI/CD**: Run full test suite termasuk instrumented tests
4. **Property test iterations**: Minimum 100 iterations untuk catch edge cases

### Coverage Goals

- **Unit Test Coverage**: Minimum 80% untuk ViewModel dan Repository layers
- **Property Test Coverage**: Semua 18 correctness properties harus diimplementasikan
- **Integration Test Coverage**: Semua critical user flows
- **UI Test Coverage**: Happy path dan error scenarios utama
