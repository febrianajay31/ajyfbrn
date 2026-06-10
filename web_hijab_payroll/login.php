<?php
/**
 * LOGIN CONTROLLER & VIEW - NATIVE PHP 8
 */
require_once 'config/database.php';
require_once 'config/security.php';

$error_msg = "";
$success_msg = "";

// Jika sudah masuk, langsung arahkan ke Dashboard
if (isset($_SESSION['user_id'])) {
    if ($_SESSION['role'] === 'Admin') {
        header("Location: admin/dashboard.php");
    } else {
        header("Location: karyawan/dashboard.php");
    }
    exit();
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $username = sanitize_input($_POST['username']);
    $password = $_POST['password'];
    $csrf_token = $_POST['csrf_token'] ?? '';
    
    // 1. Validasi CSRF
    validate_csrf_token($csrf_token);
    
    // 2. Cek Rate Limit Bruteforce
    check_login_rate_limit($username);
    
    if (empty($username) || empty($password)) {
        $error_msg = "Username dan Password wajib diisi!";
    } else {
        // 3. Query User dengan Prepared Statements PDO (Menghindari SQL Injection)
        $stmt = $pdo->prepare("SELECT * FROM users WHERE username = ? LIMIT 1");
        $stmt->execute([$username]);
        $user = $stmt->fetch();
        
        if ($user) {
            // Cek apakah akun aktif
            if ($user['status'] === 'Nonaktif') {
                $error_msg = "Akun Anda telah dinonaktifkan oleh Admin!";
                write_audit_log($pdo, $user['id'], $username, "Mencoba masuk, akun berstatus Nonaktif");
            } else {
                // 4. Verifikasi Password Hash menggunakan password_verify()
                if (password_verify($password, $user['password'])) {
                    // Regenerate session id untuk menepis Session Fixation
                    session_regenerate_id(true);
                    
                    $_SESSION['user_id'] = $user['id'];
                    $_SESSION['name'] = $user['name'];
                    $_SESSION['username'] = $user['username'];
                    $_SESSION['role'] = $user['role'];
                    
                    // Reset counter rate limiting
                    unset($_SESSION['login_fail_' . $username]);
                    
                    // Catat ke Audit Log Aktivitas
                    write_audit_log($pdo, $user['id'], $user['username'], "Berhasil login dengan peran " . $user['role']);
                    
                    if ($user['role'] === 'Admin') {
                        header("Location: admin/dashboard.php");
                    } else {
                        header("Location: karyawan/dashboard.php");
                    }
                    exit();
                } else {
                    $error_msg = "Kata sandi salah!";
                    register_login_failure($username);
                    write_audit_log($pdo, $user['id'], $username, "Gagal login: Password salah");
                }
            }
        } else {
            $error_msg = "Username tidak terdaftar!";
            register_login_failure($username);
        }
    }
}

// Helper mencatat percobaan gagal untuk Rate Limit
function register_login_failure($username) {
    $key = 'login_fail_' . $username;
    if (!isset($_SESSION[$key])) {
        $_SESSION[$key] = ['attempts' => 1, 'lockout_time' => 0];
    } else {
        $_SESSION[$key]['attempts']++;
        if ($_SESSION[$key]['attempts'] >= 5) {
            $_SESSION[$key]['lockout_time'] = time() + 300; // Lockout 5 menit
        }
    }
}

// Generate Token CSRF Baru untuk form
$csrf_token = generate_csrf_token();
?>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Masuk - Payroll Hijab Convection</title>
    <!-- Bootstrap 5 & FontAwesome Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #fce4ec 0%, #f8bbd0 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
        }
        .login-card {
            border: none;
            border-radius: 20px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.1);
            overflow: hidden;
        }
        .btn-rose {
            background-color: #d81b60;
            border-color: #d81b60;
            color: white;
            transition: all 0.3s;
        }
        .btn-rose:hover {
            background-color: #c2185b;
            border-color: #c2185b;
            color: white;
        }
    </style>
</head>
<body>

<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-5">
            <div class="card login-card p-4">
                <div class="card-body">
                    <div class="text-center mb-4">
                        <div class="bg-light p-3 rounded-circle d-inline-block mb-2 text-danger">
                            <i class="fa-solid fa-scissors fa-2x"></i>
                        </div>
                        <h4 class="fw-bold text-dark">HIJAB CONVECTION</h4>
                        <p class="text-muted small">Sistem Manajemen Karyawan & Gaji Otomatis</p>
                    </div>

                    <?php if (!empty($error_msg)): ?>
                        <div class="alert alert-danger alert-dismissible fade show" role="alert">
                            <i class="fa-solid fa-triangle-exclamation"></i> <?= sanitize_html($error_msg); ?>
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>
                    <?php endif; ?>

                    <form action="login.php" method="POST" autocomplete="off">
                        <!-- Input Token CSRF wajib -->
                        <input type="hidden" name="csrf_token" value="<?= $csrf_token; ?>">

                        <div class="mb-3">
                            <label class="form-label" for="username">Username</label>
                            <div class="input-group">
                                <span class="input-group-text"><i class="fa-solid fa-user"></i></span>
                                <input class="form-control" type="text" name="username" id="username" placeholder="Masukkan Username" required>
                            </div>
                        </div>

                        <div class="mb-4">
                            <div class="d-flex justify-content-between">
                                <label class="form-label" for="password">Password</label>
                                <a href="lupa_password.php" class="text-danger small text-decoration-none">Lupa Password?</a>
                            </div>
                            <div class="input-group">
                                <span class="input-group-text"><i class="fa-solid fa-lock"></i></span>
                                <input class="form-control" type="password" name="password" id="password" placeholder="Masukkan Password" required>
                            </div>
                        </div>

                        <button class="btn btn-rose w-100 py-2 fw-bold" type="submit">
                            <i class="fa-solid fa-sign-in-alt"></i> MASUK
                        </button>
                    </form>

                    <div class="text-center mt-4">
                        <p class="small text-muted mb-1">Karyawan Baru? <a href="register.php" class="text-danger fw-bold text-decoration-none">Daftar Akun</a></p>
                    </div>
                </div>
            </div>
            
            <div class="text-center mt-3 text-muted small">
                <strong>Demo Akun Pengujian:</strong><br>
                Admin -> user: <code>admin</code> | pass: <code>admin</code><br>
                Karyawan -> user: <code>ani</code> | pass: <code>ani</code>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
