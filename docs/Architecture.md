# Arsitektur — PX-Tracker

Dokumen ini menjelaskan batas lapisan, arsitektur gerak (*motion*) Compose, dan peta file target aplikasi **PX-Tracker**. Status saat ini berada pada **Fase 0 (Desain & Spesifikasi)**; jalur kode `.kt` di bawah merupakan cetak biru implementasi Fase 1–6.

## 1. Diagram Lapisan

```text
+-------------------------------------------------------------------+
|                        UI Layer (Compose)                         |
|  PxTrackerApp (4-Tab HorizontalPager + LiquidGlassNav + RadialFAB)|
|  Screens: Home | Wallet | Activity | Analytics | Manual | Account |
|  Motion & Glass: LiquidGlassSurface | WalletCardStack | Aurora    |
+---------------------------------+---------------------------------+
                                  | StateFlow / Callbacks
+---------------------------------v---------------------------------+
|                      Domain & Core Layer                          |
|  TrackerViewModel / StateReducer | Formatters | PrivacyMask       |
|  VoiceTransactionParser | SubscriptionScheduler | GitHubUpdater   |
+---------------------------------+---------------------------------+
                                  | Read / Atomic Write
+---------------------------------v---------------------------------+
|                       Data & Storage Layer                        |
|  PxTrackerStore (JSON schemaVersion = 1, Backup/Restore .pxtracker)|
|  Android SpeechRecognizer | Local FileProvider (APK & Card Image) |
+-------------------------------------------------------------------+
```

## 2. Arsitektur Motion (Material 3 Expressive × Apple Liquid Glass)

Agar seluruh animasi konsisten di 120Hz/144Hz tanpa *jank*, seluruh komponen gerak berbagi token fisika terpusat di `ui/theme/MotionTokens.kt`:

| Token | Nilai Target | Penggunaan |
| :--- | :--- | :--- |
| `SpringExpressive` | `spring(dampingRatio = 0.72f, stiffness = 420f)` | Indikator pil aktif bottom nav, tombol segmented, ekspansi chip FAB, dan perpindahan tab. |
| `SpringWalletStack` | `spring(dampingRatio = 0.78f, stiffness = 360f)` | Tarikan pegas tumpukan kartu Apple Wallet dan transisi kartu naik ke layar detail. |
| `SpringSheet` | `spring(dampingRatio = 0.82f, stiffness = 380f)` | Muncul/tutup *bottom sheet* Konfirmasi Transaksi, Detail Transaksi, dan Tambah Akun/Langganan. |
| `LiquidGlassSurface` | `RenderEffect.createBlurEffect` (API 31+) + translucent fill + 1dp specular border (`#FFFFFF26`) | Bottom nav mengambang, pil periode, tombol bulat kaca, dan *bottom sheet* konfirmasi. |
| `VoiceAuroraOverlay` | `Canvas` / AGSL `RuntimeShader` (API 33+, fallback multi-path cubic Bezier di API 26–32) | Gelombang cahaya tepi atas saat `Catat Suara` aktif, digerakkan oleh RMS amplitudo mikrofon. |

## 3. Alur Data Inti

1. **Pencatatan Transaksi (Manual / Suara)**: input menghasilkan `TransactionDraft` -> validasi nominal & akun -> `PxTrackerStore.addTransaction()` memperbarui daftar transaksi dan menghitung ulang saldo akun secara atomik -> UI diperbarui instan via `StateFlow`.
2. **Transfer Antar-Akun**: membuat pasangan mutasi terhubung (`TRANSFER_OUT` pada akun sumber, `TRANSFER_IN` pada akun tujuan) dengan biaya admin opsional agar total saldo konsisten dan tidak menggandakan metrik Pemasukan/Pengeluaran.
3. **Privacy Mask**: flag `isBalanceHidden` disimpan di preferensi lokal dan dibaca reaktif oleh seluruh layar melalui `CompositionLocal` atau `UiState`.

## 4. Peta File `.kt` (Cetak Biru Fase 1–6)

| Paket / File | Tanggung Jawab |
| :--- | :--- |
| `com.pratamax.pxtracker/MainActivity.kt` | Edge-to-edge, kunci refresh rate tertinggi senyap, pembersihan cache APK update |
| `data/TrackerModels.kt` | Entitas `Account`, `Transaction`, `Category`, `Subscription`, `TrackerBackup` |
| `data/PxTrackerStore.kt` | Baca/tulis JSON berversi (`schemaVersion = 1`) dengan penulisan atomik (`tmp` -> rename) |
| `core/Formatters.kt` | Format Rupiah Indonesia, *privacy mask*, label tanggal (`Hari ini`, `Kemarin`) |
| `core/VoiceTransactionParser.kt` | Ekstraksi nominal (`5rb`, `5000`, `25 ribu`), judul, tipe, dan tebakan kategori dari teks suara |
| `core/updater/GitHubUpdater.kt` | Cek rilis `pratamax00/px-tracker`, unduh APK, luncurkan installer via `FileProvider` |
| `ui/PxTrackerApp.kt` | Root scaffold, `HorizontalPager` 4 tab, `LiquidGlassBottomNav`, dan `ExpressiveFab` |
| `ui/components/LiquidGlassSurface.kt` | Primitif permukaan kaca buram + border spekular adaptif terhadap 4 tema PX |
| `ui/components/WalletCardStack.kt` | Tumpukan kartu gaya Apple Wallet dengan gestur tarik dan animasi elevasi |
| `ui/components/VoiceAuroraOverlay.kt` | Overlay gelombang *aurora* tepi atas dan pemantauan amplitudo suara |
| `ui/components/SlideToSaveButton.kt` | Tombol geser `>> Geser untuk simpan` dengan haptik dan *snap-back spring* |
| `ui/components/DonutChartCanvas.kt` | Grafik Donat & Batang ringan berbasis Compose `Canvas` tanpa library chart eksternal |
| `ui/components/PxIcons.kt` | Ikon `ImageVector` inline ringan (tanpa `material-icons-extended`) |
| `ui/theme/Theme.kt` | `LocalPxColors` (`AMOLED`, `DARK`, `LIGHT`, `SYSTEM`) |
| `ui/theme/Strings.kt` | `LocalPxStrings` (`id`, `en`, `zh`) |
| `ui/theme/MotionTokens.kt` | Konstanta *spring* dan durasi animasi terpusat |
