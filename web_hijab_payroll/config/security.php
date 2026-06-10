<?php
/**
 * SECURITY ENGINE MIDDLEWARE - NATIVE PHP 8 (PRODUCTION-READY)
 * Proteksi Terhadap: XSS, CSRF, SQL Injection, Session Hijacking, Bruteforce
 */

// Memulai Session dengan Pengaturan Cookie yang Aman
if (session_status() == PHP_SESSION_NONE) {
    ini_set('session.cookie_httponly', 1); // Melindungi dari XSS mencuri Session Cookie
    ini_set('session.use_only_cookies', 1);
    ini_set('session.cookie_secure', isset($_SERVER['HTTPS']) ? 1 : 0); // HTTPS saja jika didukung
    ini_set('session.gc_maxlifetime', 3600); // Batasi usia session idle 1 jam
    session_start();
}

/**
 * Mencegah Cross-Site Scripting (XSS) dengan merender output aman
 */
function sanitize_html($text) {
    return htmlspecialchars($text ?? '', ENT_QUOTES, 'UTF-8');
}

/**
 * Filter Input agar bebas dari spasi rusak atau tag HTML jahat
 */
function sanitize_input($data) {
    $data = trim($data ?? '');
    $data = stripslashes($data);
    $data = htmlspecialchars($data, ENT_QUOTES, 'UTF-8');
    return $data;
}

/**
 * Membuat Token CSRF untuk Perlindungan Form Post
 */
function generate_csrf_token() {
    if (empty($_SESSION['csrf_token'])) {
        $_SESSION['csrf_token'] = bin2hex(random_bytes(32));
    }
    return $_SESSION['csrf_token'];
}

/**
 * Memvalidasi Token CSRF yang dikirim dari Post Request
 */
function validate_csrf_token($token) {
    if (!isset($_SESSION['csrf_token']) || $token !== $_SESSION['csrf_token']) {
        http_response_code(403);
        die("Proteksi CSRF: Token Keamanan Tidak Valid!");
    }
    return true;
}

/**
 * Pembatasan Rate Limiting Login untuk membatasi serangan Bruteforce
 */
function check_login_rate_limit($username) {
    $key = 'login_fail_' . $username;
    if (isset($_SESSION[$key]) && $_SESSION[$key]['attempts'] >= 5) {
        $lockout_time = $_SESSION[$key]['lockout_time'];
        if (time() < $lockout_time) {
            $seconds_left = $lockout_time - time();
            die("Terlalu banyak percobaan masuk! Akun terkunci sementara. Silakan coba lagi dalam $seconds_left detik.");
        } else {
            // Reset setelah lockout kedaluwarsa
            unset($_SESSION[$key]);
        }
    }
}

/**
 * Menambahkan catatan ke Audit Log Keamanan di MySQL
 */
function write_audit_log($pdo, $user_id, $username, $activity) {
    try {
        $ip = $_SERVER['REMOTE_ADDR'] ?? 'UNKNOWN';
        $stmt = $pdo->prepare("INSERT INTO audit_logs (user_id, username, activity, ip_address) VALUES (?, ?, ?, ?)");
        $stmt->execute([$user_id, $username, $activity, $ip]);
    } catch (Exception $e) {
        // Abaikan jika pencatatan gagal agar tidak mematikan sistem
    }
}

/**
 * Proteksi Middleware Hak Akses Peran Admin
 */
function require_admin() {
    if (!isset($_SESSION['user_id']) || $_SESSION['role'] !== 'Admin') {
        header("Location: ../login.php?error=Akses ditolak! Anda harus masuk sebagai Admin.");
        exit();
    }
}

/**
 * Proteksi Middleware Hak Akses Peran Karyawan
 */
function require_karyawan() {
    if (!isset($_SESSION['user_id']) || $_SESSION['role'] !== 'Karyawan') {
        header("Location: ../login.php?error=Akses ditolak! Anda harus masuk sebagai Karyawan.");
        exit();
    }
}
?>
