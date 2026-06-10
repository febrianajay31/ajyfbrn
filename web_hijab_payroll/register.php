<?php
/**
 * EMPLOYEE REGISTER CONTROLLER & VIEW - NATIVE PHP 8
 */
require_once 'config/database.php';
require_once 'config/security.php';

$error_msg = "";
$success_msg = "";

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $name = sanitize_input($_POST['name']);
    $username = sanitize_input($_POST['username']);
    $password = $_POST['password'];
    $phone = sanitize_input($_POST['phone']);
    $address = sanitize_input($_POST['address']);
    $csrf_token = $_POST['csrf_token'] ?? '';

    // Validasi CSRF
    validate_csrf_token($csrf_token);

    if (empty($name) || empty($username) || empty($password) || empty($phone) || empty($address)) {
        $error_msg = "Harap lengkapi semua bidang!";
    } elseif (!preg_match('/^[0-9+]{10,15}$/', $phone)) {
        $error_msg = "Nomor HP tidak valid! Gunakan angka (10-15 digit).";
    } else {
        // Cek Keunikan Username
        $stmt_check = $pdo->prepare("SELECT id FROM users WHERE username = ? LIMIT 1");
        $stmt_check->execute([$username]);
        if ($stmt_check->fetch()) {
            $error_msg = "Username telah digunakan!";
        } else {
            // Hash Password yang aman sebelum disimpan
            $password_hash = password_hash($password, PASSWORD_BCRYPT);
            $join_date = date('Y-m-d');

            try {
                // Simpan user ke database
                $stmt = $pdo->prepare("INSERT INTO users (name, username, password, phone, address, enter_date, status, role) VALUES (?, ?, ?, ?, ?, ?, 'Aktif', 'Karyawan')");
                $stmt->execute([$name, $username, $password_hash, $phone, $address, $join_date]);
                
                $new_id = $pdo->lastInsertId();
                write_audit_log($pdo, $new_id, $username, "Pendaftaran akun karyawan baru secara mendiri berhasil");
                
                $success_msg = "Registrasi Berhasil! Silakan masuk kembali.";
            } catch (Exception $e) {
                $error_msg = "Gagal memproses pendaftaran: " . $e->getMessage();
            }
        }
    }
}

$csrf_token = generate_csrf_token();
?>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Daftar Karyawan Baru - Hijab Convection</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #fce4ec 0%, #f8bbd0 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
        }
        .register-card {
            border: none;
            border-radius: 20px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.1);
        }
        .btn-rose {
            background-color: #d81b60;
            border-color: #d81b60;
            color: white;
        }
        .btn-rose:hover {
            background-color: #c2185b;
            color: white;
        }
    </style>
</head>
<body>

<div class="container my-5">
    <div class="row justify-content-center">
        <div class="col-md-6">
            <div class="card register-card p-4">
                <div class="card-body">
                    <div class="text-center mb-4">
                        <h4 class="fw-bold text-dark">Daftar Akun Karyawan</h4>
                        <p class="text-muted small">Silakan lengkapi profil konveksi Anda di bawah</p>
                    </div>

                    <?php if (!empty($error_msg)): ?>
                        <div class="alert alert-danger" role="alert">
                            <i class="fa-solid fa-triangle-exclamation"></i> <?= sanitize_html($error_msg); ?>
                        </div>
                    <?php endif; ?>

                    <?php if (!empty($success_msg)): ?>
                        <div class="alert alert-success" role="alert">
                            <i class="fa-solid fa-circle-check"></i> <?= sanitize_html($success_msg); ?>
                            <br><a href="login.php" class="alert-link">Klik disini untuk Masuk</a>.
                        </div>
                    <?php endif; ?>

                    <form action="register.php" method="POST" autocomplete="off">
                        <input type="hidden" name="csrf_token" value="<?= $csrf_token; ?>">

                        <div class="mb-3">
                            <label class="form-label">Nama Lengkap Karyawan</label>
                            <input class="form-control" type="text" name="name" placeholder="Contoh: Siti Aminah" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Username Akun</label>
                            <input class="form-control" type="text" name="username" placeholder="Contoh: sitiaminah" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Password Acara</label>
                            <input class="form-control" type="password" name="password" placeholder="Atur kata sandi minimal 6 karakter" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Nomor WhatsApp Aktif</label>
                            <input class="form-control" type="text" name="phone" placeholder="Contoh: 08123456789" required>
                        </div>

                        <div class="mb-4">
                            <label class="form-label">Alamat Lengkap Rumah</label>
                            <textarea class="form-control" name="address" rows="3" placeholder="Tuliskan alamat jaland, RT/RW, Kecamatan" required></textarea>
                        </div>

                        <button class="btn btn-rose w-100 py-2 fw-bold" type="submit">
                            <i class="fa-solid fa-user-plus"></i> DAFTAR AKUN BARU
                        </button>
                    </form>

                    <div class="text-center mt-4">
                        <p class="small text-muted">Sudah mendaftar sebelumnya? <a href="login.php" class="text-danger fw-bold text-decoration-none">Masuk sekarang</a></p>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
