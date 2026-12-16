# AGENTS.md — Panduan Kerja PX-Tracker

Dokumen ini mengatur aturan kerja, invarian teknis, standar desain, dan batas arsitektur saat memodifikasi repositori `px-tracker`.

## Invarian Wajib

1. **Stack Baku**: Kotlin + Jetpack Compose + Material 3 + Kotlin Coroutines (`JDK 21`, `Gradle 8.11.1+`, `arm64-v8a`, `isMinifyEnabled = true`, `isShrinkResources = true`).
2. **Tanpa `material-icons-extended`**: gunakan `material-icons-core` dan tambahkan ikon kustom sebagai `ImageVector` inline ringan di `ui/components/PxIcons.kt`.
3. **Tema & Branding PX**: default tema adalah `AMOLED` (`#000000`), mendukung 4 mode (`AMOLED`, `DARK`, `LIGHT`, `SYSTEM`) via `LocalPxColors`, 3 bahasa (`id`, `en`, `zh`) via `LocalPxStrings`, logo 1:1 `PX TRACKER`, dan 120Hz/144Hz senyap di `MainActivity.kt` tanpa badge teks `120Hz`.
4. **Paritas Layout & Animasi Referensi**: seluruh tata letak layar dan bahasa gerak wajib mengikuti spesifikasi **Material 3 Expressive + Apple Liquid Glass** pada `docs/PRD.md` dan `design/px-tracker.figcraft` (Floating Liquid Glass Bottom Bar + swipe pager, FAB tap speed-dial & long-press radial gesture, Apple Wallet card stack spring, Voice Aurora Waveform, Slide-to-Save confirmation sheet, dan live balance preview).
5. **Offline-First & Penyimpanan Berversi**: seluruh data keuangan disimpan lokal pada `PxTrackerStore` (`schemaVersion = 1`) dengan pembacaan defensif (`opt*`) agar migrasi lintas versi selalu aman.
6. **Snackbar Instan**: selalu panggil `snackbarHostState.currentSnackbarData?.dismiss()` sebelum `showSnackbar()`.
7. **Sinkronisasi Wajib FigCraft**: setiap perubahan UI di kode Compose wajib disinkronkan ke `design/px-tracker.figcraft`, diverifikasi lewat screenshot, dan diekspor ke `design/preview.png`.
8. **Keystore Permanen, OTA & `.gitignore`**: jangan pernah mengganti, menghapus, atau mem-commit `*.jks`, `*.keystore`, `*.p12`, `keystore.properties`, maupun folder `design/reff/` ke Git. Sebelum tag rilis `v*`, pastikan 4 GitHub Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASS`, `KEY_ALIAS`, `KEY_PASS`) terpasang; CI wajib gagal cepat pada tag `v*` jika `KEYSTORE_BASE64` kosong agar update OTA tidak pernah rusak.

## Peta Kode Target

| Jalur | Tanggung Jawab |
| :--- | :--- |
| `MainActivity.kt` | Edge-to-edge, kunci refresh rate tertinggi, pembersihan cache APK update |
| `data/TrackerModels.kt` | Model immutable untuk Akun/Kartu, Transaksi, Kategori, dan Langganan |
| `data/PxTrackerStore.kt` | Penyimpanan JSON berversi (`schemaVersion = 1`), backup/restore `.pxtracker` |
| `core/Formatters.kt` | Format Rupiah, privacy mask (`Rp ••••••`), pengelompokan tanggal Indonesia |
| `core/VoiceTransactionParser.kt` | Parser lokal teks suara (`"SPBU 5000"`, dll.) ke draf transaksi terstruktur |
| `core/updater/GitHubUpdater.kt` | Cek rilis `pratamax00/px-tracker`, unduh APK, luncurkan `FileProvider` |
| `ui/PxTrackerApp.kt` | Root pager 4 tab, Floating Liquid Glass Nav, Expressive FAB (tap & radial hold) |
| `ui/screens/*` | `HomeScreen`, `WalletScreen`, `ActivityScreen`, `AnalyticsScreen`, `ManualEntryScreen`, `AddAccountScreen`, `SettingsScreen` |
| `ui/components/*` | `PxIcons`, `LiquidGlassSurface`, `WalletCardStack`, `VoiceAuroraOverlay`, `SlideToSaveButton`, `TransactionSheets`, `DonutChartCanvas` |
| `ui/theme/*` | `Theme.kt` (`LocalPxColors`), `Strings.kt` (`LocalPxStrings`), `MotionTokens.kt` |

## Larangan Agent

- Jangan mengorbankan kehalusan animasi 120Hz dengan alokasi objek berulang di dalam loop `Canvas` atau recomposition tak terkontrol pada `HorizontalPager` / `WalletCardStack`.
- Jangan menambahkan library jaringan atau JSON berat selama penyimpanan lokal `org.json` dan `HttpURLConnection` (untuk updater) mencukupi.
- Jangan menulis emoji atau basa-basi di berkas dokumentasi.
- Jangan mem-commit berkas video/aset referensi di `design/reff/`.
