# Flags de seguridad de cookies: HttpOnly, Secure y SameSite

Estas tres banderas controlan cómo el navegador maneja la cookie de sesión y son la primera línea de defensa contra robo de sesión (XSS) y ataques de falsificación de petición entre sitios (CSRF).

## HttpOnly

Impide que JavaScript en el navegador (`document.cookie`) lea o modifique la cookie. Si un atacante logra inyectar un script (XSS), no podrá exfiltrar el identificador de sesión.

| Plataforma | Dónde se configura | Valor recomendado |
|---|---|---|
| PHP | `session_set_cookie_params(['httponly' => true])` antes de `session_start()`, o `session.cookie_httponly = 1` en `php.ini` | `true` siempre |
| ASP.NET Core | `options.Cookie.HttpOnly = true` en `AddSession()` (es el valor por defecto) | `true` siempre |
| Spring Boot | `server.servlet.session.cookie.http-only=true` en `application.properties` (por defecto `true`) | `true` siempre |

## Secure

Obliga al navegador a enviar la cookie únicamente sobre HTTPS. En texto plano (HTTP) la cookie nunca viaja, evitando que se intercepte en redes no confiables (Wi-Fi público, proxies, ataques man-in-the-middle).

| Plataforma | Dónde se configura | Valor recomendado |
|---|---|---|
| PHP | `session_set_cookie_params(['secure' => true])`, o `session.cookie_secure = 1` | `true` en producción; `false` solo en `localhost` sin TLS |
| ASP.NET Core | `options.Cookie.SecurePolicy = CookieSecurePolicy.Always` | `Always` en producción |
| Spring Boot | `server.servlet.session.cookie.secure=true` | `true` en producción; `false` solo en desarrollo local |

En este repositorio, `php/configuracion.php` fija `ini_set('session.cookie_secure', '1')` y `spring-boot/src/main/resources/application.properties` deja `secure=false` porque el entorno de práctica de Spring Boot corre sobre HTTP local. **`secure` debe estar en `true`/`1` antes de desplegar a producción en ambas plataformas.**

> **Nota sobre PHP y el servidor de desarrollo (`php -S`):** aunque `cookie_secure` está en `'1'` en el código, si abres el sitio en el navegador y revisas la cookie en DevTools (pestaña Application/Storage → Cookies) **no verás marcado el flag `Secure`**. Esto no es un error de configuración: `php -S localhost:8099` sirve por HTTP plano, no HTTPS, y el navegador simplemente no persiste/muestra el atributo `Secure` en una cookie servida por un origen sin TLS (en la práctica la ignora o el navegador la descarta según el caso). El header `Set-Cookie` que envía PHP sí incluye `secure` — se puede confirmar con `curl -v` contra el servidor, que muestra el atributo tal cual lo manda el servidor sin aplicar la política de descarte del navegador. **En producción, con el sitio servido por HTTPS, este mismo `cookie_secure = '1'` se traduce en el flag `Secure` visible y aplicado normalmente en DevTools**, sin cambiar una sola línea de código.

## SameSite

Controla si la cookie se envía en peticiones que se originan en otro sitio (por ejemplo, un `<img>` o `<form>` en un dominio malicioso apuntando a tu API). Es la defensa principal contra CSRF a nivel de navegador.

| Valor | Comportamiento |
|---|---|
| `Strict` | La cookie nunca se envía en navegación cross-site, ni siquiera al hacer clic en un enlace externo hacia tu sitio. Máxima protección, pero puede romper flujos de login iniciados desde otro dominio. |
| `Lax` | La cookie se envía en navegación de nivel superior (clic en un link, `GET`) pero no en subrecursos cross-site (`<img>`, `<iframe>`, `fetch` sin `credentials` explícito) ni en `POST` cross-site. Es el balance recomendado por defecto. |
| `None` | La cookie se envía siempre, incluso cross-site. Requiere `Secure=true` obligatoriamente (los navegadores modernos lo rechazan si no). Solo se usa cuando se necesita incrustar contenido autenticado en otro dominio (iframes de terceros, widgets). |

| Plataforma | Dónde se configura | Valor usado en esta práctica |
|---|---|---|
| PHP | `ini_set('session.cookie_samesite', 'Strict')` antes de `session_start()` (PHP >= 7.3) | `Strict` |
| ASP.NET Core | `options.Cookie.SameSite = SameSiteMode.Lax` | `Lax` (referencia teórica, no implementado en esta práctica) |
| Spring Boot | `server.servlet.session.cookie.same-site=lax` | `Lax` |

## Resumen práctico

- **HttpOnly + Secure + SameSite=Lax** es la configuración mínima aceptable para cualquier cookie de sesión en producción.
- Ninguna de estas banderas sustituye a la validación de origen/CSRF token en operaciones sensibles (`agregar`, `eliminar`, `limpiar` en este carrito idealmente deberían ser `POST` con token CSRF, no `GET`, en una versión productiva).
- Estas banderas son específicas de cookies. Un esquema basado en JWT enviado por header `Authorization` no depende de estas configuraciones de cookie en absoluto — ver [jwt-vs-sesion.md](./jwt-vs-sesion.md).
