> Documento histórico de Fase 01. Para operaciones académicas y estado posterior, consultar FASE02.md.

# Fase 01 — Núcleo académico institucional

Fecha: 2 de diciembre de 2026. Referencia: Informe_Tecnico_EduGestion_Avance2.docx y reglas acordadas de matrícula anual, tres trimestres, historial, apoderado principal y permisos de Director. El documento académico original no se modifica.

## Respaldo y control

Se revisaron los cinco archivos modificados y 22 no rastreados, sin detectar patrones de claves privadas, tokens o contraseñas literales. Esto es una revisión, no una garantía absoluta contra secretos desconocidos.

Respaldo privado fuera de Git: `~/tools/edugestion/backups/fase01-20261202-094707/`.

- `codigo-y-git-antes.tar.gz`: código, archivos no rastreados y estado Git; archivo abierto y contenido esencial verificado.
- `educagestion-antes.sql` y `.sql.gz`: ocho tablas, datos, rutinas/eventos/triggers incluidos mediante mysqldump con single-transaction, sin DROP TABLE, sin tablespaces ni GTID.
- Restauración conservada: `educagestion_restore_20261202094902`. Las comprobaciones de las ocho tablas restauradas coinciden con el origen antes/después del dump.
- Recibos privados de respaldo y migración; archivos 600/directorio 700. El dump contiene datos confidenciales y derivados de contraseñas: nunca copiarlo al repositorio ni compartirlo en la exposición.

Primer commit local: `4d34acb`, consolidación de identidad y accesos. No se hace push. La identidad de Git ya existente se utiliza sin cambiar configuración.

## Migración V002 y modelo

V001 permanece intacta. V002 añade 14 tablas, total 22:

| Tabla | Función y restricciones relevantes |
|---|---|
| anios_escolares | Año único, fechas y estado PLANIFICADO/ABIERTO |
| trimestres | Año FK, número 1–3 único por año, fechas válidas |
| grados | Catálogo exclusivo primero–quinto; CHECK 1–5 |
| aulas | Código único, capacidad física, estado |
| secciones | Año/grado/nombre único, aula y capacidad oficial, estado |
| cursos | Código único, horas semanales y estado |
| ofertas_academicas | Curso por sección único, carga y estado |
| apoderados | Perfil de persona existente o nueva; persona única |
| estudiante_apoderado | Vínculo compuesto estudiante/apoderado, parentesco y estado |
| matriculas | Estudiante/año único, apoderado principal obligatorio y FK compuesta al vínculo |
| autorizaciones_cupo | Excepción individual con estudiante, sección, Director, motivo y fecha |
| historial_secciones | Adscripciones fechadas, actor y autorización; una vigente por matrícula |
| asignaciones_docentes | Responsables históricos; una asignación vigente por oferta |
| tutorias | Tutor por sección con historial; una tutoría vigente |

Todas las tablas son InnoDB/utf8mb4. Las claves generadas anulables y UNIQUE permiten conservar varias filas históricas y exactamente una fila vigente. Las FK compuestas impiden adscribir una matrícula a una sección de otro año. Índices de ocupación, carga y tutoría acompañan a PK/UNIQUE/FK.

Las siete tablas de datos de V001 permanecieron con comprobaciones idénticas tras aplicar V002. schema_migrations incorpora la nueva versión; grados recibe únicamente el catálogo de cinco grados. No se insertan estudiantes, docentes, matrículas, años ni cursos ficticios en educagestion. No se restablecen contraseñas.

## Reglas transaccionales

