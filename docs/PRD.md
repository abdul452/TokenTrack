# TokenTrack -- Product Requirements Document (PRD)

**Version:** 1.2\
**Status:** Draft\
**Product:** Smart Electricity Token Monitor\
**Platform:** Android\
**Primary language:** Kotlin\
**Architecture:** Clean Architecture, offline-first

------------------------------------------------------------------------

## 1. Product Vision

TokenTrack adalah aplikasi Android untuk membantu pengguna listrik
prabayar memonitor saldo kWh, mencatat pembelian token, mencatat
pembacaan meter, menganalisis konsumsi listrik, dan memperkirakan biaya
serta sisa hari token.

Aplikasi dikembangkan berdasarkan alur pencatatan Google Sheets yang
telah digunakan, tetapi tidak dimaksudkan sebagai salinan spreadsheet.
TokenTrack harus menawarkan pengalaman mobile yang lebih sederhana,
otomatis, informatif, dan dapat dikembangkan.

Fitur utama mencakup pencatatan manual, pembelian token dengan nominal
dan kWh yang diinput terpisah, pembacaan meter dengan bantuan
kamera/OCR, laporan konsumsi, estimasi nilai sisa token, serta backup
dan restore melalui Google Drive.

## 2. Product Goals

1.  Memudahkan pencatatan saldo awal dan pembacaan meter listrik.
2.  Mencatat pembelian token dengan nominal rupiah dan kWh diterima
    secara independen.
3.  Menghitung pemakaian listrik dari perubahan saldo dan transaksi
    pembelian.
4.  Menampilkan saldo aktual terakhir dan estimasi saldo saat ini secara
    terpisah.
5.  Menghitung rata-rata pemakaian harian dan estimasi sisa hari.
6.  Menampilkan estimasi nilai rupiah dari sisa energi.
7.  Menyediakan laporan pemakaian dan estimasi biaya bulanan.
8.  Memudahkan pencatatan meter menggunakan kamera dan OCR, dengan
    konfirmasi manual.
9.  Menyediakan backup, restore, dan sinkronisasi data melalui Google
    Drive.
10. Memberikan pengalaman personal melalui nama akun Google pada
    dashboard.

## 3. Target Users

-   Pengguna listrik prabayar PLN.
-   Pengguna yang rutin membeli token listrik.
-   Pengguna yang ingin mengontrol konsumsi dan biaya listrik.
-   Pengguna yang tidak ingin mencatat meter setiap hari.
-   Pengguna yang ingin mengetahui estimasi kapan token perlu diisi
    kembali.
-   Pengguna yang ingin memindahkan data ke perangkat Android lain.

## 4. Product Principles

### 4.1 Offline-first

Fitur pencatatan, perhitungan saldo, histori, dashboard, dan laporan
utama harus tetap berfungsi tanpa koneksi internet.

### 4.2 User-confirmed data

Hasil OCR dan hasil pemulihan backup harus dapat diperiksa sebelum
digunakan atau diterapkan apabila terdapat risiko konflik data.

### 4.3 Actual versus estimated

Aplikasi harus membedakan: - **Saldo aktual:** saldo yang benar-benar
dibaca dari meter pada waktu pencatatan. - **Saldo estimasi:** perkiraan
saldo setelah memperhitungkan transaksi dan rata-rata pemakaian sejak
pembacaan aktual terakhir.

Angka estimasi tidak boleh ditampilkan seolah-olah merupakan hasil
pembacaan meter aktual.

### 4.4 Traceable calculations

Pengguna harus dapat menelusuri pembelian, pembacaan meter, pemakaian
interval, tarif, dan sumber angka pada laporan.

### 4.5 No assumed token conversion

Nominal rupiah pembelian tidak boleh digunakan untuk menebak jumlah kWh.
Jumlah kWh yang diterima harus diinput atau diperoleh dari sumber yang
secara eksplisit dipercaya pengguna.

------------------------------------------------------------------------

## 5. Core Features

### 5.1 Google Account Integration

Pengguna dapat masuk menggunakan akun Google.

