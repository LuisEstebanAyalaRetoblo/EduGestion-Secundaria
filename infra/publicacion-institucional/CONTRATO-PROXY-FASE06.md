# Contrato de identificación del proxy para Codex 1 — Fase 06

Estado vigente: contrato implementado en Java por Codex 1 (2238a13) e integrado
en proxy.py por esta sesión. Marca privada obligatoria y login POST local
verificados sin cuentas. Pruebas humanas por rol/sesión IT pendientes por elección
del usuario; publicación externa no autorizada. Ver estado vigente de INFORME.md.

El texto que sigue conserva la especificación original como registro histórico:
sus referencias a tareas pendientes o al bloqueo POST describen la etapa previa.

Estado histórico: especificación pendiente de implementación coordinada. No es evidencia
de que el control exista. La infraestructura de Etapa A se conserva sin cambios;
el proxy actual NO inyecta esta señal, el POST de login está bloqueado y start
sigue deshabilitado. Codex 1 realizará los cambios Java dentro de Fase 06.
Esta sesión no modifica código fuente, compila ni despliega.

## Frontera de confianza

El backend recibe tanto tráfico local como tráfico reenviado desde loopback.
Por ello remoteAddr, Host local, X-Forwarded-For, Forwarded, Origin, Referer,
CF-Connecting-IP, una cookie, un parámetro o un nombre de usuario NO distinguen
confiablemente el origen. Tampoco debe confiarse en una cabecera booleana aislada.

Se utilizará una cabecera autenticada entre el proxy exclusivo y Java:
X-EduGestion-Proxy-Token. Su presencia autenticada significa SIEMPRE origen
PUBLIC_PROXY, aunque la petición al proxy provenga de localhost o no tenga
cabeceras Cloudflare. No derivar esta decisión de cabeceras del visitante.

Este esquema supone que los procesos y usuarios locales autorizados del Mac
son confiables. Un proceso local con acceso al secreto puede suplantar al proxy.
El secreto no identifica a una persona ni reemplaza autenticación, CSRF o roles.
No protege frente a un Mac comprometido. Mantener backend y proxy en loopback.

## Secreto y configuración

- Token aleatorio de al menos 32 bytes, codificado como 64 caracteres hexadecimales.
  Generarlo solo al implementar la integración; no se ha generado en esta etapa.
- Compartir el mismo valor exclusivamente entre el proxy y el backend mediante
  configuración externa privada. Contrato de nombre: EDUGESTION_PROXY_TOKEN.
  Codex 1 debe definir cómo cargarlo en GlassFish y documentar el procedimiento
  compatible con el entorno existente, sin exponer el valor.
- Nunca guardar el valor en Git, este documento, código, WAR, argumentos visibles
  de proceso, URLs, cookies, logs ni respuestas. Si se utiliza un archivo privado,
  directorio 0700 y archivo 0600 fuera de webroot y repositorio.
- No reutilizar contraseñas institucionales ni credenciales Cloudflare.
- Rotación coordinada de ambos extremos, con publicación detenida. No aceptar
  un valor vacío, predeterminado o varios tokens como solución a una discrepancia.

## Obligaciones del proxy al integrar después de Fase 06

1. Mantener la lista cerrada de cabeceras reenviables. Descartar cualquier
   X-EduGestion-Proxy-Token entrante, incluidas variantes de mayúsculas y duplicados.
2. Inyectar exactamente UNA cabecera X-EduGestion-Proxy-Token con el secreto
   configurado, en TODAS las solicitudes al backend: GET, POST y recursos.
   No condicionar su envío a Host, IP o cabeceras Cloudflare.
3. Si falta el secreto o no tiene formato válido, no iniciar el proxy habilitado
   para publicación. Si el backend rechaza la marca, no reintentar sin ella.
4. No registrar el token ni reenviar al backend cabeceras alternativas de
   identificación proporcionadas por el visitante.
5. Conservar el bloqueo actual del login y del inicio público hasta la integración
   y validación coordinadas. Esta especificación no autoriza retirarlos.

