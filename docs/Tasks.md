# Roadmap & Daftar Tugas — PX-Tracker

## Status Fase

| Fase | Judul | Status | Ringkasan |
| :--- | :--- | :--- | :--- |
| Fase 0 | Desain Ulang & Dokumentasi Standar PX | Selesai | 8 papan master FigCraft (`design/px-tracker.figcraft`), ekspor `design/preview.png`, serta seluruh dokumen standar PX Suite. |
| Fase 1 | Fondasi Proyek Android, Tema & Penyimpanan | Selesai | Scaffold Gradle/Compose (`JDK 21`, `arm64-v8a`), `LocalPxColors` (4 tema), `LocalPxStrings` (3 bahasa), `MotionTokens`, `PxTrackerStore` (`schemaVersion = 1`), dan 120Hz senyap. |
| Fase 2 | Navigasi Liquid Glass, Beranda & Aktivitas | Selesai | `HorizontalPager` 4 tab, `LiquidGlassBottomNav` bermorfing, Expressive FAB (tap speed-dial + long-press radial gesture), `HomeScreen`, `ActivityScreen`, filter periode, dan `PrivacyMask`. |
| Fase 3 | Dompet, Apple Wallet Card Stack & Langganan | Selesai | `WalletCardStack` dengan fisika spring, detail kartu, transfer antar-akun, `AddAccountScreen` (22 preset bank/e-wallet/e-money/tunai + warna polos), dan modul Langganan. |
| Fase 4 | Pencatatan Manual, Catat Suara & Slide-to-Save | Selesai | `ManualEntryScreen` dengan quick-add chips & live balance preview, `VoiceAuroraOverlay`, `VoiceTransactionParser`, ekstrak teks struk, dan `VoiceConfirmationSheet` dengan `SlideToSaveButton`. |
| Fase 5 | Laporan Analisis & Grafik Interaktif | Selesai | `AnalyticsScreen` dengan `AnimatedDonutChart` & `AnimatedBarChart`, serta rincian kategori per periode. |
| Fase 6 | Setelan, Cadangan `.pxtracker`, Updater & CI/CD | Selesai | `SettingsScreen`, ekspor/impor `.pxtracker`, `GitHubUpdater`, unit test, workflow `.github/workflows/build.yml`, dan rilis `v1.0.0`. |

## Rencana Berikutnya (v1.1.0+)

1. Integrasi kamera + OCR on-device opsional untuk `Foto Struk` langsung dari kamera.
2. Unggah gambar kustom dari galeri untuk latar kartu di `AddAccountScreen`.
3. Pengingat notifikasi lokal terjadwal H-1 jatuh tempo langganan (`WorkManager`).
4. Anggaran bulanan per kategori (*Budget Limit*) dengan indikator progres di Beranda dan Analisis.
