# Voice Changer Project

APK Android real-time voice changer berbasis **Kotlin + Jetpack Compose**, dengan DSP suara real-time dan fitur rekam/share voice note.

Source proyek ini berdasarkan:
https://github.com/darshilsingh37-commits/ddvoicechanger-android

## Build APK di GitHub Actions

Workflow tersedia di `.github/workflows/build-apk.yml` dan otomatis berjalan saat push ke branch `main`/`master`, atau bisa dijalankan manual melalui **Actions → Build debug APK → Run workflow**.

Setelah build berhasil:

1. Buka tab **Actions** di repository ini.
2. Buka run build yang berhasil.
3. Download artifact **ddvoicechanger-debug-apk**.
4. Ekstrak ZIP dan install file `app-debug.apk` di HP Android.

APK yang dihasilkan adalah **debug APK** untuk testing, bukan release APK untuk Play Store.

> Jika instalasi bentrok dengan APK asli karena package name sama, uninstall versi lama terlebih dahulu. Gunakan headset saat memakai mode real-time untuk menghindari feedback.
