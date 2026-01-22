# Aplikasi Pengingat Kegiatan Harian

Aplikasi Android untuk mencatat dan mengingatkan aktivitas harian pengguna.

## Fitur

### Fitur Wajib
- ✅ Input kegiatan dengan deskripsi, tanggal, dan waktu
- ✅ Tampilan daftar kegiatan
- ✅ Notifikasi sederhana pada waktu yang ditentukan
- ✅ Hapus kegiatan
- ✅ Persistensi data dengan Room Database

### Fitur Opsional (Future Development)
- ⏳ Repeat reminder (pengingat berulang)
- ⏳ Kalender view
- ⏳ Suara notifikasi custom

## Teknologi

- **Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Room Database
- **UI**: XML Layouts with ViewBinding
- **Async**: Kotlin Coroutines
- **Testing**: Kotest (Property-Based Testing), JUnit, Espresso

## Requirements

- Android Studio Hedgehog | 2023.1.1 atau lebih baru
- Minimum SDK: API 24 (Android 7.0)
- Target SDK: API 34 (Android 14)
- Kotlin 1.9.20

## Setup Project

1. Clone repository ini
2. Buka project di Android Studio
3. Sync Gradle files
4. Run aplikasi di emulator atau device fisik

## Permissions

Aplikasi memerlukan permissions berikut:
- `POST_NOTIFICATIONS` - Untuk menampilkan notifikasi (Android 13+)
- `SCHEDULE_EXACT_ALARM` - Untuk menjadwalkan alarm tepat waktu (Android 12+)
- `RECEIVE_BOOT_COMPLETED` - Untuk reschedule notifikasi setelah reboot
- `WAKE_LOCK` - Untuk memastikan notifikasi berfungsi saat device sleep

## Struktur Project

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/dailyactivityreminder/
│   │   │   ├── data/
│   │   │   │   ├── Activity.kt (Entity)
│   │   │   │   ├── ActivityDao.kt
│   │   │   │   └── ActivityDatabase.kt
│   │   │   ├── repository/
│   │   │   │   └── ActivityRepository.kt
│   │   │   ├── viewmodel/
│   │   │   │   └── ActivityViewModel.kt
│   │   │   ├── ui/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── AddActivityDialog.kt
│   │   │   │   └── ActivityAdapter.kt
│   │   │   └── receiver/
│   │   │       ├── NotificationReceiver.kt
│   │   │       └── BootReceiver.kt
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   ├── drawable/
│   │   │   └── values/
│   │   └── AndroidManifest.xml
│   └── test/ (Unit tests & Property-based tests)
└── build.gradle.kts
```

## Testing

Project ini menggunakan Property-Based Testing dengan Kotest untuk memvalidasi correctness properties.

Run tests:
```bash
./gradlew test
```

Run instrumented tests:
```bash
./gradlew connectedAndroidTest
```

## License

This project is for educational purposes.
