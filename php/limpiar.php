<?php
require_once __DIR__ . '/configuracion.php';

$_SESSION['carrito'] = [];

header('Location: index.php');
exit;
