# File Structure Documentation

Dokumentasi lengkap struktur file project Aplikasi Pengingat Kegiatan Harian.

## 📂 Root Directory

```
DailyActivityReminder/
├── .kiro/                          # Kiro specs directory
├── .idea/                          # Android Studio settings (auto-generated)
├── app/                            # Main application module
├── gradle/                         # Gradle wrapper files
├── .gitignore                      # Git ignore rules
├── build.gradle.kts                # Project-level Gradle config
├── settings.gradle.kts             # Gradle settings
├── gradle.properties               # Gradle properties
├── gradlew                         # Gradle wrapper script (Unix)
├── gradlew.bat                     # Gradle wrapper script (Windows)
├── local.properties.example        # Example SDK configuration
├── README.md                       # Project overview
├── SETUP.md                        # Setup instructions
├── QUICK_START.md                  # Quick start guide
├── ARCHITECTURE.md                 # Architecture documentation
├── IMPLEMENTATION_NOTES.md         # Implementation details
├── PROJECT_SUMMARY.md              # Project summary
└── FILE_STRUCTURE.md               # This file
```

---

## 📁 .kiro/specs/daily-activity-reminder/

Folder spesifikasi yang dibuat oleh Kiro workflow.

```
.kiro/specs/daily-activity-reminder/
├── requirements.md                 # Requirements document
├── design.md                       # Design document
└── tasks.md                        # Implementation tasks
```

### requirements.md
- 8 requirements dengan 34 acceptance criteria
- Format EARS (Easy Approach to Requirements Syntax)
- Glosarium dan user stories
- Fitur opsional untuk future development

### design.md
- Arsitektur MVVM lengkap
- 18 correctness properties untuk property-based testing
- Component interfaces dan implementations
- Error handling strategies
- Testing strategies

### tasks.md
- 16 top-level tasks dengan sub-tasks
- Task status tracking ([ ], [x], [-], [~])
- Required vs optional tasks (marked with *)
- Requirements traceability

---

## 📱 app/

Main application module.

```
app/
├── src/
│   ├── main/                       # Main source set
│   ├── test/                       # Unit tests (future)
│   └── androidTest/                # Instrumented tests (future)
├── build.gradle.kts                # App-level Gradle config
└── proguard-rules.pro              # ProGuard rules
```

---

## 🎯 app/src/main/

Main source code dan resources.

```
app/src/main/
├── java/com/example/dailyactivityreminder/
│   ├── data/                       # Data Layer
│   ├── repository/                 # Repository Layer
│   ├── viewmodel/                  # ViewModel Layer
│   ├── ui/                         # UI Components
│   ├── receiver/                   # Broadcast Receivers
│   └── MainActivity.kt             # Main Activity
├── res/                            # Resources
│   ├── drawable/                   # Vector drawables
│   ├── layout/                     # XML layouts
│   ├── mipmap-*/                   # App icons
│   ├── values/                     # Values (strings, colors, themes)
│   └── xml/                        # XML configs
└── AndroidManifest.xml             # App manifest
```

---

## 📦 Data Layer (app/src/main/java/.../data/)

Room Database components.

```
data/
├── Activity.kt                     # Room Entity
├── ActivityDao.kt                  # Data Access Object
└── ActivityDatabase.kt             # Database instance
```

### Activity.kt
**Purpose:** Room Entity untuk tabel activities  
**Key Features:**
- @Entity annotation dengan tableName
- @PrimaryKey dengan autoGenerate
- @ColumnInfo untuk column mapping
- Data class dengan 5 fields

**Fields:**
- `id: Long` - Primary key (auto-generated)
- `description: String` - Deskripsi kegiatan
- `dateTime: Long` - Timestamp dalam milliseconds
- `isNotified: Boolean` - Status notifikasi
- `createdAt: Long` - Timestamp pembuatan

### ActivityDao.kt
**Purpose:** Interface untuk database operations  
**Key Features:**
- @Dao annotation
- Flow untuk reactive queries
- Suspend functions untuk async operations

**Methods:**
- `getAllActivities(): Flow<List<Activity>>` - Get all activities
- `insertActivity(activity): Long` - Insert dan return ID
- `deleteActivity(activity)` - Delete by object
- `getActivityById(id): Activity?` - Get by ID
- `deleteActivityById(id)` - Delete by ID