Ketentuan: - Login Google bersifat opsional. - Pengguna dapat
menggunakan fitur lokal tanpa login. - Nama tampilan akun Google
digunakan untuk menyapa pengguna di dashboard. - Email akun dapat
ditampilkan pada halaman akun/pengaturan. - Pengguna dapat logout dari
akun Google. - Logout tidak menghapus data lokal. - Status login dan
status izin Google Drive harus ditampilkan secara jelas. - Aplikasi
tidak boleh menganggap pengguna sudah memiliki akses Drive hanya karena
proses sign-in berhasil.

Contoh personalisasi dashboard:

> Selamat datang, Abdul

Nama yang ditampilkan menggunakan display name/profile name yang
tersedia dari identitas Google. Jika nama tidak tersedia, gunakan sapaan
umum seperti "Selamat datang".

Autentikasi harus menggunakan mekanisme resmi Google yang sesuai dengan
Android, misalnya Google Identity/Credential Manager. Aplikasi tidak
boleh meminta atau menyimpan password Google pengguna.

### 5.2 Google Drive Backup, Restore, and Sync

Google Drive digunakan untuk menyimpan backup data TokenTrack sehingga
pengguna dapat memulihkan data ketika berganti perangkat atau memasang
ulang aplikasi.

Fungsi: - Menghubungkan akun Google. - Meminta otorisasi Google Drive
saat pengguna mengaktifkan backup. - Membuat backup database/data
aplikasi. - Mengunggah backup ke Google Drive. - Mengunduh backup dari
Google Drive. - Restore data ke perangkat. - Menampilkan waktu backup
terakhir. - Menampilkan status backup/sync. - Menangani kegagalan
jaringan dan izin. - Menyediakan tindakan backup dan restore manual. -
Menyediakan opsi backup otomatis setelah perubahan data atau berdasarkan
jadwal, jika diaktifkan pengguna.

Ketentuan keamanan dan konsistensi: - Login Google dan izin Google Drive
merupakan dua status yang berbeda. - Gunakan scope Google Drive
seminimal mungkin, dengan preferensi ruang penyimpanan khusus aplikasi
(`appDataFolder`) apabila sesuai dengan kebutuhan produk. - Backup harus
memiliki versi schema, waktu pembuatan, identitas aplikasi, dan metadata
yang diperlukan untuk validasi. - File backup harus divalidasi sebelum
restore. - Restore tidak boleh diam-diam menimpa data lokal. - Sebelum
restore, pengguna harus diberi tahu apakah data lokal akan diganti,
digabungkan, atau disimpan sebagai salinan. - Backup yang gagal tidak
boleh ditampilkan sebagai berhasil. - Logout tidak menghapus backup yang
sudah ada di Google Drive. - Penghapusan akun atau pencabutan izin tidak
boleh menghapus data lokal. - Operasi backup/restore harus aman terhadap
aplikasi yang ditutup atau koneksi terputus.

**Definisi MVP:** sinkronisasi pada MVP adalah backup dan restore
terkontrol (manual serta opsi otomatis sederhana), bukan kolaborasi
real-time atau penggabungan perubahan lintas perangkat secara bersamaan.
Konflik data lintas perangkat harus ditangani secara eksplisit.
Real-time bidirectional sync dapat dipertimbangkan sebagai pengembangan
berikutnya.

### 5.3 Smart Dashboard

Menampilkan: - Nama pengguna Google jika sudah login. - Sisa token
aktual terakhir dan tanggal pembacaannya. - Estimasi saldo token saat
ini. - Estimasi nilai energi tersisa dalam rupiah. - Rata-rata
penggunaan harian. - Penggunaan bulan berjalan. - Estimasi biaya
penggunaan bulan berjalan. - Estimasi sisa hari token. - Perkiraan
tanggal token habis. - Status backup dan waktu backup terakhir jika
Google Drive telah diaktifkan.

Dashboard harus memberi label yang jelas untuk data aktual dan estimasi.

### 5.4 Meter Setup and Initial Balance

Pengguna dapat membuat profil meter dengan informasi: - Nama meter. -
Lokasi/keterangan opsional. - Golongan daya. - Daya terpasang (VA). -
Tarif listrik. - Tanggal dan waktu saldo awal. - Sisa kWh awal.

