# Implementation Plan: Aplikasi Pengingat Kegiatan Harian

## Overview

Implementasi aplikasi Android menggunakan Kotlin dengan arsitektur MVVM, Room Database untuk persistensi, dan AlarmManager untuk notifikasi. Setiap task membangun di atas task sebelumnya dengan validasi incremental melalui testing.

## Tasks

- [x] 1. Setup project dan dependencies
  - Buat project Android baru di Android Studio dengan Kotlin
  - Tambahkan dependencies untuk Room, ViewModel, LiveData, Coroutines, Kotest
  - Setup build.gradle.kts dengan semua library yang diperlukan
  - Konfigurasi AndroidManifest.xml dengan permissions (POST_NOTIFICATIONS, SCHEDULE_EXACT_ALARM, RECEIVE_BOOT_COMPLETED)
  - _Requirements: 8.1, 8.3_

- [ ] 2. Implementasi Data Layer
  - [x] 2.1 Buat Activity entity class dengan Room annotations
    - Definisikan data class Activity dengan semua fields (id, description, dateTime, isNotified, createdAt)
    - Tambahkan Room annotations (@Entity, @PrimaryKey, @ColumnInfo)
    - _Requirements: 1.1, 1.5, 5.1_
  
  - [x] 2.2 Buat ActivityDao interface
    - Implementasi method getAllActivities() dengan Flow return type
    - Implementasi method insertActivity() dengan suspend dan return Long
    - Implementasi method deleteActivity() dan deleteActivityById()
    - Implementasi method getActivityById()
    - _Requirements: 1.1, 2.1, 3.1, 5.1_
  
  - [x] 2.3 Buat ActivityDatabase class
    - Implementasi RoomDatabase dengan singleton pattern
    - Definisikan database version dan entities
    - Implementasi getDatabase() method dengan synchronized block
    - _Requirements: 5.1, 5.4_
  
  - [ ]* 2.4 Write property test untuk data persistence
    - **Property 1: Round-trip persistence untuk kegiatan**
    - **Validates: Requirements 1.1, 1.4, 5.1, 5.2**
  
  - [ ]* 2.5 Write property test untuk unique ID generation
    - **Property 2: Unique ID generation**
    - **Validates: Requirements 1.5**

- [ ] 3. Implementasi Repository Layer
  - [x] 3.1 Buat ActivityRepository class
    - Implementasi constructor dengan ActivityDao parameter
    - Expose allActivities Flow dari DAO
    - Implementasi insertActivity(), deleteActivity(), getActivityById() methods
    - _Requirements: 1.1, 2.1, 3.1_
  
  - [ ]* 3.2 Write unit tests untuk repository operations
    - Test insert, delete, query operations dengan mock DAO
    - Test error scenarios
    - _Requirements: 1.1, 3.1_

- [ ] 4. Implementasi Validation Logic
  - [x] 4.1 Buat ValidationResult data class
    - Definisikan data class dengan isValid dan errorMessage fields
    - _Requirements: 6.1, 6.2, 6.3_
  
  - [x] 4.2 Implementasi validation methods di ViewModel
    - Implementasi validateActivity() method
    - Validasi deskripsi blank/whitespace
    - Validasi panjang deskripsi maksimal 200 karakter
    - Validasi dateTime tidak di masa lampau
    - Return ValidationResult dengan error message yang sesuai
    - _Requirements: 1.2, 1.3, 6.1, 6.2, 6.3_
  
  - [ ]* 4.3 Write property test untuk validasi timestamp
    - **Property 3: Validasi timestamp masa depan**
    - **Validates: Requirements 1.3, 6.2**
  
  - [ ]* 4.4 Write property test untuk validasi deskripsi
    - **Property 13: Validasi deskripsi tidak boleh kosong atau whitespace**
    - **Property 14: Validasi panjang deskripsi maksimal**
    - **Validates: Requirements 1.2, 6.1, 6.3**

