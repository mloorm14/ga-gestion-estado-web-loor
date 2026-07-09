<?php
/**
 * configuracion.php
 * Arranque de sesión, parámetros de cookie seguros y catálogo de productos.
 * Este archivo debe incluirse (require) al inicio de cada script del carrito.
 */

// --- Parámetros de la cookie de sesión ---
// Se configuran ANTES de session_start() para que surtan efecto.
ini_set('session.cookie_httponly', '1');
ini_set('session.cookie_secure', '1');
ini_set('session.cookie_samesite', 'Strict');
ini_set('session.use_strict_mode', '1');
ini_set('session.gc_maxlifetime', '1800');
session_start();
if (!isset($_SESSION['iniciada'])) {
    session_regenerate_id(true);
    $_SESSION['iniciada'] = true;
}

// Inicializar el carrito en sesión si no existe
if (!isset($_SESSION['carrito']) || !is_array($_SESSION['carrito'])) {
    $_SESSION['carrito'] = [];
}

// --- Catálogo de productos de ejemplo ---
// En una aplicación real esto vendría de una base de datos.
$catalogo = [
    1 => ['nombre' => 'Teclado mecánico', 'precio' => 45.99],
    2 => ['nombre' => 'Mouse inalámbrico', 'precio' => 19.50],
    3 => ['nombre' => 'Monitor 24"',       'precio' => 129.00],
    4 => ['nombre' => 'Audífonos USB',     'precio' => 25.75],
    5 => ['nombre' => 'Webcam HD',         'precio' => 34.30],
];

/**
 * Devuelve el catálogo de productos.
 */
function obtenerCatalogo(): array
{
    global $catalogo;
    return $catalogo;
}

/**
 * Calcula el total monetario del carrito actual.
 */
function calcularTotalCarrito(): float
{
    $catalogo = obtenerCatalogo();
    $total = 0.0;

    foreach ($_SESSION['carrito'] as $idProducto => $cantidad) {
        if (isset($catalogo[$idProducto])) {
            $total += $catalogo[$idProducto]['precio'] * $cantidad;
        }
    }

    return $total;
}