Saldo awal direpresentasikan sebagai meter reading bertipe
`INITIAL_BALANCE`.

### 5.5 Meter Reading

Pengguna dapat mencatat saldo meter dengan dua metode.

**Manual** - Tanggal dan waktu pembacaan. - Sisa kWh aktual. - Catatan
opsional.

**Camera OCR** - Pengguna mengambil foto layar meter. - Aplikasi
menjalankan OCR pada gambar. - Aplikasi menampilkan teks/angka hasil
pembacaan sebagai kandidat. - Pengguna memilih atau mengoreksi angka
kWh. - Pengguna mengonfirmasi sebelum data disimpan.

Ketentuan OCR: - OCR tidak boleh langsung menyimpan hasil tanpa
konfirmasi. - Hasil OCR yang tidak meyakinkan harus meminta input
manual. - Validasi harus mempertimbangkan pembacaan sebelumnya dan
transaksi pembelian. - Foto dapat disimpan secara opsional sesuai
kebijakan retensi dan privasi. - OCR adalah alat bantu input, bukan
sumber kebenaran.

### 5.6 Token Purchase

Pengguna mencatat: - Tanggal dan waktu pembelian. - Nominal pembelian
(Rp). - kWh yang diterima. - Keterangan promo opsional. - Catatan
opsional. - Foto struk opsional untuk pengembangan lanjutan.

Nominal rupiah dan kWh diterima adalah dua input independen.

Contoh data historis:

      Nominal   kWh diterima
  ----------- --------------
     Rp20.000           26,7
    Rp100.000          133,2
    Rp500.000          665,6

Angka tersebut hanya contoh transaksi, bukan tabel konversi tetap. Promo
PLN dapat menghasilkan jumlah kWh yang berbeda dari pembelian normal.

Setelah pembelian disimpan, saldo proyeksi bertambah sebesar kWh yang
diterima.

### 5.7 Balance Reconciliation

Meter reading aktual menjadi sumber kebenaran saldo pada waktu pembacaan
tersebut.

Di antara dua pembacaan meter, pemakaian dihitung dengan:

`Usage = Previous Actual Balance + Purchases During Interval - Current Actual Balance`

Contoh:

  Informasi                                           Nilai
  -------------------------------- ------------------------
  Saldo awal                                   1.496,93 kWh
  Pembelian 1                                     133,2 kWh
  Pembelian 2                                     665,6 kWh
  Pembelian 3                                     665,6 kWh
  Pembelian 4--6                     26,7 kWh masing-masing
  Saldo proyeksi sebelum reading               3.041,43 kWh
  Saldo aktual dari meter                      3.030,86 kWh
  Pemakaian interval                              10,57 kWh

Aplikasi harus: - Menghitung pemakaian interval. - Memperbarui saldo
aktual terakhir. - Menghitung ulang proyeksi saldo. - Menandai anomali,
misalnya pemakaian negatif atau urutan transaksi yang tidak konsisten. -
Memungkinkan pengguna memeriksa dan memperbaiki transaksi sumber.

### 5.8 Usage Analytics

Menampilkan: - Total penggunaan. - Rata-rata penggunaan harian. -
Rata-rata penggunaan mingguan. - Pemakaian tertinggi dan terendah jika
datanya memadai. - Tren penggunaan. - Periode data dan kualitas
estimasi.

### 5.9 Monthly Reports

Laporan bulanan menampilkan: - Total pemakaian kWh. - Estimasi biaya
penggunaan. - Total nominal pembelian token. - Total kWh token yang
dibeli. - Rata-rata penggunaan harian. - Perbandingan dengan bulan
sebelumnya. - Grafik penggunaan.

**Kebijakan atribusi default: reading-based.**

Pemakaian interval antara dua meter reading dicatat pada bulan
berdasarkan tanggal meter reading terbaru yang menutup interval
tersebut. Kebijakan ini mengikuti pola pencatatan spreadsheet pengguna.

Jika pengguna tidak melakukan reading tepat pada awal atau akhir bulan,
laporan tetap dapat menampilkan pemakaian berdasarkan interval reading.
Laporan harus menjelaskan bahwa angka tersebut adalah pemakaian interval
yang diatribusikan ke bulan reading terakhir, bukan pengukuran tepat
dari tanggal 1 sampai akhir bulan.

