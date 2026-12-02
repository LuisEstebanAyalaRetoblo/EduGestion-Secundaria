# Fase 07.1 — Perfiles simplificados

## Política vigente
Sustituye el formulario y verificación manual de Fase 07. IT selecciona una cuenta, abre **Editar datos personales**, modifica identidad/contacto en un formulario y pulsa **Guardar cambios**. Se muestra usuario/rol y se conserva su id interno.

- Alta inicial de ficha IT/Director y cambios de contacto: sesión IT autorizada suficiente; auditoría y motivo automático. Sin confirmar usuario, repetir contraseña, método documental, casilla o motivo manual.
- Corrección de identidad ya registrada: el servidor compara los campos con la ficha bloqueada en la transacción. El primer Guardar no escribe: conserva entradas y solicita únicamente justificación y contraseña actual. Al confirmar vuelve a comprobar permisos, cambios y duplicados. Contacto/identidad se guardan juntos con auditoría o se revierten juntos.
- El titular de cualquiera de los cuatro roles sigue limitado a contacto propio, con identidad de solo lectura. No se alteran credenciales, auth_version, roles, TOTP, invitaciones, ids existentes ni historial académico. Completar cuenta administrativa crea solo su persona real y el enlace original.

## Componentes y validación
`campos-persona.tag` se reutiliza para edición IT, alta de usuarios y registro de docentes/estudiantes/apoderados. Tipos admitidos por el CHECK existente: DNI, CE y PASAPORTE; no se agregan documentos inexistentes ni migraciones. Países ISO del JDK con nombres españoles, almacenando códigos de dos letras; DNI selecciona Perú. El CE admitido es peruano; pasaportes admiten país ISO y formato alfanumérico estructural, sin inventar reglas específicas de emisión ni consultar padrones.

Backend y frontend validan DNI de ocho dígitos, longitud/formato CE/pasaporte, país, nacimiento no futuro, correo opcional y contacto. La unicidad documental conserva el índice existente y manejo de carreras. Los mensajes se asocian al campo; se retienen entradas permitidas en la respuesta, nunca contraseñas/CSRF. La validación de duplicados requiere backend. No se corrigen automáticamente datos guardados; los campos de país desconocidos previos se muestran para revisión. Los formularios usan dos columnas adaptables y acciones compactas Guardar/Cancelar, con confirmación de éxito.

## Pruebas acotadas
57 comprobaciones del servicio con JDBC simulado: alta IT/Director sin fricción, contacto rutinario, corrección con confirmación condicional, cuatro roles, intentos manipulados, DNI/CE/pasaporte/ISO, fecha futura, duplicados explícitos/concurrentes y rollback de auditoría. Prueba del JS real con DOM simulado para tipos/países/roles/celular/mensajes; prueba Java de retención de datos sin secretos. Cuatro JSP y componente compartido traducidos/compilados offline. No se repiten suites anteriores ni se crean datos QA institucionales.

Reproducir backend: target Ant `perfil-test`; frontend sin dependencias: `node tests/js/personas-test.js`. La prueba de retención es `Institucional.FormulariosPersonaTest`.

## Entrega
Sin migración, TEST/DEMO ni infraestructura nueva. Mismas rutas y recursos estáticos: no se cambia/reinicia proxy ni Cloudflare. Un WAR institucional, un despliegue, guardando el anterior para reversión; `--keepstate=true` solicita conservar las sesiones existentes. No se reinicia GlassFish/MySQL. El resultado de compilación, despliegue y HTTP se registra al final.

## Resultado
Compilación y único despliegue institucional con JSP precompiladas correctos, con `--keepstate=true`. Mismo enlace HTTPS: login y perfil anónimo responden 200 (perfil redirige a login); JS actualizado recibido por HTTPS. Cuenta, TOTP y enrolamiento tienen bytecode idéntico al WAR anterior. Sin migración, cuentas QA, SQL de prueba ni cambios institucionales de datos; pruebas funcionales con JDBC/DOM simulados y JSP offline, sin afirmar guardado de datos personales humanos desde Chrome. La comprobación visual autenticada no se completó porque el navegador estaba siendo utilizado por el titular; no se forzó su navegación.

WAR: `.dev-build/fase071/WebEducativa-fase071.war`; SHA-256 `a6aff46e22a6ea78058e7b9c47cf6df6c8c6bfdd484d5d395b00de43da7a8d1c`. Reversión: `.dev-build/fase071/rollback-WebEducativa-fase07.war`. No se reiniciaron GlassFish, MySQL, proxy ni túnel; TEST/DEMO intactos.
