# JWT vs. Sesión: por qué el PFC usa JWT

Esta práctica (`practica-sesiones-carrito`) implementa el carrito con **sesión de servidor** (`$_SESSION` en PHP, `HttpSession` en Spring Boot) porque el objetivo es aprender ese mecanismo. El Proyecto de Fin de Carrera (PFC), en cambio, usa **JWT (JSON Web Token) transportado dentro de una cookie `HttpOnly`**.

> **Aclaración importante:** el JWT del PFC **no** se guarda en `localStorage` ni se envía manualmente por JavaScript en un header `Authorization: Bearer <token>`. Va dentro de una cookie marcada `HttpOnly` (igual que `PHPSESSID` o `CARRITO_SESSION` en esta práctica), que el navegador adjunta solo, sin que el código JavaScript de la SPA pueda leerla ni manipularla. El resto de este documento parte de ese diseño — es un punto que suele confundirse porque la mayoría de tutoriales de JWT muestran el patrón "`localStorage` + header manual", que es un patrón *distinto* con otras garantías de seguridad.

## Cómo funciona cada uno

**Sesión de servidor**
1. El servidor crea un identificador de sesión y lo guarda en memoria/disco/Redis junto con el estado del usuario.
2. Envía ese identificador al navegador como cookie (`PHPSESSID`, `JSESSIONID`, `CARRITO_SESSION`, etc.).
3. En cada petición, el navegador reenvía la cookie automáticamente y el servidor busca el estado asociado en su almacén.
4. El servidor es quien "sabe" si la sesión es válida — puede invalidarla en cualquier momento borrando la entrada del almacén.

**JWT en cookie HttpOnly (lo que usa el PFC)**
1. El servidor de autenticación firma un token que contiene los claims del usuario (id, rol, expiración) con una clave secreta o privada.
2. Envía el token al navegador dentro de un header `Set-Cookie` con los flags `HttpOnly`, `Secure` y `SameSite` — exactamente el mismo transporte que una cookie de sesión clásica.
3. En cada petición, el navegador reenvía la cookie automáticamente (igual que con `PHPSESSID`); el servidor —o cualquier otro servicio que conozca la clave pública/secreta— verifica la firma del JWT **sin consultar una base de datos ni un almacén compartido**.
4. El servidor no guarda estado de sesión: toda la información necesaria vive firmada dentro del propio token (de ahí "stateless"), aunque el *transporte* siga siendo una cookie.

## Comparación directa

| Problema | Sesión de servidor | JWT en cookie HttpOnly |
|---|---|---|
| **Estado en el servidor** | Sí: cada sesión ocupa una entrada en memoria/disco/Redis que el servidor debe guardar y consultar en cada petición. | No: el servidor no almacena nada por usuario; solo verifica la firma del token con su clave. El propio JWT contiene los claims. |
| **API REST y SPA** | Funciona en el mismo origen, pero escalar a varias instancias exige un almacén de sesión compartido (Redis) o *sticky sessions*; consumir la API desde otro origen requiere CORS con credenciales configurado con cuidado. | Sigue viajando como cookie, así que hereda las mismas reglas de dominio/`SameSite`/CORS-con-credenciales que una cookie de sesión — pero cualquier instancia nueva detrás de un balanceador puede verificar el token sin coordinarse con las demás, sin necesitar almacén compartido. |
| **Revocación** | Trivial e inmediata: borrar la entrada del almacén invalida la sesión al instante. | Difícil: el JWT es válido hasta que expira aunque el servidor "quiera" invalidarlo antes (logout, baneo). Se mitiga con expiraciones cortas + *refresh token*, o una lista de revocación (que reintroduce algo de estado compartido, aunque más pequeño que una sesión completa). |
| **Seguridad del token** | El valor de la cookie es un ID opaco sin información sensible; igual se protege con `HttpOnly`/`Secure`/`SameSite` para que no se pueda robar ni leer desde JavaScript. | El JWT sí contiene datos (claims) del usuario, pero al viajar en una cookie `HttpOnly` **JavaScript no puede leerlo** — mismo nivel de protección contra robo por XSS que una cookie de sesión clásica. Esto es justamente lo que evita la vulnerabilidad típica de guardar el JWT en `localStorage` (cualquier script inyectado por XSS podría leerlo ahí). La contrapartida: al ser `HttpOnly`, la SPA tampoco puede leer el token para decodificar claims en el cliente; si necesita datos del usuario, debe pedirlos a un endpoint. |

