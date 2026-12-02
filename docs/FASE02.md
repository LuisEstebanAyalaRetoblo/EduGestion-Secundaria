# Fase 02 — Operaciones académicas institucionales

Fecha: 2 de diciembre de 2026. Base de partida: cac3400, Fase 01. Se mantienen Java 8, javax.*, JSP, Servlet, servicios, DAO/JDBC, MySQL 8.4, Ant y GlassFish 4.1.1. Informe académico original preservado.

## Decisiones funcionales

Las reglas explícitas de esta fase sustituyen dos antecedentes: los pendientes aportan cero al promedio provisional, conservando NULL/PENDIENTE distinto de una nota real de cero; la recuperación es exclusivamente anual, no trimestral. La demo permanece sin cambios y conserva su escenario ilustrativo previo, que no certifica el cálculo institucional nuevo.

Escala 0–20, notas registradas con hasta dos decimales, aprobación oficial desde 12. Evaluaciones ilimitadas por categoría; igual peso dentro de la categoría. Las ponderaciones provienen de MySQL, no de constantes del motor. La versión inicial de V003 es 30 % tareas, 30 % prácticas y 40 % exámenes. Solo el Director crea versiones nuevas; un acta conserva la versión de su apertura, también mientras está abierta. No se recalculan retroactivamente actas al cambiar la rúbrica. El FK id_rubrica del acta permite seleccionar versiones específicas en una ampliación futura, sin interfaz específica ahora.

## Respaldo y migración

Se generó un respaldo nuevo del estado de Fase 01, sin repetir el histórico anterior:

`~/tools/edugestion/backups/fase02-20261202-114221/`

Las 22 tablas se respaldaron con mysqldump single-transaction y se restauraron en `educagestion_restore_20261202115127`. Se compararon las comprobaciones del origen antes/después y de la copia: coincidieron. Dumps privados fuera de Git, permisos 600 y directorio 700; contienen información confidencial y nunca deben compartirse en la exposición. Root se introdujo oculto y solo se mantuvo en memoria del asistente. No se utilizó director1.

V003 se aplicó primero en educagestion_test y posteriormente en educagestion tras superar pruebas. Se conservan V001/V002 y sus datos. El registro schema_migrations incorpora versión 3; las comprobaciones de las otras 21 tablas anteriores permanecieron idénticas. La base alcanza 40 tablas. Solo se precargan rúbrica y configuración operativa; no se insertan notas, evaluaciones, horarios o asistencias ficticias en la base institucional.

| Tabla nueva | Finalidad |
|---|---|
| rubricas | Versiones inmutables de ponderaciones; CHECK suma 100 |
| politicas_recuperacion | Modalidades A/B/C versionadas; sin política inicial arbitraria |
| configuracion_operativa | Punteros vigentes y mutex transaccional institucional |
| horarios_clase | Asignación/aula/día/bloque; estados sin borrar |
| actas | Oferta/trimestre único, versión de rúbrica y estado |
| evaluaciones_academicas | Categorías, título, descripción y fecha |
| notas_academicas | Evaluación/matrícula única, nota nullable y publicación |
| notas_historial | Valores/publicación anteriores y nuevos, responsable y motivo |
| solicitudes_academicas | Cierres/correcciones, decisiones y exclusión de pendientes duplicados |
| resultados_trimestrales | Promedio calculado, visible y oficial, con revisión |
| resultados_historial | Versiones oficiales anteriores |
| resultados_anuales | Tres oficiales, promedio anual y nota original/definitiva |
| anuales_historial | Versiones anuales anteriores, incluido resultado previo a recuperación |
| sesiones_asistencia | Clase/fecha única y trimestre |
| asistencias_clase | Estado distinto de pendiente, por sesión/matrícula |
| asistencias_historial | Cambios de estado/justificación con actor y fecha |
| recuperaciones_anuales | Autorización, política congelada, límite individual, nota y decisión |
| recuperaciones_historial | Versiones completas previas del flujo de recuperación |

Todas usan InnoDB/utf8mb4 y FK/índices apropiados. Los historiales y versiones de rúbrica/política reciben SELECT/INSERT, no UPDATE/DELETE, para la cuenta operativa. Configuración recibe SELECT/UPDATE. No se concede DELETE, DDL o GRANT OPTION a la aplicación.

