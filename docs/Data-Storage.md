# Data Storage — PX-Tracker

Dokumen ini menjelaskan spesifikasi penyimpanan lokal, skema JSON berversi, dan format cadangan untuk **PX-Tracker**.

## 1. Lokasi Penyimpanan Lokal

| Data | Lokasi Android | Keterangan |
| :--- | :--- | :--- |
| Database JSON Utama | `filesDir/px_tracker_store.json` | Menyimpan akun, transaksi, kategori, langganan, dan preferensi aplikasi dalam satu berkas JSON berversi. |
| Gambar Desain Kartu Kustom | `filesDir/card_images/<accountId>.webp` | Salinan terkompresi gambar unggahan pengguna untuk latar kartu (dibersihkan otomatis saat akun dihapus atau desain diganti). |
| Cache Pembaruan APK | `cacheDir/updates/PX-Tracker-v*.apk` | File APK sementara hasil unduhan In-App Updater; dibersihkan otomatis saat `MainActivity.onCreate()`. |

## 2. Skema JSON Berversi (`schemaVersion = 1`)

Seluruh pembacaan wajib bersifat defensif menggunakan metode `opt*` (`optInt`, `optLong`, `optString`, `optBoolean`, `optJSONArray`) agar berkas dari versi lebih lama atau lebih baru tidak memicu crash.

```json
{
  "schemaVersion": 1,
  "updatedAtEpochMs": 1765770300000,
  "preferences": {
    "themeMode": "AMOLED",
    "language": "id",
    "isBalanceHidden": true,
    "defaultPeriodFilter": "ALL"
  },
  "accounts": [
    {
      "id": "acc_bca_01",
      "name": "Bank BCA",
      "providerCode": "BCA",
      "type": "BANK",
      "designPreset": "AUTO",
      "customColorHex": null,
      "customImageFile": null,
      "initialBalance": 5000000,
      "categoryLabel": "Rekening Utama",
      "showCategoryOnCard": true,
      "isPrimary": true,
      "sortOrder": 0
    }
  ],
  "categories": [
    {
      "id": "cat_food",
      "name": "Makan & Minum",
      "type": "EXPENSE",
      "iconKey": "utensils",
      "colorHex": "#38BDF8"
    }
  ],
  "transactions": [
    {
      "id": "tx_001",
      "type": "EXPENSE",
      "title": "Kopi Susu",
      "amount": 25000,
      "accountId": "acc_bca_01",
      "toAccountId": null,
      "categoryId": "cat_food",
      "timestampEpochMs": 1765770300000,
      "note": "",
      "location": "",
      "items": [],
      "source": "MANUAL",
      "subscriptionId": null
    }
  ],
  "subscriptions": [
    {
      "id": "sub_netflix",
      "name": "Netflix",
      "amount": 300000,
      "cycle": "MONTHLY",
      "nextDueDateEpochMs": 1768348800000,
      "accountId": "acc_bca_01",
      "colorHex": "#B91C1C",
      "active": true
    }
  ]
}
```

## 3. Penulisan Atomik & Format Cadangan (`.pxtracker`)

- **Penulisan Atomik**: setiap penyimpanan menulis terlebih dahulu ke `px_tracker_store.json.tmp`, memanggil `sync()`, lalu mengganti berkas utama secara atomik agar data tidak korup bila aplikasi ditutup mendadak.
- **Ekspor / Impor Cadangan**: pengguna dapat mengekspor seluruh isi store ke berkas `.pxtracker` (JSON UTF-8 terstruktur dengan `schemaVersion`) melalui Storage Access Framework (SAF) dan memulihkannya kembali di perangkat lain.

## 4. Data yang Tidak Disimpan

- PX-Tracker **tidak pernah** menyimpan kredensial login perbankan, PIN ATM, nomor kartu penuh, CVV, maupun OTP.
- Rekaman audio mentah dari fitur `Catat Suara` **tidak pernah** disimpan ke penyimpanan permanen; hanya teks transkrip hasil pengenalan suara yang diteruskan ke catatan transaksi bila pengguna menyetujuinya.
- Tidak ada analitik, pelacakan iklan, maupun pengiriman data transaksi ke server pihak ketiga.
