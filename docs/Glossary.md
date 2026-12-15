# Glossary — PX-Tracker

| Istilah | Arti | Muncul di mana |
| :--- | :--- | :--- |
| Apple Liquid Glass | Gaya antarmuka permukaan transparan ber-blur dengan tepi spekular tipis dan pil aktif bermorfing halus. | `design/px-tracker.figcraft`, `docs/PRD.md`, `LiquidGlassSurface.kt` |
| Expressive FAB | Tombol aksi melayang `+` bergaya Material 3 Expressive yang mendukung *tap speed-dial* dan *long-press radial gesture*. | `PxTrackerApp.kt`, `docs/PRD.md` |
| Live Balance Preview | Estimasi saldo akhir akun (`Jadi Rp ...`) yang diperbarui secara real-time saat pengguna mengetik nominal transaksi. | `ManualEntryScreen.kt`, `docs/Domain-Rules.md` |
| `LocalPxColors` | `CompositionLocal` warna tema PX Suite yang mendukung 4 mode live (`AMOLED`, `DARK`, `LIGHT`, `SYSTEM`). | `ui/theme/Theme.kt`, `AGENTS.md` |
| `LocalPxStrings` | `CompositionLocal` lokalisasi 3 bahasa live (`id`, `en`, `zh`) tanpa restart aplikasi. | `ui/theme/Strings.kt`, `AGENTS.md` |
| Material 3 Expressive | Bahasa desain Android modern dengan bentuk pil/sudut organik, tipografi tegas, dan animasi fisika *spring*. | `docs/PRD.md`, `MotionTokens.kt` |
| Privacy Mask | Mode penyamaran nominal saldo menjadi `Rp ••••••` di seluruh layar utama dan kartu. | `HomeScreen`, `WalletScreen`, `docs/Domain-Rules.md` |
| `PxTrackerStore` | Modul penyimpanan lokal JSON berversi (`schemaVersion = 1`) dengan penulisan atomik dan cadangan `.pxtracker`. | `data/PxTrackerStore.kt`, `docs/Data-Storage.md` |
| Radial Gesture Menu | Menu melingkar di sekitar FAB `+` saat ditahan (*long-press*) sehingga pengguna cukup menggeser jari untuk memilih `Catat Suara`, `Foto Struk`, atau `Input Manual`. | `PxTrackerApp.kt`, `docs/PRD.md` |
| Slide-to-Save | Komponen tombol geser (`>> Geser untuk simpan`) pada *bottom sheet* Konfirmasi Transaksi untuk mencegah simpan tak sengaja sekaligus memberi sensasi taktil. | `SlideToSaveButton.kt`, `docs/PRD.md` |
| Voice Aurora Waveform | Gelombang cahaya berlapis di tepi atas layar yang bereaksi terhadap amplitudo mikrofon selama fitur `Catat Suara` aktif. | `VoiceAuroraOverlay.kt`, `docs/Architecture.md` |
| Wallet Card Stack | Tumpukan kartu akun (Bank, E-Wallet, E-Money, Tunai) bergaya Apple Wallet dengan tarikan pegas dan animasi buka detail. | `WalletCardStack.kt`, `WalletScreen` |
