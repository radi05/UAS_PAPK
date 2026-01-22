# Quick Start Guide 🚀

Panduan cepat untuk menjalankan Aplikasi Pengingat Kegiatan Harian dalam 5 menit!

## ⚡ Super Quick Start (Untuk yang Sudah Familiar dengan Android Studio)

```bash
# 1. Buka Android Studio
# 2. File > Open > Pilih folder project
# 3. Tunggu Gradle sync
# 4. Klik Run ▶️
```

## 📋 Prerequisites Checklist

Sebelum mulai, pastikan Anda punya:

- [ ] Android Studio (Hedgehog 2023.1.1 atau lebih baru)
- [ ] JDK 8+ (biasanya sudah include di Android Studio)
- [ ] Koneksi internet (untuk download dependencies)
- [ ] Emulator atau device Android (API 24+)

## 🎯 Langkah-Langkah Detail

### Step 1: Install Android Studio (Jika Belum Ada)

**Download:**
- Windows/Mac/Linux: https://developer.android.com/studio

**Install:**
- Ikuti wizard instalasi
- Install Android SDK yang direkomendasikan
- Install Android Emulator (opsional)

**Estimasi waktu:** 10-15 menit

---

### Step 2: Open Project

1. Buka Android Studio
2. Klik **File > Open**
3. Navigate ke folder `DailyActivityReminder`
4. Klik **OK**

**Atau:**
- Drag & drop folder project ke Android Studio

---

### Step 3: Konfigurasi SDK Path

File `local.properties` akan otomatis dibuat. Jika tidak:

**Windows:**
```properties
sdk.dir=C\:\\Users\\YourUsername\\AppData\\Local\\Android\\Sdk
```

**Mac:**
```properties
sdk.dir=/Users/YourUsername/Library/Android/sdk
```

**Linux:**
```properties
sdk.dir=/home/YourUsername/Android/Sdk
```

---

### Step 4: Gradle Sync

Android Studio akan otomatis melakukan Gradle Sync.

**Jika tidak otomatis:**
- Klik icon 🐘 "Sync Project with Gradle Files" di toolbar

**Tunggu hingga:**
- Status bar menunjukkan "Gradle sync finished"
- Dependencies selesai di-download

**Estimasi waktu:** 2-5 menit (tergantung koneksi internet)

**Troubleshooting:**
- Jika error, coba: **File > Invalidate Caches / Restart**

---

### Step 5: Setup Device

**Opsi A: Emulator (Recommended untuk Testing)**

1. Klik **Tools > Device Manager**
2. Klik **Create Device**
3. Pilih **Phone > Pixel 6** (atau device lain)
4. Pilih **System Image:**
   - Recommended: **API 34 (Android 14)** atau **API 33 (Android 13)**
   - Minimum: **API 24 (Android 7.0)**
5. Klik **Next > Finish**
6. Klik ▶️ untuk start emulator

**Opsi B: Device Fisik**

1. **Enable Developer Options:**
   - Settings > About Phone
   - Tap "Build Number" 7 kali
   
2. **Enable USB Debugging:**
   - Settings > Developer Options
   - Toggle "USB Debugging" ON
   
3. **Connect Device:**
   - Hubungkan via USB
   - Izinkan USB debugging di device

---

### Step 6: Run Aplikasi

1. **Pilih Device:**
   - Dropdown di toolbar > Pilih emulator atau device

2. **Run:**
   - Klik tombol **Run** ▶️ (hijau)
   - Atau tekan **Shift + F10**

3. **Tunggu:**
   - Build process (~1-2 menit pertama kali)
   - Install APK ke device
   - App akan otomatis terbuka

**Selamat! Aplikasi sudah berjalan! 🎉**

---

## 🧪 Testing Aplikasi

### Test Basic Functionality

1. **Add Kegiatan:**
   - Tap tombol ➕ (FAB di kanan bawah)
   - Isi deskripsi: "Meeting dengan klien"
   - Tap "Pilih Tanggal"
   - Pilih tanggal besok, jam 14:00
   - Tap "Simpan"

2. **View Kegiatan:**
   - Kegiatan muncul di list
   - Cek deskripsi dan waktu tampil dengan benar

3. **Delete Kegiatan:**
   - Tap icon 🗑️ di kegiatan
   - Kegiatan hilang dari list

4. **Test Validation:**
   - Tap ➕ lagi
   - Coba simpan tanpa isi deskripsi → Error muncul
   - Isi deskripsi > 200 karakter → Error muncul
   - Pilih tanggal kemarin → Error muncul

5. **Test Notification:**
   - Add kegiatan dengan waktu 1 menit dari sekarang
   - Tunggu 1 menit
   - Notifikasi muncul ✅
   - Tap notifikasi → App terbuka