### ActivityDatabase.kt
**Purpose:** Room Database instance  
**Key Features:**
- @Database annotation
- Singleton pattern
- Thread-safe dengan synchronized

**Components:**
- Abstract DAO getter
- Companion object dengan INSTANCE
- getDatabase() method

---

## 🗄️ Repository Layer (app/src/main/java/.../repository/)

```
repository/
└── ActivityRepository.kt           # Repository class
```

### ActivityRepository.kt
**Purpose:** Abstraksi data operations  
**Key Features:**
- Constructor injection dengan ActivityDao
- Expose Flow dari DAO
- Suspend functions untuk operations

**Methods:**
- `allActivities: Flow<List<Activity>>` - Observable data
- `insertActivity(activity): Long` - Insert operation
- `deleteActivity(activity)` - Delete operation
- `getActivityById(id): Activity?` - Query operation
- `deleteActivityById(id)` - Delete by ID

---

## 🧠 ViewModel Layer (app/src/main/java/.../viewmodel/)

```
viewmodel/
├── ActivityViewModel.kt            # ViewModel class
└── ValidationResult.kt             # Validation result data class
```

### ActivityViewModel.kt
**Purpose:** Business logic dan UI state management  
**Key Features:**
- Extends AndroidViewModel
- LiveData untuk UI state
- Validation logic
- Notification scheduling

**Properties:**
- `repository: ActivityRepository` - Data operations
- `allActivities: LiveData<List<Activity>>` - Observable data
- `validationError: LiveData<String?>` - Validation errors

**Methods:**
- `addActivity(description, dateTime): Boolean` - Add dengan validation
- `deleteActivity(activity)` - Delete dengan cancel notification
- `validateActivity(description, dateTime): ValidationResult` - Validation
- `scheduleNotification(id, description, dateTime)` - Schedule alarm
- `cancelNotification(id)` - Cancel alarm
- `clearValidationError()` - Clear error state

### ValidationResult.kt
**Purpose:** Data class untuk validation results  
**Fields:**
- `isValid: Boolean` - Validation status
- `errorMessage: String?` - Error message jika invalid

---

## 🎨 UI Layer (app/src/main/java/.../ui/)

```
ui/
├── ActivityAdapter.kt              # RecyclerView adapter
└── AddActivityDialog.kt            # Dialog fragment
```

### ActivityAdapter.kt
**Purpose:** RecyclerView adapter untuk display activities  
**Key Features:**
- Extends ListAdapter dengan DiffUtil
- ViewHolder pattern
- Delete button callback

**Components:**
- `ActivityViewHolder` - ViewHolder inner class
- `ActivityDiffCallback` - DiffUtil callback
- `onDeleteClick` - Lambda callback

### AddActivityDialog.kt
**Purpose:** Dialog untuk input kegiatan baru  
**Key Features:**
- Extends DialogFragment
- Date dan Time picker integration
- Callback untuk data submission

**Methods:**
- `onCreateDialog()` - Create dialog
- `showDatePicker()` - Show date picker
- `showTimePicker()` - Show time picker

---

## 📡 Receiver Layer (app/src/main/java/.../receiver/)

```
receiver/
├── NotificationReceiver.kt         # Notification handler
└── BootReceiver.kt                 # Boot handler
```

### NotificationReceiver.kt
**Purpose:** Handle alarm triggers dan show notifications  
**Key Features:**
- Extends BroadcastReceiver
- NotificationChannel untuk Android 8.0+
- PendingIntent untuk tap action

**Methods:**
- `onReceive(context, intent)` - Handle alarm trigger
- `showNotification(context, id, description)` - Display notification

### BootReceiver.kt
**Purpose:** Reschedule notifications setelah reboot  
**Key Features:**
- Extends BroadcastReceiver
- Listen ACTION_BOOT_COMPLETED
- Reschedule all pending notifications

**Methods:**
- `onReceive(context, intent)` - Handle boot completed
- `rescheduleNotifications(context)` - Reschedule all
- `scheduleNotificationForActivity(context, activity)` - Schedule one

---

## 🏠 MainActivity.kt

```
MainActivity.kt                     # Main activity
```

**Purpose:** Main screen dengan RecyclerView  
**Key Features:**
- Extends AppCompatActivity
- Permission handling
- ViewModel observation
- RecyclerView setup

