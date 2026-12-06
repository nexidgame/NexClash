# Nex Clash

Clash for Android yang diperbarui (package `com.nex.clash`), mendukung Android 11 – 16.

## Build via GitHub Actions
1. Upload seluruh isi folder ini ke repo GitHub (branch `main`).
2. Buka tab **Actions → Build Nex Clash → Run workflow**.
3. Hasil APK ada di Artifacts dan di Releases (arm64-v8a, armeabi-v7a, universal).

Opsional (agar APK bisa di-update antar build) tambahkan secrets:
`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

Core Clash (Go) diambil otomatis oleh workflow dari `Kr328/clash`.
Berdasarkan Clash for Android (GPL-3.0), lihat LICENSE.
