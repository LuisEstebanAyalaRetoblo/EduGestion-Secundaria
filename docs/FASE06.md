# Fase 06 — Panel IT

- Eliminación permanente individual: confirmación exacta de usuario, motivo, IT, transacción y auditoría. Prohíbe autoeliminación/último IT activo. Examina FK reales; cualquier historial protegido impide borrar y ofrece desactivación. Fichas sin historial se eliminan con la cuenta; persona solo si queda sin referencias. No se elimina auditoría.
- Indicadores IT en cuatro columnas de escritorio, adaptables a móvil; estilos limitados a it.css. Paginación Primera/Anterior/Siguiente/Última mediante POST, conservando búsqueda/filtros de sesión. Destinos/CSRF explícitos.
- Una compilación y un despliegue, exclusivamente WebEducativa. TEST/DEMO no se actualizaron; no se tocaron procesos/configuración del proxy/túnel.
- Respaldo de 48 tablas restaurado y verificado. En la copia temporal se verificaron eliminación sin historial, confirmación incorrecta, autoeliminación y bloqueo por historial; rollback de los casos y cero QA nuevas en institucional.
- Chrome puntual: CSS real de indicadores en DOM aislado (4 columnas a 1280, 1 a 390) y redirección del panel sin sesión. No se repitió login/operaciones autenticadas de suites anteriores; no se declara recorrido autenticado completo de eliminación en producción.
- DELETE de la cuenta técnica fue inicialmente rechazado por revisión automática. Tras aprobación explícita se concedió solo sobre usuarios/docentes/estudiantes/personas/auth_intentos; auditoría e historial sin DELETE. No hay cambios de esquema.

## Limpieza masiva NO ejecutada

Archivos privados en `~/tools/edugestion/backups/fase06-20261202-162034/`: respaldo/restauración verificada, resumen-limpieza.json y limpieza-pendiente.sql. No versionar esos archivos porque incluyen información privada/identificador del titular.

Propuesta: eliminar 24 de 25 usuarios (incluye director1), 11 personas, seis fichas docentes, cinco estudiantes, 26 entradas de intentos y 138 de 150 eventos de auditoría. No se asume que todas las personas sean ficticias: requiere revisión y autorización explícita. Matrículas, notas, asistencias y otros datos académicos actualmente tienen cero registros según resumen.

Conserva IT autorizado y su contraseña, cuatro roles, seis migraciones, cinco grados, institución, rúbrica y configuración operativa esenciales. El script ordena por FK, tiene guardia de IT activo y termina en ROLLBACK. Su alcance incluye borrar historial/auditoría ajena y por ello **no equivale a la eliminación individual protegida**. No debe ejecutarse sin aprobación específica y revisión del respaldo. No se deshabilitan FK.

Estado: funcionalidad institucional desplegada; limpieza pendiente de autorización. Usuarios/datos institucionales no eliminados. Sin push.

## Ampliación: separación del proxy externo

Se implementó la clasificación autenticada de proxy y exclusión IT de autenticación/sesiones públicas, sin cambiar permisos de los tres roles académicos. Token privado externo, sin valor en repositorio; CoreService mantiene una única autenticación. Sesiones ligadas al canal y revalidación del rol en cada petición. Pruebas específicas de clasificación/sesión, ocho casos de autenticación con JDBC simulado y HTTP negativo real, sin datos institucionales nuevos.

Compilación/despliegue institucional adicional autorizado tras la entrega original. Sin túnel, cambios TEST/DEMO ni ejecución de limpieza. Coordinación y pendientes de integración para Codex 2 en infra/publicacion-institucional/INFORME.md. El proxy debe inyectar la marca antes de retirar sus bloqueos actuales; Java aislado no prueba integración externa.

## Limpieza autorizada y ejecutada — 02/12/2026

El titular autorizó expresamente borrar director1 y el resto del plan. Verificados 25 usuarios/11 personas/6 docentes/5 estudiantes/26 intentos y 138 eventos a eliminar. Había un evento IT adicional, conservado. Comparación exacta contra la copia restaurada de los registros protegidos y a eliminar; sin repetir restauración, exceptuando de igualdad los contadores efímeros de intentos y eventos propios de IT conservados.

