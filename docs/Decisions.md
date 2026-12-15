# Architecture Decision Records (ADR) — PX-Tracker

## ADR-001: Tema PX Suite Dipadukan dengan Layout & Motion Referensi (M3 Expressive × Liquid Glass)

- **Konteks**: PX-Tracker adalah bagian dari ekosistem PX Suite yang memiliki standar palet `AMOLED #000000`, 4 tema live, dan logo 1:1, namun pengguna menginginkan tata letak, interaksi kartu, dan animasi persis seperti video referensi (*Material 3 Expressive + Apple Liquid Glass*).
- **Keputusan**: Menggunakan palet warna, tipografi, dan branding **PX Suite** sebagai fondasi token (`LocalPxColors`), sementara tata letak 4 tab, *floating liquid glass navbar*, FAB dwifungsi (*tap* + *long-press radial*), *Apple Wallet card stack*, *voice aurora wave*, dan *slide-to-save* diadopsi penuh dari referensi.
- **Konsekuensi**: Aplikasi tetap terasa satu keluarga dengan `PX-Files`, `PX-Player`, dan `PX-Ledger`, sekaligus memiliki rasa gerak dan keinteraktifan kelas atas pada layar 120Hz.

## ADR-002: Penyimpanan Offline-First JSON Berversi (`schemaVersion = 1`)

- **Konteks**: Aplikasi pencatat keuangan pribadi harus merespons instan tanpa menunggu jaringan dan menjaga privasi data pengguna di perangkat.
- **Keputusan**: Menyimpan seluruh data akun, transaksi, kategori, dan langganan secara lokal pada berkas JSON berversi (`PxTrackerStore`, `schemaVersion = 1`) menggunakan `org.json` bawaan Android dengan penulisan atomik, serta fitur ekspor/impor `.pxtracker`.
- **Konsekuensi**: Ukuran APK tetap sangat kecil (tanpa overhead Room/KSP/Gson), startup instan, dan migrasi versi aman lewat pembacaan defensif `opt*`. Jika jumlah transaksi di masa depan melebihi puluhan ribu baris, migrasi ke SQLite lokal dapat dilakukan melalui kenaikan `schemaVersion`.

## ADR-003: Grafik & Efek Visual Berbasis Compose `Canvas` + `RenderEffect` Native

- **Konteks**: Library chart dan blur pihak ketiga sering membengkakkan ukuran APK dan sulit disinkronkan dengan animasi *spring* 120Hz.
- **Keputusan**: Membangun `DonutChartCanvas`, `BarChartCanvas`, `WalletCardStack`, dan `VoiceAuroraOverlay` langsung di atas Compose `Canvas` dan API native Android (`RenderEffect` / AGSL pada Android 12+/13+ dengan fallback halus untuk Android 8–11).
- **Konsekuensi**: Kontrol penuh atas fisika animasi, nol dependensi UI pihak ketiga, dan ukuran APK tetap ringan.

## ADR-004: Input Suara Menggunakan Android `SpeechRecognizer` + Parser Lokal

- **Konteks**: Fitur `Catat Suara` pada referensi memproses ucapan singkat seperti `"SPBU 5000"` dengan sangat cepat menuju *bottom sheet* konfirmasi.
- **Keputusan**: Menggunakan `SpeechRecognizer` bawaan Android (mode `id-ID` / mengikuti bahasa aktif) dipadukan dengan `VoiceTransactionParser` deterministik lokal untuk mengekstrak nominal, judul, dan kategori secara instan tanpa biaya API.
- **Konsekuensi**: Latensi rendah dan gratis. Akurasi bergantung pada layanan pengenalan suara bawaan perangkat; dukungan parsing lanjutan berbasis AI opsional tetap terbuka di fase mendatang (perlu konfirmasi).

## ADR-005: Transaksi Transfer Terpisah dari Metrik Pemasukan/Pengeluaran

- **Konteks**: Pengguna memindahkan saldo antar kartu (mis. dari `BCA` ke `GoPay`) melalui tombol `Transfer` di halaman Dompet dan detail kartu.
- **Keputusan**: Memodelkan transfer sebagai tipe transaksi `TRANSFER` tersendiri yang mengurangi saldo akun sumber dan menambah saldo akun tujuan tanpa menambah total `Pemasukan` maupun `Pengeluaran` pada ringkasan Beranda dan Laporan Analisis.
- **Konsekuensi**: Laporan pengeluaran bulanan tetap akurat dan tidak terdistorsi oleh perpindahan dana internal.

## ADR-006: Tanpa `material-icons-extended` & R8 Penuh (`arm64-v8a`)

- **Konteks**: Mengikuti standar engineering Android PX Suite agar APK tetap ringkas dan cepat dipasang.
- **Keputusan**: Mengunci ABI release ke `arm64-v8a`, mengaktifkan `isMinifyEnabled = true` dan `isShrinkResources = true`, serta mendefinisikan ikon tambahan secara inline di `PxIcons.kt`.
- **Konsekuensi**: Ukuran APK terjaga ringan dan waktu build CI singkat.
