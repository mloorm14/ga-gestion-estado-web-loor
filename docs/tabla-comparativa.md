# Tabla comparativa: PHP vs ASP.NET Core vs Spring Boot

Comparación del manejo de sesiones HTTP (estado del carrito) en las tres plataformas.

| Aspecto | PHP | ASP.NET Core | Spring Boot |
|---|---|---|---|
| Mecanismo de sesión | `$_SESSION` (extensión nativa `session`) | `ISession` sobre `IDistributedCache` (middleware `UseSession`) | `HttpSession` (Servlet API), gestionada por el contenedor (Tomcat embebido) |
| Nombre de cookie por defecto | `PHPSESSID` | `.AspNetCore.Session` | `JSESSIONID` |
| Dónde se guarda el estado | Archivos en disco (`session.save_path`) por defecto; Redis/DB si se configura | En memoria por defecto (`AddDistributedMemoryCache`); Redis/SQL Server recomendado en producción | En memoria del servidor (heap del Servlet container); Redis/JDBC con Spring Session si se requiere clúster |
| Arranque de sesión | Explícito: `session_start()` antes de cualquier salida | Automático vía middleware (`app.UseSession()`) registrado en el pipeline | Automático: se crea al primer `request.getSession()` o `HttpSession` inyectado |
| Configuración de cookie | `session_set_cookie_params()` antes de `session_start()`, o `php.ini` | `services.AddSession(options => options.Cookie...)` en `Program.cs` | `server.servlet.session.cookie.*` en `application.properties`/`.yml` |
| Tipado / verificación en compilación | No (tipado dinámico, errores en tiempo de ejecución) | Sí (C# fuertemente tipado, errores en compilación) | Sí (Java fuertemente tipado, errores en compilación) |
| Escalabilidad horizontal (múltiples instancias) | Requiere backend de sesión compartido (Redis/Memcached); por defecto no escala | Requiere `IDistributedCache` compartido (Redis/SQL Server); por defecto no escala | Requiere Spring Session + Redis/JDBC; por defecto no escala |
| Expiración de sesión | `session.gc_maxlifetime` (garbage collection probabilístico) | `options.IdleTimeout` (expiración por inactividad, gestionada por el framework) | `server.servlet.session.timeout` (expiración por inactividad) |
| Uso típico en esta práctica | Carrito en `$_SESSION['carrito']`, servido por Apache/Nginx + PHP-FPM | No implementado en esta práctica (referencia teórica) | Carrito en atributo de `HttpSession`, servido por Tomcat embebido |
| Curva de aprendizaje | Baja; sesión disponible como superglobal sin configuración | Media; requiere entender el pipeline de middleware | Media; requiere entender el ciclo de vida del contenedor de Spring |

## Conclusión relevante para el PFC

Los tres enfoques comparten la misma limitación de fondo: la sesión basada en cookie ata el estado al servidor que la creó (o a un almacén compartido adicional), lo cual complica APIs sin estado, apps móviles y arquitecturas distribuidas. Ver [jwt-vs-sesion.md](./jwt-vs-sesion.md) para la justificación de por qué el PFC usa JWT en lugar de sesiones.
