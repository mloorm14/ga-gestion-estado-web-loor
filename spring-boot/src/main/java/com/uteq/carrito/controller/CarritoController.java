package com.uteq.carrito.controller;

import com.uteq.carrito.model.Producto;
import com.uteq.carrito.service.CatalogoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Carrito basado en HttpSession, equivalente funcional a php/index.php,
 * php/agregar.php, php/eliminar.php y php/limpiar.php.
 */
@RestController
public class CarritoController {

    private static final String ATRIBUTO_CARRITO = "carrito";

    private final CatalogoService catalogoService;

    public CarritoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public String index(HttpSession session) {
        Map<Integer, Integer> carrito = obtenerCarrito(session);
        Map<Integer, Producto> catalogo = catalogoService.obtenerCatalogo();

        double total = carrito.entrySet().stream()
                .filter(e -> catalogo.containsKey(e.getKey()))
                .mapToDouble(e -> catalogo.get(e.getKey()).precio() * e.getValue())
                .sum();

        return renderizarPagina(catalogo, carrito, total);
    }

    @GetMapping("/agregar")
    public RedirectView agregar(@RequestParam("id") int id, HttpSession session) {
        Map<Integer, Integer> carrito = obtenerCarrito(session);

        if (catalogoService.obtenerProducto(id) != null) {
            carrito.merge(id, 1, Integer::sum);
        }

        session.setAttribute(ATRIBUTO_CARRITO, carrito);
        return new RedirectView("/");
    }

    @GetMapping("/eliminar")
    public RedirectView eliminar(@RequestParam("id") int id, HttpSession session) {
        Map<Integer, Integer> carrito = obtenerCarrito(session);

        carrito.computeIfPresent(id, (k, cantidad) -> cantidad - 1);
        carrito.entrySet().removeIf(e -> e.getValue() <= 0);

        session.setAttribute(ATRIBUTO_CARRITO, carrito);
        return new RedirectView("/");
    }

    @GetMapping("/limpiar")
    public RedirectView limpiar(HttpSession session) {
        session.setAttribute(ATRIBUTO_CARRITO, new LinkedHashMap<Integer, Integer>());
        return new RedirectView("/");
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, Integer> obtenerCarrito(HttpSession session) {
        Object carrito = session.getAttribute(ATRIBUTO_CARRITO);
        if (carrito == null) {
            Map<Integer, Integer> nuevo = new LinkedHashMap<>();
            session.setAttribute(ATRIBUTO_CARRITO, nuevo);
            return nuevo;
        }
        return (Map<Integer, Integer>) carrito;
    }

    private String renderizarPagina(Map<Integer, Producto> catalogo, Map<Integer, Integer> carrito, double total) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"UTF-8\">")
            .append("<title>Carrito de Compras - Spring Boot Sesiones</title>")
            .append("<style>body{font-family:Arial,sans-serif;max-width:800px;margin:2rem auto;padding:0 1rem;}")
            .append("table{width:100%;border-collapse:collapse;margin-bottom:1.5rem;}")
            .append("th,td{padding:.6rem;border-bottom:1px solid #ddd;text-align:left;}th{background:#f4f4f4;}")
            .append(".btn{padding:.4rem .8rem;text-decoration:none;border-radius:4px;color:#fff;font-size:.85rem;}")
            .append(".btn-agregar{background:#2e7d32;}.btn-eliminar{background:#c62828;}")
            .append(".btn-limpiar{background:#757575;display:inline-block;margin-top:1rem;}")
            .append(".total{font-size:1.2rem;font-weight:bold;}.vacio{color:#777;font-style:italic;}")
            .append("</style></head><body>")
            .append("<h1>🛒 Carrito de Compras (Spring Boot + Sesión HTTP)</h1>")
            .append("<h2>Catálogo de productos</h2><table><thead><tr><th>Producto</th><th>Precio</th><th>Acción</th></tr></thead><tbody>");

        for (Map.Entry<Integer, Producto> entry : catalogo.entrySet()) {
            Producto p = entry.getValue();
            html.append("<tr><td>").append(p.nombre()).append("</td>")
                .append("<td>$").append(String.format(Locale.US, "%.2f", p.precio())).append("</td>")
                .append("<td><a class=\"btn btn-agregar\" href=\"/agregar?id=").append(entry.getKey()).append("\">Agregar</a></td></tr>");
        }
        html.append("</tbody></table><h2>Contenido del carrito</h2>");

        if (carrito.isEmpty()) {
            html.append("<p class=\"vacio\">El carrito está vacío.</p>");
        } else {
            html.append("<table><thead><tr><th>Producto</th><th>Precio unitario</th><th>Cantidad</th><th>Subtotal</th><th>Acción</th></tr></thead><tbody>");
            for (Map.Entry<Integer, Integer> entry : carrito.entrySet()) {
                Producto p = catalogo.get(entry.getKey());
                if (p == null) continue;
                int cantidad = entry.getValue();
                html.append("<tr><td>").append(p.nombre()).append("</td>")
                    .append("<td>$").append(String.format(Locale.US, "%.2f", p.precio())).append("</td>")
                    .append("<td>").append(cantidad).append("</td>")
                    .append("<td>$").append(String.format(Locale.US, "%.2f", p.precio() * cantidad)).append("</td>")
                    .append("<td><a class=\"btn btn-eliminar\" href=\"/eliminar?id=").append(entry.getKey()).append("\">Quitar</a></td></tr>");
            }
            html.append("</tbody></table>")
                .append("<p class=\"total\">Total: $").append(String.format(Locale.US, "%.2f", total)).append("</p>")
                .append("<a class=\"btn btn-limpiar\" href=\"/limpiar\">Vaciar carrito</a>");
        }

        html.append("</body></html>");
        return html.toString();
    }
}
