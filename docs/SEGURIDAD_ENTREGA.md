# Revisión de publicación de la demo

Revisión realizada el 28 de octubre de 2026, antes de publicar el código de esta entrega.

## Alcance

- Repositorio autorizado: `LuisEstebanAyalaRetoblo/EduGestion-Secundaria`.
- Rama `main`, sincronizada inicialmente con `origin/main`; árbol inicial sin cambios ajenos.
- Se revisaron todos los commits alcanzables tras actualizar las referencias remotas. Antes del commit de demo existía una revisión inicial.
- Se revisaron fuentes, configuraciones, documentación, adjuntos versionables y capturas. El informe académico no se publica.
- Búsqueda de claves privadas, tokens conocidos, credenciales literales, correos y posibles documentos/contactos personales.
- Las referencias de Ant a `${gfv3.password}` son sustituciones, no contraseñas. Los campos HTML `type="password"` no contienen credenciales. Una coincidencia numérica en el CSS distribuido de Bootstrap no representa un documento personal.
- No se detectaron secretos ni datos personales reales en el contenido revisado. Esto no equivale a una garantía absoluta de ausencia de secretos desconocidos.

## Medidas de esta entrega

- Rutas reales de autenticación y aplicación bloqueadas; demo pública sin autenticación ni sesión institucional.
- POST de demo rechazado; formularios solo previsualizan sin enviar escrituras.
- Recursos locales con versiones fijadas; sin dependencia de CDN durante la exposición.
- Datos sintéticos e inmutables compartidos por módulos; sin archivos de base de datos ni dumps.
- JAR, WAR, salidas de compilación, configuraciones privadas, certificados y documentos académicos excluidos del versionado.
- JavaDoc en las clases nuevas; README distingue implementación, simulación y propuesta futura.
- MySQL no se inicia y no se ejecutan sentencias SQL.

## Limitaciones

El código institucional original conserva riesgos documentados en README y no está habilitado para producción. No se ha realizado una auditoría de seguridad exhaustiva ni un pentest. Publicar el repositorio no publica el servicio local de GlassFish.

El cambio de visibilidad se limita al repositorio autorizado y se realizará únicamente después de confirmar compilación, pruebas y push sin sobrescritura forzada. Las credenciales existentes se utilizan desde el llavero; no se copian al repositorio ni a esta documentación.

## Dependencia local distribuida

Bootstrap 5.3.3, licencia MIT, obtenido del paquete npm servido por jsDelivr; no se instaló un framework nuevo.

- `bootstrap.min.css` SHA-256: `3c8f27e6009ccfd710a905e6dcf12d0ee3c6f2ac7da05b0572d3e0d12e736fc8`
- `bootstrap.bundle.min.js` SHA-256: `0833b2e9c3a26c258476c46266e6877fc75218625162e0460be9a3a098a61c6c`

## Actualización Fase 05 — IT

