package com.uteq.carrito.service;

import com.uteq.carrito.model.Producto;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Catalogo de productos en memoria, equivalente al array $catalogo de configuracion.php.
 */
@Service
public class CatalogoService {

    private final Map<Integer, Producto> catalogo = new LinkedHashMap<>();

    public CatalogoService() {
        catalogo.put(1, new Producto("Teclado mecánico", 45.99));
        catalogo.put(2, new Producto("Mouse inalámbrico", 19.50));
        catalogo.put(3, new Producto("Monitor 24\"", 129.00));
        catalogo.put(4, new Producto("Audífonos USB", 25.75));
        catalogo.put(5, new Producto("Webcam HD", 34.30));
    }

    public Map<Integer, Producto> obtenerCatalogo() {
        return catalogo;
    }

    public Producto obtenerProducto(int id) {
        return catalogo.get(id);
    }
}
