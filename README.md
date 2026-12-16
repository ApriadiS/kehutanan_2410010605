# SIKPH Kehutanan — Sistem Informasi Pengelolaan Hutan

Aplikasi desktop berbasis **Java Swing** dan **MySQL** untuk pengelolaan wilayah kehutanan, inventarisasi petak ukur & tegakan pohon, operasional produksi hasil hutan, perizinan kelola, pencatatan kerusakan/kehilangan lengkap dengan bukti foto (`LONGBLOB`), serta pelaporan makro luas hutan dan PNBP.

Aplikasi ini dirancang dengan arsitektur modular dan telah dikemas dalam format **portable `.exe` Windows (tanpa installer & tanpa perlu instal Java terpisah)** pada folder `release/`.

---

## Daftar Isi

1. [Identitas Pengembang & Akademik](#identitas-pengembang--akademik)
2. [Fitur Utama & Modul Aplikasi](#fitur-utama--modul-aplikasi)
3. [Arsitektur & Relasi Basis Data](#arsitektur--relasi-basis-data)
4. [Teknologi & Library](#teknologi--library)
5. [Struktur Direktori Proyek](#struktur-direktori-proyek)
6. [Persiapan Database (Wajib Sebelum Menjalankan)](#persiapan-database-wajib-sebelum-menjalankan)
7. [Cara Menjalankan Aplikasi](#cara-menjalankan-aplikasi)
   - [Opsi 1: Menjalankan Langsung Versi Portable `.exe` di Folder `release/` (Disarankan)](#opsi-1-menjalankan-langsung-versi-portable-exe-di-folder-release-disarankan)
   - [Opsi 2: Menjalankan dari Source Code di Apache NetBeans IDE](#opsi-2-menjalankan-dari-source-code-di-apache-netbeans-ide)
   - [Opsi 3: Menjalankan File `.jar` via Terminal / PowerShell](#opsi-3-menjalankan-file-jar-via-terminal--powershell)
8. [Panduan Penggunaan & Alur Input Data](#panduan-penggunaan--alur-input-data)
9. [Build Ulang Portable `.exe`](#build-ulang-portable-exe)
10. [Pemecahan Masalah (Troubleshooting)](#pemecahan-masalah-troubleshooting)

---

## Identitas Pengembang & Akademik

| Keterangan | Detail |
| :--- | :--- |
| **Nama** | Apriadi Salim |
| **NPM** | 2410010605 |
| **Kelas** | 5A Non Reguler Banjarmasin |
| **Program Studi** | S1 Teknik Informatika |
| **Universitas** | UNISKA Muhammad Arsyad Al Banjari Banjarmasin |
| **Mata Kuliah** | Pemrograman Berbasis Object 2 |
| **Versi Aplikasi** | 1.0.0 |
| **Referensi Jurnal** | [E-Journal Politeknik Harapan Bersama — Artikel #6262](https://ejournal.poltekharber.ac.id/index.php/informatika/article/view/6262) |

---

## Fitur Utama & Modul Aplikasi

### 1. Autentikasi & Manajemen Hak Akses
* Login terhubung langsung ke tabel `users` dengan manajemen sesi terpusat (`core.Session`).
* Pembatasan menu berbasis hak akses:
  * **`admin`**: Akses penuh ke seluruh modul termasuk **Manajemen Users**.
  * **`user`**: Akses penuh ke dashboard dan seluruh modul operasional kehutanan.
* Proteksi penghapusan akun yang sedang aktif login.
* Deteksi otomatis koneksi MySQL/XAMPP saat login agar tidak memunculkan error beruntun apabila layanan database belum aktif.

### 2. Dashboard Monitoring Interaktif (`frameUtama`)
* **8 Kartu KPI Ringkasan:** Total Petak Ukur, Total BDH, Total RPH, Total Petak Hutan, Izin Kelola Aktif, Jenis Potensi (HHK + HHBK), Catatan Produksi, dan Total PNBP.
* **Strip Ringkasan Makro:** Menampilkan akumulasi Luas Hutan Lindung, Luas Hutan Produksi, dan Total Insiden Kerusakan/Kehilangan.
* **Grafik Batang Dinamis (`BarChartPanel`):** Visualisasi distribusi luas wilayah per BDH serta tren nominal PNBP per tahun yang otomatis mengikuti perubahan data di modul CRUD.
* **3 Tab Rekapitulasi:** Estimasi Volume Hasil Hutan per Hektare, Rekap Produksi Hutan, serta Log Kerusakan & Kehilangan.

### 3. Daftar Lengkap 16 Form Aplikasi (13 Modul CRUD + Login, Dashboard, About)

| No | Kategori | Form / Class | Tabel DB | Keterangan & Fitur Khusus |
| :-: | :--- | :--- | :--- | :--- |
| 1 | Autentikasi | `features.auth.frameLogin` | `users` | Validasi koneksi DB, login role `admin`/`user`. |
| 2 | Dashboard | `features.dashboard.frameUtama` | *Semua* | Sidebar navigasi, 8 KPI, 2 grafik, 3 tab rekap. |
| 3 | Wilayah | `features.bdh.frameBdh` | `bdh` | Master Bagian Daerah Hutan; dilengkapi demo perbandingan **PreparedStatement (`DbCrud`) vs Statement Manual**. |
| 4 | Wilayah | `features.rph.frameRph` | `rph` | Master Resort Pemangkuan Hutan (relasi ke `bdh`). |
| 5 | Wilayah | `features.petak.framePetak` | `petak` | Master Petak Hutan (relasi ke `rph`, `hhk`, `hhbk`). |
| 6 | Potensi | `features.hhk.frameHhk` | `hhk` | Master Hasil Hutan Kayu & jenis tegakan. |
| 7 | Potensi | `features.hhbk.frameHhbk` | `hhbk` | Master Hasil Hutan Bukan Kayu. |
| 8 | Inventarisasi | `features.inventarisasi.frameDataUtama` | `data_utama` | Formulir lapangan **25 atribut Petak Ukur** dengan *auto-scroll* dan `JDateChooser`. |
| 9 | Inventarisasi | `features.inventarisasi.frameDataTegak` | `data_tegak` | Pendataan pohon (keliling & tinggi) per Petak Ukur untuk kalkulasi estimasi volume di Dashboard. |
| 10 | Operasional | `features.produksi.frameProduksi` | `produksi` | Pencatatan berat/volume produksi HHK & HHBK per petak. |
| 11 | Operasional | `features.izin.frameIzinKelola` | `izin_kelola` | Perizinan berusaha kelompok tani hutan (KTH), nomor SK, dan luas izin. |
| 12 | Gangguan | `features.kerusakan.frameRusakHilang` | `rusak_hilang` | Log insiden & koordinat dengan **upload & preview foto bukti (`LONGBLOB`, maks 5 MB)**. |
| 13 | Makro | `features.makro.frameLuasHutan` | `luas_hutan` | Rekapitulasi luas hutan lindung, produksi, dan total otomatis. |
| 14 | Makro | `features.makro.framePnbp` | `pnbp` | Pencatatan nominal PNBP tahunan (terhubung ke grafik PNBP Dashboard). |
| 15 | Administrasi | `features.users.frameUsers` | `users` | Manajemen akun (khusus `admin`); password boleh dikosongkan saat Ubah jika tidak diganti. |
| 16 | Informasi | `features.about.frameAbout` | — | Profil pengembang dengan avatar lingkaran, info mata kuliah, dan tautan jurnal yang dapat diklik langsung ke browser. |

### 4. Penyempurnaan UI/UX Desktop
* **Tema & Branding Kustom:** Menggunakan **FlatLaf** dengan palet hijau kehutanan, ikon kustom di seluruh jendela serta taskbar Windows, dan judul aplikasi **SIKPH Kehutanan**.
* **State Tombol CRUD & Badge Mode:**
  * **Mode Tambah Baru (`● Mode: Tambah Baru` — Hijau):** Tombol `Simpan` aktif; `Ubah` & `Hapus` nonaktif.
  * **Mode Edit Data (`● Mode: Edit Data (ID #...)` — Oranye):** Saat baris tabel diklik, tombol `Simpan` nonaktif; `Ubah` & `Hapus` aktif; teks tombol `Reset` berubah menjadi `Batal`.
* **Sorting Header & Format Angka Otomatis:** Seluruh tabel mendukung pengurutan kolom (`RowSorter`) dengan pemetaan indeks aman (`getSelectedModelRow`), format otomatis mata uang Rupiah (`Rp 150.000.000`) & angka desimal rata kanan, serta counter jumlah data di bawah tabel.
* **Shortcut Keyboard:** Tekan **`Esc`** pada form CRUD untuk reset/batal ke Mode Tambah Baru, atau menutup jendela *About*.
* **Auto-Refresh Dropdown Relasi:** Dropdown pada form berelasi otomatis memuat data terbaru saat jendela form kembali aktif (*window focus*) tanpa perlu menutup dan membuka ulang form.

---

## Arsitektur & Relasi Basis Data

Aplikasi menerapkan arsitektur modular berbasis paket `core` (komponen bersama) dan `features` (modul independen):

* **`core.Config`**: Membaca konfigurasi koneksi MySQL dari file eksternal `config.properties`.
* **`core.DbCrud`**: Pengelola koneksi tunggal (*singleton connection*), operasi CRUD dinamis berbasis `PreparedStatement`, `duplicateKey`, pembacaan/penulisan `LONGBLOB`, pengisian `JTable` + counter baris, serta pengisian `JComboBox` yang mempertahankan pilihan saat *refresh*.
* **`core.UIHelper`**: Sentralisasi tema FlatLaf, ikon multi-resolusi (16/32/64/128 px), builder layout CRUD responsif (`MigLayout`), renderer tabel Rupiah/angka, manajemen *state* tombol CRUD, shortcut `Esc`, dan *auto-refresh*.
* **`core.Validator`**: Validasi input wajib isi serta konversi aman tipe `Integer`, `Long`, dan `Double`.
* **`core.Session` & `core.ComboItem`**: Penyimpanan sesi pengguna login dan model pasangan `(id, label)` untuk dropdown relasi.

### Alur Relasi Tabel Utama
```text
bdh ──► rph ──► petak ──┬──► produksi (terhubung ke hhk / hhbk)
                        ├──► izin_kelola
                        ├──► data_utama ──► data_tegak (terhubung ke hhk / hhbk)
                        └──► rusak_hilang (opsional terhubung ke data_tegak)

Tabel Independen / Makro: hhk, hhbk, luas_hutan, pnbp, users
```

---

## Teknologi & Library

| Komponen | Spesifikasi / Versi | Fungsi |
| :--- | :--- | :--- |
| **Bahasa & Runtime** | Java (JDK 21+ / JDK 27), Java Swing | Pengembangan antarmuka desktop & logika aplikasi |
| **IDE & Build Tool** | Apache NetBeans IDE (Ant + `jpackage`) | Pengembangan form GUI & packaging portable `.exe` |
| **Database** | MySQL / MariaDB (via XAMPP) | Penyimpanan data relasional & foto bukti (`LONGBLOB`) |
| **FlatLaf** | `flatlaf-3.5.4.jar` | Look & Feel modern & konsisten |
| **MigLayout** | `miglayout-swing-11.4.2.jar`, `miglayout-core-11.4.2.jar` | Layout form & dashboard responsif |
| **JCalendar** | `jcalendar` | Komponen kalender (`JDateChooser`) |
| **MySQL Connector** | `mysql-connector-java` | Driver JDBC untuk koneksi ke MySQL |

---

## Struktur Direktori Proyek

```text
kehutanan_2410010605/
├── src/
│   ├── assets/                        # icon.png (ikon aplikasi) & profile.jpg/png (foto About)
│   ├── core/                          # Config, DbCrud, Session, UIHelper, Validator, ComboItem
│   ├── features/
│   │   ├── about/                     # frameAbout
│   │   ├── auth/                      # frameLogin
│   │   ├── bdh/                       # frameBdh
│   │   ├── dashboard/                 # frameUtama, BarChartPanel
│   │   ├── hhbk/                      # frameHhbk
│   │   ├── hhk/                       # frameHhk
│   │   ├── inventarisasi/             # frameDataUtama, frameDataTegak
│   │   ├── izin/                      # frameIzinKelola
│   │   ├── kerusakan/                 # frameRusakHilang
│   │   ├── makro/                     # frameLuasHutan, framePnbp
│   │   ├── petak/                     # framePetak
│   │   ├── produksi/                  # frameProduksi
│   │   ├── rph/                       # frameRph
│   │   └── users/                     # frameUsers
│   └── kehutanan_2410010605/          # Main class (entry point)
├── lib/                               # Dependensi JAR eksternal
├── dist/                              # Hasil kompilasi JAR & lib dari NetBeans
├── release/
│   └── SIKPH Kehutanan/               # Paket Portable siap pakai (tanpa installer)
│       ├── SIKPH Kehutanan.exe        # Executable utama Windows
│       ├── config.properties          # Konfigurasi koneksi DB untuk versi portable
│       ├── app/                       # JAR aplikasi & seluruh library
│       └── runtime/                   # Java Runtime bawaan (jlink)
├── config.properties                  # Konfigurasi koneksi DB (development)
├── icon.ico                           # Ikon Windows 256x256 untuk executable
└── build.xml                          # Skrip Ant dengan target otomatis build-exe
```

---

## Persiapan Database (Wajib Sebelum Menjalankan)

Langkah ini wajib dilakukan terlebih dahulu baik saat menjalankan versi portable `.exe` maupun dari NetBeans:

1. Buka **XAMPP Control Panel**, lalu klik **Start** pada layanan **Apache** dan **MySQL** hingga keduanya berstatus hijau (*Running*).
2. Buka **phpMyAdmin** melalui browser di `http://localhost/phpmyadmin`.
3. Buat database baru sesuai nama pada `config.properties` (bawaan: `db_kehutanan`), lalu buka tab **Import** dan unggah file `.sql` database proyek ini.
4. Periksa isi file **`config.properties`** dan sesuaikan jika port/username/password MySQL di komputer berbeda:
   ```properties
   db.host=localhost
   db.port=3306
   db.name=db_kehutanan
   db.user=root
   db.pass=
   ```
5. **Akun Login Default:**
   * **Username:** `admin`
   * **Password:** `admin123`

---

## Cara Menjalankan Aplikasi

### Opsi 1: Menjalankan Langsung Versi Portable `.exe` di Folder `release/` (Disarankan)

Versi di folder `release/` adalah paket **siap pakai (portable)** yang sudah membawa *Java Runtime* sendiri di dalamnya, sehingga dapat dijalankan di komputer Windows mana pun **tanpa perlu menginstal JDK/JRE atau NetBeans**.

1. Pastikan layanan **MySQL di XAMPP** sudah berjalan dan database sudah di-import.
2. Buka folder:
   ```text
   release\SIKPH Kehutanan\
   ```
3. *(Opsional)* Jika komputer tujuan memakai nama database atau password MySQL berbeda, edit file **`config.properties`** yang berada **di dalam folder `release\SIKPH Kehutanan\`** (sejajar dengan file `.exe`) menggunakan Notepad.
4. Klik dua kali file **`SIKPH Kehutanan.exe`**.
5. Jendela Login **SIKPH Kehutanan** akan langsung terbuka tanpa jendela konsol hitam (CMD), lengkap dengan ikon dan nama aplikasi di taskbar Windows.
6. Login menggunakan akun default (`admin` / `admin123`).

> **Catatan Distribusi / Pemindahan ke Komputer Lain:**
> Jangan memindahkan file `SIKPH Kehutanan.exe` sendirian. Salin atau kompres **seluruh folder `SIKPH Kehutanan`** (berisi `SIKPH Kehutanan.exe`, `config.properties`, folder `app\`, dan folder `runtime\`) bersama file `.sql` database menjadi satu file `.zip`.

---

### Opsi 2: Menjalankan dari Source Code di Apache NetBeans IDE

1. Pastikan **JDK 21+** (disarankan sesuai JDK proyek) dan **Apache NetBeans IDE** sudah terinstal.
2. Buka NetBeans, lalu pilih **File > Open Project...** dan arahkan ke folder `kehutanan_2410010605`.
3. Pastikan file `config.properties` di root proyek sesuai dengan pengaturan MySQL lokal.
4. Tekan **`F11`** (*Build Project*) untuk mengompilasi kode sumber.
5. Tekan **`F6`** (*Run Project*) untuk menjalankan aplikasi.

---

### Opsi 3: Menjalankan File `.jar` via Terminal / PowerShell

Jika JDK sudah terpasang di sistem dan folder `dist/` sudah terbentuk dari hasil *Build*:

```powershell
cd "kehutanan_2410010605"
java --enable-native-access=ALL-UNNAMED -jar "dist\kehutanan_2410010605.jar"
```

---

## Panduan Penggunaan & Alur Input Data

### Urutan Pengisian Data yang Disarankan
Karena beberapa tabel saling terhubung melalui *Foreign Key*, pengisian data baru dari awal sebaiknya mengikuti urutan berikut:
1. **Data Master Wilayah & Potensi:** Isi **Data BDH** → **Data RPH** → **Potensi Kayu (HHK)** & **Bukan Kayu (HHBK)** → **Data Petak**.
2. **Data Inventarisasi:** Isi **Data Utama (Petak Ukur)** terlebih dahulu sebelum mengisi **Data Tegakan (Pohon)**.
3. **Data Operasional & Gangguan:** Isi **Produksi Hutan**, **Izin Kelola Hutan**, dan **Kerusakan / Kehilangan** (klik **Pilih Foto** untuk melampirkan gambar JPG/PNG maks 5 MB, lalu klik **Preview** untuk melihatnya kembali).
4. **Data Makro:** Isi **Luas Hutan** dan **Data PNBP** untuk memperbarui strip makro dan grafik di Dashboard.

### Kontrol Cepat pada Setiap Form CRUD
* **Tambah Data:** Pastikan badge berstatus `● Mode: Tambah Baru`, isi kolom input, lalu klik **Simpan**.
* **Ubah / Hapus Data:** Klik salah satu baris di tabel hingga badge berubah menjadi `● Mode: Edit Data (ID #...)`, lakukan perubahan lalu klik **Ubah**, atau klik **Hapus** untuk menghapus data terpilih.
* **Batal / Reset Cepat:** Klik tombol **Reset / Batal** atau tekan tombol **`Esc`** pada keyboard.
* **Urutkan & Cari Data:** Klik judul kolom pada tabel untuk mengurutkan (*ascending/descending*), atau ketik kata kunci di kotak pencarian kanan atas untuk memfilter secara *real-time*.

---

## Build Ulang Portable `.exe`

Jika ada perubahan kode sumber dan ingin memperbarui isi folder `release/SIKPH Kehutanan/`:

### Cara 1: Otomatis 1 Klik dari NetBeans (Disarankan)
Target Ant **`build-exe`** sudah dikonfigurasi di `build.xml` untuk mengompilasi `.jar`, membangun ulang *app-image* lewat `jpackage`, dan menyalin `config.properties` secara otomatis:
1. Di NetBeans, buka tab **Files** (di sebelah tab *Projects*).
2. Klik kanan **`build.xml`** > **Run Target** > **Other Targets** > **`build-exe`**.
3. Tunggu hingga muncul **`BUILD SUCCESSFUL`** (sekitar 10–15 detik). Hasil terbaru langsung tersedia di `release\SIKPH Kehutanan\`.

### Cara 2: Manual via PowerShell
Pastikan sudah menjalankan **Build (`F11`)** di NetBeans terlebih dahulu, lalu jalankan di root proyek:
```powershell
$jp = (Get-ChildItem "C:\Program Files\Java" -Recurse -Filter "jpackage.exe" -ErrorAction SilentlyContinue | Select-Object -Last 1).FullName
Remove-Item -Recurse -Force release -ErrorAction SilentlyContinue
& $jp --type app-image --name "SIKPH Kehutanan" --app-version "1.0.0" --vendor "Apriadi Salim" --input dist --main-jar kehutanan_2410010605.jar --main-class kehutanan_2410010605.Kehutanan_2410010605 --icon icon.ico --dest release --java-options "--enable-native-access=ALL-UNNAMED"
Copy-Item config.properties "release\SIKPH Kehutanan\" -Force
```

---

## Pemecahan Masalah (Troubleshooting)

| Masalah | Penyebab Umum | Solusi |
| :--- | :--- | :--- |
| Muncul dialog **"Koneksi Database Gagal"** saat Login | Layanan MySQL di XAMPP belum aktif atau nama database/password salah. | Nyalakan **MySQL** di XAMPP Control Panel dan pastikan `db.name`, `db.user`, dan `db.pass` di `config.properties` sudah tepat. |
| Perubahan `config.properties` tidak berpengaruh saat membuka `.exe` | File yang diedit adalah `config.properties` di folder root proyek, bukan yang di dalam folder `release`. | Edit `config.properties` yang berada di **`release\SIKPH Kehutanan\config.properties`** sejajar dengan `SIKPH Kehutanan.exe`. |
| Windows memunculkan peringatan **Windows protected your PC (SmartScreen)** saat membuka `.exe` | File `.exe` portable tidak ditandatangani sertifikat berbayar (*unsigned*). | Klik **More info** lalu klik **Run anyway**. |
| Aplikasi gagal *Clean and Build* atau `build-exe` gagal menghapus folder `release` | File `SIKPH Kehutanan.exe` masih terbuka/berjalan di latar belakang sehingga folder terkunci oleh Windows. | Tutup aplikasi `SIKPH Kehutanan` terlebih dahulu (cek Task Manager jika masih aktif), lalu jalankan ulang `build-exe`. |
| Error `Failed to update icon` saat menjalankan `jpackage` | Format `icon.ico` tidak standar atau resolusinya melebihi 256×256 px. | Pastikan `icon.ico` menggunakan format `.ico` valid berukuran 256×256 px (atau matikan *Real-time protection* antivirus sementara saat build). |
| Foto profil pada menu **About** hanya menampilkan inisial **AS** | File `profile.jpg` atau `profile.png` belum ada di `src/assets/`. | Simpan file foto dengan nama `profile.jpg` atau `profile.png` ke dalam folder `src/assets/`, lalu jalankan ulang **Build (`F11`)** atau **`build-exe`**. |