**Methods:**
- `onCreate()` - Initialize components
- `requestNotificationPermissions()` - Request permissions
- `setupRecyclerView()` - Setup RecyclerView
- `observeViewModel()` - Observe LiveData
- `showAddActivityDialog()` - Show input dialog
- `handleNotificationIntent()` - Handle notification tap
- `onRequestPermissionsResult()` - Handle permission result

---

## 🎨 Resources (app/src/main/res/)

### drawable/
```
drawable/
├── ic_add.xml                      # Add icon (FAB)
├── ic_delete.xml                   # Delete icon
└── ic_notification.xml             # Notification icon
```

### layout/
```
layout/
├── activity_main.xml               # Main screen layout
├── dialog_add_activity.xml         # Add dialog layout
└── item_activity.xml               # RecyclerView item layout
```

#### activity_main.xml
**Components:**
- CoordinatorLayout (root)
- LinearLayout (container)
- TextView (empty state)
- RecyclerView (activity list)
- FloatingActionButton (add button)

#### dialog_add_activity.xml
**Components:**
- LinearLayout (root)
- TextInputLayout + TextInputEditText (description)
- Button (select date)
- TextView (selected date time)

#### item_activity.xml
**Components:**
- MaterialCardView (root)
- LinearLayout (horizontal)
- LinearLayout (vertical) - description & date time
- TextView (description)
- TextView (date time)
- ImageButton (delete)

### values/
```
values/
├── colors.xml                      # Color definitions
├── strings.xml                     # String resources
└── themes.xml                      # App theme
```

#### colors.xml
**Colors:**
- Primary colors (blue)
- Accent color (orange)
- Text colors (primary, secondary)
- Background color

#### strings.xml
**Categories:**
- App name
- Main screen strings
- Dialog strings
- Validation messages
- Error messages
- Permission messages
- Notification strings
- Content descriptions

#### themes.xml
**Theme:**
- Base: Theme.MaterialComponents.DayLight.DarkActionBar
- Custom colors applied

### xml/
```
xml/
├── backup_rules.xml                # Backup rules
└── data_extraction_rules.xml       # Data extraction rules
```

**Purpose:** Exclude database dari backup untuk privacy.

### mipmap-anydpi-v26/
```
mipmap-anydpi-v26/
├── ic_launcher.xml                 # Adaptive icon
└── ic_launcher_round.xml           # Adaptive icon (round)
```

---

## ⚙️ Configuration Files

### build.gradle.kts (Project-level)
**Purpose:** Project-level Gradle configuration  
**Content:**
- Plugin versions
- Kotlin version
- Android Gradle Plugin version
- KSP version

### build.gradle.kts (App-level)
**Purpose:** App-level Gradle configuration  
**Content:**
- Plugins (Android, Kotlin, KSP)
- Android config (namespace, SDK versions)
- Build types
- Compile options
- Dependencies

**Dependencies Categories:**
- Core Android
- Lifecycle components
- Room Database
- Coroutines
- RecyclerView
- Testing (JUnit, Kotest, Mockito, Espresso)

### settings.gradle.kts
**Purpose:** Gradle settings  
**Content:**
- Plugin management
- Dependency resolution
- Repository configuration
- Module inclusion

### gradle.properties
**Purpose:** Gradle properties  
**Content:**
- JVM arguments
- AndroidX flag
- Kotlin code style
- Non-transitive R class

### AndroidManifest.xml
**Purpose:** App manifest  
**Content:**
- Permissions declarations
- Application configuration
- Activity declarations
- Receiver declarations

**Permissions:**
- POST_NOTIFICATIONS
- SCHEDULE_EXACT_ALARM
- USE_EXACT_ALARM
- RECEIVE_BOOT_COMPLETED
- WAKE_LOCK

**Components:**
- MainActivity (launcher)
- NotificationReceiver
- BootReceiver (BOOT_COMPLETED)

### proguard-rules.pro
**Purpose:** ProGuard rules untuk code obfuscation  
**Content:**
- Keep Room entities
- Keep Room database
- Debug information preservation

---

## 📚 Documentation Files

### README.md
**Purpose:** Project overview  
**Content:**
- Fitur aplikasi
- Teknologi stack
- Requirements
- Setup instructions
- Struktur project
- Testing
- License

