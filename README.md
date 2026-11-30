# Cross-Border Baggage Tracking System

**Sistem Pelacakan & Manajemen Bagasi Lintas Negara**

Aplikasi desktop berbasis Java Swing untuk mengelola proses *check-in*, perhitungan tarif penanganan, pemantauan pergerakan (*real-time tracking*), hingga simulasi transit bagasi penerbangan internasional. Proyek ini dikembangkan sebagai Tugas Akhir mata kuliah **Pemrograman Berbasis Objek (PBO)**.

## Daftar Isi

* [Fitur Utama](#fitur-utama)
* [Implementasi Konsep PBO & Java Lanjutan](#implementasi-konsep-pbo--java-lanjutan)
* [Struktur Proyek](#struktur-proyek)
* [Aturan Bisnis & Perhitungan Tarif](#aturan-bisnis--perhitungan-tarif)
* [Cara Menjalankan Aplikasi](#cara-menjalankan-aplikasi)
* [Anggota Kelompok 1](#anggota-kelompok-1)

## Fitur Utama

1. **Registrasi Bagasi (Konter Check-In):** Mendukung pendaftaran bagasi dengan validasi input otomatis sesuai kategori (*Reguler*, *Fragile*, dan *Oversize*).
2. **Pencarian Multi-Mode:** Mencari data bagasi secara spesifik menggunakan **ID Tag** atau mencari seluruh bagasi milik penumpang berdasarkan **Nama Penumpang & Nomor Penerbangan**.
3. **Monitoring & Kontrol Checkpoint:** Melacak posisi terkini bagasi melalui 4 tahapan standar penerbangan internasional:
   * *Konter Check-In*
   * *Pemindaian Keamanan (X-Ray & Bea Cukai)*
   * *Lambung Pesawat (In-Transit)*
   * *Conveyor Belt Bandara Tujuan*
4. **Simulasi Transit Otomatis (Multithreading):** Simulasi perpindahan pos pemeriksaan secara otomatis di latar belakang tanpa membekukan antarmuka pengguna (UI).
5. **Log Riwayat & Instruksi Penanganan:** Menampilkan catatan waktu (*timestamp*) setiap perpindahan lokasi serta prosedur penanganan khusus sesuai jenis bagasi.
6. **Persistensi Data (Ekspor & Impor CSV):** Menyimpan dan memuat ulang data bagasi ke/dari berkas `.csv`.

## Implementasi Konsep PBO & Java Lanjutan

Proyek ini dirancang dengan menerapkan pilar-pilar utama Pemrograman Berbasis Objek dan fitur bahasa Java:

| Konsep | Implementasi dalam Kode |
| :--- | :--- |
| **Abstraction** | Kelas abstrak `Bagasi` (turunan dari `KargoBandara`) mendefinisikan kerangka atribut dasar dan kontrak metode seperti `hitungBiayaPenanganan()`, `getJenisBagasi()`, dan `getInstruksiPenanganan()`. |
| **Inheritance** | Kelas `BagasiReguler`, `BagasiFragile`, dan `BagasiOversize` mewarisi atribut dan perilaku dasar dari kelas induk `Bagasi`. |
| **Polymorphism (Overriding)** | Setiap subclass meng-override `hitungBiayaPenanganan()` dan `getInstruksiPenanganan()` dengan formula tarif dan aturan keselamatan yang berbeda. |
| **Polymorphism (Overloading)** | Kelas `ManajemenBagasi` menyediakan dua metode `cariBagasi(String nomorTag)` dan `cariBagasi(String namaPenumpang, String nomorPenerbangan)`. |
| **Encapsulation** | Atribut sensitif seperti `lokasiTerkini` dan `riwayatPelacakan` disembunyikan dengan modifier `private`. Perubahan lokasi hanya dapat dilakukan melalui metode terkontrol `perbaruiLokasi()` dan riwayat dikembalikan menggunakan `Collections.unmodifiableList()`. |
| **Exception Handling & Assertion** | Menggunakan *Custom Checked Exception* (`BagasiException`) untuk validasi aturan bisnis (misal: batas berat maksimal bagasi reguler) serta `assert` untuk memverifikasi invarian internal. |
| **Multithreading & Synchronization** | Kelas `SimulasiTransitThread` memperluas `Thread` untuk menjalankan simulasi transit secara asinkron, dipadukan dengan `SwingUtilities.invokeLater()` dan keyword `synchronized` pada kelas `Bagasi` agar *thread-safe*. |
| **File I/O** | Kelas `PenyimpananBagasi` memanfaatkan `BufferedWriter` dan `BufferedReader` untuk serialisasi dan deserialisasi data ke format CSV. |

## Struktur Proyek

```text
├── SistemBagasiGUI.java         # Antarmuka pengguna (Java Swing) & titik masuk program (main)
├── ManajemenBagasi.java         # Pengelola koleksi objek bagasi & fitur pencarian (Overloading)
├── Bagasi.java                  # Kelas abstrak induk dengan logika enkapsulasi checkpoint
├── BagasiReguler.java           # Subclass untuk bagasi standar (maks. 32 kg)
├── BagasiFragile.java           # Subclass untuk barang pecah belah / sensitif
├── BagasiOversize.java          # Subclass untuk barang berdimensi besar
├── BagasiException.java         # Custom exception untuk validasi domain bagasi
├── SimulasiTransitThread.java   # Thread latar belakang untuk simulasi perpindahan lokasi
└── PenyimpananBagasi.java       # Utilitas ekspor dan impor data ke format CSV
```

*(Catatan: Pastikan kelas induk `KargoBandara.java` juga berada dalam direktori yang sama saat kompilasi).*

## Aturan Bisnis & Perhitungan Tarif

Setiap kategori bagasi memiliki skema biaya penanganan internasional yang berbeda:

1. **Bagasi Reguler:**
   * Gratis bagasi hingga **20.0 kg** (hanya dikenakan biaya admin internasional **Rp 50.000**).
   * Kelebihan berat dikenakan tarif **Rp 75.000 / kg**.
   * Batas maksimal berat adalah **32.0 kg** (jika melebihi, sistem akan melempar `BagasiException`).
2. **Bagasi Fragile:**
   * Biaya tambahan (*surcharge*) asuransi & bantalan khusus sebesar **Rp 175.000** + **Rp 60.000 / kg**.
3. **Bagasi Oversize:**
   * Biaya tambahan (*surcharge*) alat angkut khusus sebesar **Rp 250.000** + **Rp 85.000 / kg**.

## Cara Menjalankan Aplikasi

### Prasyarat

* **Java Development Kit (JDK)** versi 11 atau yang lebih baru.

### Kompilasi & Eksekusi via Terminal

1. Buka terminal/command prompt dan arahkan ke direktori tempat berkas `.java` disimpan:
   ```bash
   cd path/ke/folder-proyek
   ```
2. Kompilasi seluruh berkas Java:
   ```bash
   javac *.java
   ```
3. Jalankan aplikasi (disarankan menambahkan flag `-ea` untuk mengaktifkan pengecekan *assertion*):
   ```bash
   java -ea SistemBagasiGUI
   ```
### Alternatif (Menggunakan File .jar)

1. Buka terminal/command prompt dan arahkan ke direktori tempat berkas `SistemBagasiInternasional.jar` disimpan
2. Ketik perintah berikut ini untuk menjalankan aplikasi:
```bash
java -ea -jar SistemBagasiInternasional.jar
```

## Anggota Kelompok 1

**Mata Kuliah:** Pemrograman Berbasis Objek

| No | Nama Lengkap | NIM |
| :---: | :--- | :---: |
| 1 | IRAWAN PRASETYO | L0125016 |
| 2 | MUHAMMAD ENNO RAMADHAN AL FIRDAUS | L0125024 |
| 3 | MUHAMMAD YOGA PRAKASA | L0125056 |
| 4 | ANDRA SATRIA ARDIANSYAH | L0125072 |
