# Domain Rules — PX-Tracker

Dokumen ini mendefinisikan aturan bisnis inti PX-Tracker yang menjadi kontrak implementasi pada Fase 1–6.

## 1. Akun & Saldo

| Aturan | Spesifikasi |
| :--- | :--- |
| Tipe Akun | Terdiri dari 4 kategori tetap: `BANK`, `E_WALLET`, `E_MONEY`, dan `CASH` (`Tunai`). |
| Saldo Awal & Mutasi | Saldo akun saat ini dihitung dari `initialBalance + sum(INCOME) - sum(EXPENSE) + sum(TRANSFER_IN) - sum(TRANSFER_OUT)`. |
| Rekening Utama | Maksimal satu akun dapat ditandai sebagai `isPrimary = true` (ditampilkan dengan label `Rekening Utama` di kartu dan dipilih otomatis sebagai sumber dana bawaan saat mencatat transaksi baru). |
| Penghapusan Akun | Menghapus akun yang masih memiliki transaksi wajib meminta konfirmasi pengguna (pilihan: arsipkan akun atau hapus beserta transaksinya — perlu konfirmasi perilaku final saat implementasi). |
| Kustomisasi Kartu | Mendukung preset bank/e-wallet/e-money Indonesia (`BCA`, `Mandiri`, `BRI`, `BNI`, `BSI`, `Jago`, `SeaBank`, `blu`, `GoPay`, `OVO`, `DANA`, `ShopeePay`, `LinkAja`, `e-Money`, `Flazz`, `Brizzi`, `TapCash`, `JakCard`, `Tunai`), warna polos, atau gambar kustom lokal. |

## 2. Transaksi

| Aturan | Spesifikasi |
| :--- | :--- |
| Tipe Transaksi | `EXPENSE` (Pengeluaran), `INCOME` (Pemasukan), dan `TRANSFER` (Transfer antar-akun). |
| Validasi Wajib | Nominal wajib `> 0`, sumber dana wajib dipilih, dan judul wajib tidak kosong (pada input manual tombol `Simpan` tetap nonaktif dengan label panduan `"Isi nominal dulu"` / `"Isi judul dulu"` sampai valid). |
| Pratinjau Saldo Live | Saat mengetik nominal di layar Catat Manual, estimasi saldo akhir (`Jadi Rp ...`) dihitung langsung dari `currentAccountBalance - draftAmount` (untuk Pengeluaran) atau `currentAccountBalance + draftAmount` (untuk Pemasukan). |
| Pengelompokan Daftar | Daftar transaksi di Beranda dan Aktivitas dikelompokkan berdasarkan tanggal kalender lokal (`Hari ini`, `Kemarin`, lalu format `dd MMM yyyy`), masing-masing menampilkan total bersih harian (`+ Rp ...` atau `- Rp ...`). |
| Edit & Hapus | Mengubah nominal, tipe, atau akun transaksi wajib langsung menyinkronkan saldo akun terkait. Penghapusan transaksi mengembalikan saldo akun ke kondisi sebelum transaksi tercatat. |

## 3. Langganan (Subscriptions)

| Aturan | Spesifikasi |
| :--- | :--- |
| Siklus Tagihan | Mendukung siklus `MONTHLY` (Bulanan) dan `YEARLY` (Tahunan) dengan tanggal jatuh tempo berikutnya (`nextDueDateEpochMs`). |
| Aksi `Tandai dibayar` | Membuat transaksi `EXPENSE` baru pada akun pembayaran yang tertaut (jika dipilih), mencatat entri di riwayat pembayaran langganan, dan memajukan `nextDueDateEpochMs` satu siklus ke depan. |
| Estimasi Bulanan | Ringkasan `Rp ••••••/bln` pada header strip Langganan menjumlahkan seluruh langganan aktif (langganan tahunan dibagi 12 untuk estimasi per bulan). |

## 4. Parser Catat Suara (`VoiceTransactionParser`)

| Aturan | Spesifikasi |
| :--- | :--- |
| Ekstraksi Nominal | Mengenali angka polos (`5000`, `25.000`) maupun singkatan umum Indonesia (`5rb`, `5 ribu`, `25k`, `1,5jt`, `1.5 juta`). |
| Ekstraksi Judul & Catatan | Teks non-nominal dibersihkan menjadi judul transaksi (mis. `"SPBU 5000"` -> judul `"SPBU"`, nominal `5000`); transkrip mentah disimpan pada kolom catatan (`Input suara: "SPBU 5000"`). |
| Konfirmasi Wajib | Hasil parser **tidak pernah langsung tersimpan** tanpa konfirmasi; pengguna wajib menggeser tombol `>> Geser untuk simpan` pada *bottom sheet* **Konfirmasi Transaksi** (atau menekan tombol Edit terlebih dahulu). |

## 5. Privacy Mask

- Ketika `isBalanceHidden = true`, seluruh tampilan Total Saldo, saldo pada kartu Dompet, nominal kartu Langganan, dan estimasi bulanan disamarkan menjadi `Rp ••••••`.
- Nominal transaksi individual pada daftar riwayat tetap dapat dilihat agar pengguna tetap bisa memeriksa rincian mutasi (perlu konfirmasi jika ingin opsi menyamarkan riwayat transaksi juga).
