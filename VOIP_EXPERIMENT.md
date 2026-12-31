# VoIP Call Voice Changer — Experiment

Source eksperimen: https://github.com/SucceedHQ-innovations/voice-changer-android (MIT).

Workflow `.github/workflows/build-voip-apk.yml` mengambil source repo tersebut langsung dari GitHub dan membangun APK release terpisah. Artifact Actions bernama `voip-call-voice-changer-apk`.

APK eksperimen menggunakan applicationId `com.wanzavyra.voipcall` untuk menghindari signature conflict dengan instalasi app `com.voicechanger` yang sudah ada.

Build icon fix menambahkan drawable launcher microphone dan memperbaiki adaptive icon agar logo tidak kosong di home screen.

> **Penting:** source repo #1 menggunakan acoustic coupling: audio hasil ubahan diputar melalui speaker dan ditangkap lagi oleh mikrofon. Ini bukan virtual microphone dan dapat menimbulkan feedback atau hasil yang tidak konsisten pada panggilan WhatsApp/Telegram. APK ini hanya untuk eksperimen, bukan jaminan pengubahan suara panggilan cellular.