## Por qué el PFC usa JWT en cookie HttpOnly y no sesión de servidor tradicional

1. **Escalabilidad sin estado (stateless)**
   No mantener estado de sesión en el servidor simplifica el escalado horizontal: cualquier instancia nueva puede verificar el token desde el primer segundo, sin necesitar *sticky sessions* ni replicar estado en un almacén compartido.

2. **Desacoplar verificación de la disponibilidad del backend de autenticación**
   Como el JWT es autocontenido y verificable con una firma, un servicio puede validar la identidad del usuario sin tener que hacer una llamada de red al servidor que originalmente lo autenticó.

3. **Misma protección XSS que una sesión, pero sin estado en el servidor**
   Al ir en cookie `HttpOnly`, el PFC conserva la defensa contra robo de token vía XSS que ya se estudió en esta práctica con `PHPSESSID`/`CARRITO_SESSION`, evitando el error común de guardar el JWT en `localStorage`.

4. **Lo que este diseño *no* resuelve por sí solo:** al ser una cookie, sigue atado al modelo de navegador (dominio, `SameSite`, CORS con credenciales) igual que una sesión — la ventaja frente a una sesión tradicional es la ausencia de estado en el servidor, no la independencia del navegador. Si el PFC necesita servir un cliente que no sea navegador (app móvil nativa, integración servidor-a-servidor), ese cliente consumiría el mismo JWT por otro canal (header `Authorization` gestionado por esa integración específica), no por la cookie `HttpOnly` pensada para la SPA web.

## Las contrapartidas que el PFC debe gestionar

Usar JWT en cookie `HttpOnly` no es gratis; cambia dónde vive la complejidad:

- **CSRF**: al ser una cookie, el navegador la adjunta automáticamente en cualquier petición al dominio — incluidas las originadas desde otro sitio. A diferencia de un JWT enviado manualmente por header desde JavaScript (que un sitio malicioso no puede forzar), la variante en cookie **sí reintroduce el riesgo de CSRF** y exige las mismas mitigaciones que una sesión: `SameSite=Strict`/`Lax` y, en operaciones sensibles, un token CSRF adicional.
- **Revocación**: como se explica en la tabla, no es inmediata; requiere expiraciones cortas + *refresh tokens* o una lista de revocación.
- **Tamaño del token**: el JWT viaja completo en cada petición (a diferencia de un simple ID de sesión de ~32 bytes), lo que aumenta el overhead de cada request, igual que ocurriría si fuera una cookie de sesión con datos embebidos.
- **Secretos y rotación de claves**: comprometer la clave de firma compromete todos los tokens emitidos hasta que expiren; se requiere gestión de claves (rotación, `kid` en el header JWT) que una sesión tradicional no necesita.

## Resumen

La práctica de sesiones sirve para entender el mecanismo clásico y sus flags de seguridad (ver [flags-seguridad.md](./flags-seguridad.md)) — flags que, de hecho, el PFC reutiliza tal cual para proteger la cookie que transporta el JWT. El PFC elige JWT en cookie `HttpOnly` porque su arquitectura objetivo prioriza no mantener estado de sesión en el servidor (escalado horizontal simple, verificación desacoplada del backend de autenticación) sin renunciar a la protección XSS que ya ofrece una cookie `HttpOnly` — a cambio de una revocación menos inmediata y de tener que mitigar CSRF explícitamente, algo que una sesión de servidor con `SameSite` ya resuelve de forma más simple.