- Director activo y sin cambio pendiente: filtro y servicio. No basta ocultar enlaces.
- Cada año se crea/edita junto con sus tres trimestres, ordenados y sin superposición. Fechas del año no se alteran cuando ya tiene matrículas.
- Registrar estudiante no matricula; registrar docente no asigna cursos. No se crean cuentas al matricular.
- Un registro de matrícula por estudiante/año, incluso retirado: no hay un segundo alta para el mismo año. Reingreso anual de una matrícula retirada queda pendiente de un flujo específico.
- Apoderado principal obligatorio y perteneciente a un vínculo activo del estudiante. Se pueden mantener secundarios; cambiar principal exige motivo.
- Persona documental ya existente como apoderado: exige confirmación explícita; se conservan sus datos, no se sobrescriben ni se crea una cuenta.
- Capacidad: sección bloqueada durante matrícula/traslado; aislamiento READ_COMMITTED para contar ocupación después de adquirir el bloqueo. Estudiante bloqueado y UNIQUE anual para duplicados concurrentes.
- Sobrecupo: solo autorización expresa y motivo de al menos diez caracteres; no cambia capacidad oficial. Se mantiene como límite físico la capacidad del aula, aun con excepción de sección.
- Traslado conserva grado/año, cierra adscripción anterior e inserta la nueva en una transacción. Nunca borra matrícula o historial.
- Retiro conserva matrícula y finaliza su adscripción; no se borra. Desactivar estudiante con matrícula activa o docente con asignaciones/tutorías activas se rechaza.
- Reemplazo de responsable/tutor exige confirmación y motivo; fecha final para anterior y nueva fila vigente. Unicidad también en MySQL.
- Cambios de estado invalidan las sesiones del perfil afectado mediante auth_version; no cambian sus credenciales.
- Una falla de auditoría revierte la operación completa. DDL no es transaccional: ante una migración parcial se detiene y se preserva para revisión, sin reintentos ciegos.
- No se crean horarios en esta fase. Las futuras asignaciones de horario deberán rechazar conflictos de docente/aula/sección; no se declara esa validación implementada.

## Rutas y presentación

Bajo `/WebEducativa/institucional/academico/`:

configuracion, secciones, cursos, ofertas, apoderados, matriculas, asignaciones, tutorias y fichas.

GET muestra catálogos; POST valida CSRF, unicidad de parámetros y permisos. Los identificadores personales se envían en POST, no en query strings. La ficha usa POST incluso para abrirse. Éxitos usan POST/redirect/GET; no se muestran errores SQL internos. La auditoría registra actor, operación, referencia, campos numéricos permitidos y motivos; no es un registro de contraseñas o documentos.

La interfaz mantiene sidebar azul, tarjetas y tablas de la demo, con formularios específicos. Búsquedas en tablas se ejecutan en el navegador sobre los datos que el Director ya está autorizado a ver. Los registros con nombre empezando por TEST muestran ese marcador; no se afirma que otro registro sea una persona real. Los totales incluyen todos los registros conservados.

QA-001 se reprodujo: limpio 200, utm_source=chatgpt.com 400. Se acepta exclusivamente GET login con un único utm_source estructuralmente válido para redirigir a la URL limpia. Se conserva el rechazo de otros parámetros. QA-002/004/005/012 se resuelven para los módulos institucionales de esta fase; la demo mantiene su simulación. QA-003 se aborda con formularios específicos por módulo, no con un CRUD universal.

## Pruebas y aislamiento

`educagestion_test` se creó vacía e independiente y recibió V001/V002. No se copian datos personales de la restauración al despliegue de prueba. `/WebEducativaTest` selecciona su configuración privada por contexto y classloader; la aplicación normal sigue usando su configuración institucional. No hay un parámetro HTTP que permita elegir base.

CoreIntegrationTest exige educagestion_test antes de escribir y usa WebEducativaTest. AcademicoIntegrationTest exige lo mismo. No conocen ni utilizan la contraseña del Director real.

Pruebas preparadas/ejecutadas se detallan al cierre de esta fase: compilación y unitarias, regresión identidad, trimestres y grados, registro/vínculos, matrícula, duplicados, capacidad física y sobrecupo, concurrencia de cupos/duplicidad, traslados, responsables/tutores históricos, edición/estado, rollback de auditoría, POST HTTP, permisos de estudiante/docente, CSRF, seguimiento de URL y once pantallas DEMO.