### Test Permissions

**Android 13+ (API 33):**
- Saat pertama kali buka app, dialog permission muncul
- Allow notification permission
- Test notification berfungsi

**Android 12+ (API 31):**
- Dialog untuk exact alarm permission muncul
- Allow permission di Settings
- Test notification berfungsi

---

## 🐛 Troubleshooting

### Problem: Gradle Sync Failed

**Solution:**
```bash
# 1. Check internet connection
# 2. Invalidate caches
File > Invalidate Caches / Restart

# 3. Clean project
Build > Clean Project

# 4. Rebuild
Build > Rebuild Project
```

---

### Problem: Emulator Tidak Start

**Solution:**
- Pastikan Virtualization enabled di BIOS
- Install Intel HAXM (Windows) atau enable Hypervisor
- Coba buat emulator baru dengan system image berbeda

---

### Problem: App Crash Saat Run

**Solution:**
1. Check Logcat untuk error message
2. Pastikan minimum SDK device >= API 24
3. Uninstall app dari device dan run ulang

---

### Problem: Notification Tidak Muncul

**Solution:**
1. Check permission sudah granted
2. Check waktu kegiatan di masa depan
3. Check notification settings di device
4. Restart app dan coba lagi

---

## 📱 Build APK untuk Install Manual

### Debug APK (Untuk Testing)

```bash
# Via Terminal
./gradlew assembleDebug

# Atau via Android Studio
Build > Build Bundle(s) / APK(s) > Build APK(s)
```

**APK Location:**
```
app/build/outputs/apk/debug/app-debug.apk
```

**Install ke Device:**
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 🎓 Next Steps

Setelah aplikasi berjalan:

### 1. Explore Code
```
app/src/main/java/com/example/dailyactivityreminder/
├── data/           # Lihat Room Database setup
├── repository/     # Lihat data operations
├── viewmodel/      # Lihat business logic
├── ui/             # Lihat UI components
└── receiver/       # Lihat notification handling
```

### 2. Customize
- **Colors:** `app/src/main/res/values/colors.xml`
- **Strings:** `app/src/main/res/values/strings.xml`
- **Layouts:** `app/src/main/res/layout/`
- **Theme:** `app/src/main/res/values/themes.xml`

### 3. Add Features
Lihat **tasks.md** untuk optional tasks:
- Property-based tests
- Unit tests
- Repeat reminders
- Calendar view
- Custom notification sound

### 4. Read Documentation
- **ARCHITECTURE.md** - Understand the architecture
- **IMPLEMENTATION_NOTES.md** - Implementation details
- **PROJECT_SUMMARY.md** - Complete overview

---

## 📚 Helpful Commands

### Gradle Commands

```bash
# Clean project
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest

# Check dependencies
./gradlew dependencies
```

### ADB Commands

```bash
# List connected devices
adb devices

# Install APK
adb install path/to/app.apk

# Uninstall app
adb uninstall com.example.dailyactivityreminder

# View logs
adb logcat

# Clear app data
adb shell pm clear com.example.dailyactivityreminder
```

---

## 🆘 Need Help?

### Resources
- **Android Docs:** https://developer.android.com/docs
- **Stack Overflow:** https://stackoverflow.com/questions/tagged/android
- **Kotlin Docs:** https://kotlinlang.org/docs/home.html

### Check Logs
- Android Studio > Logcat
- Filter by package: `com.example.dailyactivityreminder`
- Look for errors (red) and warnings (orange)

### Common Issues
- **Build errors:** Check `build.gradle.kts` syntax
- **Runtime errors:** Check Logcat for stack trace
- **UI issues:** Check XML layouts
- **Database issues:** Check Room entity and DAO

---

## ✅ Success Checklist

Aplikasi berhasil jika:

- [ ] App terbuka tanpa crash
- [ ] Bisa add kegiatan baru
- [ ] Kegiatan muncul di list
- [ ] Bisa delete kegiatan
- [ ] Validation errors muncul dengan benar
- [ ] Notification muncul pada waktu yang ditentukan
- [ ] Tap notification membuka app
- [ ] Data tetap ada setelah close app

**Jika semua ✅, selamat! Aplikasi berjalan dengan sempurna! 🎉**

---

## 🚀 Ready to Code?

Sekarang Anda siap untuk:
- Explore dan modify code
- Add new features
- Write tests
- Customize UI
- Deploy to device

**Happy Coding! 💻**

---

**Estimated Total Time:** 15-20 menit (termasuk download dan setup)  
**Difficulty Level:** Beginner-Friendly  
**Support:** Check documentation files untuk detail lebih lanjut