- [ ] 5. Implementasi Notification System
  - [x] 5.1 Buat NotificationReceiver class (BroadcastReceiver)
    - Implementasi onReceive() method
    - Extract activity data dari Intent extras
    - Implementasi showNotification() method
    - Buat NotificationChannel untuk Android 8.0+
    - Build notification dengan NotificationCompat.Builder
    - Set title "Pengingat Kegiatan" dan content dari activity description
    - Set PendingIntent untuk membuka MainActivity dengan activity ID
    - _Requirements: 4.2, 4.3, 4.4_
  
  - [x] 5.2 Buat BootReceiver class untuk reschedule setelah reboot
    - Implementasi onReceive() untuk ACTION_BOOT_COMPLETED
    - Implementasi rescheduleNotifications() method
    - Query semua activities dari database
    - Filter activities dengan dateTime > currentTime
    - Reschedule notification untuk setiap activity
    - _Requirements: 4.5_
  
  - [ ]* 5.3 Write property test untuk notification format
    - **Property 10: Format notifikasi**
    - **Validates: Requirements 4.2, 4.3**
  
  - [ ]* 5.4 Write property test untuk notification intent
    - **Property 11: Intent notifikasi mengandung activity ID**
    - **Validates: Requirements 4.4**
  
  - [ ]* 5.5 Write property test untuk persistence setelah reboot
    - **Property 12: Persistence notifikasi setelah reboot**
    - **Validates: Requirements 4.5**

- [ ] 6. Checkpoint - Ensure core data dan notification logic berfungsi
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 7. Implementasi ViewModel Layer
  - [ ] 7.1 Buat ActivityViewModel class
    - Extend AndroidViewModel
    - Inject repository dan initialize allActivities LiveData
    - Setup MutableLiveData untuk validationError
    - _Requirements: 1.1, 2.1_
  
  - [ ] 7.2 Implementasi addActivity() method
    - Call validateActivity() untuk validasi input
    - Jika validasi gagal, set validationError dan return false
    - Jika valid, create Activity object dan insert ke repository
    - Schedule notification dengan scheduleNotification()
    - _Requirements: 1.1, 1.2, 1.3, 4.1_
  
  - [ ] 7.3 Implementasi deleteActivity() method
    - Call repository.deleteActivity()
    - Cancel notification dengan cancelNotification()
    - _Requirements: 3.1, 3.2_
  
  - [ ] 7.4 Implementasi scheduleNotification() method
    - Get AlarmManager system service
    - Create Intent untuk NotificationReceiver dengan activity data
    - Create PendingIntent dengan activity ID sebagai request code
    - Schedule exact alarm dengan setExactAndAllowWhileIdle()
    - Handle Android 12+ permission check untuk SCHEDULE_EXACT_ALARM
    - _Requirements: 4.1, 8.3, 8.4_
  
  - [ ] 7.5 Implementasi cancelNotification() method
    - Get AlarmManager system service
    - Create matching PendingIntent
    - Cancel alarm dengan alarmManager.cancel()
    - _Requirements: 3.2_
  
  - [ ]* 7.6 Write property test untuk scheduling notifikasi
    - **Property 9: Scheduling notifikasi untuk kegiatan baru**
    - **Validates: Requirements 4.1**
  
  - [ ]* 7.7 Write property test untuk penghapusan dan cancellation
    - **Property 4: Penghapusan kegiatan menghapus dari database**
    - **Property 5: Penghapusan membatalkan notifikasi**
    - **Property 6: Daftar kegiatan diupdate setelah penghapusan**
    - **Validates: Requirements 3.1, 3.2, 3.3**
  
  - [ ]* 7.8 Write unit tests untuk ViewModel logic
    - Test validation scenarios dengan specific examples
    - Test error handling
    - Test LiveData updates
    - _Requirements: 1.2, 1.3, 6.1, 6.2, 6.3_

