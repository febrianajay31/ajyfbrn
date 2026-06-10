# PANDUAN INSTALASI & DOKUMENTASI SISTEM penggajian KONVEKSI HIJAB

Aplikasi ini dirakit menggunakan arsitektur bersih bergaya **Model-View-Controller (MVC) Sederhana** menggunakan teknologi **PHP 8 Native** (bebas framework tambahan) dan **MySQL Berkeamanan Tinggi**. 

Dokumen ini menjelaskan struktur folder, cara memasang di editor VS Code, konfigurasi web server lokal (XAMPP), serta rancangan API untuk komunikasi data dengan Android di kemudian hari.

---

## 1. STRUKTUR FOLDER PROYEK WEB

Dalam XAMPP (`htdocs/payroll_hijab/`), struktur folder dirancang seperti berikut:

```text
payroll_hijab/
│
├── config/
│   ├── database.php        <-- Koneksi aman PDO & konfigurasi UTF8
│   └── security.php        <-- Middleware Keamanan (Anti-XSS, CSRF, Rate-Limit, Session Lock)
│
├── admin/                  <-- Modul Administratif Khusus Admin
│   ├── dashboard.php       <-- Statistik, Grafik Produktivitas, Realtime Audit Logs
│   ├── karyawan.php        <-- Mengelola Data Karyawan (CRUD, Toggle Status, Reset Sandi)
│   ├── produk.php          <-- Mengatur Harga kompensasi Jasa per Hijab (Jahit, Payet, Kemas, Resi)
│   ├── cuti.php            <-- Verifikasi dan Persetujuan Cuti Karyawan
│   └── gaji.php            <-- Rekap Gaji Otomatis, Cetak Slip, Transfer, Ekspor Keuangan
│
├── karyawan/               <-- Modul Khusus Karyawan
│   ├── dashboard.php       <-- Input laporan pengerjaan otomatis harian, Belanja operasional, & Status Cuti
│   └── slip_gaji.php       <-- Memeriksa Rincian Pendapatan, Cetak Slip Bluetooth, & Unduh Laporan
│
├── database.sql            <-- Skema Database Relasional Lengkap
├── login.php               <-- Form Masuk (Anti-Bruteforce & CSRF token)
├── register.php            <-- Pendaftaran mandiri karyawan baru
├── lupa_password.php       <-- Atur ulang kata sandi mandiri ke default
└── logout.php              <-- Pembersihan total session & logbook aktivitas
```

---

## 2. CARA INSTALASI PADA VS CODE (VISUAL STUDIO CODE)

1. **Jalankan Editor VS Code**: Buka aplikasi VS Code di perangkat Anda.
2. **Buka Folder Proyek**: Klik `File` -> `Open Folder` lalu arahkan ke lokasi folder proyek `payroll_hijab` yang ditaruh di dalam direktori server lokal.
3. **Konfigurasi Rekomendasi Ekstensi**:
   - Pasang ekstensi **PHP Intelephense** guna memperoleh fitur pendeteksi error kode serta auto-complete instan.
   - Pasang ekstensi **MySQL Syntax** untuk pewarnaan sintaks berkas `database.sql` agar mudah dibaca.
   - Pasang ekstensi **PHP Server** (opsional) atau gunakan server bawaan XAMPP.

---

## 3. CARA MENJALANKAN DI SERVER LOKAL XAMPP

1. **Unduh & Pasang XAMPP**: Pastikan Anda telah memasang XAMPP (Direkomendasikan versi PHP 8.1 ke atas) di komputer Anda.
2. **Pindahkan Folder Proyek**:
   - Copy folder `web_hijab_payroll` ke dalam direktori:
     - Windows: `C:\xampp\htdocs\payroll_hijab`
     - macOS: `/Applications/XAMPP/htdocs/payroll_hijab`
3. **Nyalakan Layanan Web Server**:
   - Buka aplikasi **XAMPP Control Panel**.
   - Klik tombol **Start** pada layanan **Apache** dan **MySQL** hingga indikator berwarna hijau.
4. **Impor Skema Database Relasional**:
   - Buka browser Anda dan luncurkan URL: `http://localhost/phpmyadmin/`
   - Buat database baru dengan nama `hijab_payroll_db`.
   - Klik tab **Import** pada menu atas, pilih berkas `database.sql` dari folder proyek Anda, lalu klik tombol **Import** atau **Go** di bagian bawah.
5. **Jalankan Aplikasi Web**:
   - Akses browser dan buka tautan berikut: `http://localhost/payroll_hijab/login.php`
   - Gunakan akun demo untuk masuk dan menguji sistem:
     - **Admin**: Username: `admin` | Password: `admin`
     - **Karyawan**: Username: `ani` | Password: `ani`

---

## 4. BEST PRACTICE KEAMANAN SIBER YANG TERPASANG

Sistem ini didesain mengutamakan proteksi sistem tingkat tinggi:
* **Anti SQL Injection**: Tidak ada data mentah yang dimasukkan ke dalam query. Koneksi database menggunakan PDO `prepare()` statement sehingga semua parameter input dinetralkan sepenuhnya sebelum dieksekusi oleh mesin SQL.
* **Anti Cross-Site Scripting (XSS)**: Semua output string text dari database disaring menggunakan fungsi `htmlspecialchars()` sebelum dirender ke HTML, guna mencegah penyisipan skript jahat `<script>`.
* **Cross-Site Request Forgery (CSRF) Protection**: Dilengkapi generate token kriptografi acak satu arah yang divalidasi pada setiap transaksi form POST demi menjamin form dikirim asli oleh user bersangkutan.
* **Session Hijacking Mitigation**: Pengaturan parameter Cookie diaktifkan dengan modus `httponly` (JS tidak dapat mencuri cookie session) dan `session_regenerate_id()` otomatis saat login berhasil agar ID session lama diganti secara konstan.
* **Anti-Bruteforce Rate Limiting**: Membatasi maksimal 5kali login gagal, jika melampaui batas, sistem akan mengunci proses login secara temporer selama 5 menit guna menghambat serangan peretas menebak kata sandi.

---

## 5. RANCANGAN MIGRASI MENUJU INTEGRASI APLIKASI ANDROID (API READY)

Aplikasi PHP native ini dirancang sangat fleksibel untuk dikembangkan ke aplikasi Android di masa depan. Anda cukup mendaftarkan API endpoints pendeteksi JSON di dalam `/config` atau membuat sub-folder baru khusus API, misalnya `api/`.

Contoh implementasi Endpoint API untuk Autentikasi / Mengambil Daftar Jasa Hijab (`api/produk.php`):

```php
<?php
// api/produk.php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
require_once '../config/database.php';

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $stmt = $pdo->prepare("SELECT * FROM products ORDER BY id DESC");
    $stmt->execute();
    $products = $stmt->fetchAll();
    
    echo json_encode([
        "status" => "success",
        "data" => $products
    ]);
}
?>
```

Aplikasi **Android Kotlin Jetpack Compose** yang disertakan pada emulator ini merupakan miniatur klien yang mensimulasikan persis logika ini secara offline-dengan-Room database lokal, sehingga kelak pengembangan ke database cloud MySQL Anda hanya perlu mengubah repositori data untuk memanggil API HTTP Retrofit di endpoint `/api/` tersebut!
