# Setup Guide - Aplikasi Pengingat Kegiatan Harian

## Prerequisites

Sebelum memulai, pastikan Anda telah menginstall:

1. **Android Studio** (Hedgehog | 2023.1.1 atau lebih baru)
   - Download dari: https://developer.android.com/studio
   
2. **Java Development Kit (JDK) 8 atau lebih tinggi**
   - Android Studio biasanya sudah include JDK
   
3. **Android SDK** dengan komponen:
   - Android SDK Platform 34 (Android 14)
   - Android SDK Build-Tools
   - Android Emulator (opsional, untuk testing)

## Langkah Setup

### 1. Clone atau Download Project

Jika Anda mendapatkan project ini dari repository:
```bash
git clone <repository-url>
cd DailyActivityReminder
```

### 2. Konfigurasi SDK Path

Buat file `local.properties` di root project (jika belum ada):

**Windows:**
```properties
sdk.dir=C\:\\Users\\YourUsername\\AppData\\Local\\Android\\Sdk
```

**Mac/Linux:**
```properties
sdk.dir=/Users/YourUsername/Library/Android/sdk
```

Ganti `YourUsername` dengan username komputer Anda.

### 3. Open Project di Android Studio

1. Buka Android Studio
2. Pilih **File > Open**
3. Navigate ke folder project dan pilih folder root
4. Klik **OK**
5. Tunggu Android Studio melakukan **Gradle Sync** (proses ini akan download dependencies)

### 4. Sync Gradle

Jika Gradle Sync tidak otomatis berjalan:
1. Klik **File > Sync Project with Gradle Files**
2. Atau klik icon "Sync" di toolbar

### 5. Setup Emulator atau Device

**Opsi A: Menggunakan Emulator**
1. Klik **Tools > Device Manager**
2. Klik **Create Device**
3. Pilih device (contoh: Pixel 6)
4. Pilih system image (minimal API 24, recommended API 34)
5. Klik **Finish**

**Opsi B: Menggunakan Device Fisik**
1. Aktifkan **Developer Options** di device Android Anda
2. Aktifkan **USB Debugging**
3. Hubungkan device ke komputer via USB
4. Izinkan USB debugging ketika diminta

### 6. Run Aplikasi

1. Pilih device/emulator dari dropdown di toolbar
2. Klik tombol **Run** (icon play hijau) atau tekan **Shift + F10**
3. Aplikasi akan di-build dan diinstall ke device

## Troubleshooting

### Gradle Sync Failed

**Problem:** Gradle sync gagal dengan error dependency
**Solution:**
1. Pastikan koneksi internet stabil
2. Coba **File > Invalidate Caches / Restart**
3. Hapus folder `.gradle` di home directory dan sync ulang

### SDK Not Found

**Problem:** Error "SDK location not found"
**Solution:**
1. Pastikan file `local.properties` sudah dibuat dengan path SDK yang benar
2. Atau set SDK path di **File > Project Structure > SDK Location**

### Build Failed - KSP Error

**Problem:** Error terkait KSP (Kotlin Symbol Processing)
**Solution:**
1. Pastikan versi KSP compatible dengan Kotlin version
2. Clean project: **Build > Clean Project**
3. Rebuild: **Build > Rebuild Project**

### Emulator Tidak Muncul

**Problem:** Emulator tidak terdeteksi
**Solution:**
1. Pastikan Intel HAXM atau AMD Hypervisor sudah terinstall
2. Restart Android Studio
3. Buat emulator baru dengan system image yang berbeda

### Permission Denied di Device

**Problem:** Aplikasi tidak bisa request permission
**Solution:**
1. Pastikan target SDK di `build.gradle.kts` sesuai dengan Android version device
2. Untuk Android 13+, pastikan permission POST_NOTIFICATIONS sudah di-declare
3. Uninstall aplikasi dari device dan install ulang

## Testing

### Run Unit Tests
```bash
./gradlew test
```

Atau di Android Studio:
1. Right-click pada folder `test`
2. Pilih **Run 'Tests in...'**

### Run Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

Atau di Android Studio:
1. Right-click pada folder `androidTest`
2. Pilih **Run 'Tests in...'**

## Build APK

### Debug APK
```bash
./gradlew assembleDebug
```
APK akan tersimpan di: `app/build/outputs/apk/debug/app-debug.apk`

### Release APK
```bash
./gradlew assembleRelease
```
APK akan tersimpan di: `app/build/outputs/apk/release/app-release.apk`

**Note:** Untuk release build, Anda perlu setup signing config terlebih dahulu.

## Project Structure

```
DailyActivityReminder/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/dailyactivityreminder/
│   │   │   │   ├── data/              # Room Database entities & DAO
│   │   │   │   ├── repository/        # Repository layer
│   │   │   │   ├── viewmodel/         # ViewModel & validation
│   │   │   │   ├── ui/                # Activities, Dialogs, Adapters
│   │   │   │   ├── receiver/          # BroadcastReceivers
│   │   │   │   └── MainActivity.kt
│   │   │   ├── res/                   # Resources (layouts, drawables, etc)
│   │   │   └── AndroidManifest.xml
│   │   └── test/                      # Unit tests
│   └── build.gradle.kts               # App-level Gradle config
├── build.gradle.kts                   # Project-level Gradle config
├── settings.gradle.kts                # Gradle settings
└── README.md
```

## Next Steps

Setelah setup berhasil:

1. **Explore Code**: Baca kode di folder `app/src/main/java`
2. **Customize**: Sesuaikan warna, string, atau layout sesuai kebutuhan
3. **Add Features**: Implementasikan fitur opsional (repeat reminder, calendar view, dll)
4. **Test**: Jalankan unit tests dan instrumented tests
5. **Deploy**: Build release APK untuk distribusi

## Support

Jika mengalami masalah:
1. Check dokumentasi Android: https://developer.android.com/docs
2. Check Stack Overflow: https://stackoverflow.com/questions/tagged/android
3. Review error logs di Logcat (Android Studio)

## License

This project is for educational purposes.
