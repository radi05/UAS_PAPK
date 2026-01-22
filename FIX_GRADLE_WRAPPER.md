# Fix: Gradle Wrapper Error

## 🔍 Masalah

Error saat menjalankan `gradlew.bat`:
```
Error: Could not find or load main class org.gradle.wrapper.GradleWrapperMain
Caused by: java.lang.ClassNotFoundException: org.gradle.wrapper.GradleWrapperMain
```

**Penyebab:**
- File `gradle-wrapper.jar` hilang atau corrupt
- Gradle wrapper tidak ter-setup dengan benar

---

## ✅ Solusi: Build APK via Android Studio

Karena Gradle wrapper bermasalah, **gunakan Android Studio** untuk build APK:

### Step 1: Pastikan Project Terbuka di Android Studio

**Check:**
- Android Studio sudah buka
- Project "DailyActivityReminder" sudah loaded
- Gradle sync sudah selesai

---

### Step 2: Clean Project

**Di Android Studio:**
```
Build > Clean Project
```

Tunggu hingga selesai (~30 detik)

---

### Step 3: Rebuild Project

**Di Android Studio:**
```
Build > Rebuild Project
```

Tunggu hingga selesai (~1-2 menit)

**Harus muncul di Build panel:**
```
BUILD SUCCESSFUL in 1m 23s
```

**Jika ada error:**
- Screenshot error message
- Check FIX_BUILD_ERRORS.md
- Fix error terlebih dahulu

---

### Step 4: Build APK

**Di Android Studio:**
```
Build > Build Bundle(s) / APK(s) > Build APK(s)
```

**Cara:**
1. Klik menu **"Build"** di top menu bar
2. Hover ke **"Build Bundle(s) / APK(s)"**
3. Klik **"Build APK(s)"**

**Progress:**
- Progress bar muncul di bawah
- Text: "Building APK..."
- Estimasi: 1-3 menit

**Tunggu hingga notification muncul:**
```
✅ APK(s) generated successfully.
   Locate
```

---

### Step 5: Locate APK

**Klik "Locate" di notification**

**Atau buka manual di File Explorer:**
```
C:\Users\fikriyansyah\Documents\project radi\app\build\outputs\apk\debug\
```

**Harus ada file:**
```
app-debug.apk (~5-10 MB)
```

✅ **APK berhasil dibuat!**

---

## 🔧 Alternative: Fix Gradle Wrapper (Advanced)

Jika Anda ingin fix Gradle wrapper untuk command line:

### Option 1: Re-download Gradle Wrapper

**Di Android Studio Terminal:**
```bash
gradle wrapper
```

**Atau:**
```bash
gradle wrapper --gradle-version 8.4
```

Ini akan re-download `gradle-wrapper.jar`

---

### Option 2: Manual Download

1. **Download Gradle 8.4:**
   - https://services.gradle.org/distributions/gradle-8.4-bin.zip

2. **Extract ke:**
   ```
   C:\Users\fikriyansyah\.gradle\wrapper\dists\gradle-8.4-bin\
   ```

3. **Update `gradle-wrapper.properties`:**
   ```properties
   distributionUrl=https\://services.gradle.org/distributions/gradle-8.4-bin.zip
   ```

4. **Try build lagi:**
   ```cmd
   gradlew.bat assembleDebug
   ```

---

### Option 3: Use Android Studio's Gradle

**Di Android Studio Terminal (bukan CMD):**
```bash
./gradlew assembleDebug
```

Android Studio punya Gradle built-in yang bisa digunakan.

---

## 📋 Recommended Approach

**GUNAKAN ANDROID STUDIO** untuk build APK:

### Pros:
- ✅ Tidak perlu fix Gradle wrapper
- ✅ Lebih mudah dan reliable
- ✅ Visual progress indicator
- ✅ Error messages lebih jelas
- ✅ One-click build

### Cons of Command Line:
- ❌ Perlu fix Gradle wrapper dulu
- ❌ Lebih technical
- ❌ Error messages di terminal
- ❌ No visual progress

---

## 🎯 Step-by-Step via Android Studio

### 1. Open Android Studio
- Pastikan project sudah loaded
- Gradle sync selesai

### 2. Clean & Rebuild
```
Build > Clean Project
Build > Rebuild Project
```

### 3. Build APK
```
Build > Build Bundle(s) / APK(s) > Build APK(s)
```

### 4. Wait for Notification
```
✅ APK(s) generated successfully.
```

### 5. Click "Locate"
- File Explorer terbuka
- APK file visible

### 6. Copy APK to Device
- Via USB
- Via email
- Via WhatsApp

### 7. Install & Test
- Tap APK di device
- Install
- Test app

---

## 🐛 Troubleshooting

### Build Failed in Android Studio

**Check:**
1. Build panel untuk error message
2. Event Log untuk warnings
3. Gradle Console untuk detailed logs

**Common fixes:**
1. Clean Project
2. Invalidate Caches & Restart
3. Sync Gradle
4. Rebuild

---

### APK Still Not Generated

**Check:**
1. Build panel: "BUILD SUCCESSFUL"?
2. No errors in Build output?
3. Notification appeared?
4. Check folder manually:
   ```
   app\build\outputs\apk\debug\
   ```

---

### Android Studio Stuck

**Solution:**
1. Stop build (click ❌)
2. File > Invalidate Caches / Restart
3. Wait for restart
4. Try build again

---

## ✅ Success Checklist

- [ ] Android Studio opened
- [ ] Project loaded
- [ ] Gradle sync finished
- [ ] Clean Project done
- [ ] Rebuild Project → BUILD SUCCESSFUL
- [ ] Build APK → APK(s) generated successfully
- [ ] APK file exists in outputs folder
- [ ] APK size ~5-10 MB
- [ ] Ready to install

---

## 📱 After APK Created

**APK Location:**
```
C:\Users\fikriyansyah\Documents\project radi\app\build\outputs\apk\debug\app-debug.apk
```

**Next steps:**
1. Copy to device
2. Install
3. Test all features
4. Share with others

---

## 💡 Tips

### Faster Build
- Use SSD for project
- Increase Gradle memory
- Enable parallel build
- Close other apps

### Check Build Time
- Build panel shows duration
- Typical: 1-3 minutes
- First build: 3-5 minutes

### Build Variants
- Debug: For testing (faster)
- Release: For distribution (slower, optimized)

---

## 🎯 Summary

**Problem:** Gradle wrapper error  
**Solution:** Use Android Studio to build APK  
**Steps:** Clean > Rebuild > Build APK  
**Result:** APK file in outputs folder  
**Time:** 5-10 minutes  

---

**GUNAKAN ANDROID STUDIO UNTUK BUILD APK!**

```
Build > Build Bundle(s) / APK(s) > Build APK(s)
```

**Ini cara paling mudah dan reliable! 🚀**

---

**Status:** ✅ Solution provided  
**Recommended:** Use Android Studio  
**Alternative:** Fix Gradle wrapper (advanced)  

**Good luck! 🎉**
