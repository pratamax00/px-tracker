# Product Requirements Document (PRD) — PX-Tracker

## 1. Latar Belakang

Sebagian besar aplikasi pencatat keuangan pribadi di Android memiliki antarmuka kaku, beriklan, atau lambat saat mencatat pengeluaran harian. **PX-Tracker** hadir sebagai aplikasi pencatat keuangan pribadi *offline-first* di keluarga **PX Suite** yang memadukan identitas visual bersih **PX Suite** (`AMOLED #000000`, 4 tema live, 3 bahasa live) dengan tata letak dan kehalusan animasi **Material 3 Expressive + Apple Liquid Glass** agar pencatatan transaksi terasa instan dan menyenangkan di layar 120Hz/144Hz.

## 2. Target Pengguna

- Pengguna Android yang mencatat pemasukan, pengeluaran, saldo multi-rekening (Bank, E-Wallet, Kartu Elektronik, Tunai), serta tagihan langganan rutin.
- Pengguna yang menginginkan privasi penuh (penyimpanan lokal, *privacy mask* saldo `Rp ••••••`, ekspor cadangan `.pxtracker`) tanpa wajib mendaftar akun cloud.
- Pengguna ekosistem **PX Suite** yang menginginkan konsistensi tema, bahasa, dan pembaruan in-app GitHub Releases.

## 3. Ruang Lingkup Produk (MVP v1.0)

| Modul | Cakupan Fungsional |
| :--- | :--- |
| Beranda (Home) | Header filter periode (`Semua Periode` / bulanan), tombol Setelan & Notifikasi, Total Saldo dengan *privacy mask*, kartu ringkasan `Pemasukan` & `Pengeluaran`, daftar transaksi terbaru terkelompok per tanggal, dan *bottom sheet* detail (`Edit` / `Hapus`). |
| Dompet & Kartu | Header saldo + tombol sembunyikan saldo, Transfer antar-akun, dan Tambah (`Kartu atau rekening` / `Langganan`); strip horizontal **Langganan** + layar detail (`Tandai dibayar`, `Ubah`, riwayat pembayaran); tumpukan **Kartu** gaya Apple Wallet + layar detail kartu; layar **Tambah Akun Baru** (Bank, E-Wallet, Kartu Elektronik, Tunai) dengan pratinjau kartu *live* dan pemilih desain kartu. |
| Aktivitas | Pencarian transaksi real-time, filter periode, ringkasan Pengeluaran & Pemasukan, dan daftar lengkap transaksi per tanggal. |
| Laporan Analisis | Filter periode, tab ringkasan Pengeluaran & Pemasukan, kartu **Per kategori** dengan pengalih grafik *Donut Chart* / *Bar Chart*, serta rincian kategori (persentase, jumlah transaksi, nominal, bilah proporsi). |
| Input Transaksi Multi-Modal | **Input Manual** (segmented `Pengeluaran`/`Pemasukan`, nominal besar, *quick-add chips* `+10rb`/`+20rb`/`+50rb`/`+100rb`, pratinjau sisa saldo *live* `Jadi Rp ...`, kategori, judul wajib, tanggal/jam, opsional item/lokasi/catatan); **Catat Suara** (*aurora waveform*, transkripsi real-time, parser lokal ke *bottom sheet* **Konfirmasi Transaksi** dengan tombol geser *slide-to-save*); **Foto Struk** (OCR struk — fase lanjutan atau integrasi ML Kit on-device, perlu konfirmasi). |
| Setelan & Standar PX | 4 Tema Live (`AMOLED`, `DARK`, `LIGHT`, `SYSTEM`), 3 Bahasa Live (`id`, `en`, `zh`), ekspor/impor cadangan `.pxtracker`, serta In-App Updater GitHub Releases. |

## 4. Spesifikasi Tata Letak & Animasi (Paritas Referensi M3 Expressive × Liquid Glass)

Tata letak seluruh layar dan seluruh perilaku animasi wajib mengikuti referensi desain (`design/px-tracker.figcraft`):