Estimasi kalender bulanan berdasarkan alokasi harian dapat ditambahkan
sebagai metrik terpisah. Estimasi tersebut tidak boleh dicampur dengan
total reading-based.

### 5.10 Tariff Management

Pengguna dapat mengatur: - Golongan daya. - Tarif energi per kWh. -
Tanggal mulai berlaku. - Histori perubahan tarif.

Tarif disimpan dengan presisi dua desimal rupiah per kWh.

Perhitungan historis menggunakan tarif yang berlaku pada periode
terkait. Perubahan tarif baru tidak boleh mengubah laporan historis
secara diam-diam.

Komponen PPJ dan biaya administrasi dapat ditambahkan sebagai
konfigurasi estimasi biaya yang lebih lengkap, tetapi harus dipisahkan
dari tarif energi dasar.

### 5.11 Remaining Token Value

Rumus:

`Remaining Energy Value = Estimated Remaining kWh × Applicable Tariff`

Nilai harus diberi label **estimasi nilai energi**, bukan uang tunai
atau nilai pengembalian pembelian token.

### 5.12 Remaining Days Prediction

Rumus:

`Remaining Days = Estimated Current Balance / Average Daily Usage`

Aplikasi menampilkan: - Rata-rata pemakaian yang digunakan. - Periode
data dasar. - Estimasi sisa hari. - Perkiraan tanggal habis.

Jika data belum cukup atau rata-rata pemakaian nol, tampilkan status
"Belum cukup data" dan jangan membuat prediksi yang menyesatkan.

### 5.13 Transaction History

Pengguna dapat: - Melihat meter reading. - Melihat pembelian token. -
Memfilter berdasarkan bulan. - Melihat detail transaksi. - Mengedit
transaksi. - Menghapus transaksi dengan konfirmasi. - Melihat sumber
reading (manual/OCR). - Melihat hasil perhitungan interval.

Perubahan transaksi historis harus memicu kalkulasi ulang data
terdampak.

### 5.14 Notifications

Notifikasi opsional: - Estimasi token tersisa 7 hari. - Estimasi token
tersisa 3 hari. - Estimasi token tersisa 1 hari.

Notifikasi harus menjelaskan bahwa prediksi didasarkan pada rata-rata
penggunaan dan dapat berubah.

### 5.15 Export and Data Management

-   Ekspor laporan CSV.
-   Backup data ke Google Drive.
-   Restore data dari Google Drive.
-   Menampilkan waktu backup terakhir.
-   Validasi versi backup.
-   Menangani backup/restore yang gagal.
-   Menjaga data lokal ketika pengguna logout.

------------------------------------------------------------------------

## 6. Application Navigation

Menu utama: 1. Dashboard 2. Transactions 3. Reports 4. Settings

Quick actions: - Add Purchase - Add Reading - Scan Meter

Halaman akun/pengaturan: - Google account status. - Display name. -
Email akun. - Google Drive authorization status. - Backup now. - Restore
backup. - Last backup time. - Automatic backup preference. - Sign out.

------------------------------------------------------------------------

## 7. Functional Requirements

  ID      Requirement
  ------- ---------------------------------------------
  FR-01   Setup meter dan saldo awal
  FR-02   Input meter reading manual
  FR-03   Input meter reading melalui OCR
  FR-04   Konfirmasi dan edit hasil OCR
  FR-05   Input pembelian token
  FR-06   Input nominal dan kWh secara independen
  FR-07   Saldo proyeksi bertambah setelah pembelian
  FR-08   Rekonsiliasi saldo dengan meter aktual
  FR-09   Perhitungan pemakaian interval
  FR-10   Rata-rata pemakaian harian
  FR-11   Estimasi saldo saat ini
  FR-12   Estimasi nilai energi tersisa
  FR-13   Estimasi hari tersisa
  FR-14   Laporan bulanan
  FR-15   Perbandingan konsumsi bulanan
  FR-16   Histori tarif
  FR-17   Notifikasi token hampir habis
  FR-18   Backup dan restore Google Drive
  FR-19   Google sign-in dan sign-out
  FR-20   Personalisasi dashboard dengan display name
  FR-21   Status backup dan waktu backup terakhir
  FR-22   Ekspor laporan CSV