Script privado preparado ejecutado con guardias y transacción confirmada. Resultado: un usuario IT activo, misma credencial/auth_version, cero personas/docentes/estudiantes, cuatro roles, seis migraciones, cinco grados y 48 tablas. Configuración esencial comparada y conservada. Se registró la operación autorizada en auditoría y se guardó recibo privado de COMMIT. TEST/DEMO intactos. No hubo compilación, despliegue ni activación de túnel en esta operación.

Restricción IT remota ya desplegada en 2238a13. Codex 2 informa integración del token y pruebas específicas de transporte completadas; siguen pendientes autorización de publicación y validaciones humanas/externas. Tras la limpieza solo existe IT: no hay cuentas académicas para acceso remoto hasta que el titular las cree expresamente.

## Cambio aprobado: acceso IT por proxy autorizado — 02/12/2026
La política de 2238a13 queda sustituida: los cuatro roles pueden autenticar y usar sesiones por PUBLIC_PROXY. Se conserva la marca autenticada, rechazo de marcas inválidas, separación LOCAL/PUBLIC_PROXY, revalidación de cuenta, permisos, CSRF y auditoría. Ninguna sesión local se convierte en pública. No se cambian cuentas, credenciales ni estructura/datos de MySQL.
Los usuarios admiten 3–40 caracteres ASCII según la validación existente, sin exigir correo: admin01, director01, docente01 y estudiante01. El correo de contacto de la ficha docente es un campo independiente; esta intervención no cambia esa regla ni incorpora verificación por correo.
Codex 2 debe habilitar las tres rutas IT y su recurso CSS en su lista explícita y preparar una protección previa por integrante sin correo, preferentemente certificados de cliente individuales/mTLS en la entrada HTTPS o acceso VPN con claves individuales revocables. La lista de usuarios de la aplicación no sustituye dicha protección ni debe confiarse en cabeceras de identidad del visitante. La protección adicional queda pendiente de implementación/coordinación antes de publicar IT. No se activa túnel en esta intervención.

### Ampliación posterior: TOTP IT sin correo
El titular sustituyó la propuesta de control externo por segundo factor TOTP de la aplicación (contrato `COORDINACION-IT-SIN-CORREO.md`). Las recomendaciones mTLS/VPN anteriores quedan superadas para esta entrega. Alta y recuperación locales protegidas; IT remoto permanece pendiente sin privilegios hasta verificar TOTP. Factores cifrados fuera de MySQL, sin migración; 48 tablas se mantienen. Ver manual IT/seguridad/respaldo. El primer ajuste de política ya estaba desplegado al recibirse la ampliación TOTP, por lo que fue necesaria una entrega adicional agrupada para esta ampliación.

Entrega TOTP: compilación completa y despliegue institucional con JSP precompiladas correctos. Pasan 46 comprobaciones del factor, prueba de transiciones de sesión con mocks, ocho casos de autenticación con JDBC simulado y HTTP anónimo/CSRF/token sobre el despliegue. No se probaron contraseñas humanas ni se modificó MySQL automáticamente. La vinculación del titular y validación integrada por proxy/HTTPS siguen pendientes; se solicitaron de forma privada. No se activa el túnel desde esta sesión.

### Autorización individual para alta inicial remota
Por requerimiento posterior, IT puede emitir desde MFA una autorización temporal de 15 minutos para una cuenta IT activa sin factor previo. Canje individual de un uso, ligado a id/auth_version, alta pendiente de cinco minutos y contraseña temporal cambiada antes de confirmar TOTP. No cambia recuperación, esquema ni datos/credenciales existentes automáticamente. Pruebas específicas: 26 comprobaciones de invitación/canje, regresión del almacén afectado (46) y transiciones de sesión. Sin suites anteriores ni QA institucionales.
Resultado del ajuste: una compilación y un despliegue institucional, ambos correctos, con JSP precompiladas. HTTP de emisión/canje sin CSRF y marca falsa: 403; MFA anónimo: 302; login por proxy: 200. Validación humana real del alta remota aún pendiente de coordinación con Codex 2; no se crearon ni modificaron cuentas para probarla.