No se desactiva seguridad para probar. La base de pruebas y la copia restaurada se conservan; sus cuentas ficticias se inactivan. No se usa director1 para pruebas automatizadas ni se modifica cloudflared. La persistencia por nueva conexión y redespliegue se verifica separadamente del mero renderizado.

## Diferencias académicas y próxima fase

El ER original de 17 tablas y el diagrama original de clases se conservan como ANTES. El núcleo actual usa personas/perfiles relacionados y servicios, en lugar de imponer la herencia representada en el dibujo. PBKDF2 sustituye SHA-256 simple en las rutas reales; el código antiguo permanece bloqueado. V002 atiende parcialmente RF-03; RF-04/05 académicos, RF-06 y RF-07 siguen pendientes. No se declara cumplimiento integral del informe.

Siguiente fase: horarios completos y conflictos, evaluaciones/anulaciones, notas versionadas, asistencia, cierres solicitados por docente y autorizados por Director, correcciones auditadas, recuperaciones sin cero automático, promedios y reportes. Faltan paneles académicos de consulta para alumnos/docentes; sus perfiles y cambios de contraseña siguen operativos.

## Resultado de QA y despliegue

- `war`, `identity-classes`, `identity-test` y `demo-test`: BUILD SUCCESSFUL.
- Regresión final de identidad: **141 comprobaciones**, exclusivamente en educagestion_test.
- Regresión final académica: **65 comprobaciones**, incluida carrera real de dos solicitudes para una plaza y carrera de duplicidad anual, con un único éxito en cada caso.
- Se probaron errores de trimestres superpuestos, grado fuera de secundaria, oferta duplicada, matrícula sin vínculo de apoderado, sobrecupo sin autorización y exceso del aula; todos rechazados.
- Traslado histórico, cambio de principal, retiro conservando historial, reemplazo docente/tutor, edición/estado de persona y rollback por falla de auditoría aprobados.
- Nueve JSP académicas autenticadas: HTTP 200. POST real de curso: 302 y registro persistido. Falta de CSRF: 403. Acceso por DOCENTE/ESTUDIANTE: 403. Acceso anónimo: 302 al login.
- Once pantallas DEMO: HTTP 200 en la regresión, sin conexión a los datos institucionales.
- QA-001: login limpio 200; seguimiento permitido 302 hacia limpio; query arbitraria 400.
- Persistencia: tras volver a desplegar WebEducativaTest, estudiante, docente, matrícula e historial continuaron presentes. No se reinició MySQL ni se presenta este redespliegue como reinicio de Windows o del equipo.
- Revisión visual de escritorio y móvil sobre HTML real sanitizado del entorno de prueba. CDP confirmó viewport 390 y scrollWidth 390, sin desbordamiento horizontal, y menú móvil expandible. No es una evaluación exhaustiva de accesibilidad.
- Incidencia corregida: JSP no convertía un Integer de SQL a Boolean en el marcador TEST; se cambió la comparación a `== 1`. La regresión final no tiene fallos pendientes.
- Se recompiló y desplegó el WAR final en WebEducativa y WebEducativaTest con `--upload=true`. No se modificó cloudflared ni se configuró exposición pública.
- Lectura final de educagestion: versiones 1 y 2, 22 tablas, 10 personas, 20 usuarios, cinco estudiantes y cinco docentes (conteos previos conservados). Solo los cinco grados están precargados; los demás catálogos académicos se entregan vacíos. Director activo, sin cambio obligatorio y misma versión de autenticación 3.
- GlassFish y MySQL siguen activos en localhost. Persisten advertencias históricas de GlassFish sobre certificados y HTTP2; no se afirma HTTPS directo validado.

Las pruebas fallidas durante desarrollo quedaron corregidas; no se ocultan como aprobadas. Las cuentas TEST se conservaron inactivas en la base aislada. No se eliminaron registros de la base institucional.