Autenticación PBKDF2 y sesión revalidada únicas. Rutas /institucional/it/* restringidas a IT en filtro y servicio. Solo IT crea IT/Director; Director conserva docentes/estudiantes. IT no hereda operaciones académicas. No cambio de roles ni eliminación física. Auto-desactivación/bloqueo prohibidos, al menos un IT activo, operaciones serializadas con mutex existente.

Restablecimiento IT exige contraseña/confirmación enmascaradas y motivo; no muestra secretos, obliga cambio, desbloquea y aumenta auth_version. Desbloqueo, estado, cambio de usuario y revocación invalidan sesiones. Bloqueo temporal reutiliza auth_intentos por 15 minutos. La auditoría central es de lectura, paginada y exclusiva IT; no muestra hashes de credenciales ni identificadores derivados de intentos. Cambios/motivos se registran sin contraseñas.

La cuenta técnica añade SELECT de auditoría y conserva INSERT sin UPDATE/DELETE. No se amplían privilegios de escritura de roles ni se da acceso MySQL a los usuarios finales. BootstrapIT es consola local de primera cuenta, nunca Servlet. director1 permanece sin restablecer hasta que su titular lo haga desde IT.

## Segundo factor para IT remoto — 02/12/2026

- El proxy autorizado mantiene su token de transporte y cookies separadas. El token no es un factor de usuario. Los cuatro roles usan el mismo enlace, sin exigir correo.
- Contraseña IT remota válida registra `LOGIN_PASSWORD_IT_PENDIENTE_MFA`, sin `cuentaReal` ni privilegios. El pendiente solo llega a `/institucional/mfa`, vence en cinco minutos y se revalida contra id/versión/estado/rol. Cancelar descarta esa sesión. TOTP correcto rota otra vez sesión y CSRF antes de conceder identidad.
- RFC 6238 SHA-1/160 bits, seis dígitos, 30 s, tolerancia ±1 paso. Último paso consumido persistido, bloqueo de archivo más mutex para impedir replay concurrente. Cinco fallos bloquean el factor 15 minutos, sin crear una nueva ventana al cambiar de sesión. Recuperación comparte ese límite.
- Alta únicamente con IT local autenticado, contraseña actual y confirmación TOTP; semilla/código de recuperación en vista local sin caché, no en logs. Datos temporales del alta no se serializan con la sesión. Recuperación únicamente local con contraseña y código aleatorio de 160 bits de un uso, almacenado como SHA-256; nunca hay fallback remoto solo contraseña.
- `~/.config/edugestion/mfa/` (0700) guarda `master.key` (AES-128, 0600), factores `<id>.enc` AES-GCM con nonce aleatorio/AAD del id (0600) y bloqueo de archivo. No hay DDL ni claves/semillas en SQL, Git o WAR. La clave se conserva; si falta y hay factores existentes, no se reemplaza automáticamente. Cifrado no protege frente a un proceso que controle el mismo usuario del Mac.
- Cada solicitud IT pública comprueba la revisión vigente del factor además de auth_version/rol; recuperar/revocar factor invalida sesiones remotas. IT local continúa protegido por contraseña y controles existentes. Auditoría MFA registra actor, evento y motivo genérico, nunca semilla, código, recuperación, hash ni contraseña. Se registra validación antes de escritura atómica del factor; un fallo de almacenamiento deniega acceso aunque exista ese evento. Una validación auditada no prueba por sí sola que se haya creado sesión.
- Solo se despliega institucional. Antes de activar IT externo, el titular debe completar personalmente enrolamiento y prueba por proxy/HTTPS; no se generará un recibo de validación humana sin esa evidencia.

### Ampliación: autorización individual de alta inicial remota
Sustituye exclusivamente la exigencia de alta inicial siempre local: IT con sesión plenamente autorizada confirma su contraseña y emite autorización para una cuenta IT activa sin factor previo, con motivo auditado. Token aleatorio de 160 bits, almacenado solo como digest en el mismo almacén cifrado, ligado a id/auth_version, caducidad 15 min. Se muestra una vez en respuesta sin caché, nunca en URL/log/auditoría. El canje consume el token mediante el bloqueo de archivo existente y crea una autorización de sesión de cinco minutos; emitir otra invalida también cualquier canje anterior.
El pendiente remoto sigue sin cuentaReal y solo alcanza MFA/cancelación. Si exige cambio de contraseña, este se realiza dentro del pendiente antes de mostrar la semilla; únicamente ese cambio propio actualiza la versión ligada al canje. Un fallo posterior al cambio no revierte la contraseña ni concede acceso: requiere nueva autorización. La confirmación TOTP, bajo bloqueo y límite persistido de intentos, consume el canje y establece la sesión autorizada. Códigos/semillas y autorizaciones no se almacenan en auditoría. La recuperación continúa exclusivamente local con contraseña y código de recuperación; no hay re-enrolamiento remoto de factores previos.