## Arquitectura, permisos y fechas

OperacionesServlet → OperacionesService → AcademicoDao/IdentityDao/AuditDao → MySQL. Promedios es un motor puro BigDecimal compartido por cálculo y simulación. Las rutas viejas /app/* y /login siguen bloqueadas; no se reutiliza Conectar.java.

Los formularios usan CSRF y POST, no query strings con datos personales. El servidor revalida rol y propiedad del acta/oferta/sesión/resultado. Director supervisa y resuelve; docente necesita asignación vigente para operaciones y consultas de esos grupos; estudiante solo accede a su matrícula. Finalizar asignación revoca ese acceso, pero no borra el historial, disponible al Director. Las consultas de estudiante enmascaran en SQL las notas no publicadas. El historial de borradores nunca se entrega al estudiante. La nota de recuperación presentada tampoco se entrega al estudiante antes de aprobarla el Director.

La conexión conserva VERIFY_CA y TLS obligatorio. La sesión JDBC usa -05:00 y las fechas de negocio America/Lima; TIMESTAMP se almacena internamente en UTC. Esto alinea las adscripciones de clase con la hora peruana sin alterar los instantes almacenados ni las credenciales. No requiere cargar tablas de zonas horarias de MySQL.

## Horarios y concurrencia

El horario referencia una asignación docente real y vigente, no un docente arbitrario. Las colisiones se comprueban por año/día y intervalos [inicio,fin): bloques adyacentes se admiten; solapamientos del docente, sección o aula se rechazan. Se valida la capacidad del aula frente a la ocupación. La matrícula respeta también la menor capacidad de las aulas utilizadas en horarios activos.

El servicio bloquea configuracion_operativa dentro de cada transacción de escritura de Fase 02. Fase 01 participa en ese mutex cuando V003 está instalada. Así se serializan comprobaciones y cambios concurrentes, incluyendo matrícula/cierre. Es una decisión de integridad sencilla para el volumen académico actual; no es un diseño de alta concurrencia ilimitada.

Se muestra carga programada como suma de minutos de bloques activos / 60, diferenciada de las horas configuradas de oferta. Un horario con sesiones registradas no cambia retrospectivamente de fecha semanal, bloque, aula o asignación: se desactiva y crea otro. No se permite finalizar/reemplazar una asignación con horarios activos sin desactivarlos previamente.

## Evaluaciones, publicación y promedios

El docente abre el acta de una oferta/trimestre del mismo año. Solo puede editar si está ABIERTO. Puede crear tareas/prácticas/exámenes; los cambios estructurales de evaluación se restringen cuando ya tiene notas para conservar trazabilidad. No se implementa eliminación ni anulación de evaluaciones en esta fase.

Cada categoría aporta: suma de notas / número de evaluaciones existentes de esa categoría × ponderación / 100. Los pendientes entran en el denominador y aportan cero; una categoría sin evaluaciones aporta cero provisionalmente. Para el estudiante solo se suman notas publicadas. Las notas en borrador se sustituyen por pendientes sin revelar valores en HTML ni en el simulador.

Promedios.calcular utiliza BigDecimal; conserva el calculado a 16 decimales, coherente con la columna persistida. Presentación a dos decimales HALF_UP; oficial a entero HALF_UP a partir del valor de dos decimales. Casos comprobados: 11.494→11.49→11; 11.495→11.50→12; 15.49→15; 15.50→16. No se usa ceil para una nota oficial.

El registro masivo es una transacción. Vacío significa pendiente, no cero. Publicar hace visibles las notas no pendientes enviadas; guardar sin publicar conserva borradores. Corregir un valor publicado mientras el acta está abierta exige motivo. Cada modificación conserva valor/publicación anteriores y nuevos, actor, fecha y motivo.

## Simulador

Solo ESTUDIANTE, únicamente evaluaciones pendientes de su acta. Usa el mismo motor y versión de rúbrica. La interacción envía un POST de lectura con debounce y reemplaza el resultado en la página; no llama al servicio de escritura ni genera auditoría de modificaciones. No guarda hipótesis en MySQL.

Muestra promedio actual/simulado, máximo poniendo 20 en pendientes y nota uniforme necesaria en las evaluaciones pendientes para alcanzar aprobación oficial. El umbral matemático del doble redondeo es 11.495; se verifica que la nota necesaria, expresada a dos decimales, realmente lo alcance. No se simulan evaluaciones futuras aún inexistentes. Restablecer limpia las hipótesis.

## Asistencia

Sesión única por horario/fecha, dentro del trimestre y en el día semanal correcto; no se registra por adelantado. La lista procede de adscripciones históricas vigentes al comienzo de la clase, no de asumir que todos los inscritos hoy asistían antes del traslado.

Los registros iniciales son PENDIENTE. El botón de presentes modifica el formulario, no la base hasta guardar. Estados: PRESENTE, TARDANZA, AUSENTE, JUSTIFICADO y PENDIENTE. El docente responsable justifica directamente con motivo de al menos cinco caracteres. Guardado masivo transaccional e historial de modificaciones; sin duplicados de sesión/matrícula.

Indicador: (presentes + tardanzas) / (presentes + tardanzas + ausentes injustificados) × 100, a dos decimales. Justificados y pendientes se muestran separados y se excluyen del denominador. Sin denominador se muestra “Sin registros computables”. Consulta histórica filtrable por texto de fecha, curso, código de estudiante o trimestre dentro del alcance autorizado.

## Cierres y correcciones

Estados del acta: ABIERTO → SOLICITADO → CERRADO. Solicitudes: PENDIENTE → APROBADA/RECHAZADA/RETIRADA. Se exige al menos una evaluación de cada categoría con ponderación positiva, alumnado y todas las notas publicadas/no pendientes. No hay cierres trimestrales con recuperaciones pendientes en esta versión.

Una solicitud pendiente congela modificaciones de notas/evaluaciones; el docente puede retirarla justificadamente. El Director revalida todo antes de aprobar. El rechazo devuelve el acta a ABIERTO y registra motivo. Unicidad de cierre pendiente, bloqueo transaccional y estado impiden dos aprobaciones. La matrícula/traslado/retiro tampoco puede invalidar solicitudes pendientes o cierres del periodo vigente: resolver/retirar antes de cambiar composición.

Después del cierre no hay edición directa. Corrección solicitada con nota anterior capturada desde MySQL, propuesta y motivo; el Director aprueba/rechaza. La aprobación verifica que la nota anterior sigue vigente, conserva historial y recalcula trimestre/anual en la misma transacción. La interfaz privada muestra versiones anteriores; el alumno no ve el historial de borradores.

## Anual y recuperación

Se requieren tres resultados trimestrales oficiales para generar anual. Se toman los oficiales del curso correspondientes a la adscripción del estudiante al terminar cada trimestre; en traslados se conserva el resto del historial. Cada trimestre pesa igual. Promedio anual con dos decimales; nota oficial con HALF_UP. El motor expone una variante con ponderaciones para una futura configuración, que no se publica en esta fase.

Recuperación únicamente tras finalizar el año y con nota anual oficial original desaprobada. El Director configura explícitamente A/B/C antes de autorizar y establece límite individual:

- A: nota oficial de recuperación reemplaza anual.
- B: promedio de la nota anual oficial original y la nota de recuperación; doble HALF_UP.
- C: si aprueba la recuperación, definitiva 12; si no, se conserva la anual original desaprobada.

La recuperación conserva su versión de política aunque el Director cambie la vigente. Estados AUTORIZADA → PRESENTADA → APROBADA/RECHAZADA; REVISION si una corrección anual invalida la base anterior. El docente registra y el Director aprueba el resultado definitivo. Rechazar no modifica la nota anual. Aprobar un resultado de recuperación desaprobado no convierte el curso en aprobado.

Una fecha vencida se muestra PENDIENTE_REVISION sin escribir un cero. El Director puede reprogramar preservando historial. Una corrección posterior del anual conserva las versiones anteriores, restaura como definitiva el anual recalculado y exige revisar la recuperación anterior; el Director puede rechazar esa revisión cuando ya no se necesita recuperación.

## Rutas

Bajo `/WebEducativa/institucional/operaciones/`: horarios, rubrica, evaluaciones, calificaciones, asistencia, solicitudes, resultados y recuperaciones. Navegación desde los tres paneles. GET consulta, POST selecciona registros o ejecuta una acción protegida. Las selecciones se guardan como IDs de sesión y se revalidan en cada solicitud; no son una autorización.

WebEducativaTest usa exclusivamente educagestion_test. No se modifican cloudflared ni listeners públicos. No se configura autoinicio ni se instala software.

## QA y reproducción

Targets Ant: operaciones-test (motor puro), operaciones-integration (base aislada) y las regresiones identity-test, demo-test, identity-integration, academic-integration. Las pruebas no usan director1 y se niegan a escribir si el catálogo no es educagestion_test. Los datos ficticios se conservan con cuentas inactivadas.

Se verifican roles/propiedad, conflictos y carreras de horarios/cierres, ponderaciones/versiones, redondeo, pendientes/cero, publicación, simulador HTTP sin persistencia ni filtración, rollback de notas/asistencia, cierres, correcciones, anual, modalidades A/B/C, vencimiento sin cero, historial y las pantallas por rol. La persistencia tras redespliegue se comprueba separadamente.

La primera prueba HTTP de privacidad falló con 403 porque el cliente reutilizaba el CSRF anterior al login. Se corrigió el cliente obteniendo el token rotado; no se debilitó el servidor. Los resultados finales y el despliegue se registran al cierre.

## Alcance y Fase 03

No se implementan reportes exportables, comunicados, paneles consolidados avanzados, recuperación por correo, publicación institucional por Internet ni aplicación móvil. Tampoco se añade una interfaz de rúbricas específicas o ponderaciones trimestrales. La anulación de evaluaciones y reapertura administrativa extraordinaria no se presentan como terminadas.

Persisten las limitaciones de una plataforma antigua GlassFish/Java EE: advertencias históricas de certificados/HTTP2 y ausencia de validación HTTPS directa. La protección actual es localhost, TLS a MySQL y separación total de la demo. Windows no está probado. No se declara una auditoría de seguridad exhaustiva ni capacidad de gran escala.

## Resultado final verificado

- Compilación del WAR, identity-test, demo-test y operaciones-test: BUILD SUCCESSFUL.
- Batería final consolidada: **141 comprobaciones de identidad + 65 de Fase 01 + 78 de operaciones**, todas aprobadas en educagestion_test.
- Ocho pantallas de operaciones por cada rol: HTTP 200 en la regresión. Cambios por rol indebido y formularios sin CSRF: 403.
- Simulador por HTTP: 200, sin nota privada en la respuesta y sin modificar notas/historial. Se probó rechazo por matrícula/acta ajena.
- Carreras reales: un solo horario aceptado para aula simultánea y una sola aprobación de cierre. Rollback real de notas por fallo inyectado de auditoría y de asistencia masiva ante justificación inválida.
- Corrección autorizada recalcula oficiales y anual; la recuperación previa pasa a revisión, manteniendo versiones. Se probaron A/B/C y vencimiento sin nota cero.
- Persistencia confirmada tras volver a desplegar WebEducativaTest: resultado anual, sesión de asistencia, matrícula e historial seguían presentes. No se presenta un redespliegue como reinicio de Windows/MySQL.
- El WAR validado se desplegó con upload=true en WebEducativa. La lectura final confirmó versiones 1/2/3 y 40 tablas; 10 personas, 20 usuarios, cinco estudiantes y cinco docentes, como antes. Director activo, cambio obligatorio desactivado y auth_version=3, sin intervención de pruebas.
- Rúbrica institucional inicial 30/30/40; política de recuperación sin configurar. Catálogos de operaciones institucionales vacíos: no hay clases, actas, notas o asistencias ficticias en educagestion.
- Login institucional y once rutas de demo: HTTP 200 después del despliegue. GlassFish 8080/8181/4848/3700 y MySQL 3306 continúan en 127.0.0.1; no se observó 33060. No se modificó cloudflared.
- Revisión visual de HTML real sanitizado de prueba en escritorio y móvil. CDP: viewport 390, scrollWidth 390 y menú expandible. No es una evaluación completa de accesibilidad ni una prueba en todos los dispositivos.

Sin fallos pendientes en las baterías ejecutadas. La revisión no equivale a un pentest ni a una garantía de ausencia de errores no cubiertos. Las copias aisladas y los datos ficticios se conservan; no se borraron registros para hacer pasar las pruebas.
