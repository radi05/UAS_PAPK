# Fix: APK Tidak Ada di Output Folder

## 🔍 Masalah

Folder `app/build/outputs/` hanya berisi `logs`, tidak ada folder `apk`.

**Penyebab:**
- Build APK belum pernah dijalankan
- Atau build gagal
- Atau build belum selesai

---

## ✅ Solusi: Build APK Sekarang

### Step 1: Pastikan Gradle Sync Selesai

**Check di Android Studio:**
- Status bar di bawah harus menunjukkan: "Gradle sync finished"
- Tidak ada error di Build panel

**Jika belum selesai:**
```
File > Sync Project with Gradle Files
```

Tunggu hingga selesai (~2-3 menit)

---

### Step 2: Clean & Rebuild Project

**Di Android Studio:**

```
1. Build > Clean Project
   (Tunggu ~30 detik)

2. Build > Rebuild Project
   (Tunggu ~1-2 menit)
```

**Harus muncul:**
```
BUILD SUCCESSFUL in 1m 23s
```

**Jika ada error:**
- Lihat error message di Build panel
- Fix error terlebih dahulu
- Rebuild lagi

---

### Step 3: Build APK

**Setelah rebuild sukses, build APK:**

```
Build > Build Bundle(s) / APK(s) > Build APK(s)
```

**Atau via menu:**
1. Klik menu **Build** di top bar
2. Hover ke **Build Bundle(s) / APK(s)**
3. Klik **Build APK(s)**

**Progress:**
- Progress bar muncul di bawah
- Text: "Building APK..."
- Estimasi: 1-3 menit

**Tunggu hingga muncul notification:**
```
✅ APK(s) generated successfully.
   Locate
```

---

### Step 4: Verify APK Created

**Klik "Locate" di notification**

**Atau check manual:**

**Di File Explorer, navigate ke:**
```
project_root/app/build/outputs/apk/debug/
```

**Harus ada file:**
```
app-debug.apk (~5-10 MB)
```

**Jika ada:**
✅ APK berhasil dibuat!

**Jika tidak ada:**
❌ Build gagal, lihat error di Build panel

---

## 💻 Alternative: Build via Command Line

Jika build via Android Studio tidak berhasil, coba via command line:

### Windows (CMD)

**Buka CMD di folder project:**
```cmd
cd C:\path\to\DailyActivityReminder
gradlew.bat clean
gradlew.bat assembleDebug
```

### Mac/Linux (Terminal)

**Buka Terminal di folder project:**
```bash
cd /path/to/DailyActivityReminder
./gradlew clean
./gradlew assembleDebug
```

**Output:**
```
BUILD SUCCESSFUL in 1m 45s
43 actionable tasks: 43 executed

APK location:
app/build/outputs/apk/debug/app-debug.apk
```

**Check folder:**
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## 🐛 Troubleshooting

### Error: "Task assembleDebug failed"

**Penyebab:** Ada error di code atau configuration

**Solution:**
1. Check Build panel untuk error message
2. Fix error
3. Rebuild project
4. Try build APK again

**Common errors:**
- Syntax error di Kotlin files
- Missing dependencies
- Resource errors
- Manifest errors

---

### Error: "Gradle sync failed"

**Solution:**
```
1. File > Invalidate Caches / Restart
2. Restart Android Studio
3. File > Sync Project with Gradle Files
4. Build > Rebuild Project
5. Build APK
```

---

### Error: "Out of memory"

**Solution:**

Edit `gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx2048m -XX:MaxMetaspaceSize=512m
```

Restart Android Studio dan build lagi.

---

### Build Stuck/Hanging

**Solution:**
1. Stop build: Click ❌ di Build panel
2. Clean project: `Build > Clean Project`
3. Restart Android Studio
4. Build APK lagi

---

## 📋 Checklist Build APK

Ikuti step by step:

- [ ] **Step 1:** Gradle sync selesai (no errors)
- [ ] **Step 2:** Clean Project
- [ ] **Step 3:** Rebuild Project → BUILD SUCCESSFUL
- [ ] **Step 4:** Build APK → APK(s) generated successfully
- [ ] **Step 5:** Verify APK exists di `app/build/outputs/apk/debug/`
- [ ] **Step 6:** APK file size ~5-10 MB
- [ ] **Step 7:** Ready to install

---

## 🎯 Expected Folder Structure

Setelah build APK berhasil:

```
app/
└── build/
    └── outputs/
        ├── apk/
        │   └── debug/
        │       ├── app-debug.apk ✅ (This is what you need!)
        │       └── output-metadata.json
        └── logs/
            └── manifest-merger-debug-report.txt
```

---

## 📱 After APK Created

**Setelah APK berhasil dibuat:**

1. **Locate APK:**
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

2. **Copy to device:**
   - Via USB
   - Via email
   - Via WhatsApp
   - Via Google Drive

3. **Install:**
   - Tap APK file di device
   - Allow "Install from unknown sources"
   - Tap "Install"
   - Done! ✅

---

## 💡 Tips

### Faster Build

**Enable parallel build:**

Edit `gradle.properties`:
```properties
org.gradle.parallel=true
org.gradle.caching=true
```

### Check Build Progress

**Di Android Studio:**
- Klik tab "Build" di bawah
- Lihat progress dan error messages

### Build Variants

**Debug APK:**
- For testing
- Auto-signed
- Larger size
- Includes debug info

**Release APK:**
- For distribution
- Need manual signing
- Smaller size
- Optimized

---

## 🚀 Quick Commands

### Via Android Studio
```
Build > Build Bundle(s) / APK(s) > Build APK(s)
```

### Via Command Line (Windows)
```cmd
gradlew.bat assembleDebug
```

### Via Command Line (Mac/Linux)
```bash
./gradlew assembleDebug
```

### Check APK
```
dir app\build\outputs\apk\debug\  (Windows)
ls app/build/outputs/apk/debug/   (Mac/Linux)
```

---

## 📞 Still No APK?

**Jika masih tidak ada APK setelah semua step:**

1. **Check Build Output:**
   - Klik tab "Build" di Android Studio
   - Lihat error messages
   - Copy error text

2. **Check Event Log:**
   - View > Tool Windows > Event Log
   - Lihat warnings dan errors

3. **Check Gradle Console:**
   - View > Tool Windows > Gradle
   - Lihat build logs

4. **Screenshot error** dan check:
   - TROUBLESHOOTING.md
   - BUILD_APK_GUIDE.md
   - FIX_BUILD_ERRORS.md

---

## ✅ Success Indicators

**APK build berhasil jika:**

1. ✅ Notification: "APK(s) generated successfully"
2. ✅ File exists: `app/build/outputs/apk/debug/app-debug.apk`
3. ✅ File size: ~5-10 MB
4. ✅ No errors di Build panel
5. ✅ Can install on device

---

## 🎯 Summary

**Problem:** No APK in outputs folder  
**Cause:** Build APK not run yet or failed  
**Solution:** Build APK now via Android Studio or command line  

**Steps:**
1. Gradle sync
2. Clean & Rebuild
3. Build APK
4. Verify APK exists
5. Install to device

**Estimated Time:** 5-10 minutes  
**Difficulty:** Easy  

---

**MULAI BUILD APK SEKARANG!**

```
Build > Build Bundle(s) / APK(s) > Build APK(s)
```

**Tunggu hingga notification muncul, lalu check folder output!**

**Good luck! 🚀**