------------------------------------------------------------------------

## 8. Non-Functional Requirements

-   Offline-first untuk fungsi inti.
-   Login Google opsional.
-   Database lokal menggunakan Room/SQLite.
-   Kotlin dan Jetpack Compose.
-   Material 3.
-   Clean Architecture.
-   Coroutines dan Flow.
-   Dependency Injection.
-   OCR on-device jika memungkinkan.
-   Perhitungan menggunakan integer berskala atau decimal presisi
    tinggi.
-   Format angka dan tanggal Indonesia.
-   Backup memiliki schema version.
-   Data sensitif dan token autentikasi tidak disimpan dalam plaintext.
-   Google OAuth mengikuti prinsip least privilege.
-   Restore harus divalidasi dan meminta konfirmasi sebelum mengganti
    data.
-   Unit test untuk calculation engine dan backup validation.
-   UI tetap dapat digunakan ketika Google Drive tidak tersedia.

------------------------------------------------------------------------

## 9. Data Model -- Initial Design

### 9.1 MeterEntity

  Field             Type      Description
  ----------------- --------- -------------------
  id                String    Primary key
  name              String    Nama meter
  location          String?   Lokasi/keterangan
  powerCapacityVa   Int?      Daya terpasang
  isActive          Boolean   Status meter
  createdAt         Long      Waktu dibuat
  updatedAt         Long      Waktu diperbarui

### 9.2 MeterReadingEntity

  Field               Type      Description
  ------------------- --------- -------------------------------
  id                  String    Primary key
  meterId             String    Foreign key
  recordedAt          Long      Waktu pencatatan
  remainingMilliKwh   Long      Sisa kWh dalam milli-kWh
  readingType         String    INITIAL_BALANCE / REGULAR
  source              String    MANUAL / OCR
  ocrRawText          String?   Teks hasil OCR
  ocrConfidence       Float?    Confidence jika tersedia
  photoReference      String?   Referensi foto lokal opsional
  notes               String?   Catatan
  createdAt           Long      Waktu dibuat
  updatedAt           Long      Waktu diperbarui

### 9.3 TokenPurchaseEntity

  Field              Type      Description
  ------------------ --------- ------------------------------
  id                 String    Primary key
  meterId            String    Foreign key
  purchasedAt        Long      Waktu pembelian
  purchaseAmount     Long      Nominal rupiah
  receivedMilliKwh   Long      kWh diterima dalam milli-kWh
  promoDescription   String?   Keterangan promo
  notes              String?   Catatan
  createdAt          Long      Waktu dibuat
  updatedAt          Long      Waktu diperbarui

### 9.4 ElectricityTariffEntity

  Field                Type     Description
  -------------------- -------- ------------------------
  id                   String   Primary key
  meterId              String   Foreign key
  tariffPerKwhScaled   Long     Tarif rupiah/kWh × 100
  effectiveFrom        Long     Mulai berlaku
  createdAt            Long     Waktu dibuat

### 9.5 MeteringConfigurationEntity

  Field                    Type      Description
  ------------------------ --------- ------------------------------
  id                       String    Primary key
  meterId                  String    Foreign key
  averageUsageWindowDays   Int       Jendela rata-rata penggunaan
  lowTokenThresholdDays    Int       Ambang notifikasi
  notificationEnabled      Boolean   Status notifikasi

### 9.6 GoogleAccountProfile

Identitas Google sebaiknya dipisahkan dari transaksi listrik.

Informasi profil yang dapat digunakan: - Google subject/user
identifier. - Display name. - Email. - Photo URL opsional. - Sign-in
status.

Profil akun dapat disimpan sebagai metadata lokal yang dapat diperbarui
saat sign-in. Jangan menyimpan password Google.

### 9.7 CloudBackupMetadata

Metadata backup dapat mencakup: - Backup ID. - Google Drive file ID. -
Backup schema version. - Created timestamp. - Last successful backup
timestamp. - Application version. - Database content version/checksum. -
Backup status.