- [ ] 8. Implementasi UI Components - RecyclerView Adapter
  - [x] 8.1 Buat ActivityAdapter class
    - Extend ListAdapter dengan ActivityDiffCallback
    - Implementasi onCreateViewHolder() dan onBindViewHolder()
    - Create ViewHolder dengan bind() method
    - Bind description dan formatted dateTime ke TextViews
    - Setup delete button click listener
    - _Requirements: 2.2, 3.1_
  
  - [x] 8.2 Buat ActivityDiffCallback class
    - Implementasi areItemsTheSame() dengan ID comparison
    - Implementasi areContentsTheSame() dengan equality check
    - _Requirements: 2.1_
  
  - [x] 8.3 Buat layout file item_activity.xml
    - Design item layout dengan TextViews untuk description dan dateTime
    - Tambahkan ImageButton untuk delete action
    - _Requirements: 2.2_
  
  - [ ]* 8.4 Write property test untuk rendering kegiatan
    - **Property 8: Rendering kegiatan mengandung semua field**
    - **Validates: Requirements 2.2**
  
  - [ ]* 8.5 Write property test untuk urutan kegiatan
    - **Property 7: Urutan kegiatan berdasarkan waktu**
    - **Validates: Requirements 2.4**

- [ ] 9. Implementasi UI Components - Add Activity Dialog
  - [x] 9.1 Buat AddActivityDialog class
    - Extend DialogFragment
    - Implementasi onCreateDialog() dengan custom view
    - Setup EditText untuk description input
    - Setup Button untuk select date dan time
    - Setup TextView untuk display selected date-time
    - _Requirements: 7.2, 7.3, 7.4_
  
  - [x] 9.2 Implementasi date dan time picker
    - Implementasi showDatePicker() dengan DatePickerDialog
    - Implementasi showTimePicker() dengan TimePickerDialog
    - Combine selected date dan time ke Calendar object
    - Convert ke timestamp dan display formatted string
    - _Requirements: 7.3_
  
  - [x] 9.3 Implementasi dialog buttons
    - Setup positive button "Simpan" untuk call callback dengan data
    - Setup negative button "Batal" untuk dismiss dialog
    - _Requirements: 7.4, 7.5_
  
  - [x] 9.4 Buat layout file dialog_add_activity.xml
    - Design dialog layout dengan EditText, Buttons, TextView
    - _Requirements: 7.2_
  
  - [ ]* 9.5 Write property test untuk cancel action
    - **Property 16: Cancel action tidak menyimpan data**
    - **Validates: Requirements 7.5**

- [ ] 10. Implementasi MainActivity
  - [x] 10.1 Setup MainActivity basic structure
    - Extend AppCompatActivity
    - Setup ViewBinding atau findViewById
    - Initialize ViewModel dengan ViewModelProvider
    - _Requirements: 2.1, 7.1_
  
  - [x] 10.2 Implementasi permission requests
    - Implementasi requestNotificationPermissions() method
    - Request POST_NOTIFICATIONS untuk Android 13+
    - Request SCHEDULE_EXACT_ALARM untuk Android 12+
    - Implementasi onRequestPermissionsResult()
    - Handle permission denied dengan warning message
    - _Requirements: 8.1, 8.2, 8.3_
  
  - [x] 10.3 Setup RecyclerView
    - Initialize ActivityAdapter dengan delete callback
    - Setup RecyclerView dengan LinearLayoutManager
    - Set adapter ke RecyclerView
    - _Requirements: 2.1_
  
  - [x] 10.4 Implementasi ViewModel observers
    - Observe allActivities LiveData
    - Update adapter dengan submitList()
    - Toggle empty state visibility berdasarkan list size
    - Observe validationError LiveData dan show Toast
    - _Requirements: 2.1, 2.3, 6.1, 6.2, 6.3_
  
  - [x] 10.5 Setup FloatingActionButton
    - Setup FAB click listener untuk show AddActivityDialog
    - Pass callback ke dialog untuk call viewModel.addActivity()
    - _Requirements: 7.1, 7.2_
  
  - [x] 10.6 Implementasi notification tap handling
    - Implementasi handleNotificationIntent() method
    - Extract activity ID dari Intent extras
    - Optional: scroll ke activity atau show detail
    - _Requirements: 4.4_
  
  - [x] 10.7 Buat layout file activity_main.xml
    - Design main layout dengan RecyclerView, FAB, empty state TextView
    - _Requirements: 2.1, 2.3, 7.1_
  
  - [ ]* 10.8 Write property test untuk permission handling
    - **Property 17: App berfungsi tanpa permission notifikasi**
    - **Property 18: Notification scheduling aktif dengan permission**
    - **Validates: Requirements 8.2, 8.4**
  
  - [ ]* 10.9 Write property test untuk form validation UI
    - **Property 15: Form mempertahankan input saat validasi gagal**
    - **Validates: Requirements 6.4**

