# Matriz de roles y permisos — Fase 05

IT es superior en identidad/seguridad; no implica herencia de funciones académicas. Backend y filtro validan permisos, además de los menús.

| Operación | IT | Director | Docente | Estudiante |
|---|---|---|---|---|
| Crear IT/Director | Sí | No | No | No |
| Administrar usuarios de todos los roles | Sí | No | No | No |
| Crear/administrar Docente y Estudiante | Sí, identidad | Sí, ámbito vigente | No | No |
| Modificar otro Director o IT | Sí | No | No | No |
| Restablecer claves de IT/Director | Sí, otras cuentas | No | No | No |
| Restablecer claves Docente/Estudiante | Sí | Sí | No | No |
| Bloquear/desbloquear y revocar sesiones | Sí | Solo revocación vinculada a sus operaciones autorizadas | No | No |
| Consultar auditoría central | Sí | No | No | No |
| Configuración/matrícula/cierre/reapertura/anulación autorizada | No | Sí | Solicitudes propias | No |
| Evaluaciones/notas/asistencia | No | Supervisión/autorizaciones implementadas | Solo asignaciones autorizadas | Consulta propia/publicada |
| Reportes/boletas académicos | No | Sí | Según funciones vigentes, sin boletas completas | Solo boleta propia |
| Comunicados | No en este módulo | Emitir/gestionar | Leer destinatarios | Leer destinatarios |
| Cambiar contraseña personal validando actual | Sí | Sí | Sí | Sí |
| Cambiar rol / borrar cuentas con historial | No | No | No | No |
| Eliminar cuenta sin historial protegido, confirmación y motivo | Sí, excepto propia/último IT activo | No | No | No |

IT no puede desactivarse ni bloquearse a sí mismo; nunca se deja sin IT activo. No se duplica autenticación. La cuenta técnica de JDBC es compartida por la aplicación: los permisos funcionales por persona se aplican en Java; no se conceden credenciales de MySQL a usuarios finales.

## Fase 07 institucional
| Operación | IT | Director | Docente | Estudiante |
|---|---|---|---|---|
| Consultar Mi perfil | Propio | Propio | Propio | Propio |
| Editar contacto propio | Sí | Sí | Sí | Sí |
| Editar contacto ajeno | Sí, con motivo | No | No | No |
| Completar identidad inicial | Sí, sesión IT autorizada | No | No | No |
| Corregir identidad existente | Sí, motivo y confirmación de contraseña al guardar | No | No | No |
La antigua edición de identidad del Director deja de estar permitida. El filtro mantiene bloqueo de perfiles durante MFA pendiente/cambio obligatorio. No se amplían permisos académicos IT.