Metadata cloud dan status sinkronisasi harus dipisahkan dari sumber data
transaksi lokal.

------------------------------------------------------------------------

## 10. Calculation Engine

Domain service yang disiapkan:

-   `calculateProjectedBalance()`
-   `calculateUsageBetweenReadings()`
-   `calculateDailyAverage()`
-   `estimateCurrentBalance()`
-   `calculateRemainingValue()`
-   `calculateRemainingDays()`
-   `estimateExhaustionDate()`
-   `calculateMonthlyUsage()`
-   `calculateMonthlyCost()`
-   `resolveApplicableTariff()`

Semua fungsi perhitungan harus deterministic dan dapat diuji tanpa
Android framework atau database.

------------------------------------------------------------------------

## 11. Backup and Restore Workflow

### 11.1 Sign-in

1.  Pengguna memilih Sign in with Google.
2.  Google Identity menjalankan autentikasi.
3.  Aplikasi memperoleh identitas akun yang diperlukan.
4.  Display name ditampilkan pada dashboard.
5.  Status Google Drive ditampilkan terpisah dari status sign-in.

### 11.2 Enable Drive Backup

1.  Pengguna memilih aktifkan backup.
2.  Aplikasi meminta izin Google Drive yang diperlukan.
3.  Aplikasi memvalidasi akses.
4.  Pengguna dapat menjalankan backup pertama.
5.  Aplikasi menampilkan hasil dan waktu backup terakhir.

### 11.3 Backup

1.  Ambil snapshot database yang konsisten.
2.  Sertakan metadata dan schema version.
3.  Validasi isi backup.
4.  Unggah ke lokasi penyimpanan aplikasi di Google Drive.
5.  Simpan metadata file backup.
6.  Tampilkan status berhasil atau gagal.

### 11.4 Restore

1.  Pengguna memilih restore.
2.  Aplikasi mengambil daftar backup yang tersedia.
3.  Pengguna memilih backup.
4.  Aplikasi memvalidasi file, schema, dan integritas data.
5.  Aplikasi menjelaskan dampak restore terhadap data lokal.
6.  Aplikasi meminta konfirmasi.
7.  Aplikasi membuat salinan pengaman data lokal saat diperlukan.
8.  Aplikasi melakukan restore secara atomik.
9.  Aplikasi memvalidasi hasil dan memuat ulang dashboard.

### 11.5 Sync Policy for MVP

MVP menggunakan backup/restore terkontrol, bukan real-time multi-device
synchronization.

Ketentuan: - Backup manual tersedia. - Automatic backup dapat
diaktifkan. - Restore memerlukan tindakan dan konfirmasi pengguna. -
Jika ada data lokal dan cloud yang berbeda, aplikasi tidak boleh
diam-diam menggabungkannya atau menimpa salah satunya. - Strategi
konflik harus eksplisit. - Multi-device conflict resolution yang
kompleks dapat dikembangkan setelah MVP.

------------------------------------------------------------------------

## 12. MVP Scope and Priorities

### P0 -- Core Product

-   Setup meter.
-   Initial balance.
-   Token purchase.
-   Meter reading manual.
-   Calculation engine.
-   Balance reconciliation.
-   Dashboard.
-   Daily usage.
-   Remaining days.
-   Remaining energy value.
-   Tariff settings.
-   Monthly reports.
-   Transaction history.
-   Local Room database.

### P1 -- Connected and Smart Features

-   Google sign-in.
-   Dashboard personalization.
-   Google Drive backup.
-   Google Drive restore.
-   Backup status and metadata.
-   Camera OCR.
-   Monthly comparison.
-   Notifications.
-   CSV export.

### P2 -- Future Enhancements

-   Automatic backup scheduling improvements.
-   Multi-meter support.
-   Advanced conflict resolution.
-   Cloud-based bidirectional sync.
-   Household sharing.
-   Receipt OCR.
-   Android home-screen widget.
-   Advanced consumption analytics.

------------------------------------------------------------------------

## 13. Acceptance Criteria

### Meter and Purchase

