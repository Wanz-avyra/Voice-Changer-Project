# Voice Changer Project

APK Android real-time voice changer berbasis **Kotlin + Jetpack Compose**, dengan DSP suara real-time dan fitur rekam/share voice note.

Tampilan baru bergaya **iOS + Liquid Glass**: kartu translucent, border highlight, segmented control, tombol pill, dan slider/toggle ala iOS.

Preset real-time tersedia untuk **CWE (cewe), CWO (cowok), Robot, Alien, Monster, Echo**, serta preset studio lainnya. Robot memakai ring modulation + bitcrush, sedangkan Echo memakai delay feedback.

> Panggilan cellular biasa tidak dapat diubah oleh aplikasi ini pada Android tanpa root. Gunakan mic → headset untuk monitoring real-time, rekam voice note, atau integrasikan engine ke aplikasi VoIP yang mendukung virtual microphone.

Source proyek ini berdasarkan:
https://github.com/darshilsingh37-commits/ddvoicechanger-android

## Build release APK di GitHub Actions

Workflow tersedia di `.github/workflows/build-apk.yml` dan otomatis berjalan saat push ke branch `main`/`master`, atau bisa dijalankan manual melalui **Actions → Build release APK → Run workflow**.

Setelah build berhasil:

1. Buka tab **Actions** di repository ini.
2. Buka run build yang berhasil.
3. Download artifact **ddvoicechanger-release-apk**.
4. Ekstrak ZIP dan install file `app-release.apk` di HP Android.

> Release ini di-sign dengan key sementara di GitHub Actions untuk testing. Karena key berubah pada tiap build, uninstall versi sebelumnya sebelum install build baru. Untuk distribusi atau Play Store, siapkan keystore release sendiri dan simpan sebagai GitHub secret.

> Jika instalasi bentrok dengan APK asli karena package name sama, uninstall versi lama terlebih dahulu. Gunakan headset saat memakai mode real-time untuk menghindari feedback.
