<?php
require_once __DIR__ . '/configuracion.php';

$catalogo = obtenerCatalogo();
$total = calcularTotalCarrito();
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Carrito de Compras - PHP Sesiones</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 800px; margin: 2rem auto; padding: 0 1rem; }
        table { width: 100%; border-collapse: collapse; margin-bottom: 1.5rem; }
        th, td { padding: 0.6rem; border-bottom: 1px solid #ddd; text-align: left; }
        th { background: #f4f4f4; }
        .btn { padding: 0.4rem 0.8rem; text-decoration: none; border-radius: 4px; color: #fff; font-size: 0.85rem; }
        .btn-agregar { background: #2e7d32; }
        .btn-eliminar { background: #c62828; }
        .btn-limpiar { background: #757575; display: inline-block; margin-top: 1rem; }
        .total { font-size: 1.2rem; font-weight: bold; }
        .vacio { color: #777; font-style: italic; }
    </style>
</head>
<body>
    <h1>🛒 Carrito de Compras (PHP + Sesiones)</h1>

    <h2>Catálogo de productos</h2>
    <table>
        <thead>
            <tr>
                <th>Producto</th>
                <th>Precio</th>
                <th>Acción</th>
            </tr>
        </thead>
        <tbody>
            <?php foreach ($catalogo as $id => $producto): ?>
                <tr>
                    <td><?= htmlspecialchars($producto['nombre']) ?></td>
                    <td>$<?= number_format($producto['precio'], 2) ?></td>
                    <td>
                        <a class="btn btn-agregar" href="agregar.php?id=<?= (int) $id ?>">Agregar</a>
                    </td>
                </tr>
            <?php endforeach; ?>
        </tbody>
    </table>

    <h2>Contenido del carrito</h2>
    <?php if (empty($_SESSION['carrito'])): ?>
        <p class="vacio">El carrito está vacío.</p>
    <?php else: ?>
        <table>
            <thead>
                <tr>
                    <th>Producto</th>
                    <th>Precio unitario</th>
                    <th>Cantidad</th>
                    <th>Subtotal</th>
                    <th>Acción</th>
                </tr>
            </thead>
            <tbody>
                <?php foreach ($_SESSION['carrito'] as $id => $cantidad): ?>
                    <?php if (!isset($catalogo[$id])) continue; ?>
                    <?php $producto = $catalogo[$id]; ?>
                    <tr>
                        <td><?= htmlspecialchars($producto['nombre']) ?></td>
                        <td>$<?= number_format($producto['precio'], 2) ?></td>
                        <td><?= (int) $cantidad ?></td>
                        <td>$<?= number_format($producto['precio'] * $cantidad, 2) ?></td>
                        <td>
                            <a class="btn btn-eliminar" href="eliminar.php?id=<?= (int) $id ?>">Quitar</a>
                        </td>
                    </tr>
                <?php endforeach; ?>
            </tbody>
        </table>
        <p class="total">Total: $<?= number_format($total, 2) ?></p>
        <a class="btn btn-limpiar" href="limpiar.php">Vaciar carrito</a>
    <?php endif; ?>
</body>
</html>