La implementación del proxy de esta señal queda PENDIENTE para una intervención
posterior coordinada; no basta con desplegar el Java de Fase 06.

## Obligaciones Java de Codex 1

Aplicar el control antes de autenticación/autorización en las rutas institucionales.
No confiar directamente en el valor del visitante ni modificar la frontera
existente de localhost para aceptar IP remota arbitraria.

Clasificación cerrada, usando getHeaders para detectar duplicados:
- Cabecera ausente: acceso LOCAL solo si pasa la frontera local existente
  (remoteAddr loopback, Host permitido y controles actuales). El proxy jamás debe
  producir este caso: la garantía depende también de su implementación anterior.
- Una cabecera, formato válido, origen de transporte loopback y token coincidente:
  PUBLIC_PROXY. Comparar bytes mediante MessageDigest.isEqual, sin log del valor.
- Cabecera presente vacía, malformada, duplicada, token incorrecto, token esperado
  ausente/no configurado o transporte no permitido: RECHAZAR; nunca degradar a LOCAL.

Guardar la clasificación validada como atributo interno de la solicitud, por
ejemplo edugestion.origen=LOCAL o PUBLIC_PROXY. Los controladores y servicios
deben consumir ese resultado confiable; no volver a interpretar cabeceras ni
permitir que formularios seleccionen el origen. En forwards internos conservar
la decisión, sin marcar como local una solicitud reenviada.

Para PUBLIC_PROXY:
- Excluir el rol IT de la autenticación ANTES de establecer o rotar una sesión
  autenticada y antes de registrar éxito/actualizar estado de acceso exitoso.
  Propagar el contexto confiable a la capa de autenticación, con política de
  roles permitidos DIRECTOR, DOCENTE y ESTUDIANTE; desconocidos denegados.
- Responder de forma genérica para evitar revelar existencia/rol de cuentas.
  Mantener política coherente de intentos y auditoría sin guardar secretos.
- En CADA solicitud institucional rechazar una sesión cuyo usuario vigente sea
  IT, incluidas login, panel, clave, salir, rutas IT y forwards. Revalidar rol,
  revocación y cambios de permisos; no confiar solo en el rol al iniciar sesión.
- Impedir que cambio obligatorio de contraseña, aliases, login ya autenticado
  o sesiones previamente locales eludan la política.
- Vincular las sesiones públicas al contexto PUBLIC_PROXY para evitar cruce
  accidental de sesiones entre canales. La cookie distinta del proxy es una
  defensa adicional, no la decisión de autorización.
- Mantener CSRF, PBKDF2, bloqueo temporal, auditoría, consultas parametrizadas,
  revocación y permisos actuales. El token del proxy no autoriza operaciones.
- No redirigir a destinos del panel IT. Conservar el bloqueo de /it/* del proxy.

Para LOCAL mantener disponible el acceso IT sujeto a todos los controles actuales.
No confiar de forma global en X-Forwarded-Proto para cambiar req.isSecure().
La traducción de cookies Secure y redirecciones se conserva en el proxy; cualquier
cambio de semántica HTTPS del backend exige un diseño explícito con señal validada.

## Criterios de integración pendientes, sin ejecutarlos en esta sesión

Codex 1 deberá cubrir en su trabajo: tokens válidos/incorrectos/ausentes/duplicados,
configuración incompleta, intentos de falsificación del visitante, clasificación
en forwards, rechazo IT antes de sesión/éxito, sesión IT preexistente y rol cambiado,
cambio obligatorio de clave y continuidad del IT local. La integración debe
confirmar que el proxy realmente inyecta el token y no reenvía valores del visitante.
Un fallo en el envío del token podría parecer LOCAL: nunca retirar el bloqueo
de publicación basándose únicamente en el cambio Java.

Las pruebas satisfactorias de Etapa A permanecen registradas; no se repiten ahora.
Tras Fase 06 se evaluarán solo los cambios y pruebas de integración necesarios.
La finalización de Fase 06 no activa la publicación: requiere además autorización
expresa del usuario, coordinación de datos y los pendientes de Etapa B del informe.