### SETUP.md
**Purpose:** Detailed setup instructions  
**Content:**
- Prerequisites
- Step-by-step setup
- Troubleshooting
- Testing instructions
- Build APK instructions
- Project structure

### QUICK_START.md
**Purpose:** Quick start guide  
**Content:**
- Super quick start
- Prerequisites checklist
- Detailed steps
- Testing guide
- Troubleshooting
- Helpful commands

### ARCHITECTURE.md
**Purpose:** Architecture documentation  
**Content:**
- Architecture overview
- Layer descriptions
- Data flow diagrams
- Design patterns
- Threading model
- Testing strategy
- Performance considerations

### IMPLEMENTATION_NOTES.md
**Purpose:** Implementation details  
**Content:**
- Completed tasks
- Optional tasks
- Key decisions
- Android version compatibility
- Known limitations
- Testing strategy
- Deployment checklist

### PROJECT_SUMMARY.md
**Purpose:** Complete project summary  
**Content:**
- About aplikasi
- Technology stack
- File structure
- Implemented features
- How to run
- Documentation index
- Dependencies
- Future enhancements

### FILE_STRUCTURE.md
**Purpose:** File structure documentation (this file)  
**Content:**
- Complete file tree
- File descriptions
- Purpose and features
- Key components

---

## 📊 File Statistics

### By Type
- **Kotlin Files:** 11
- **XML Files:** 13
- **Gradle Files:** 4
- **Markdown Files:** 7
- **Properties Files:** 2
- **ProGuard Files:** 1

### By Layer
- **Data Layer:** 3 files
- **Repository Layer:** 1 file
- **ViewModel Layer:** 2 files
- **UI Layer:** 2 files
- **Receiver Layer:** 2 files
- **Main:** 1 file

### Lines of Code (Approximate)
- **Kotlin:** ~1500 lines
- **XML:** ~500 lines
- **Gradle:** ~200 lines
- **Documentation:** ~3000 lines
- **Total:** ~5200 lines

---

## 🔍 File Naming Conventions

### Kotlin Files
- **PascalCase** untuk class names
- **camelCase** untuk method dan variable names
- Suffix sesuai type:
  - `*Activity.kt` - Activities
  - `*Fragment.kt` - Fragments
  - `*Dialog.kt` - Dialogs
  - `*Adapter.kt` - Adapters
  - `*ViewModel.kt` - ViewModels
  - `*Repository.kt` - Repositories
  - `*Dao.kt` - DAOs
  - `*Database.kt` - Databases
  - `*Receiver.kt` - Receivers

### XML Files
- **snake_case** untuk file names
- Prefix sesuai type:
  - `activity_*.xml` - Activity layouts
  - `fragment_*.xml` - Fragment layouts
  - `dialog_*.xml` - Dialog layouts
  - `item_*.xml` - RecyclerView item layouts
  - `ic_*.xml` - Icons

### Resource IDs
- **snake_case** dengan prefix:
  - `text_*` - TextViews
  - `button_*` - Buttons
  - `edit_text_*` - EditTexts
  - `recycler_view_*` - RecyclerViews
  - `fab_*` - FloatingActionButtons

---

## 🎯 Key Files to Understand

### For Beginners
1. **MainActivity.kt** - Start here
2. **activity_main.xml** - UI layout
3. **Activity.kt** - Data model
4. **ActivityViewModel.kt** - Business logic

### For Architecture
1. **ARCHITECTURE.md** - Architecture overview
2. **ActivityDatabase.kt** - Database setup
3. **ActivityRepository.kt** - Data operations
4. **ActivityViewModel.kt** - ViewModel pattern

### For Customization
1. **colors.xml** - Change colors
2. **strings.xml** - Change text
3. **themes.xml** - Change theme
4. **activity_main.xml** - Change layout

### For Testing
1. **tasks.md** - Test checklist
2. **IMPLEMENTATION_NOTES.md** - Testing strategy
3. **build.gradle.kts** - Test dependencies

---

## 📝 Notes

- All Kotlin files use package: `com.example.dailyactivityreminder`
- All layouts use Material Design components
- All strings are externalized to `strings.xml`
- All colors are defined in `colors.xml`
- All icons are vector drawables
- Database name: `activity_database`
- Notification channel ID: `activity_reminder_channel`

---

**Last Updated:** January 16, 2026  
**Total Files:** 40+  
**Total Directories:** 20+
