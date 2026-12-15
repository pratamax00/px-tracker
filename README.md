# PX-Tracker

Aplikasi **Android Personal Finance, Wallet Stack, Subscription Tracker, dan Expense Analytics** open-source dari keluarga **PX Suite** yang ringan (`arm64-v8a` + R8), menggabungkan **tema standar PX** (**4 tema live**: `AMOLED #000000`, `Dark`, `Light`, `System`; **3 bahasa live**: `Indonesia`, `English`, `中文`) dengan tata letak dan bahasa gerak **Material 3 Expressive + Apple Liquid Glass** pada layar **120Hz/144Hz**. Dibangun dengan **Kotlin** + **Jetpack Compose** tanpa ketergantungan backend wajib (*offline-first*).

![PX-Tracker UI Preview](./design/preview.png)

## Dokumentasi

| Dokumen | Isi |
| :--- | :--- |
| [docs/PRD.md](./docs/PRD.md) | Latar belakang, target pengguna, ruang lingkup MVP, spesifikasi animasi referensi, dan kriteria v1.0 |
| [docs/Tasks.md](./docs/Tasks.md) | Riwayat fase pengerjaan, tonggak rilis, dan rencana pengembangan bertahap |
| [docs/Architecture.md](./docs/Architecture.md) | Diagram lapisan ASCII, arsitektur Motion/Liquid Glass Compose, dan peta file `.kt` |
| [docs/Decisions.md](./docs/Decisions.md) | Architecture Decision Records (`ADR-001` s.d. `ADR-006`) |
| [docs/Domain-Rules.md](./docs/Domain-Rules.md) | Aturan saldo, transfer antar-akun, siklus langganan, privacy mask, dan parser input suara |
| [docs/Data-Storage.md](./docs/Data-Storage.md) | Lokasi penyimpanan `PxTrackerStore`, skema `schemaVersion = 1`, dan cadangan `.pxtracker` |
| [docs/Glossary.md](./docs/Glossary.md) | Daftar istilah teknis dan domain PX-Tracker |
| [AGENTS.md](./AGENTS.md) | Aturan kerja, invarian wajib, standar logo 1:1 PX Product, dan alur rilis |

---

## Fitur Utama

- **Beranda & Ringkasan Keuangan Real-Time**
  - Filter periode interaktif (`Semua Periode` maupun per bulan), *privacy mask* saldo (`Rp ••••••`), ringkasan Pemasukan dan Pengeluaran, serta daftar transaksi harian dengan *bottom sheet* detail (`Edit` / `Hapus`).
- **Dompet & Kartu (Apple Wallet–Style Stack)**
  - Tumpukan kartu visual (*Bank*, *E-Wallet*, *Kartu Elektronik/E-Money*, dan *Tunai*) dengan animasi *spring* tarik/gulir dan *shared-element lift* menuju detail kartu, transfer antar-akun, serta kustomisasi desain kartu (preset bank/e-wallet Indonesia, warna polos, atau unggah gambar).
  - Strip horizontal **Langganan** (Netflix, YouTube Premium, Spotify, dll.) lengkap dengan tanggal jatuh tempo, aksi `Tandai dibayar`, dan riwayat pembayaran.
- **Pencatatan Transaksi Multi-Modal**
  - **Catat Suara**: gelombang *aurora waveform* di tepi atas layar, transkripsi real-time, ekstraksi otomatis judul/nominal/kategori, dan *bottom sheet* **Konfirmasi Transaksi** dengan tombol geser *slide-to-save* (`>> Geser untuk simpan`).
  - **Foto Struk**: pemindaian struk belanja otomatis (*OCR*) menuju layar konfirmasi transaksi.
  - **Input Manual**: tombol *quick-add* (`+10rb`, `+20rb`, `+50rb`, `+100rb`), pratinjau sisa saldo secara *live* (`Jadi Rp ...`), serta kolom opsional item, lokasi, dan catatan.
- **Aktivitas & Laporan Analisis**
  - Pencarian instan, filter periode, dan daftar transaksi terkelompok per tanggal.
  - Grafik **Per kategori** dengan pengalih tampilan *Donut Chart* dan *Bar Chart*, lengkap dengan persentase, jumlah transaksi, dan bilah proporsi.
- **Antarmuka Material 3 Expressive × Apple Liquid Glass**
  - *Floating Liquid Glass Bottom Navigation* dengan indikator pil aktif bermorfing dan dukungan *horizontal swipe* antar tab.
  - Tombol **FAB `+`** dwifungsi: *tap* untuk *speed-dial chips*, atau *long-press + geser* untuk *radial gesture menu* (`Geser untuk memilih`).
  - **Standar Ekosistem PX**: **4 Tema Live** (`AMOLED #000000`, `Dark`, `Light`, `System`), **3 Bahasa Live** (`ID`/`EN`/`ZH`), cadangan lokal `.pxtracker`, serta **In-App Updater GitHub Releases**.

---

## Repositori & Rilis

- Repositori: [github.com/pratamax00/px-tracker](https://github.com/pratamax00/px-tracker)
- Desain master FigCraft: [design/px-tracker.figcraft](./design/px-tracker.figcraft)
- Pratinjau UI: [design/preview.png](./design/preview.png)

---

## Dokumentasi Terkait

- [CHANGELOG.md](./CHANGELOG.md) — Riwayat perubahan tiap versi.
- [docs/Tasks.md](./docs/Tasks.md) — Roadmap dan fase pengembangan bertahap.
- [LICENSE](./LICENSE) — Lisensi MIT Open Source.