| Komponen / Interaksi | Perilaku Visual & Fisika Gerak |
| :--- | :--- |
| Floating Liquid Glass Bottom Bar | Kapsul melayang transparan (`#18181BE8` pada AMOLED) dengan tepi spekular tipis (`#FFFFFF26`) dan *backdrop blur* (Android 12+ `RenderEffect`, fallback permukaan translucent rapi pada Android 8–11). Indikator pil aktif (`#FFFFFF` di AMOLED) bermorfing mulus mengikuti progress geseran `HorizontalPager` antar 4 tab (`Beranda`, `Kartu`, `Aktivitas`, `Analisis`). |
| Expressive FAB `+` (Dwifungsi) | Terpisah di kanan bawah sejajar dengan bottom bar. **Tap singkat**: FAB berputar menjadi `×`, layar meredup (*scrim*), dan 3 chip *speed-dial* (`Catat Suara`, `Foto Struk`, `Input Manual`) muncul berjenjang (*staggered spring*). **Long-press + geser**: memunculkan 3 tombol bulat radial di sekitar FAB dengan tooltip `"Geser untuk memilih"`, umpan balik haptik saat kursor memasuki target, dan langsung membuka mode terpilih saat jari dilepas. |
| Apple Wallet Card Stack | Kartu ditumpuk vertikal dengan *overlap* terukur dan bayangan elevasi halus. Tarikan ke bawah (*overscroll*) merenggangkan jarak kartu dengan fisika *spring*; ketukan pada kartu mengangkat kartu terpilih ke layar detail (*shared-element transition*) beserta daftar transaksi khusus akun tersebut dan tombol `Transfer` / `Ubah`. |
| Dropdown Filter Periode | Pil `Semua Periode ▾` membuka menu mengambang *frosted glass* di tengah atas dengan *spring scale + fade* dan sorotan pil aktif saat memilih bulan (`Maret 2026`, `April 2026`, dst.). |
| Voice Glow Waveform & Confirmation Sheet | Saat `Catat Suara` aktif, bagian atas layar menampilkan gelombang cahaya *aurora* berlapis yang bereaksi terhadap amplitudo mikrofon secara real-time, diikuti teks status `"Mendengarkan suara Anda..."` dan transkrip live. Setelah selesai, muncul indikator centang lalu *bottom sheet* **Konfirmasi Transaksi** naik dengan *spring*. Di bagian bawah terdapat track **Slide-to-Save** (`>> Geser untuk simpan`) yang memicu haptik dan menyimpan transaksi saat digeser penuh ke kanan, serta tombol edit di sebelahnya. |
| Input Manual & Live Balance Preview | Saat pengguna mengetik nominal atau mengetuk chip `+10rb`/`+20rb`/`+50rb`/`+100rb`, teks nominal beranimasi skala halus dan sub-label pada kartu Sumber Dana langsung memperbarui estimasi saldo akhir (`Jadi Rp 4.765.000`) secara *real-time*. |
| Donut & Bar Chart Transition | Pengalih tab `Pengeluaran` / `Pemasukan` dan pengalih `Bar` / `Donut` menganimasikan *sweep angle* segmen donut serta lebar bilah proporsi kategori dengan kurva *spring* cepat (120Hz). |
| Privacy Mask (`Rp ••••••`) | Tombol sembunyikan saldo menukar angka nominal dan `Rp ••••••` secara serentak pada Beranda, Dompet, Langganan, dan Kartu dengan transisi *crossfade* ringan. |

## 5. Batasan & Hal yang Perlu Konfirmasi

- **Engine OCR Foto Struk**: perlu konfirmasi apakah menggunakan Google ML Kit Text Recognition on-device (offline, menambah ukuran APK) atau disiapkan sebagai fase lanjutan setelah v1.0.
- **Engine Speech-to-Text**: default direncanakan memakai Android `SpeechRecognizer` bawaan perangkat agar ukuran APK tetap kecil; perlu konfirmasi jika dibutuhkan integrasi LLM/API eksternal untuk parsing suara kompleks.
- **Target API & Minimum SDK**: mengikuti standar PX Suite (Android 8.0 / API 26 s.d. Android 16 / API 36, ABI `arm64-v8a`).

## 6. Kriteria Selesai v1.0

1. Seluruh 4 tab utama, tumpukan kartu Apple Wallet, input manual, catat suara + slide-to-save, langganan, dan laporan analisis berjalan lancar pada 120Hz tanpa *frame drop* berat.
2. Seluruh 4 tema live (`AMOLED`, `DARK`, `LIGHT`, `SYSTEM`) dan 3 bahasa live (`id`, `en`, `zh`) berganti instan tanpa restart.
3. Unit test domain (saldo, transfer, parser suara, serializer `PxTrackerStore`) lulus di CI GitHub Actions.
4. APK Release `arm64-v8a` ter-minify dengan R8, ditandatangani keystore permanen, dan tersedia via GitHub Releases.
