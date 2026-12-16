# Changelog — PX-Tracker

Seluruh perubahan penting pada repositori `px-tracker` dicatat pada berkas ini. Rilis terbaru berada di paling atas.

## [v1.0.2] — 2026-12-16

- **Keystore Permanen & Guard Anti-Gagal OTA:** Memasang keystore rilis permanen (`KEYSTORE_BASE64` di GitHub Secrets) dan menambahkan fail-fast guard pada `.github/workflows/build.yml` agar tag rilis `v*` tidak pernah ditandatangani dengan sertifikat sementara, sehingga seluruh pembaruan OTA dari `v1.0.2` ke versi berikutnya selalu berjalan mulus secara *in-place*.

## [v1.0.1] — 2026-12-16

- **Interaktivitas Penuh & Umpan Balik Taktil (`bounceClick`):** Seluruh kartu, pil filter, dan tombol kini memiliki efek *spring press-scale* + haptik halus 120Hz serta animasi tata letak item (`animateItem`).
- **Beranda, Dompet, Aktivitas & Analisis Lebih Dinamis:** Kartu `Pemasukan`/`Pengeluaran` di Beranda membuka Analisis langsung pada tab terkait; ikon Lonceng membuka sheet **Pengingat & Langganan** (dengan tombol `Bayar` instan); grup tanggal bisa dilipat/dibuka; Dompet memiliki tombol `Perluas`/`Tumpuk` tumpukan kartu dan kartu `+ Tambah` langganan; Aktivitas mendukung filter langsung lewat kartu ringkasan dan pil akun; rincian kategori di Analisis bisa diketuk untuk membuka daftar transaksi secara inline.
- **Input Manual, Konfirmasi Suara & Ubah Langganan:** Tanggal & jam di Catat Manual kini membuka `DatePickerDialog` dan `TimePickerDialog` native, ditambah fitur `Tambah item` dinamis; `Sumber Dana` & `Kategori` di *bottom sheet* Konfirmasi Suara bisa diganti langsung sebelum *Slide-to-Save*; serta tombol `Ubah` langganan aktif di layar Detail Langganan.

## [v1.0.0] — 2026-12-15

- **Rilis Perdana PX-Tracker (M3 Expressive × Apple Liquid Glass):** Aplikasi Android pencatat keuangan pribadi *offline-first* (`Kotlin` + `Jetpack Compose`, `arm64-v8a` + R8) dengan 4 tema live (`AMOLED #000000`, `Dark`, `Light`, `System`), 3 bahasa live (`id`, `en`, `zh`), logo 1:1 `PX TRACKER`, dan kunci refresh rate 120Hz/144Hz senyap.
- **Navigasi Liquid Glass & Expressive Dual-Mode FAB:** `HorizontalPager` 4 tab (`Beranda`, `Kartu`, `Aktivitas`, `Analisis`) dengan pil aktif bermorfing mengikuti geseran layar, serta FAB `+` dwifungsi (*tap* speed-dial chips dan *long-press + geser* radial menu berhaptik).
- **Dompet Apple Wallet Stack & Langganan:** Tumpukan kartu visual 22 preset Bank/E-Wallet/E-Money/Tunai dengan tarikan pegas, detail kartu, transfer antar-akun, kustomisasi desain kartu, serta pelacak langganan dengan aksi `Tandai dibayar` dan riwayat pembayaran.
- **Pencatatan Multi-Modal & Laporan Analisis:** Input Manual dengan *quick-add chips* dan *live balance preview* (`Jadi Rp ...`), Catat Suara dengan *Aurora Waveform* & *Slide-to-Save* (`>> Geser untuk simpan`), ekstrak cepat teks struk, grafik Donat & Batang beranimasi, cadangan `.pxtracker`, serta In-App Updater GitHub Releases.
