# Fase 05 — Administración IT

Partida e19a681. Implementación de identidad y seguridad, sin nuevas funciones académicas, push ni modificación de Cloudflared. Servicios permanecen locales.

## Implementado

Rol IT, panel propio, indicadores, búsqueda/filtros y paginación de 20 usuarios, altas de los cuatro roles, edición de persona existente/usuario, activación/desactivación, bloqueo temporal de 15 minutos/desbloqueo, revocación de sesiones, restablecimiento enmascarado con cambio obligatorio y consulta paginada de auditoría. Cuenta personal mediante cambio de contraseña existente y cambio de usuario con clave actual.

CoreService mantiene única autenticación/registro compartido; ITService/ITServlet añaden autorización de seguridad. Las fichas Docente/Estudiante se crean por el proceso compartido, en la misma transacción y con auditoría. No se inventan datos personales para administradores sin ficha. No se permiten cambios de rol ni borrados físicos. Director mantiene su ámbito Docente/Estudiante y no administra otros directores/IT. IT no edita operaciones académicas ni entra a sus rutas.

Contraseñas de creación/restablecimiento IT introducidas en campos enmascarados, nunca devueltas por la interfaz ni almacenadas en sesión/auditoría. El primer IT se crea exclusivamente desde BootstrapIT en consola local, si no existe ninguna cuenta IT, con password oculto y sal aleatoria. La utilidad no sobrescribe una cuenta existente.

## Base y preservación

V006 elimina/recrea ck_rol con IT y añade la fila IT. **Se mantienen 48 tablas**. No modifica usuarios existentes. Se concede SELECT sobre auditoria_eventos a la cuenta técnica (manteniendo INSERT, sin UPDATE/DELETE); las consultas funcionales requieren IT. No se concede UPDATE sobre roles.

Respaldo consistente de 48 tablas restaurado y verificado antes de V006; aplicación primero TEST y después institucional. En producción se compararon 46 tablas de datos sin roles/schema_migrations, que cambian intencionadamente por rol/versión; se verificaron también los IDs/códigos de los roles previos sin cambios. Después se insertó únicamente la primera cuenta IT autorizada. Institucional conserva 10 personas, cinco estudiantes y cinco docentes; usuarios pasa de 20 a 21. director1 no se restableció.

Los dos IT tienen contraseñas elegidas mediante consola oculta e identidades distintas: institucional solicitado por su titular y ficticio TEST it-demof05. Las cuentas previas de ambos entornos permanecen. QA crea únicamente usuarios efímeros nuevos en TEST y los inactiva al terminar.

## Pruebas

- Batería IT inicial: 312 comprobaciones aprobadas.
- Pasada final afectada por ajustes de auditoría/búsqueda y cobertura HTTP: 323 comprobaciones aprobadas, incluyendo creación/perfiles, roles, cambio de datos/usuario, bloqueo/desbloqueo, restablecimiento real por HTTP, cambio obligatorio, sesiones, filtros/paginación, auditoría sin secretos y preservación de cuentas previas. El número incluye comparaciones por cuenta existente, no 323 casos independientes.
- Director, Docente y Estudiante reciben 403 en URLs IT y solicitudes manipuladas. IT recibe 403 en reportes/calificaciones académicas.
- Director conserva creación subordinada; no puede restablecer IT ni otro Director. Transacción revertida ante fallo de auditoría inyectado.
- Restauración/rol/DDL verificados; ambos catálogos con 48 tablas y checksums de migraciones contrastados mediante lectura.
- Regresión pura de PBKDF2/documentos aprobada; no se repitieron las 2.202 comprobaciones anteriores.
- Compilación Java 8 y precompilación JSP TEST aprobadas. Despliegue final y disponibilidad se registran al cierre.

El primer intento de bootstrap TEST terminó con 1142: el bloqueo FOR UPDATE de roles requería permisos adicionales. No creó cuenta ni guardó contraseña. Se corrigió reutilizando el mutex operativo existente, sin ampliar permisos sobre roles, y se completó correctamente con nueva entrada oculta.

## Documentación y diagramas

MANUAL-IT.md, ROLES-PERMISOS.md y actualizaciones de README, seguridad, instalación/recuperación y diagramas. El esquema continúa con 48 tablas y el diagrama de clases se regenera con 62 clases de aplicación reales. La arquitectura mantiene autenticación única y distingue autoridad IT de académica. El informe original permanece intacto.

## Acceso

Institucional: http://127.0.0.1:8080/WebEducativa/institucional/login . TEST: http://127.0.0.1:8080/WebEducativaTest/institucional/login . Tras autenticación IT, panel automático; enlace directo bajo cada contexto `/institucional/it/panel`.

TEST: it-demof05; se conservan demof03-director, demof03-d1 y demof03-e1a. No se publican contraseñas ni el identificador personal institucional en Git. Recuperación manual de director1 documentada en MANUAL-IT.md y pendiente de acción del titular, no automatizada por esta entrega.

## Límites

Bloqueo temporal de 15 minutos; desactivación es independiente y persistente. No hay borrado físico, cambio de rol ni edición documental inventada de cuentas administrativas sin persona. El último IT se protege frente a operaciones de esta aplicación, no frente a un administrador MySQL que modifique datos manualmente. Recuperar un IT sin acceso y sin otro IT requiere intervención administrativa local autorizada; no existe recuperación pública por correo.

La auditoría muestra motivos y campos permitidos; el responsable no debe introducir secretos en texto libre. No se certifica pentest, carga, Windows, acceso público o instalación limpia nueva. El pendiente de ruta personal en historial Git de V1.0 sigue sin reescribirse ni publicarse.

## Verificación final de despliegue

WebEducativa y WebEducativaTest desplegadas con JSP precompiladas, sin reinicio de GlassFish. Login HTTP 200 en ambos, IT sin sesión redirige 302; Host externo y cabecera de reenvío reciben 403. DEMO inicio HTTP 200. GlassFish 8080/8181/4848/3700 y MySQL 3306 siguen en 127.0.0.1. No se modificó Cloudflared.

Primera cuenta IT institucional: activa, sin persona inventada, cambio obligatorio desactivado porque su titular eligió la contraseña final en consola; las altas/restablecimientos posteriores del panel sí son temporales con cambio obligatorio. TEST it-demof05 activo. Director1 sigue DIRECTOR activo, debe_cambiar_clave=false y auth_version=3, como antes. No se probó su login ni se cambió su clave.

Metadatos finales coincidentes en ambos catálogos y checksums V001–V006 correctos. Se conservan los recibos/respaldos privados fuera de Git. Commits locales separados de implementación y documentación; sin push.

Commit de implementación: `b824033`. El commit siguiente reúne documentación y diagramas; no cambia datos ni servicios.
