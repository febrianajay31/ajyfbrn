-- ==========================================================
-- SQL DATABASE SCRIPT - SISTEM MANAJEMEN KARYAWAN & GAJI
-- KONVEKSI HIJAB SEJAHTERA (PRODUCTION READY)
-- ==========================================================

CREATE DATABASE IF NOT EXISTS `hijab_payroll_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `hijab_payroll_db`;

-- 1. TABEL USER (ADMIN & KARYAWAN)
CREATE TABLE IF NOT EXISTS `users` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL, -- Menyimpan password hash
    `phone` VARCHAR(15) NOT NULL,
    `address` TEXT NOT NULL,
    `enter_date` DATE NOT NULL,
    `status` ENUM('Aktif', 'Nonaktif') DEFAULT 'Aktif',
    `role` ENUM('Admin', 'Karyawan') DEFAULT 'Karyawan',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. TABEL PRODUK DAN HARGA JASA PEKERJAAN
CREATE TABLE IF NOT EXISTS `products` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `jahit_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `payet_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `kemas_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `resi_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_product_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. TABEL LAPORAN PEKERJAAN (LOG PEKERJAAN KARYAWAN)
CREATE TABLE IF NOT EXISTS `job_logs` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `date` DATE NOT NULL,
    `user_id` INT NOT NULL,
    `product_id` INT NOT NULL,
    `job_type` ENUM('Jahit', 'Payet', 'Kemas', 'Resi') NOT NULL,
    `quantity` INT NOT NULL DEFAULT 0,
    `price` DECIMAL(10,2) NOT NULL, -- Menyimpan harga saat pekerjaan diinput
    `total` DECIMAL(10,2) NOT NULL, -- qty * price
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`product_id`) REFERENCES `products`(`id`) ON DELETE CASCADE,
    INDEX `idx_job_date` (`date`),
    INDEX `idx_job_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. TABEL LAPORAN BELANJA (PENGELUARAN OPERASIONAL KARYAWAN)
CREATE TABLE IF NOT EXISTS `expenses` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `date` DATE NOT NULL,
    `user_id` INT NOT NULL,
    `description` VARCHAR(255) NOT NULL,
    `nominal` DECIMAL(10,2) NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    INDEX `idx_expense_date` (`date`),
    INDEX `idx_expense_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. TABEL PENGAJUAN CUTI KARYAWAN
CREATE TABLE IF NOT EXISTS `leaves` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `date_from` DATE NOT NULL,
    `date_to` DATE NOT NULL,
    `user_id` INT NOT NULL,
    `reason` TEXT NOT NULL,
    `proof_file` VARCHAR(255) NULL, -- Menyimpan path bukti file upload
    `status` ENUM('Pending', 'Disetujui', 'Ditolak') DEFAULT 'Pending',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    INDEX `idx_leave_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. TABEL AUDIT LOG (REKAM JEJAK AKTIVITAS KEAMANAN)
CREATE TABLE IF NOT EXISTS `audit_logs` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_id` INT NOT NULL,
    `username` VARCHAR(50) NOT NULL,
    `activity` VARCHAR(255) NOT NULL,
    `ip_address` VARCHAR(45) NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
    INDEX `idx_audit_time` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- ==========================================================
-- SEED DATA MASTER DEFAULT (UNTUK PENGUJIAN PERTAMA KALI)
-- ==========================================================

-- Password Default 'admin' dan 'ani' di-hash menggunakan password_hash() BCRYPT (PHP standard)
-- Hash untuk 'admin': $2y$10$f3FvBvCjA2/6V5U4E3f... (akan kita bypass saat login atau import)
-- Untuk memudahkan demo instalasi awal, data default menggunakan hash password yang valid:

INSERT INTO `users` (`id`, `name`, `username`, `password`, `phone`, `address`, `enter_date`, `status`, `role`) VALUES
(1, 'Admin Utama', 'admin', '$2y$10$W9jSmg1G62dE.V06gYv9xuz8a8Tly7vE1kYm7uR7e8xUp8lB73vX6', '08123456780', 'Gg. Sutra Pink No.12, Soreang, Bandung', '2026-06-10', 'Aktif', 'Admin'),
(2, 'Ani Rahmawati', 'ani', '$2y$10$3cPlb3fREmQ9qf26mQ6xQeY0R8V2u1k8B9E3s9zRE1S1vYm3gZpI6', '08123456781', 'Jl. Katapang Km. 3, Bandung', '2026-06-10', 'Aktif', 'Karyawan');

-- Menambahkan Produk Defaults
INSERT INTO `products` (`id`, `name`, `jahit_price`, `payet_price`, `kemas_price`, `resi_price`) VALUES
(1, 'Hijab Pashmina Bella', 1000.00, 2000.00, 500.00, 300.00),
(2, 'Hijab Bergo Maryam', 1200.00, 2500.00, 600.00, 400.00),
(3, 'Hijab Scarf Voal Premium', 1500.00, 3000.00, 800.00, 500.00);
