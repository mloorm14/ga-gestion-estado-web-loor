<?php
require_once __DIR__ . '/configuracion.php';

$id = filter_input(INPUT_GET, 'id', FILTER_VALIDATE_INT);

if ($id !== null && $id !== false && isset($_SESSION['carrito'][$id])) {
    $_SESSION['carrito'][$id]--;

    if ($_SESSION['carrito'][$id] <= 0) {
        unset($_SESSION['carrito'][$id]);
    }
}

header('Location: index.php');
exit;
