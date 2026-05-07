# Panduan Build Savera Mobile App - Fix Dependency Issue

## Masalah yang Terjadi

Project ini menggunakan `GBDaoGenerator` yang memerlukan library `greendao-generator`. Library ini tidak tersedia di public Maven repositories dan Jitpack tidak bisa build dari commit hash yang spesifik.

## Status Setup Saat Ini

✅ Java SDK 21 - Terdeteksi dan dikonfigurasi  
✅ Android SDK - Ditemukan di `C:\Users\alfian.yustianda\AppData\Local\Android\Sdk`  
✅ Git Repository - Diinisialisasi  
✅ local.properties - Dikonfigurasi dengan Android SDK path  
❌ GBDaoGenerator dependency - **Belum resolved**

## Solusi Workaround

### Opsi 1: Build dengan Pre-compiled GreenDAO Generator

1. **Download greendao-generator JAR secara manual:**
   
   Download dari salah satu sumber ini:
   - https://github.com/greenrobot/greenDAO-generator/releases
   - https://central.sonatype.com/artifact/de.greenrobot/greendao-generator
   
   File yang diperlukan: `greendao-generator-1.3.3.jar` atau versi terbaru

2. **Tempatkan JAR di folder project:**
   ```
   d:\savera-mobile-dev-zanur\GBDaoGenerator\libs\greendao-generator.jar
   ```

3. **Edit `GBDaoGenerator\build.gradle`:**
   ```gradle
   dependencies {
       implementation fileTree(dir: 'libs', include: ['*.jar'])
   }
   ```

4. **Build project:**
   ```powershell
   $env:JAVA_HOME = 'C:\Program Files\Microsoft\jdk-21.0.9.10-hotspot'
   cd d:\savera-mobile-dev-zanur
   .\gradlew.bat assembleMainlineDebug
   ```

### Opsi 2: Setup dengan Android Studio

1. **Buka project di Android Studio**
2. Android Studio akan otomatis handle dependency resolution
3. Sync Gradle files
4. Build APK dari menu: Build → Build Bundle(s) / APK(s) → Build APK(s)

## Install APK ke HP

Setelah berhasil build, APK akan ada di:
```
d:\savera-mobile-dev-zanur\app\build\outputs\apk\mainline\debug\app-mainline-debug.apk
```

**Install ke HP:**

1. **Enable USB Debugging di HP:**
   - Buka Settings → About Phone
   - Tap "Build Number" 7 kali
   - Kembali → Developer Options → Enable "USB Debugging"

2. **Connect HP via USB**

3. **Install dengan ADB:**
   ```powershell
   adb install "d:\savera-mobile-dev-zanur\app\build\outputs\apk\mainline\debug\app-mainline-debug.apk"
   ```

## Troubleshooting

### Error: greendao-generator not found
- Download JAR manually (Opsi 1)
- Atau gunakan Android Studio (Opsi 3)

### Error: Device not found (adb)
- Enable USB Debugging di HP
- Install ADB tools: `choco install adb` atau download dari Android SDK

### Build success tapi APK tidak ada
- Check folder: `app\build\outputs\apk\`
- Try build variant lain: `assembleMainlineRelease`

## Contact/Resources

- GreenDAO GitHub: https://github.com/greenrobot/greenDAO
- Android Developer Guide: https://developer.android.com/studio/build/building-cmdline

---
**Generated:** 2026-01-03
**Project:** Savera Mobile