1.  Saldo awal dapat disimpan.
2.  Nominal pembelian tidak menentukan kWh secara otomatis.
3.  Pembelian promo dapat menyimpan jumlah kWh yang tidak biasa.
4.  Pembelian menambah saldo proyeksi.
5.  Meter reading aktual dapat merekonsiliasi saldo proyeksi.
6.  Pemakaian interval memperhitungkan pembelian di antara dua reading.

### Analytics

7.  Rata-rata harian dihitung dari interval yang valid.
8.  Estimasi saldo dibedakan dari saldo aktual.
9.  Estimasi nilai energi menggunakan tarif yang berlaku.
10. Estimasi hari tidak ditampilkan jika data tidak cukup.
11. Laporan bulanan menggunakan kebijakan atribusi yang konsisten.
12. Estimasi kalender dan reading-based tidak dicampur tanpa label.

### OCR

13. Hasil OCR dapat diperiksa dan dikoreksi.
14. OCR tidak menyimpan reading tanpa konfirmasi.
15. Hasil yang tidak meyakinkan dapat dialihkan ke input manual.

### Google Account and Drive

16. Pengguna dapat menggunakan aplikasi tanpa login Google.
17. Pengguna dapat login dan logout Google.
18. Display name ditampilkan setelah sign-in berhasil.
19. Login Google tidak otomatis dianggap sebagai izin Google Drive.
20. Pengguna dapat mengaktifkan backup Google Drive setelah memberikan
    izin.
21. Backup yang gagal tidak ditandai berhasil.
22. Restore memvalidasi file dan schema version.
23. Restore meminta konfirmasi sebelum mengganti data lokal.
24. Logout tidak menghapus data lokal.
25. Kegagalan koneksi tidak merusak database lokal.

### Data Integrity

26. Perubahan transaksi historis memicu kalkulasi ulang.
27. Data backup dapat dipulihkan dengan relasi yang utuh.
28. Semua calculation engine memiliki unit test.
29. Backup/restore memiliki integration test untuk kasus berhasil dan
    gagal.

------------------------------------------------------------------------

## 14. Implementation Roadmap

  Phase   Deliverable
  ------- ---------------------------------------
  1       Project foundation and architecture
  2       Room database and migrations
  3       Meter setup and initial balance
  4       Token purchase workflow
  5       Meter reading workflow
  6       Calculation engine and unit tests
  7       Dashboard and transaction history
  8       Monthly reports and tariff management
  9       Google sign-in and profile
  10      Google Drive backup and restore
  11      CameraX and OCR
  12      Notifications and export
  13      QA, security review, and release

------------------------------------------------------------------------

## 15. Open Technical Decisions

Hal-hal berikut perlu diputuskan pada tahap technical design:

1.  Pilihan mekanisme Google Identity/Credential Manager yang kompatibel
    dengan target Android.
2.  Strategi otorisasi Google Drive dan scope minimum.
3.  Apakah backup menggunakan `appDataFolder` atau folder yang terlihat
    pengguna.
4.  Format backup: database snapshot atau format data terstruktur yang
    versioned.
5.  Kebijakan automatic backup dan batas frekuensi.
6.  Strategi konflik ketika perangkat lokal dan backup cloud sama-sama
    berubah.
7.  Kebijakan penyimpanan foto meter hasil OCR.
8.  Periode default untuk perhitungan rata-rata penggunaan.

Keputusan tersebut tidak boleh mengurangi kemampuan aplikasi untuk
digunakan secara offline.

------------------------------------------------------------------------

## 16. Product Success Criteria

TokenTrack dianggap berhasil mencapai MVP apabila:

-   Pengguna dapat mencatat pembelian dan meter reading tanpa
    spreadsheet.
-   Perhitungan saldo dan pemakaian dapat direkonsiliasi dengan contoh
    Google Sheets.
-   Pengguna dapat mengetahui saldo aktual dan estimasi saldo.
-   Pengguna dapat melihat estimasi biaya dan sisa hari.
-   Pengguna dapat mengakses laporan bulanan.
-   Pengguna dapat melakukan backup dan restore melalui Google Drive.
-   Pengguna dapat menggunakan aplikasi tanpa login.
-   Pengguna dapat memulihkan data di perangkat lain melalui akun Google
    yang sama.

**End of PRD v1.2**
