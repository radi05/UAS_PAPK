# 🚀 Build APK Sekarang - Quick Guide

## ⚡ Cara Tercepat Build APK (2 Menit)

### Step 1: Pastikan Build Sukses

**Di Android Studio, pastikan:**
- ✅ Gradle sync selesai (no errors)
- ✅ Build successful

**Jika belum:**
```
Build > Clean Project
Build > Rebuild Project
```

Tunggu hingga muncul: **"BUILD SUCCESSFUL"**

---

### Step 2: Build APK

**Di Android Studio:**

```
Build > Build Bundle(s) / APK(s) > Build APK(s)
```

**Atau:**
1. Klik menu **Build** di top menu bar
2. Pilih **Build Bundle(s) / APK(s)**
3. Klik **Build APK(s)**

**Tunggu 1-3 menit...**

Progress bar muncul di bawah dengan text:
```
Building APK...
Gradle build running...
```

---

### Step 3: APK Selesai!

**Notification muncul:**
```
✅ APK(s) generated successfully.
   Locate
```

**Klik "Locate"** untuk buka folder APK.

**Atau manual buka:**
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## 📱 Install APK ke Device

### Cara 1: Transfer via USB

1. **Connect device** ke komputer via USB
2. **Copy file** `app-debug.apk` ke device
3. **Buka file manager** di device
4. **Tap APK file**
5. **Tap "Install"**
6. **Allow "Install from unknown sources"** jika diminta
7. **Done!** App terinstall

---

### Cara 2: Via ADB (Jika Device Sudah Connect)

**Di Terminal/CMD:**
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

**Output:**
```
Performing Streamed Install
Success
```

**Done!** App terinstall di device.

---

### Cara 3: Share via Email/WhatsApp

1. **Locate APK file:**
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

2. **Attach ke email** atau **share via WhatsApp**

3. **Recipient:**
   - Download APK
   - Tap to install
   - Allow "Install from unknown sources"
   - Install

---

## 🎯 APK Info

**File Name:** `app-debug.apk`  
**Location:** `app/build/outputs/apk/debug/`  
**Size:** ~5-10 MB  
**Type:** Debug APK (for testing)  
**Signed:** ✅ Auto-signed (debug key)  
**Ready to Install:** ✅ Yes  

---

## ✅ Verification

Setelah install, test:

- [ ] App icon muncul di launcher
- [ ] App bisa dibuka
- [ ] Bisa add kegiatan
- [ ] Bisa delete kegiatan
- [ ] Notifikasi berfungsi
- [ ] Dark mode berfungsi
- [ ] No crash

---

## 🐛 Troubleshooting

### Error: "Build failed"

**Solution:**
```
1. Build > Clean Project
2. Build > Rebuild Project
3. Try build APK again
```

---

### Error: "APK not found"

**Solution:**
```
Check folder:
app/build/outputs/apk/debug/

If empty, build APK again.
```

---

### Error: "App not installing"

**Solution:**
1. Enable "Install from unknown sources" di device
2. Settings > Security > Unknown sources > ON
3. Try install again

---

### Error: "App won't install"

**Solution:**
1. Uninstall old version first
2. Install new APK
3. Or use different package name

---

## 💻 Alternative: Build via Command Line

**Windows (CMD):**
```cmd
cd path\to\DailyActivityReminder
gradlew.bat assembleDebug
```

**Mac/Linux (Terminal):**
```bash
cd path/to/DailyActivityReminder
./gradlew assembleDebug
```

**Output:**
```
BUILD SUCCESSFUL in 1m 23s
43 actionable tasks: 43 executed

APK location:
app/build/outputs/apk/debug/app-debug.apk
```

---

## 📦 Share APK

### Via Google Drive

1. Upload `app-debug.apk` ke Google Drive
2. Set sharing: "Anyone with the link"
3. Copy link
4. Share link

**Recipients:**
- Click link
- Download APK
- Install

---

### Via Email

1. Attach `app-debug.apk` to email
2. Send to recipients
3. Recipients download and install

**Note:** Some email providers block APK files. Use Google Drive instead.

---

## 🎉 Success Checklist

- [ ] ✅ Build APK successful
- [ ] ✅ APK file exists in `app/build/outputs/apk/debug/`
- [ ] ✅ APK installed on device
- [ ] ✅ App running without crash
- [ ] ✅ All features work
- [ ] ✅ Ready to share

---

## 📊 Quick Reference

| Action | Command/Menu |
|--------|--------------|
| **Build APK** | Build > Build Bundle(s) / APK(s) > Build APK(s) |
| **Locate APK** | app/build/outputs/apk/debug/app-debug.apk |
| **Install via ADB** | `adb install app-debug.apk` |
| **Uninstall** | `adb uninstall com.example.dailyactivityreminder` |

---

## 🚀 Next Steps

Setelah APK berhasil dibuat:

1. **Test di device** - Install dan test semua fitur
2. **Share dengan tester** - Kirim APK ke teman/keluarga
3. **Collect feedback** - Tanya pendapat mereka
4. **Fix bugs** - Perbaiki jika ada masalah
5. **Build release APK** - Untuk distribusi resmi
6. **Publish to Play Store** - (Optional) Upload ke Google Play

---

## 📚 Documentation

Untuk panduan lengkap:
- **BUILD_APK_GUIDE.md** - Complete guide
- **TROUBLESHOOTING.md** - Fix common issues
- **PROJECT_SUMMARY.md** - Project overview

---

## 🎯 Summary

**What to do:**
1. Build > Build Bundle(s) / APK(s) > Build APK(s)
2. Wait 1-3 minutes
3. Click "Locate" when done
4. Copy APK to device
5. Install and test

**APK Location:**
```
app/build/outputs/apk/debug/app-debug.apk
```

**Estimated Time:** 2-5 minutes  
**Difficulty:** Easy  
**Status:** ✅ Ready to build  

---

**MULAI BUILD APK SEKARANG!**

```
Build > Build Bundle(s) / APK(s) > Build APK(s)
```

**Good luck! 🚀**
