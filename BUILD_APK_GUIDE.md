# Panduan Build APK - Aplikasi Pengingat Kegiatan Harian

## 🎯 Cara Membuat File APK

Ada 2 cara untuk membuat APK:
1. **Via Android Studio** (Recommended - Mudah)
2. **Via Command Line** (Advanced)

---

## 📱 Cara 1: Build APK via Android Studio (RECOMMENDED)

### Step 1: Pastikan Project Sudah Build Sukses

Sebelum build APK, pastikan:
- ✅ Gradle sync selesai
- ✅ Build successful (no errors)

**Jika belum:**
```
1. File > Sync Project with Gradle Files
2. Build > Clean Project
3. Build > Rebuild Project
```

---

### Step 2: Build APK Debug (Untuk Testing)

**Di Android Studio:**

```
Build > Build Bundle(s) / APK(s) > Build APK(s)
```

**Atau shortcut:**
- Windows: `Ctrl + Shift + A` → ketik "Build APK" → Enter
- Mac: `Cmd + Shift + A` → ketik "Build APK" → Enter

**Tunggu proses build:**
- Progress bar muncul di bawah
- Estimasi waktu: 1-3 menit
- Notification muncul: "APK(s) generated successfully"

---

### Step 3: Locate APK File

**Setelah build selesai:**

1. **Klik notification** "locate" atau "Locate"
2. **Atau manual:** Navigate ke folder:
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

**File APK:**
- Nama: `app-debug.apk`
- Size: ~5-10 MB
- Location: `app/build/outputs/apk/debug/`

---

### Step 4: Install APK ke Device

**Cara A: Via Android Studio**
1. Connect device via USB
2. Enable USB debugging
3. Drag & drop APK ke device
4. Tap APK file di device
5. Tap "Install"

**Cara B: Via ADB**
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

**Cara C: Transfer Manual**
1. Copy `app-debug.apk` ke device (via USB/Bluetooth/Email)
2. Buka file manager di device
3. Tap APK file
4. Tap "Install"
5. Allow "Install from unknown sources" jika diminta

---

## 🔐 Cara 2: Build APK Release (Untuk Distribusi)

### Step 1: Generate Signing Key

**Di Android Studio:**
```
Build > Generate Signed Bundle / APK
```

**Pilih:**
- ⚪ Android App Bundle
- ⚫ APK
- Click "Next"

---

### Step 2: Create New Keystore

**Jika belum punya keystore:**

1. Click "Create new..."
2. **Key store path:** Pilih lokasi save (contoh: `C:\keystore\my-release-key.jks`)
3. **Password:** Buat password (INGAT INI!)
4. **Alias:** `my-key-alias`
5. **Alias password:** Buat password (INGAT INI!)
6. **Validity (years):** 25
7. **Certificate:**
   - First and Last Name: Nama Anda
   - Organizational Unit: (optional)
   - Organization: (optional)
   - City or Locality: Kota Anda
   - State or Province: Provinsi Anda
   - Country Code: ID
8. Click "OK"

**PENTING:** Simpan keystore file dan password dengan aman!

---

### Step 3: Build Release APK

1. **Choose existing keystore** (yang baru dibuat)
2. **Enter passwords**
3. **Select build variants:**
   - ⚫ release
4. **Signature Versions:**
   - ✅ V1 (Jar Signature)
   - ✅ V2 (Full APK Signature)
5. Click "Finish"

**Tunggu build selesai** (~2-5 menit)

---

### Step 4: Locate Release APK

**APK Location:**
```
app/build/outputs/apk/release/app-release.apk
```

**File Info:**
- Nama: `app-release.apk`
- Size: ~5-10 MB (optimized)
- Signed: ✅ Yes
- Ready for distribution: ✅ Yes

---

## 💻 Cara 3: Build APK via Command Line

### Debug APK

**Windows (CMD):**
```cmd
gradlew.bat assembleDebug
```

**Mac/Linux (Terminal):**
```bash
./gradlew assembleDebug
```

**Output:**
```
app/build/outputs/apk/debug/app-debug.apk
```

---

### Release APK (Unsigned)

**Windows:**
```cmd
gradlew.bat assembleRelease
```

**Mac/Linux:**
```bash
./gradlew assembleRelease
```

**Output:**
```
app/build/outputs/apk/release/app-release-unsigned.apk
```

**Note:** Unsigned APK tidak bisa diinstall. Perlu signing dulu.

---

## 📊 APK Types Comparison

| Type | Size | Signed | Use Case | Command |
|------|------|--------|----------|---------|
| **Debug** | ~8 MB | Auto | Testing | `assembleDebug` |
| **Release** | ~5 MB | Manual | Distribution | `assembleRelease` |

---

## 🔍 Verify APK

### Check APK Info

**Via Command Line:**
```bash
aapt dump badging app/build/outputs/apk/debug/app-debug.apk
```

