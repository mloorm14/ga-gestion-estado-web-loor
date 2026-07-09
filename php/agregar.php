<?php
require_once __DIR__ . '/configuracion.php';

$id = filter_input(INPUT_GET, 'id', FILTER_VALIDATE_INT);
$catalogo = obtenerCatalogo();

if ($id !== null && $id !== false && isset($catalogo[$id])) {
    if (isset($_SESSION['carrito'][$id])) {
        $_SESSION['carrito'][$id]++;
    } else {
        $_SESSION['carrito'][$id] = 1;
    }
}

header('Location: index.php');
exit;
