# Troubleshooting Guide

## Error yang Muncul di Android Studio

### 1. IDE Error Occurred - See details and submit report

**Penyebab:**
- Android Studio internal error
- Biasanya tidak mempengaruhi build

**Solusi:**
1. Restart Android Studio
2. File > Invalidate Caches / Restart
3. Jika masih error, submit report ke JetBrains

---

### 2. Gradle JDK Configuration Was Moved

**Penyebab:**
- Android Studio memindahkan konfigurasi JDK ke lokasi baru
- Project JDK sekarang di `GRADLE_LOCAL_JAVA_HOME` macro

**Solusi:**
1. Klik notification "More..."
2. Atau abaikan, ini hanya informasi
3. Build akan tetap berjalan normal

---

### 3. Project Update Recommended - Gradle Plugin 8.2.0

**Penyebab:**
- Ada update available untuk Android Gradle Plugin

**Solusi (Optional):**
1. Klik "Start AGP Upgrade Assistant"
2. Atau abaikan jika build berjalan normal
3. Update bisa dilakukan nanti

---

### 4. SDK Processing Warning

**Penyebab:**
- SDK version hanya support SDK XML version 2

**Solusi:**
- Abaikan warning ini
- Tidak mempengaruhi build

---

### 5. Build Errors (Jika Ada)

#### Error: Unresolved reference

**Penyebab:**
- Gradle sync belum selesai
- Dependencies belum di-download
- Import statements salah

**Solusi:**
1. Tunggu Gradle sync selesai
2. File > Sync Project with Gradle Files
3. Build > Clean Project
4. Build > Rebuild Project

#### Error: Cannot resolve symbol 'R'

**Penyebab:**
- Resource files belum di-generate
- Build belum selesai

**Solusi:**
1. Build > Clean Project
2. Build > Rebuild Project
3. Restart Android Studio

#### Error: CoordinatorLayout not found

**Penyebab:**
- Dependency belum ditambahkan

**Solusi:**
- Sudah diperbaiki dengan menambahkan:
```kotlin
implementation("androidx.coordinatorlayout:coordinatorlayout:1.2.0")
```

---

## Langkah-Langkah Perbaikan Umum

### 1. Sync Gradle

```
File > Sync Project with Gradle Files
```

Atau klik icon 🐘 di toolbar.

**Tunggu hingga:**
- Status bar: "Gradle sync finished"
- Build panel: No errors

---

### 2. Clean & Rebuild

```
Build > Clean Project
```

Tunggu selesai, lalu:

```
Build > Rebuild Project
```

**Estimasi waktu:** 2-5 menit

---

### 3. Invalidate Caches

```
File > Invalidate Caches / Restart
```

Pilih:
- [x] Invalidate and Restart

**Catatan:** Android Studio akan restart.

---

### 4. Check SDK Location

```
File > Project Structure > SDK Location
```

Pastikan:
- Android SDK Location terisi
- JDK Location terisi

**Windows:**
```
C:\Users\YourUsername\AppData\Local\Android\Sdk
```

**Mac:**
```
/Users/YourUsername/Library/Android/sdk
```

---

### 5. Update Gradle (Jika Diperlukan)

Jika diminta update Gradle:

1. Klik notification "Update"
2. Atau manual edit `gradle/wrapper/gradle-wrapper.properties`:

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.2-bin.zip
```

---

## Checklist Sebelum Build

- [ ] Gradle sync selesai (no errors)
- [ ] SDK location configured
- [ ] JDK configured (Java 8+)
- [ ] Internet connection stable
- [ ] Disk space cukup (min 5GB free)
- [ ] Antivirus tidak block Gradle

---

## Build Success Indicators

✅ **Gradle Sync:**
- Status bar: "Gradle sync finished"
- No red errors di Build panel

✅ **Project Structure:**
- Folder `app` tidak ada icon error
- Kotlin files tidak ada red underlines

✅ **Dependencies:**
- External Libraries terisi di Project panel
- Room, Kotlin, AndroidX visible

---

## Jika Masih Error

### 1. Check Logcat

```
View > Tool Windows > Logcat
```

Filter by:
- Package: com.example.dailyactivityreminder
- Level: Error

### 2. Check Build Output

```
View > Tool Windows > Build
```

Lihat error messages detail.

### 3. Check Event Log

```
View > Tool Windows > Event Log
```

Lihat warnings dan errors.

---

## Common Solutions

### Error: "Could not resolve all dependencies"

**Solusi:**
1. Check internet connection
2. Try different repository mirror
3. Clear Gradle cache:
```bash
# Windows
rmdir /s /q %USERPROFILE%\.gradle\caches

# Mac/Linux
rm -rf ~/.gradle/caches
```

### Error: "Execution failed for task ':app:kspDebugKotlin'"

**Solusi:**
1. Clean project
2. Delete `.gradle` folder di project
3. Sync Gradle again

### Error: "Android SDK not found"

**Solusi:**
1. File > Project Structure > SDK Location
2. Set Android SDK location
3. Download SDK if needed:
   - Tools > SDK Manager
   - Install Android SDK Platform 34

---

## Performance Tips

### Speed Up Gradle Build

Edit `gradle.properties`:

```properties
# Enable parallel build
org.gradle.parallel=true

# Enable caching
org.gradle.caching=true

# Increase memory
org.gradle.jvmargs=-Xmx4096m -XX:MaxMetaspaceSize=512m
```

### Speed Up Android Studio

1. **Increase Memory:**
   - Help > Edit Custom VM Options
   - Set: `-Xmx4096m`

2. **Disable Unused Plugins:**
   - File > Settings > Plugins
   - Disable plugins you don't use

3. **Exclude Folders:**
   - Right-click `.gradle` folder
   - Mark Directory as > Excluded

---

## Current Project Status

### ✅ Completed
- Project structure created
- All Kotlin files created
- All XML layouts created
- All resources created
- Dependencies configured
- AndroidManifest configured

### 🔄 In Progress
- Gradle sync
- First build

### ⏳ Next Steps
1. Wait for Gradle sync to finish
2. Resolve any build errors
3. Run app on emulator/device

---

## Quick Commands

### Gradle Commands (Terminal)

```bash
# Clean
./gradlew clean

# Build
./gradlew build

# Assemble Debug APK
./gradlew assembleDebug

# Check dependencies
./gradlew dependencies
```

### ADB Commands

```bash
# List devices
adb devices

# Install APK
adb install app/build/outputs/apk/debug/app-debug.apk

# View logs
adb logcat | grep "DailyActivityReminder"
```

---

## Contact & Support

### Resources
- **Android Docs:** https://developer.android.com/docs
- **Stack Overflow:** https://stackoverflow.com/questions/tagged/android-studio
- **Gradle Issues:** https://github.com/gradle/gradle/issues

### Check Versions
- **Android Studio:** Help > About
- **Gradle:** Check `gradle/wrapper/gradle-wrapper.properties`
- **Kotlin:** Check `build.gradle.kts` (project level)
- **AGP:** Check `build.gradle.kts` (project level)

---

**Last Updated:** January 17, 2026  
**Status:** Ready for troubleshooting
