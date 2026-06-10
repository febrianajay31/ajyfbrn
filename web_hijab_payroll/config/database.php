<?php
/**
 * DATABASE CONNECTION - NATIVE PHP 8
 * Menggunakan PDO (PHP Data Objects) untuk Keamanan & Prepared Statements
 */

define('DB_HOST', 'localhost');
define('DB_USER', 'root');
define('DB_PASS', ''); // Bypass default XAMPP
define('DB_NAME', 'hijab_payroll_db');

try {
    // Larik opsi koneksi PDO yang aman
    $options = [
        PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION, // Menyalakan laporan error exception
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,       // Fetch database as associative array
        PDO::ATTR_EMULATE_PREPARES   => false,                  // Menggunakan prepared statement native
        PDO::MYSQL_ATTR_INIT_COMMAND => "SET NAMES utf8mb4"     // Memastikan karakter set mendukung emotikon/simbol
    ];
    
    // Inisialisasi DSN pdo mysql
    $dsn = "mysql:host=" . DB_HOST . ";dbname=" . DB_NAME . ";charset=utf8mb4";
    $pdo = new PDO($dsn, DB_USER, DB_PASS, $options);
    
} catch (PDOException $e) {
    // Menampilkan pesan tertata saat gagal koneksi
    die("Koneksi Database Gagal: " . $e->getMessage());
}
?>