**Output:**
- Package name
- Version code
- Version name
- SDK versions
- Permissions

---

### Test APK

**Before distributing:**
1. ✅ Install di device
2. ✅ Test semua fitur
3. ✅ Test di berbagai Android versions
4. ✅ Test dark mode
5. ✅ Test notifications
6. ✅ Test permissions

---

## 🐛 Troubleshooting

### Error: "Build failed"

**Solution:**
1. Clean project: `Build > Clean Project`
2. Rebuild: `Build > Rebuild Project`
3. Try build APK again

---

### Error: "Keystore not found"

**Solution:**
1. Check keystore path correct
2. Recreate keystore if lost
3. Use debug APK for testing

---

### Error: "APK not installing"

**Solution:**
1. Enable "Install from unknown sources"
2. Uninstall old version first
3. Check device storage
4. Check Android version (min API 24)

---

### Error: "Signature verification failed"

**Solution:**
1. Uninstall old version
2. Install new APK
3. Or use same keystore for signing

---

## 📦 APK Distribution

### For Testing (Debug APK)

**Share via:**
- ✅ USB transfer
- ✅ Email attachment
- ✅ Google Drive
- ✅ WhatsApp
- ✅ Bluetooth

**Recipients need to:**
1. Enable "Install from unknown sources"
2. Download APK
3. Tap to install

---

### For Production (Release APK)

**Options:**
1. **Google Play Store** (Recommended)
   - Need Google Play Console account ($25 one-time)
   - Upload APK or AAB
   - Fill store listing
   - Submit for review

2. **Direct Distribution**
   - Host on website
   - Share download link
   - Users install manually

3. **Alternative Stores**
   - Amazon Appstore
   - Samsung Galaxy Store
   - Huawei AppGallery

---

## 📋 Checklist Before Distribution

### Debug APK (Testing)
- [ ] Build successful
- [ ] APK file exists
- [ ] Installed on test device
- [ ] All features work
- [ ] No crashes

### Release APK (Production)
- [ ] Build successful
- [ ] Signed with keystore
- [ ] Keystore backed up
- [ ] Tested on multiple devices
- [ ] Tested on different Android versions
- [ ] All features work
- [ ] No crashes
- [ ] Permissions work
- [ ] Dark mode works
- [ ] Notifications work
- [ ] Version code incremented

---

## 🎯 Quick Commands Reference

### Build Commands

```bash
# Debug APK
./gradlew assembleDebug

# Release APK
./gradlew assembleRelease

# Clean build
./gradlew clean

# Build and install
./gradlew installDebug
```

### ADB Commands

```bash
# Install APK
adb install app-debug.apk

# Uninstall app
adb uninstall com.example.dailyactivityreminder

# List installed packages
adb shell pm list packages | grep daily

# Clear app data
adb shell pm clear com.example.dailyactivityreminder
```

---

## 📱 APK File Locations

### Debug APK
```
app/build/outputs/apk/debug/app-debug.apk
```

### Release APK
```
app/build/outputs/apk/release/app-release.apk
```

### AAB (Android App Bundle)
```
app/build/outputs/bundle/release/app-release.aab
```

---

## 💡 Tips

### Reduce APK Size

1. **Enable ProGuard:**
   ```kotlin
   buildTypes {
       release {
           isMinifyEnabled = true
           proguardFiles(...)
       }
   }
   ```

2. **Enable shrinkResources:**
   ```kotlin
   buildTypes {
       release {
           isShrinkResources = true
       }
   }
   ```

3. **Use WebP images** instead of PNG
4. **Remove unused resources**
5. **Use Android App Bundle** (AAB) instead of APK

---

### Version Management

**Update version before release:**

File: `app/build.gradle.kts`
```kotlin
defaultConfig {
    versionCode = 2  // Increment this
    versionName = "1.1"  // Update this
}
```

**Version naming:**
- 1.0 - Initial release
- 1.1 - Minor update
- 2.0 - Major update

---

## 🎉 Success!

Setelah build APK berhasil:

1. ✅ APK file created
2. ✅ Located in `app/build/outputs/apk/`
3. ✅ Ready to install
4. ✅ Ready to share

**Next steps:**
- Install di device
- Test semua fitur
- Share dengan tester
- Collect feedback
- Fix bugs
- Release to Play Store (optional)

---

## 📞 Need Help?

### Common Issues
- Build errors → Check BUILD_APK_GUIDE.md
- Install errors → Check device settings
- Signing errors → Recreate keystore

### Resources
- Android Docs: https://developer.android.com/studio/build
- Stack Overflow: https://stackoverflow.com/questions/tagged/android-apk

---

**Status:** ✅ Ready to build APK  
**Estimated Time:** 2-5 minutes  
**Difficulty:** Easy  

**MULAI BUILD APK SEKARANG!**

```
Build > Build Bundle(s) / APK(s) > Build APK(s)
```

**Good luck! 🚀**
