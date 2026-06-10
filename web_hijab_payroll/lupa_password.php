<?php
/**
 * FORGOT PASSWORD CONTROLLER & VIEW - NATIVE PHP 8
 */
require_once 'config/database.php';
require_once 'config/security.php';

$error_msg = "";
$success_msg = "";

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $username = sanitize_input($_POST['username']);
    $csrf_token = $_POST['csrf_token'] ?? '';

    validate_csrf_token($csrf_token);

    if (empty($username)) {
        $error_msg = "Harap masukkan username Anda!";
    } else {
        $stmt = $pdo->prepare("SELECT id, name FROM users WHERE username = ? LIMIT 1");
        $stmt->execute([$username]);
        $user = $stmt->fetch();

        if ($user) {
            // Dalam sistem konveksi mandiri, password direset ke default 'karyawan123'
            // untuk disetujui atau dikomunikasikan ke admin
            $default_pass = "karyawan123";
            $hash = password_hash($default_pass, PASSWORD_BCRYPT);

            $stmt_update = $pdo->prepare("UPDATE users SET password = ? WHERE id = ?");
            $stmt_update->execute([$hash, $user['id']]);

            write_audit_log($pdo, $user['id'], $username, "Mereset password menjadi default 'karyawan123' karena lupa");

            $success_msg = "Permintaan Berhasil! Kata sandi akun @$username diset ke default: 'karyawan123'. Silakan login sekarang.";
        } else {
            $error_msg = "Username tidak terdaftar di database!";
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
    <title>Lupa Kata Sandi - Hijab Convection</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body {
            background: linear-gradient(135deg, #fce4ec 0%, #f8bbd0 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
        }
        .claim-card {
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

<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-5">
            <div class="card claim-card p-4">
                <div class="card-body">
                    <div class="text-center mb-4">
                        <h4 class="fw-bold text-dark">Lupa Kata Sandi</h4>
                        <p class="text-muted small">Kembalikan akses akun karyawan konveksi Anda</p>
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

                    <form action="lupa_password.php" method="POST" autocomplete="off">
                        <input type="hidden" name="csrf_token" value="<?= $csrf_token; ?>">

                        <div class="mb-4">
                            <label class="form-label" for="username">Username Akun Anda</label>
                            <div class="input-group">
                                <span class="input-group-text"><i class="fa-solid fa-user"></i></span>
                                <input class="form-control" type="text" name="username" id="username" placeholder="Masukkan Username" required>
                            </div>
                            <div class="form-text text-muted small mt-2">
                                Kata sandi Anda akan disetel ulang menjadi <strong>karyawan123</strong>. Harap ganti sandi Anda setelah masuk.
                            </div>
                        </div>

                        <button class="btn btn-rose w-100 py-2 fw-bold mb-3" type="submit">
                            <i class="fa-solid fa-paper-plane"></i> ATUR ULANG KATA SANDI
                        </button>

                        <a href="login.php" class="btn btn-outline-secondary w-100 py-2 fw-bold">
                            BATAL
                        </a>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
