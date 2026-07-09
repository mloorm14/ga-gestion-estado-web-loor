# JWT vs. Sesión: por qué el PFC usa JWT

Esta práctica (`practica-sesiones-carrito`) implementa el carrito con **sesión de servidor** (`$_SESSION` en PHP, `HttpSession` en Spring Boot) porque el objetivo es aprender ese mecanismo. Sin embargo, el Proyecto de Fin de Carrera (PFC) usa **JWT (JSON Web Token)** para autenticación/autorización. Este documento explica el porqué.

## Cómo funciona cada uno

**Sesión de servidor**
1. El servidor crea un identificador de sesión y lo guarda en memoria/disco/Redis junto con el estado del usuario.
2. Envía ese identificador al navegador como cookie (`PHPSESSID`, `JSESSIONID`, etc.).
3. En cada petición, el navegador reenvía la cookie y el servidor busca el estado asociado en su almacén.
4. El servidor es quien "sabe" si la sesión es válida — puede invalidarla en cualquier momento borrando la entrada.

**JWT**
1. El servidor de autenticación firma un token que contiene los claims del usuario (id, rol, expiración) con una clave secreta o privada.
2. Envía el token al cliente, que lo guarda (memoria, almacenamiento seguro de la app, `Authorization` header).
3. En cada petición, el cliente envía el token; **cualquier servicio que conozca la clave pública/secreta puede verificar la firma sin consultar una base de datos ni un almacén compartido.**
4. El servidor no guarda estado de sesión: toda la información necesaria vive en el propio token (de ahí "stateless").

## Por qué el PFC usa JWT y no sesiones

1. **Arquitectura distribuida / múltiples servicios**
   El PFC no es un monolito con un único servidor sirviendo HTML. Si el backend crece a varios microservicios o se despliegan varias instancias detrás de un balanceador, una sesión en memoria del servidor A no es visible desde el servidor B. Con sesiones habría que añadir un almacén compartido (Redis) solo para esto; con JWT, cualquier instancia valida el token de forma local con la clave pública, sin coordinación adicional.

2. **Clientes no-navegador**
   El PFC expone (o prevé exponer) la API a un cliente que no es un navegador tradicional con cookies (app móvil, SPA consumiendo la API desde otro origen, integraciones de terceros). Las cookies de sesión están atadas al modelo de navegador (dominio, `SameSite`, CORS con credenciales); un header `Authorization: Bearer <token>` es agnóstico al tipo de cliente.

3. **Desacoplar autenticación de la disponibilidad del backend**
   Como el JWT es autocontenido y verificable con una firma, un servicio puede validar la identidad del usuario sin tener que hacer una llamada de red al servidor que originalmente autenticó al usuario. Esto reduce acoplamiento y puntos únicos de fallo.

4. **Escalabilidad sin estado (stateless)**
   No mantener estado de sesión en el servidor simplifica el escalado horizontal: cualquier instancia nueva puede atender peticiones desde el primer segundo, sin necesitar "pegajosidad" de sesión (`sticky sessions`) ni replicación de estado.

## Las contrapartidas que el PFC debe gestionar

Usar JWT no es gratis; cambia dónde vive la complejidad:

- **Revocación**: un JWT es válido hasta que expira, aunque el servidor "quiera" invalidarlo antes (por ejemplo, al cerrar sesión o banear a un usuario). El PFC debe mitigar esto con expiraciones cortas + *refresh tokens*, o una lista de revocación (que reintroduce estado compartido, aunque más pequeño que una sesión completa).
- **Tamaño del token**: el JWT viaja completo en cada petición (a diferencia de un simple ID de sesión de ~32 bytes), lo que aumenta el overhead de cada request.
- **Almacenamiento en el cliente**: guardar el JWT de forma segura en el cliente (evitando exposición vía XSS si se usa `localStorage`) requiere cuidado explícito — es un problema análogo al que resuelve `HttpOnly` en cookies de sesión, pero hay que resolverlo a mano.
- **Secretos y rotación de claves**: comprometer la clave de firma compromete todos los tokens emitidos hasta que expiren; se requiere gestión de claves (rotación, `kid` en el header JWT) que una sesión tradicional no necesita.

## Resumen

| | Sesión (esta práctica) | JWT (el PFC) |
|---|---|---|
| Estado | En el servidor | En el propio token (cliente) |
| Escalado horizontal | Requiere almacén compartido | Nativo, sin coordinación |
| Revocación inmediata | Trivial (borrar del almacén) | Requiere diseño adicional (expiración corta, blacklist) |
| Clientes no-navegador | Incómodo (depende de cookies) | Natural (header `Authorization`) |
| Complejidad operativa | Baja | Media-alta (gestión de claves, refresh tokens) |

La práctica de sesiones sirve para entender el mecanismo clásico y sus flags de seguridad (ver [flags-seguridad.md](./flags-seguridad.md)); el PFC elige JWT porque su arquitectura objetivo prioriza estado distribuido y clientes heterogéneos por sobre la simplicidad de revocación inmediata que ofrece una sesión de servidor.
