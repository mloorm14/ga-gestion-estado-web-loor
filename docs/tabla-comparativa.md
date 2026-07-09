# Tabla comparativa: PHP vs ASP.NET Core vs Spring Boot

Comparación del mecanismo concreto de sesión HTTP en las tres plataformas.

| | PHP | ASP.NET Core | Spring Boot |
|---|---|---|---|
| **Iniciar sesión** | `session_start();` | `builder.Services.AddSession();` (registro) + `app.UseSession();` (middleware en el pipeline) | `HttpSession` inyectada automáticamente como parámetro del controlador (se crea en el primer `request.getSession()`) |
| **Guardar dato** | `$_SESSION['key'] = valor;` | `HttpContext.Session.SetString("key", "valor");` | `session.setAttribute("key", valor);` |
| **Leer dato** | `$_SESSION['key']` | `HttpContext.Session.GetString("key")` | `session.getAttribute("key")` |
| **Destruir sesión** | `session_destroy();` | `HttpContext.Session.Clear();` | `session.invalidate();` |
| **Almacenamiento** | Archivos en `/tmp` (`session.save_path`, por defecto) | Memoria del proceso (`AddDistributedMemoryCache`) por defecto; Redis/SQL Server en producción | Memoria de la JVM (heap del contenedor Servlet embebido) |
| **Cookie por defecto** | `PHPSESSID` | `.AspNetCore.Session` | `JSESSIONID` |
| **Timeout por defecto** | 24 min (`session.gc_maxlifetime` = 1440 s) | 20 min (`options.IdleTimeout`) | 30 min (timeout por defecto del contenedor Servlet) |

> Estos son los valores **por defecto de cada plataforma sin configuración adicional**. Esta práctica los sobreescribe explícitamente: `php/configuracion.php` fija `session.gc_maxlifetime` en `1800` (30 min) y `spring-boot/src/main/resources/application.yml` fija `timeout: 30m`, además de usar el nombre de cookie `CARRITO_SESSION` en vez de `JSESSIONID`. Ver [flags-seguridad.md](./flags-seguridad.md) para el detalle de esa configuración.

## Conclusión relevante para el PFC

Los tres enfoques comparten la misma limitación de fondo: la sesión basada en cookie ata el estado al servidor que la creó (o a un almacén compartido adicional), lo cual complica APIs sin estado, apps móviles y arquitecturas distribuidas. Ver [jwt-vs-sesion.md](./jwt-vs-sesion.md) para la justificación de por qué el PFC usa JWT en lugar de sesiones.
