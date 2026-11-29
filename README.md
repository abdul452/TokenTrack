<div align="center">

# ⚡ TokenTrack

### Pantau energi, kendalikan penggunaan.

Aplikasi Android untuk mencatat saldo listrik prabayar, pembelian token, pembacaan meter, dan memantau estimasi pemakaian listrik dalam satu tempat.

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![License](https://img.shields.io/badge/License-TBD-lightgrey.svg)](#lisensi)

</div>

---

## Daftar Isi

- [Tentang TokenTrack](#tentang-tokentrack)
- [Preview Aplikasi](#preview-aplikasi)
- [Fitur](#fitur)
- [Teknologi](#teknologi)
- [Cara Kerja Pencatatan](#cara-kerja-pencatatan)
- [OCR Pembacaan Meter](#ocr-pembacaan-meter)
- [Backup dan Restore](#backup-dan-restore)
- [Arsitektur Proyek](#arsitektur-proyek)
- [Persyaratan](#persyaratan)
- [Menjalankan Proyek](#menjalankan-proyek)
- [Konfigurasi Google Drive](#konfigurasi-google-drive)
- [Pengujian](#pengujian)
- [Catatan dan Batasan](#catatan-dan-batasan)
- [Roadmap](#roadmap)
- [Kontribusi](#kontribusi)

## Tentang TokenTrack

TokenTrack dibuat untuk membantu pengguna listrik prabayar memahami kondisi pemakaian listriknya, bukan sekadar mencatat nominal pembelian token.

Data pembelian token dan pembacaan meter disimpan agar aplikasi dapat menyajikan ringkasan seperti:

- Estimasi saldo energi saat ini dalam kWh.
- Pemakaian listrik bulanan.
- Rata-rata pemakaian harian.
- Perkiraan sisa hari berdasarkan pola pemakaian.
- Estimasi nilai energi berdasarkan tarif listrik yang dikonfigurasi.

**Prinsip utama:** data lokal tetap menjadi sumber data utama (*local-first*). Aplikasi dapat digunakan untuk pencatatan tanpa harus selalu terhubung ke internet. Koneksi internet diperlukan untuk fitur Google Drive Backup dan pemuatan layanan terkait.

## Preview Aplikasi

Preview berikut merupakan ilustrasi UI berdasarkan tampilan aplikasi saat ini. Angka dan data pada gambar hanya contoh, bukan data pengguna.

<table>
  <tr>
    <td align="center" width="50%">
      <strong>Dashboard</strong><br/>
      <img src="docs/images/dashboard-preview.svg" alt="Ilustrasi dashboard TokenTrack" width="280"/>
    </td>
    <td align="center" width="50%">
      <strong>Splash Screen</strong><br/>
      <img src="docs/images/splash-preview.svg" alt="Ilustrasi splash screen TokenTrack" width="280"/>
    </td>
  </tr>
</table>

> Untuk dokumentasi rilis, ilustrasi ini dapat diganti atau dilengkapi dengan screenshot aktual dari perangkat/emulator.

## Fitur

### 1. Dashboard

- Sapaan menggunakan nama profil Google setelah pengguna mengotorisasi fitur Google Drive; nama meter digunakan sebagai fallback.
- Menampilkan estimasi saldo listrik saat ini.
- Menampilkan saldo aktual dari pembacaan meter terakhir.
- Menampilkan estimasi sisa hari dan estimasi nilai energi.
- Ringkasan pemakaian bulan ini dan rata-rata harian.
- Aksi cepat untuk membeli token, scan meter, dan input pembacaan manual.
- Menampilkan transaksi terbaru.

### 2. Pencatatan meter dan token

- Pengaturan meter awal: nama meter, saldo awal kWh, dan tanggal pencatatan.
- Pencatatan pembelian token dengan nominal rupiah, kWh yang diterima, catatan, dan tanggal pembelian.
- Nominal pembelian dan kWh dicatat terpisah agar bonus/promosi token dapat dicatat sesuai jumlah kWh yang benar-benar diterima.
- Pencatatan pembacaan meter secara manual.
- Riwayat transaksi dapat dibuka untuk menampilkan tindakan edit dan hapus pada data yang mendukungnya.
- Catatan saldo awal diperlakukan sebagai data dasar dan tidak menyediakan tindakan edit/hapus seperti transaksi biasa.

### 3. Laporan

- Total pemakaian bulan berjalan.
- Rata-rata pemakaian harian.
- Estimasi biaya bulan berjalan.
- Grafik pemakaian enam bulan terakhir.
- Rincian laporan bulanan.

### 4. OCR pembacaan meter

- Kamera menggunakan CameraX.
- Teks pada foto dibaca secara lokal menggunakan Google ML Kit Text Recognition.
- Gambar diputar berdasarkan metadata rotasi kamera.
- Pemrosesan OCR menggunakan crop area tengah yang disesuaikan dengan panduan kuning pada preview kamera.
- Kandidat angka kWh ditampilkan agar pengguna dapat memeriksa dan mengeditnya sebelum disimpan.

OCR hanya membantu membaca angka. **Hasil OCR bukan pembacaan final sampai pengguna memeriksa dan menyimpannya.**

### 5. Pengaturan tarif

- Tarif listrik per kWh dapat dikonfigurasi dari halaman Pengaturan.
- Tarif digunakan untuk menghitung estimasi nilai energi dan estimasi biaya pemakaian.
- Estimasi nilai energi merupakan nilai indikatif energi tersisa, bukan saldo uang yang dapat dicairkan atau dikembalikan.

### 6. Backup dan restore Google Drive

- Backup manual ke Google Drive AppDataFolder.
- Menampilkan daftar backup yang tersimpan.
- Restore backup dengan konfirmasi sebelum mengganti data lokal.
- Menghapus backup yang dipilih.
- Menyimpan maksimal **5 backup terbaru**; backup lama dipangkas setelah backup baru berhasil diunggah.
- Restore memvalidasi format dan relasi data sebelum mengganti database.
- Penggantian data lokal dilakukan dalam transaksi database agar perubahan bersifat atomik.

Google Drive AppDataFolder adalah area penyimpanan aplikasi yang tersembunyi dari tampilan Drive biasa. Backup tidak disinkronkan secara realtime.

## Teknologi

| Area | Teknologi |
|---|---|
| Bahasa | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Navigasi | Navigation Compose |
| Database lokal | Room / SQLite |
| Dependency Injection | Hilt |
| Asynchronous | Kotlin Coroutines dan Flow |
| Kamera | CameraX |
| OCR | Google ML Kit Text Recognition |
| Cloud backup | Google Drive API v3 AppDataFolder |
| Google authorization | Google Identity Services |
| Splash screen | AndroidX Core SplashScreen |
| Build | Gradle Kotlin DSL |
| Unit test | JUnit |

### Versi utama

Versi berikut mengikuti konfigurasi proyek saat dokumentasi ini diperbarui.

| Komponen | Versi |
|---|---:|
| Android Gradle Plugin | 9.3.1 |
| Gradle Wrapper | 9.5.0 |
| Kotlin | 2.4.21 |
| Compile SDK | 37 |
| Target SDK | 37 |
| Minimum SDK | 26 (Android 8.0) |
| JDK | 17 |
| Compose BOM | 2026.09.00 |
| Room | 2.8.5 |
| Hilt | 2.60.1 |
| ML Kit Text Recognition | 16.0.1 |

## Cara Kerja Pencatatan

Alur data utama:

1. Pengguna membuat meter dan memasukkan saldo awal beserta tanggal pembacaan.
2. Pengguna mencatat pembelian token dengan nominal dan kWh yang diterima.
3. Pengguna mencatat pembacaan meter berikutnya secara manual atau menggunakan bantuan OCR.
4. Aplikasi menggunakan data pembelian dan pembacaan untuk menyusun ringkasan pemakaian.
5. Tarif listrik yang aktif digunakan untuk membuat estimasi nilai energi dan biaya.

Pembacaan meter merupakan titik acuan pemakaian. Pastikan tanggal dan angka pembacaan benar agar hasil laporan lebih bermakna.

## OCR Pembacaan Meter

Alur OCR:

```text
CameraX Preview / Capture
          |
          v
ImageProxy -> Bitmap
          |
          v
Rotate using image rotation metadata
          |
          v
Crop central yellow-guide area
          |
          v
ML Kit Text Recognition
          |
          v
Extract kWh candidate
          |
          v
User reviews / edits the value
          |
          v
Save meter reading
```

Crop saat ini merupakan kalibrasi awal untuk preview portrait dengan CameraX `FILL_CENTER`:

- Lebar crop sekitar 50% dari lebar gambar setelah rotasi.
- Tinggi crop sekitar 14% dari tinggi gambar setelah rotasi.
- Area crop berada di tengah gambar.
- ML Kit dijalankan pada hasil crop, bukan seluruh frame.

Jika angka meter terpotong atau OCR gagal membaca angka, kalibrasi crop perlu dievaluasi menggunakan screenshot perangkat dan foto meter sebenarnya.

## Backup dan Restore

### Backup

1. Buka **Pengaturan**.
2. Hubungkan akun Google dan berikan izin yang diminta.
3. Tekan **Backup sekarang**.
4. Aplikasi membuat snapshot data dan mengunggahnya ke AppDataFolder.
5. Aplikasi mempertahankan maksimal lima backup terbaru.

### Restore

1. Pilih backup dari daftar.
2. Periksa informasi backup.
3. Setujui konfirmasi restore.
4. Aplikasi memvalidasi file dan relasi datanya.
5. Data Room lokal diganti dalam transaksi database.

> **Penting:** restore mengganti data lokal saat ini dengan isi backup yang dipilih. Buat backup terbaru terlebih dahulu jika data saat ini masih diperlukan.

### Data yang dicadangkan

Backup JSON mencakup data meter, pembacaan meter, pembelian token, dan tarif listrik. File foto OCR tidak termasuk dalam backup saat ini.

## Arsitektur Proyek

Struktur kode utama:

```text
app/src/main/
├── java/com/abdul/tokentrack/
│   ├── data/
│   │   ├── backup/
│   │   │   ├── GoogleDriveBackupManager.kt
│   │   │   ├── JsonBackupExporter.kt
│   │   │   └── JsonBackupImporter.kt
│   │   └── local/
│   │       ├── dao/
│   │       ├── entity/
│   │       └── TokenTrackDatabase.kt
│   ├── feature/
│   │   ├── ocr/
│   │   │   └── MeterOcrParser.kt
│   │   ├── settings/
│   │   │   ├── GoogleDriveBackupSection.kt
│   │   │   └── GoogleDriveBackupViewModel.kt
│   │   └── TokenTrackApp.kt
│   ├── ui/
│   │   └── theme/
│   ├── MainActivity.kt
│   └── TokenTrackApplication.kt
└── res/
    ├── drawable/
    ├── mipmap-anydpi-v26/
    └── values/
```

Gambaran tanggung jawab:

- **data/local** — Room database, entity, dan DAO untuk penyimpanan lokal.
- **data/backup** — ekspor JSON, validasi dan restore, serta komunikasi backup Google Drive.
- **feature/ocr** — parsing kandidat nilai kWh dari teks hasil OCR.
- **feature/settings** — UI dan state pengelolaan Google Drive Backup.
- **feature/TokenTrackApp.kt** — integrasi layar utama dan alur UI aplikasi.
- **ui/theme** — warna dan tema Material 3.

## Persyaratan

- Android Studio yang mendukung Android Gradle Plugin pada proyek.
- JDK 17.
- Android SDK 37.
- Android device atau emulator dengan Android 8.0 (API 26) atau lebih baru.
- Koneksi internet untuk mengakses Google Drive Backup.
- Akun Google untuk menguji otorisasi dan backup Drive.

## Menjalankan Proyek

Clone repository:

```powershell
git clone https://github.com/abdul452/TokenTrack.git
cd TokenTrack
```

Buka folder proyek melalui Android Studio, tunggu Gradle Sync selesai, lalu jalankan konfigurasi aplikasi.

### Build dari terminal Windows

```powershell
.\gradlew.bat :app:assembleDebug
```

APK debug dihasilkan pada:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Build dari macOS / Linux

```bash
./gradlew :app:assembleDebug
```

## Konfigurasi Google Drive

Untuk menguji Google Drive Backup pada project sendiri:

1. Buat project di Google Cloud Console.
2. Aktifkan **Google Drive API**.
3. Konfigurasikan Google Auth Platform / OAuth consent screen.
4. Jika aplikasi masih dalam mode Testing, tambahkan akun Google yang akan digunakan sebagai test user.
5. Buat OAuth Client ID bertipe **Android**.
6. Isi package name dengan `com.abdul.tokentrack`.
7. Masukkan SHA-1 dari signing configuration yang digunakan.

Untuk memperoleh SHA-1 debug:

```powershell
.\gradlew.bat signingReport
```

Gunakan SHA-1 dari variant debug untuk pengujian lokal. Untuk distribusi Play Store, konfigurasi fingerprint release / Play App Signing juga perlu disiapkan sesuai signing yang digunakan.

Jangan pernah memasukkan password Google, access token, atau OAuth client secret ke repository.

## Pengujian

Jalankan unit test:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Build debug:

```powershell
.\gradlew.bat :app:assembleDebug
```

Checklist pengujian manual yang disarankan:

- [ ] Setup meter awal dan tanggal saldo.
- [ ] Input pembelian token dengan nominal dan kWh.
- [ ] Input pembacaan meter manual.
- [ ] Scan meter dan verifikasi kandidat OCR sebelum menyimpan.
- [ ] Edit dan hapus transaksi yang mendukung tindakan tersebut.
- [ ] Periksa ringkasan dashboard dan laporan.
- [ ] Ubah tarif listrik dan periksa estimasi.
- [ ] Backup ke Google Drive.
- [ ] Restore backup dan verifikasi data.
- [ ] Hapus backup dari daftar.
- [ ] Periksa batas retensi lima backup.

## Catatan dan Batasan

- Aplikasi menggunakan Room/SQLite lokal sebagai sumber data utama.
- Google Drive Backup bersifat manual, bukan realtime sync.
- Foto hasil scan OCR belum termasuk dalam file backup.
- OCR dapat menghasilkan kandidat yang keliru; pengguna harus memeriksa angka sebelum menyimpan.
- Crop OCR saat ini merupakan kalibrasi awal untuk layout kamera portrait dan dapat perlu disesuaikan pada perangkat atau kondisi meter berbeda.
- Estimasi saldo, sisa hari, dan biaya bergantung pada kelengkapan serta ketepatan data yang dicatat.
- Estimasi nilai energi bukan saldo uang yang dapat dicairkan.

## Roadmap

Rencana pengembangan berikutnya:

- [ ] Penyempurnaan visual dashboard dan hierarki informasi.
- [ ] Peningkatan grafik dan analisis pemakaian listrik.
- [ ] Pengujian OCR pada lebih banyak tipe meter dan perangkat.
- [ ] Backup dan restore file foto OCR.
- [ ] Export laporan untuk kebutuhan arsip.
- [ ] Persiapan release dan publikasi Play Store.

## Kontribusi

Repository ini dikembangkan secara bertahap. Untuk perubahan besar, disarankan:

1. Buat branch fitur dari `main`.
2. Implementasikan perubahan dalam lingkup yang terfokus.
3. Jalankan unit test dan debug build.
4. Uji perubahan pada emulator atau perangkat.
5. Ajukan Pull Request dengan ringkasan perubahan dan hasil pengujian.

## Lisensi

Lisensi proyek belum ditetapkan. Sampai file lisensi ditambahkan, jangan mengasumsikan bahwa kode dapat digunakan ulang atau didistribusikan dengan lisensi open-source tertentu.
