# Manual de usuario V1.0

## Acceso común

Entrar por `/WebEducativa/institucional/login`. Usar cuenta entregada por el Director. La contraseña temporal obliga a cambiarla antes de acceder. Cambiar contraseña exige clave actual y confirmación; si se olvida, solicitar restablecimiento administrativo. No enviar contraseñas por chat ni compartir sesiones. Cerrar sesión al terminar.

El entorno `/WebEducativaTest` usa cuentas ficticias y base separada; la DEMO `/demo/inicio` es solo ilustrativa. Una URL localhost funciona en la Mac que ejecuta el servidor, no en otros equipos. No se ha habilitado acceso institucional público.

## Director

1. Configurar institución, año y exactamente tres trimestres sin solapamiento. Crear aulas/secciones, cursos y ofertas; asignar docentes y tutores.
2. Registrar estudiantes/docentes y entregar credenciales por canal privado. Gestionar apoderados y matrícula con un principal; consultar vacantes. El sobrecupo de sección exige autorización/motivo y no cambia capacidad oficial ni permite exceder la del aula.
3. Trasladar manteniendo historial. Retirar con motivo. Para reingresar, usar el ID original de matrícula retirada, sección del mismo año y apoderado vinculado. Se verifica capacidad, unicidad y bloqueos; se añade una adscripción, no una nueva matrícula anual.
4. Revisar cierres/correcciones y recuperaciones en operaciones. La recuperación es anual; elegir política A/B/C y fecha individual, aprobar/rechazar con motivo. Vencimiento no crea cero automático.
5. Crear comunicados, seleccionar destinatarios, guardar borrador/publicar/archivar. La edición conserva versiones y renueva el estado no leído.
6. Consultar reportes con filtros pertinentes, exportar CSV/PDF o imprimir. Las boletas solo contienen datos autorizados; no son certificados MINEDU.
7. En **Cierre y operaciones extraordinarias**, cerrar globalmente un año finalizado. Debe tener tres trimestres, matrículas con oferta, cierres y anuales vigentes completos, sin solicitudes ni recuperaciones pendientes/rechazadas/en revisión. Si falla, corregir el módulo indicado; no forzar el estado mediante SQL.
8. Para una corrección extraordinaria después del cierre global, reabrir primero el año con motivo. Después reabrir el acta cerrada, sin solicitudes pendientes. Los resultados previos se conservan, pero se ocultan como vigentes. El docente modifica, vuelve a solicitar cierre y el Director aprueba. Revisar recuperaciones afectadas y cerrar nuevamente el año. Las boletas vuelven a ser definitivas tras superar las validaciones.
9. Anulación: resolver la solicitud del docente con motivo. No se borran evaluaciones ni notas. Si un acta cerrada quedaría sin una categoría ponderada, primero reabrir y preparar reemplazo. En actas cerradas válidas se recalculan resultados con historial; en abiertas se actualiza la proyección y se requiere nuevo cierre.

## Docente

Consultar únicamente cursos/secciones asignados, horarios, próximas evaluaciones y pendientes del panel. Crear evaluaciones por categoría, registrar notas en borrador y publicar cuando corresponda. El estudiante nunca ve borradores. Registrar asistencia de sus clases; justificar con motivo.

Solicitar cierre cuando no existan notas pendientes/borradores y estén presentes las categorías de la rúbrica congelada en el acta. Solicitar correcciones de notas cerradas para resolución del Director. Solicitar anulación por ID de evaluación propia en el módulo extraordinario; no puede aprobarla ni reabrir años/actas. No editar una evaluación anulada ni sus notas históricas. Atender recuperaciones autorizadas y esperar aprobación antes de mostrar su nota al alumno.

## Estudiante

Consultar perfil, matrícula, tutor, clases, evaluaciones y notas publicadas propias. Distinguir promedio provisional, notas pendientes y resultado oficial; una pendiente no es un cero registrado. Usar simulador sin alterar calificaciones. Consultar asistencia, resultados y recuperación aprobada. Leer comunicados dirigidos a su cuenta y exportar su propia boleta. No puede consultar otros estudiantes ni emitir comunicados.

## Mensajes y límites

Formulario vencido: recargar para obtener CSRF vigente. Servicio no disponible: informar al responsable, no reiterar escrituras sin revisar. Año cerrado: requiere reapertura explícita del Director. No hay registros: comprobar filtros y asignación/matrícula.

No usar el botón Atrás para repetir operaciones. Los formularios conservan el diseño existente; algunas operaciones extraordinarias utilizan IDs visibles en los módulos de evaluaciones/actas/matrículas. No introducir IDs tomados de otras cuentas.

## Mi perfil — próxima versión, pendiente de despliegue (Fase 07)
Los cuatro roles dispondrán de **Mi perfil**. La identidad se muestra en modo de solo lectura; para corregirla, solicitar revisión de IT. Dirección domiciliaria, celular y correo opcional se guardan desde el formulario de contacto. El correo no cambia el usuario de acceso. Si la cuenta no tiene ficha personal, IT debe completarla primero con datos reales. Durante el cambio obligatorio de contraseña o TOTP pendiente no se habilita esta sección.
