# Práctica: Carrito de compras con sesiones

Implementación comparativa de un carrito de compras usando **sesión HTTP** en dos plataformas (PHP nativo y Spring Boot), más documentación teórica sobre el manejo de sesiones y la elección de JWT para el PFC.

> El enlace al repositorio va en el PDF que se sube al SGA. Este README solo explica cómo correr cada parte localmente.

## Estructura

```
practica-sesiones-carrito/
├── php/                  Carrito con $_SESSION (PHP nativo)
├── spring-boot/          Carrito con HttpSession (proyecto Maven)
├── docs/                 Comparativa PHP/ASP.NET Core/Spring Boot, flags de seguridad y JWT vs sesión
└── README.md
```

## 1. Correr la parte PHP

**Requisitos**: PHP 7.3+ (por `samesite` en `session_set_cookie_params`).

Desde la carpeta `php/`, usando el servidor embebido de PHP:

```bash
cd php
php -S localhost:8000
```

Luego abrir [http://localhost:8000/index.php](http://localhost:8000/index.php) en el navegador.

- `agregar.php?id=<id>` agrega una unidad del producto al carrito.
- `eliminar.php?id=<id>` quita una unidad del producto.
- `limpiar.php` vacía el carrito por completo.
- Todo el estado vive en `$_SESSION['carrito']`, configurado en `configuracion.php`.

## 2. Correr la parte Spring Boot

**Requisitos**: Java 21+ y Maven 3.9+ (o usar el wrapper si se genera con `mvn -N wrapper:wrapper`).

Desde la carpeta `spring-boot/`:

```bash
cd spring-boot
mvn spring-boot:run
```

Luego abrir [http://localhost:8080/](http://localhost:8080/) en el navegador.

- `GET /agregar?id=<id>` agrega una unidad del producto al carrito.
- `GET /eliminar?id=<id>` quita una unidad del producto.
- `GET /limpiar` vacía el carrito.
- El estado vive en `HttpSession` (cookie `JSESSIONID`), configurado en `src/main/resources/application.properties`.

Para generar el JAR ejecutable:

```bash
mvn clean package
java -jar target/carrito-1.0.0.jar
```

## 3. Documentación

- [docs/tabla-comparativa.md](docs/tabla-comparativa.md) — comparación del manejo de sesiones entre PHP, ASP.NET Core y Spring Boot.
- [docs/flags-seguridad.md](docs/flags-seguridad.md) — qué hacen `HttpOnly`, `Secure` y `SameSite`, y cómo se configuran en cada plataforma.
- [docs/jwt-vs-sesion.md](docs/jwt-vs-sesion.md) — por qué el PFC usa JWT en lugar de sesiones de servidor.

## Notas de seguridad

Ambas implementaciones dejan la cookie de sesión con `Secure=false` porque corren sobre HTTP en `localhost`. **Debe activarse `Secure=true` antes de cualquier despliegue en producción sobre HTTPS.** Ver detalle en [docs/flags-seguridad.md](docs/flags-seguridad.md).