- [ ] 11. Update AndroidManifest.xml
  - [x] 11.1 Register receivers dan permissions
    - Register NotificationReceiver dengan intent-filter
    - Register BootReceiver dengan BOOT_COMPLETED intent-filter
    - Declare permissions: POST_NOTIFICATIONS, SCHEDULE_EXACT_ALARM, RECEIVE_BOOT_COMPLETED, WAKE_LOCK
    - _Requirements: 4.5, 8.1, 8.3_

- [ ] 12. Buat resources dan assets
  - [x] 12.1 Buat drawable resources
    - Buat ic_notification.xml untuk notification icon
    - Buat ic_delete.xml untuk delete button icon
    - Buat ic_add.xml untuk FAB icon
    - _Requirements: 2.2, 4.3, 7.1_
  
  - [x] 12.2 Buat string resources
    - Tambahkan semua string literals ke strings.xml
    - Include error messages, labels, titles
    - _Requirements: 6.1, 6.2, 6.3_
  
  - [x] 12.3 Buat color dan style resources
    - Define color palette di colors.xml
    - Define app theme di themes.xml
    - _Requirements: 7.1_

- [ ] 13. Checkpoint - Integration testing
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 14. Implementasi error handling
  - [x] 14.1 Add try-catch blocks untuk database operations
    - Wrap repository calls dengan try-catch
    - Show Toast dengan error message untuk failures
    - _Requirements: 5.3_
  
  - [x] 14.2 Add error handling untuk notification scheduling
    - Check AlarmManager availability
    - Handle permission denied scenarios
    - Log errors untuk debugging
    - _Requirements: 8.2, 8.4_
  
  - [ ]* 14.3 Write unit tests untuk error scenarios
    - Test database failures
    - Test permission denied scenarios
    - _Requirements: 5.3, 8.2_

- [ ] 15. Final testing dan polish
  - [ ]* 15.1 Write integration tests
    - Test end-to-end flow: add → view → delete
    - Test notification scheduling end-to-end
    - Test permission flows
    - _Requirements: 1.1, 2.1, 3.1, 4.1_
  
  - [ ]* 15.2 Write UI tests dengan Espresso
    - Test user flow dengan Espresso
    - Test empty state display
    - Test dialog interactions
    - _Requirements: 2.3, 7.2, 7.5_
  
  - [x] 15.3 Manual testing dan bug fixes
    - Test aplikasi di berbagai Android versions
    - Test permission flows di Android 12+ dan 13+
    - Test notification scheduling dan display
    - Test app behavior setelah reboot
    - Fix any bugs yang ditemukan
    - _Requirements: All_

- [ ] 16. Final checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` adalah optional dan dapat di-skip untuk MVP lebih cepat
- Setiap task reference specific requirements untuk traceability
- Checkpoints memastikan validasi incremental
- Property tests memvalidasi universal correctness properties dengan minimum 100 iterations
- Unit tests memvalidasi specific examples dan edge cases
- Gunakan Kotest Property Testing library untuk property-based tests
- Setiap property test harus include tag comment: `// Feature: daily-activity-reminder, Property {number}: {property_text}`
