<?php
/**
 * LOGOUT CONTROLLER - NATIVE PHP 8
 */
require_once 'config/database.php';
require_once 'config/security.php';

if (isset($_SESSION['user_id'])) {
    write_audit_log($pdo, $_SESSION['user_id'], $_SESSION['username'], "Karyawan log keluar dari sistem panggajian");
}

// Hancurkan data session secara total untuk keamanan
$_SESSION = [];
if (ini_get("session.use_cookies")) {
    $params = session_get_cookie_params();
    setcookie(session_name(), '', time() - 42000,
        $params["path"], $params["domain"],
        $params["secure"], $params["httponly"]
    );
}
session_destroy();

header("Location: login.php");
exit();
?>
