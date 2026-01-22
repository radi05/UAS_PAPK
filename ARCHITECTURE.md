# Architecture Documentation

## Overview

Aplikasi Pengingat Kegiatan Harian menggunakan **MVVM (Model-View-ViewModel)** architecture pattern dengan **Clean Architecture** principles. Arsitektur ini memisahkan concerns dan membuat kode lebih maintainable, testable, dan scalable.

## Architecture Layers

### 1. Data Layer (`data/`)

**Responsibility:** Mengelola data persistence dan data sources

**Components:**
- `Activity.kt` - Room Entity yang merepresentasikan tabel database
- `ActivityDao.kt` - Data Access Object untuk operasi database
- `ActivityDatabase.kt` - Room Database instance dengan singleton pattern

**Key Features:**
- Room Database untuk local persistence
- Flow untuk reactive data streams
- Suspend functions untuk async operations
- Auto-generated primary keys

**Example:**
```kotlin
@Entity(tableName = "activities")
data class Activity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val description: String,
    val dateTime: Long,
    val isNotified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
```

### 2. Repository Layer (`repository/`)

**Responsibility:** Abstraksi antara data sources dan business logic

**Components:**
- `ActivityRepository.kt` - Repository untuk Activity data

**Key Features:**
- Single source of truth untuk data
- Expose Flow untuk reactive updates
- Handle data operations (CRUD)
- Dapat di-extend untuk multiple data sources (local + remote)

**Benefits:**
- Decoupling data sources dari ViewModel
- Easier testing dengan mock repositories
- Centralized data management

### 3. ViewModel Layer (`viewmodel/`)

**Responsibility:** Business logic dan UI state management

**Components:**
- `ActivityViewModel.kt` - ViewModel untuk Activity operations
- `ValidationResult.kt` - Data class untuk validation results

**Key Features:**
- Extends AndroidViewModel untuk Application context
- LiveData untuk observable UI state
- Input validation logic
- Notification scheduling logic
- Survives configuration changes

**Validation Rules:**
- Description tidak boleh blank
- Description maksimal 200 karakter
- DateTime harus di masa depan

### 4. UI Layer (`ui/` & `MainActivity.kt`)

**Responsibility:** User interface dan user interactions

**Components:**
- `MainActivity.kt` - Main screen dengan RecyclerView
- `AddActivityDialog.kt` - Dialog untuk input kegiatan baru
- `ActivityAdapter.kt` - RecyclerView adapter dengan DiffUtil

**Key Features:**
- ViewBinding untuk type-safe view access
- Material Design components
- Permission handling (POST_NOTIFICATIONS, SCHEDULE_EXACT_ALARM)
- Observer pattern untuk reactive UI updates

### 5. Receiver Layer (`receiver/`)

**Responsibility:** Handle system broadcasts dan notifications

**Components:**
- `NotificationReceiver.kt` - Handle alarm triggers dan show notifications
- `BootReceiver.kt` - Reschedule notifications setelah device reboot

**Key Features:**
- BroadcastReceiver untuk system events
- NotificationChannel untuk Android 8.0+
- PendingIntent untuk notification actions
- Exact alarm scheduling dengan AlarmManager

## Data Flow

### Adding Activity Flow

```
User Input (AddActivityDialog)
    ↓
ViewModel.addActivity()
    ↓
Validation (validateActivity)
    ↓ (if valid)
Repository.insertActivity()
    ↓
Room Database (ActivityDao)
    ↓
scheduleNotification()
    ↓
AlarmManager
    ↓
LiveData Update
    ↓
UI Update (RecyclerView)
```

### Notification Flow

```
AlarmManager triggers at scheduled time
    ↓
NotificationReceiver.onReceive()
    ↓
showNotification()
    ↓
NotificationManager displays notification
    ↓ (user taps notification)
MainActivity opens with activity ID
```

### Delete Activity Flow

```
User clicks delete button
    ↓
ViewModel.deleteActivity()
    ↓
Repository.deleteActivity()
    ↓
Room Database (ActivityDao)
    ↓
cancelNotification()
    ↓
AlarmManager cancels alarm
    ↓
LiveData Update
    ↓
UI Update (RecyclerView)
```

## Design Patterns

### 1. Singleton Pattern
- `ActivityDatabase` menggunakan singleton untuk ensure single instance

### 2. Observer Pattern
- LiveData/Flow untuk reactive data updates
- ViewModel observes Repository
- UI observes ViewModel

### 3. Repository Pattern
- Abstraksi data sources
- Single source of truth

### 4. Factory Pattern
- ViewModelProvider untuk create ViewModel instances

### 5. Adapter Pattern
- RecyclerView.Adapter untuk bind data ke views

## Threading Model

### Main Thread (UI Thread)
- UI updates
- LiveData observations
- View interactions

### Background Thread (Coroutines)
- Database operations (suspend functions)
- Repository operations
- Heavy computations

**Coroutine Scopes:**
- `viewModelScope` - Tied to ViewModel lifecycle
- `CoroutineScope(Dispatchers.IO)` - For background work in receivers

## Dependency Injection

Saat ini menggunakan **manual dependency injection**:
- ActivityDatabase instance di-pass ke Repository
- Repository instance di-pass ke ViewModel

**Future Enhancement:** Dapat di-upgrade ke Hilt/Dagger untuk automatic DI

## Testing Strategy

### Unit Tests
- ViewModel validation logic
- Repository operations dengan mock DAO
- Data transformations

### Property-Based Tests (Kotest)
- Validation properties
- Data persistence properties
- Notification scheduling properties

### Integration Tests
- End-to-end flows
- Database operations
- ViewModel + Repository integration

### UI Tests (Espresso)
- User interactions
- Navigation flows
- Permission handling

## Error Handling

### Validation Errors
- Handled di ViewModel
- Exposed via LiveData
- Displayed as Toast messages

### Database Errors
- Try-catch blocks di Repository
- Error messages to user
- Logging for debugging

### Permission Errors
- Runtime permission checks
- User-friendly error messages
- Graceful degradation (app works without notifications)

## Performance Considerations

### Database
- Indexed columns (date_time) untuk faster queries
- Flow untuk efficient data streaming
- Transactions untuk data integrity

### UI
- DiffUtil untuk efficient RecyclerView updates
- ViewBinding untuk faster view access
- No blocking operations on main thread

### Memory
- ViewModel survives configuration changes
- Database singleton prevents multiple instances
- Proper lifecycle management

## Security Considerations

### Data Privacy
- Local-only storage (no network)
- No sensitive data collection
- Backup rules exclude database

### Permissions
- Runtime permission requests
- Graceful handling of denied permissions
- Minimal required permissions

## Scalability

### Adding Features
- Easy to add new entities (Room)
- Easy to add new ViewModels
- Repository pattern supports multiple data sources

### Code Organization
- Clear separation of concerns
- Package by feature ready
- Easy to navigate and maintain

## Future Enhancements

1. **Dependency Injection**: Migrate to Hilt
2. **Compose UI**: Migrate from XML to Jetpack Compose
3. **Remote Sync**: Add cloud backup/sync
4. **Work Manager**: Use WorkManager for reliable background tasks
5. **Paging**: Implement Paging 3 for large datasets
6. **Navigation Component**: Use Navigation Component for complex navigation

## References

- [Android Architecture Guide](https://developer.android.com/topic/architecture)
- [MVVM Pattern](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [Room Database](https://developer.android.com/training/data-storage/room)
- [Kotlin Coroutines](https://developer.android.com/kotlin/coroutines)
