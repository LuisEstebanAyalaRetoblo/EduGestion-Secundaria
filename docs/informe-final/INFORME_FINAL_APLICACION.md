# Propuestas de actualización académica de EduGestión Secundaria

**Corte documental:** 2 de diciembre de 2026, Fases 01–07.1; commit de referencia `5396ea2`. La incorporación de Fase 07.1 fue confirmada expresamente por el responsable del proyecto durante esta tarea.

**Destino:** complementar el informe existente del curso Integrador I: Sistemas Software. Este archivo no sustituye el informe ni modifica el documento compartido. Se consultó en modo de lectura el archivo proporcionado en Google Drive; el conector lo identifica como DOCX, aunque el enlace abre el editor de documentos. La extracción permite contrastar textos y tablas, pero no acredita una inspección visual de todas sus figuras.

**Convención editorial:** se conservan los números y títulos de los apartados del informe. Las tablas A-01–A-12 y figuras A-01–A-10 tienen identificadores provisionales de esta entrega, no números definitivos del informe. Al integrar, ChatGPT deberá continuar la numeración global, aplicar títulos y notas conforme a APA 7.ª edición y mantener la tipografía del documento. Los identificadores de requerimientos RF-A son propuestas locales; no sustituyen RF-01–RF-08. Las referencias a rutas se entienden relativas a la raíz del repositorio.

**Criterio de evidencia:** «implementado» indica respaldo en código/migraciones; «verificado» identifica comprobaciones registradas, con su entorno; «pendiente de validación» señala lo que carece de comprobación suficiente. Los resultados de ejecución se recuperan de las actas técnicas existentes; no se ejecutaron nuevamente pruebas ni se consultó la base de datos durante esta tarea. Una prueba con JDBC simulado no equivale a integración MySQL ni a recorrido autenticado en producción.

## 1. Propuestas para el capítulo 1

### 1.1 Introducción

**Apartado:** 1.1 Introducción.

**Tipo de intervención:** añadir y actualizar parcialmente.

**Contenido afectado:** añadir un párrafo final sobre la evolución; ajustar únicamente la afirmación de que el Director administra todo el sistema y el estudiante carece de cualquier permiso de modificación. La mención de SHA-256 requiere corrección coordinada con Codex 2: el flujo institucional usa PBKDF2, no SHA-256 simple.

**Contenido propuesto:**

En el último avance, la aplicación incorporó una separación entre la administración tecnológica de cuentas, a cargo del rol IT, y la administración académica, a cargo del Director. El alcance se amplió con matrícula anual e historial de adscripciones, control de capacidad y horarios, evaluación mediante rúbricas versionadas, publicación de calificaciones, simulación sin persistencia, asistencia, cierres académicos y recuperación anual. Los paneles y reportes utilizan información persistida y mantienen restricciones por rol y pertenencia de los registros. Asimismo, los cuatro roles disponen de un perfil personal con identidad de solo lectura y actualización de su propio contacto. La versión 07.1 unifica la edición administrativa de identidad y contacto, con confirmación adicional únicamente cuando se corrige una identidad existente.

**Evidencia:** `docs/FASE01.md`–`docs/FASE071.md`; `src/java/Institucional/{ITService,PerfilService,OperacionesService,Promedios,ReporteService}.java`; `Passwords.java` para la corrección técnica coordinada.

**Estado:** implementado; verificación delimitada por las pruebas de cada fase. Revisión visual autenticada y guardado con datos reales de 07.1 pendientes de validación.

### 1.4 Toma de requerimientos del sistema

**Apartado:** 1.4 Toma de requerimientos del sistema.

**Tipo de intervención:** actualizar parcialmente y añadir.

**Contenido afectado:** ampliar los actores de 1.4.1; complementar 1.4.3 conservando los códigos originales. RF-01 y RF-08 mantienen su finalidad. RF-02 incorpora IT; RF-03 delimita la autoridad del Director; RF-04 incorpora control de estados y autorizaciones; RF-05 añade contacto propio y simulación; RF-06 reserva emisión al Director; RF-07 incorpora exportaciones y boletas. En RNF-06, añadir retroalimentación junto al campo y conservación segura de entradas; en RNF-07, explicitar la capa de servicios.

**Contenido propuesto:**

Se incorpora IT como actor responsable de la administración tecnológica de las cuentas y de la consulta de auditoría central, sin facultad para modificar resultados académicos. El Director conserva la configuración y supervisión académica, la gestión subordinada de cuentas docentes y estudiantiles y la resolución de solicitudes. El estudiante mantiene acceso exclusivo a sus registros y puede modificar su contacto y formular hipótesis de calificación sin alterar notas oficiales.

**Tabla A-01**  
*Requerimientos complementarios del último avance*

| Código provisional | Intervención | Requerimiento y criterio de aceptación |
|---|---|---|
| RF-A01 | Añadir; ampliar RF-02/03 | IT administra cuentas de los cuatro roles, filtros, paginación, estado, bloqueo, restablecimiento y revocación de sesiones; se rechaza el cambio de rol y se protege la continuidad de IT. |
| RF-A02 | Añadir; precisar RF-05 | Cada titular consulta su identidad y actualiza exclusivamente su contacto. La identidad ajena solo se modifica por IT. El destinatario del perfil propio procede de la sesión. |
| RF-A03 | Añadir, 07.1 | IT edita identidad y contacto en un formulario. El alta inicial de ficha administrativa y el contacto no requieren justificación manual ni contraseña adicional; corregir identidad existente exige ambas antes de guardar. |
| RF-A04 | Actualizar RF-03 | Configurar año con tres trimestres, grados de secundaria, aulas, secciones, cursos y ofertas; impedir fechas incompatibles y duplicidades definidas en el esquema. |
| RF-A05 | Actualizar RF-03 | Matricular una vez por estudiante/año con apoderado principal válido; comprobar cupos y capacidad física; conservar traslados, retiro y reingreso mediante historial. |
| RF-A06 | Actualizar RF-03/04 | Mantener responsables y tutores históricos, una asignación vigente por oferta y horarios sin solapamiento de docente, aula o sección. |
| RF-A07 | Actualizar RF-04 | Registrar evaluaciones y notas con rúbrica congelada por acta, borradores/publicación, pendientes diferenciados del cero e historial de cambios. |
| RF-A08 | Añadir a RF-05 | Simular únicamente pendientes de evaluaciones existentes de un acta propia, con el motor institucional y sin guardar hipótesis. |
| RF-A09 | Añadir a RF-04 | Solicitar y resolver cierre trimestral; bloquear la edición mientras se resuelve o tras el cierre; tramitar correcciones, reapertura y anulación con autorización e historial. |
| RF-A10 | Añadir | Gestionar recuperación exclusivamente anual con política versionada A/B/C, autorización del Director, registro docente y aprobación del resultado. El vencimiento no genera cero. |
| RF-A11 | Añadir | Cerrar y reabrir el año mediante validación global; emitir boleta definitiva solamente cuando existe cierre anual vigente. |
| RF-A12 | Actualizar RF-07 | Consultar 25 opciones de reporte con filtros pertinentes y exportación CSV/PDF, impresión y boleta individual según autorización. |
| RF-A13 | Añadir | Registrar actor, operación, referencia, fecha y motivo o campos permitidos; revertir operaciones transaccionales cuando falla su auditoría. |
| RF-A14 | Añadir a RNF-06 | Presentar tipos documentales y países en listas, validaciones junto al campo y retención de entradas permitidas ante errores, excluyendo contraseñas y tokens. |

*Nota.* Elaboración propia a partir de RF-01–RF-08 del informe, `docs/TRAZABILIDAD.md`, migraciones V001–V006 y servicios institucionales. Son ampliaciones propuestas, no una renumeración del catálogo académico original. La verificación se detalla en 3.3.

**Evidencia:** `docs/TRAZABILIDAD.md`, `docs/FASE04.md`, `docs/FASE05.md`, `docs/FASE071.md`; clases `AcademicoService`, `OperacionesService`, `EstabilizacionService`, `ITService`, `PerfilService`, `FormulariosPersona`, `ValidacionCampo` y `ReporteService`.

**Estado:** implementado; verificado en los ámbitos documentados en 3.3. RF-A03 y RF-A14 tienen pruebas aisladas aprobadas; validación humana institucional pendiente.

### 1.5.3 Alcance funcional

**Apartado:** 1.5.3 Alcance funcional.

**Tipo de intervención:** actualizar parcialmente.

**Contenido afectado:** modificar exclusivamente las filas de módulos ampliados. La fila previa de Anuncios permite publicación al Docente; debe restringirse al Director. No reproducir filas sin cambios.

**Contenido propuesto:**

**Tabla A-02**  
*Ampliaciones de módulos y responsabilidades*

| Módulo ampliado | Funciones consolidadas | Roles autorizados |
|---|---|---|
| Usuarios y auditoría | Administración transversal de cuentas, estados, bloqueo, restablecimiento, sesiones, búsqueda y auditoría; eliminación individual condicionada a ausencia de historial protegido. | IT; Director conserva administración subordinada de Docente/Estudiante. |
| Perfil personal | Consulta propia, contacto editable y formulario IT unificado; confirmación condicional para corregir identidad. | Cuatro roles sobre contacto propio; IT sobre identidad/contacto ajenos. |
| Configuración y matrícula | Tres trimestres, capacidades, apoderado principal, traslado, retiro, reingreso e historial. | Director. |
| Asignaciones y horarios | Historial de responsables/tutores, carga y validación de conflictos. | Director gestiona; Docente consulta su ámbito. |
| Evaluaciones y notas | Rúbricas versionadas, publicación, solicitudes de cierre/corrección/anulación y resultados. | Docente en asignaciones vigentes; Director configura y resuelve; Estudiante consulta lo publicado propio. |
| Simulador | Proyección sobre pendientes existentes, sin persistencia. | Estudiante, acta propia. |
| Asistencia | Sesión por horario/fecha, estados, justificación e historial. | Docente responsable; Director supervisa; Estudiante consulta lo propio. |
| Ciclo académico | Recuperación anual A/B/C, cierre global y reapertura extraordinaria. | Director autoriza y resuelve; Docente presenta lo autorizado; Estudiante consulta resultados permitidos. |
| Comunicados | Borrador, publicación, archivo, segmentación por institución/rol/grado/sección, versiones y lecturas. | Director emite; Docente/Estudiante leen si son destinatarios. |
| Reportes y boletas | 25 opciones, filtros, HTML, CSV, PDF e impresión; boletas provisionales/definitivas. | Director; Docente en reportes habilitados de su ámbito; Estudiante en consultas/boleta propias. IT sin acceso académico. |

*Nota.* Elaboración propia; fuentes: `ROLES-PERMISOS.md`, `FASE01.md`–`FASE071.md` y controles de los servicios. La cuenta IT no se convierte en autoridad académica por administrar credenciales.

**Evidencia:** `ITService.java`, `CoreService.java`, `PortalService.java`, `ReporteService.java`, `InstitutionFilter.java`, `PerfilService.java` y manuales funcionales.

**Estado:** implementado; verificado según entorno y pruebas disponibles. No implica recorrido institucional completo reciente de todos los módulos.

### 1.6 Alcances y Limitaciones

**Apartado:** 1.6 Alcances y Limitaciones.

**Tipo de intervención:** actualizar parcialmente.

**Contenido afectado:** ampliar 1.6.1 con IT/perfiles/ciclo académico y retirar de 1.6.2 la ausencia de exportaciones PDF/Excel. Precisar que CSV compatible con Excel no es un libro XLSX nativo.

**Contenido propuesto:**

El alcance implementado comprende cuatro roles, procesos académicos persistentes, matrícula e historial, evaluación y asistencia, simulación de calificaciones, cierre trimestral y anual, recuperación anual, comunicados y reportes. Se dispone de exportación PDF y CSV UTF-8 compatible con Excel, además de impresión; no se ha acreditado exportación nativa XLSX. Las boletas definitivas requieren cierre anual vigente y no constituyen certificados oficiales del MINEDU.

Las verificaciones académicas principales corresponden al entorno TEST y a pruebas automatizadas. La versión 07.1 fue compilada y desplegada institucionalmente y cuenta con pruebas de servicio con JDBC simulado, frontend con DOM simulado, retención de datos y compilación JSP; quedan pendientes la comprobación visual autenticada y el guardado con datos reales. La disponibilidad de una ruta pública no demuestra que todos los procesos académicos hayan sido ejecutados en ese entorno.

Se mantienen como limitaciones la ausencia de aplicación móvil nativa, integración con plataformas externas y recuperación pública de contraseña por correo. Tampoco se acredita prueba de carga, evaluación exhaustiva de accesibilidad, instalación limpia completa ni validación en Windows. Los reportes se generan en memoria y requieren evaluación de rendimiento para grandes volúmenes. La reconstrucción de sesiones pendientes utiliza horarios vigentes; no reconstruye íntegramente horarios desactivados. Los años con retiros sin resultados completos requieren revisión académica antes del cierre; no se crean notas para completar requisitos. Una solicitud de anulación rechazada no dispone de reenvío automático para la misma evaluación.

Como mejoras futuras se proponen paginación y agregación de reportes de gran volumen, pruebas de carga y accesibilidad, evaluación de actualización de la plataforma y definición de excepciones académicas explícitas. La descripción de infraestructura y publicación se integra desde el documento de Codex 2.

**Evidencia:** `docs/FASE03.md`, `docs/FASE04.md`, `docs/FASE071.md`, `ExportadorReportes.java`, `EstabilizacionService.java`.

**Estado:** funcionalidades implementadas; límites y pendientes explícitos. No se certifica rendimiento ni experiencia de uso institucional completa.

### 1.9 Roles, permisos y seguridad

**Apartado:** 1.9 Roles, permisos y seguridad.

**Tipo de intervención:** actualizar parcialmente.

**Contenido afectado:** ampliar la matriz de tres a cuatro roles y corregir la administración absoluta del Director. Mantener la explicación válida sobre autorización de rutas. Coordinar detalles de autenticación y seguridad con Codex 2.

**Contenido propuesto:**

IT administra las cuentas y consulta la auditoría central. Sus facultades incluyen crear cuentas de los cuatro roles, cambiar identificadores de acceso dentro de las restricciones, activar/desactivar, bloquear/desbloquear, restablecer contraseñas y revocar sesiones. El restablecimiento requiere cambio posterior de contraseña por el titular. No se admite cambiar el rol de una cuenta existente; la eliminación individual exige confirmación exacta y motivo, y se rechaza ante historial protegido, autoeliminación o eliminación del último IT activo. La desactivación permanece como alternativa de conservación.

El Director dirige la configuración y operación académica y conserva creación/administración subordinada de cuentas docentes y estudiantiles; no administra IT ni otros Directores. Desde la Fase 07 deja de corregir identidad personal en el módulo académico. El Docente opera únicamente sobre asignaciones vigentes y presenta solicitudes cuya resolución corresponde al Director. El Estudiante consulta información propia y publicada, utiliza el simulador y actualiza su contacto.

En Fase 07.1, IT utiliza un formulario unificado para identidad y contacto. El alta inicial de ficha IT/Director y la actualización de contacto requieren sesión IT autorizada y auditoría, con motivo automático. Cuando cambian campos de identidad ya registrada, el primer envío no escribe y solicita justificación y contraseña actual; la confirmación vuelve a validar y guarda identidad/contacto de manera atómica. Los titulares de los cuatro roles mantienen identidad de solo lectura. Estas validaciones son estructurales y de autorización; no acreditan consultas a RENIEC ni validación documental externa.

**Tabla A-03**  
*Matriz resumida de permisos vigentes*

| Operación | IT | Director | Docente | Estudiante |
|---|---|---|---|---|
| Administrar cuentas de todos los roles | Sí | No | No | No |
| Administrar cuentas docentes/estudiantiles | Sí | Sí, ámbito subordinado | No | No |
| Corregir identidad personal existente | Sí, justificación y contraseña | No | No | No |
| Consultar identidad y editar contacto propio | Sí | Sí | Sí | Sí |
| Consultar auditoría central | Sí | No | No | No |
| Configurar año, matrícula y horarios | No | Sí | Consulta asignada | Consulta propia |
| Crear rúbricas/políticas y resolver solicitudes | No | Sí | Solicita en su ámbito | No |
| Registrar notas/asistencia | No | Supervisión y resoluciones previstas | Asignaciones vigentes | No |
| Simular calificaciones | No | No | No | Acta propia |
| Emitir comunicados | No | Sí | No | No |
| Consultar reportes académicos | No | Sí | Alcance habilitado | Información propia |
| Consultar boleta completa | No | Sí | No | Propia |
| Cerrar/reabrir año | No | Sí | No | No |
| Eliminar cuenta sin historial protegido | Sí, con restricciones | No | No | No |

*Nota.* Elaboración propia a partir de los filtros y servicios institucionales y `ROLES-PERMISOS.md`. La ocultación de enlaces complementa los controles del servidor y no los sustituye. «Supervisión» no concede edición arbitraria de notas al Director.

**Evidencia:** `ITService.java`, `EliminarUsuario.java`, `CoreService.java`, `PerfilService.java`, `InstitutionFilter.java`, `web/WEB-INF/tags/menu-institucional.tag`; `docs/FASE05.md`–`docs/FASE071.md`.

**Estado:** implementado; permisos verificados por pruebas de servicios, integración y navegación según 3.3. Guardado real y visual autenticado 07.1 pendientes.

### 1.10 Diagrama de entidad relación

**Apartado:** 1.10 Diagrama de entidad relación.

**Tipo de intervención:** añadir.

**Contenido afectado:** conservar la figura anterior como antecedente y añadir el modelo consolidado; evitar presentar las 17 entidades originales como esquema físico vigente.

**Contenido propuesto:**

El modelo consolidado contiene 48 tablas, incluidas las de identidad, auditoría e historial de migraciones. La identidad personal se centraliza en `personas`; las cuentas se relacionan con `roles` y, opcionalmente, con una persona. Las fichas de docentes y estudiantes se vinculan a identidad y cuenta. La organización académica se estructura mediante año, tres trimestres, grados, aulas, secciones, cursos y ofertas. La matrícula se conserva por estudiante/año, mientras los cambios de sección se representan mediante adscripciones históricas.

La evaluación se relaciona con actas de oferta/trimestre y rúbricas versionadas. Notas, resultados, asistencia y recuperaciones disponen de historiales específicos. El modelo incorpora cierre anual, revisión de actas, anulación de evaluaciones y eventos académicos; los comunicados cuentan con versiones y lecturas. La incorporación de IT mediante V006 amplía el catálogo de roles sin crear tablas; las Fases 07 y 07.1 reutilizan identidad y auditoría sin migraciones.

**Figura A-01.** *Modelo entidad-relación consolidado de EduGestión Secundaria.* Fuente editable: `docs/diagramas/modelo-er-completo.mmd`. Para exposición puede utilizarse el mapa `modelo-er-modular.mmd`; no sustituye al ER detallado.  
*Nota.* Elaboración del proyecto a partir de metadatos MySQL, según `docs/ARQUITECTURA-BD.md`. La revisión documental contó 48 sentencias CREATE TABLE únicas en el esquema exportado; no realizó una nueva consulta a MySQL. Se conserva la figura previa del informe.

**Evidencia:** `docs/diagramas/{esquema-bd.sql,modelo-er.dbml,modelo-er-completo.mmd,modelo-er-modular.mmd,MAPA-MODULOS.md}`; migraciones V001–V006.

**Estado:** esquema implementado; correspondencia TEST/institucional registrada en fases previas; conteo del archivo verificado documentalmente en esta tarea. Renderizado y revisión visual completados; inserción y paginación final por verificar.

## 2. Propuestas para el capítulo 2

### 2.3 Modelos BPM

**Apartado:** 2.3 Modelos BPM.

**Tipo de intervención:** añadir y actualizar parcialmente.

**Contenido afectado:** conservar los procesos originales válidos; complementar las decisiones y autorizaciones nuevas. No se encontraron fuentes de procesos actualizadas en el repositorio; la extracción del informe no permite certificar la vigencia visual de sus imágenes. Antes de insertar, comprobar duplicación con las figuras originales.

**Contenido propuesto:**

Los procesos actualizados diferencian quién inicia una operación, quién la autoriza y qué condiciones impiden confirmarla. La administración tecnológica y la operación académica constituyen responsabilidades distintas. Se presentan diagramas de flujo Mermaid como complementos al modelado de procesos; no se afirma conformidad formal con BPMN 2.0.

Las figuras A-02–A-09 representan, respectivamente: administración de cuentas/perfiles; matrícula y control de capacidad; asignación docente y horario; evaluación y publicación; asistencia; cierre trimestral y corrección; recuperación anual; y cierre/reapertura del año. Las ramas de rechazo conservan información o historial y no se convierten en autorizaciones implícitas.

Fuentes nuevas en `docs/informe-final/diagramas-aplicacion/`: `01-cuentas-perfiles.mmd`, `02-matricula-capacidad.mmd`, `03-asignacion-horarios.mmd`, `04-evaluacion-publicacion.mmd`, `05-asistencia.mmd`, `06-cierre-trimestral.mmd`, `07-recuperacion-anual.mmd` y `08-cierre-anual.mmd`. Los títulos, notas y orden están en `diagramas-aplicacion/INDICE.md`.

**Evidencia:** `CoreService.java`, `ITService.java`, `PerfilService.java`, `AcademicoService.java`, `OperacionesService.java`, `EstabilizacionService.java`; fases 01–07.1.

**Estado:** flujos sustentados en implementación y pruebas existentes; fuentes nuevas renderizadas y revisadas visualmente; ver `diagramas-aplicacion/REVISION_VISUAL.md`.

### 2.4 Diseño de Base de Datos

**Apartado:** 2.4 Diseño de Base de Datos.

**Tipo de intervención:** añadir y actualizar parcialmente.

**Contenido afectado:** conservar definiciones básicas existentes; complementar el cuadro de 17 tablas con el modelo vigente. En 2.4.1 y 2.4.2, corregir puntualmente la confusión entre modelo lógico/físico y los flujos de autenticación/arquitectura: conservar estos últimos como vistas arquitectónicas en 2.9, sin eliminarlos.

**Contenido propuesto:**

El esquema físico consolidado contiene 48 tablas InnoDB con codificación utf8mb4. El conteo incluye `schema_migrations`, `auth_intentos` y `auditoria_eventos`; no representa exclusivamente entidades de negocio. La evolución se desarrolla mediante seis migraciones versionadas. V006 incorpora IT al catálogo y restricción de roles; no incrementa el número de tablas. Los perfiles de las Fases 07/07.1 no requieren cambios estructurales.

**Tabla A-04**  
*Evolución del esquema por migración*

| Migración | Finalidad | Tablas creadas | Acumulado |
|---|---|---:|---:|
| V001__identidad.sql | Identidad, cuentas, roles, intentos, auditoría y versiones | 8 | 8 |
| V002__nucleo_academico.sql | Organización, apoderados, matrícula, adscripciones y responsables | 14 | 22 |
| V003__operaciones_academicas.sql | Evaluación, resultados, asistencia y recuperación | 18 | 40 |
| V004__portal_comunicados.sql | Institución, comunicados, versiones y lecturas | 4 | 44 |
| V005__estabilizacion.sql | Cierre anual, revisión, anulación y eventos | 4 | 48 |
| V006__administracion_it.sql | Ampliación de roles con IT | 0 | 48 |

*Nota.* Conteo directo de sentencias CREATE TABLE de las migraciones y contraste con 48 nombres únicos en `docs/diagramas/esquema-bd.sql`. No se ejecutó SQL. La versión de fase y la versión de migración son identificadores diferentes.

**Tabla A-05**  
*Diccionario resumido por agrupaciones funcionales del modelo ampliado*

| Grupo y cantidad | Tablas | Datos y relaciones relevantes |
|---|---|---|
| Identidad y control, 8 | schema_migrations, roles, personas, usuarios, estudiantes, docentes, auditoria_eventos, auth_intentos | Persona centralizada; documento compuesto único; cuenta con rol y persona opcional; fichas académicas vinculadas; eventos e intentos separados. |
| Núcleo académico, 14 | anios_escolares, trimestres, grados, aulas, secciones, cursos, ofertas_academicas, apoderados, estudiante_apoderado, matriculas, autorizaciones_cupo, historial_secciones, asignaciones_docentes, tutorias | Año/trimestres y oferta curso/sección; apoderado principal de vínculo válido; matrícula anual única; adscripciones y responsables fechados. |
| Evaluación y recuperación, 15 | rubricas, politicas_recuperacion, configuracion_operativa, actas, evaluaciones_academicas, notas_academicas, notas_historial, solicitudes_academicas, resultados_trimestrales, resultados_historial, resultados_anuales, anuales_historial, recuperaciones_anuales, recuperaciones_historial, revisiones_actas | Acta conserva rúbrica; nota nullable/publicación; oficial trimestral y anual versionados; recuperación ligada a política y resultado; marca de revisión. |
| Horarios y asistencia, 4 | horarios_clase, sesiones_asistencia, asistencias_clase, asistencias_historial | Horario de asignación real; sesión por horario/fecha; asistencia por sesión/matrícula; cambios históricos. |
| Ciclo extraordinario, 3 | cierres_anuales, anulaciones_evaluaciones, eventos_academicos | Estado/revisión de cierre por año; solicitud de anulación y resolución; eventos aditivos relacionados con año, acta, evaluación o matrícula. |
| Portal institucional, 4 | institucion, comunicados, comunicados_versiones, comunicados_lecturas | Configuración única y año activo; comunicado segmentado; instantánea por versión y lectura única de usuario/versión. |

*Nota.* Agrupación analítica de esta propuesta; 8 + 14 + 15 + 4 + 3 + 4 = 48, sin repetir tablas. El mapa modular previo reúne estas áreas en cuatro bloques mayores. El DDL es el diccionario físico exhaustivo; esta tabla resume el modelo ampliado respecto al informe previo.

La integridad se distribuye entre restricciones físicas y validaciones transaccionales. En MySQL se establecen claves primarias y foráneas, unicidad documental `(tipo_documento, pais_emisor, numero_documento)`, matrícula única por estudiante/año, oferta única por curso/sección y acta única por oferta/trimestre. También se evita duplicar nota por evaluación/matrícula, sesión por horario/fecha y asistencia por sesión/matrícula. Las claves compuestas vinculan el apoderado principal con el estudiante y mantienen coherencia del año en las adscripciones. Columnas generadas anulables e índices únicos limitan a una fila vigente las adscripciones, asignaciones y tutorías, conservando filas históricas.

Los CHECK restringen catálogos, rangos y ponderaciones; la rúbrica suma 100. Las reglas de cupos, colisiones horarias y cierre global requieren adicionalmente servicios y bloqueos, pues no se resuelven únicamente con claves foráneas. Las escrituras académicas utilizan el mutex de `configuracion_operativa`; matrícula y cambios relacionados se validan dentro de la transacción. Notas, resultados, asistencia, recuperaciones y eventos conservan versiones y actores. Una falla de auditoría provoca rollback de la operación que debe registrar.

El diseño lógico se representa mediante entidades, relaciones y cardinalidades del ER y DBML. El diseño físico se documenta mediante tipos, PK, FK, UNIQUE, CHECK, índices y columnas generadas del archivo SQL. Los flujos de autenticación y de capas se conservan como diagramas de comportamiento y arquitectura, respectivamente, sin presentarlos como modelo físico relacional.

**Evidencia:** `db/migrations/V001__identidad.sql`–`V006__administracion_it.sql`; `docs/diagramas/esquema-bd.sql`, `modelo-er.dbml`, `modelo-er-completo.mmd`; servicios académicos y `docs/ARQUITECTURA-BD.md`.

**Estado:** implementado; conteos y correspondencia de nombres verificados contra archivos. Comparación con MySQL respaldada por fases 04/05, sin nueva ejecución en esta tarea.

### 2.5 Diagrama de clases

**Apartado:** 2.5 Diagrama de clases.

**Tipo de intervención:** añadir.

**Contenido afectado:** conservar el diagrama previo del informe y reutilizar `docs/diagramas/diagrama-clases.puml` como inventario histórico de 62 declaraciones de clases, sin afirmar que incluye componentes posteriores de perfiles o MFA.

**Contenido propuesto:**

La implementación institucional amplía el control Servlet y el acceso DAO mediante servicios transaccionales. `AcademicoService` gestiona configuración, matrículas y responsables; `OperacionesService` coordina evaluación, asistencia, cierres y recuperación; `EstabilizacionService` concentra cierre anual, reapertura, anulación y reingreso. `PortalService`, `PanelService` y `ReporteService` atienden comunicados, indicadores y documentos; `ExportadorReportes` produce CSV y PDF. `Promedios` centraliza el cálculo decimal y la simulación.

`ITServlet`/`ITService` gestionan cuentas y auditoría; `EliminarUsuario` evalúa referencias e historial antes de permitir una eliminación individual. `PerfilServlet` y `PerfilService` incorporan consulta propia, contacto y edición administrativa unificada. En 07.1, `FormulariosPersona` retiene exclusivamente entradas permitidas; `ValidacionCampo` asocia mensajes a campos; `PersonaInput` y `Documentos` validan y normalizan datos personales. `PerfilService.ConfirmacionIdentidad` representa la necesidad de confirmación adicional cuando se corrige identidad existente. No existe una clase de entidad Java por cada tabla; se utilizan también modelos de cuenta/reporte y mapas de filas.

**Figura A-10.** *Complemento de clases de administración de cuentas y perfiles, Fases 06–07.1.* Fuente: `diagramas-aplicacion/09-clases-perfiles.mmd`.  
*Nota.* Elaboración propia a partir del código del commit `5396ea2`. Es una vista parcial de responsabilidades y dependencias, no un inventario total ni sustitución de las firmas históricas. Los componentes técnicos de MFA se desarrollan en la documentación de Codex 2.

**Evidencia:** `docs/diagramas/diagrama-clases.puml`; clases citadas de `src/java/Institucional/`; commits `b824033`, `72e0465`, `0ea4e56`, `5396ea2`.

**Estado:** clases implementadas; complemento contrastado con código, renderizado y revisado visualmente. No se regeneró el inventario compilado ni se asignó un total nuevo de clases a la versión actual.

### 2.7 Diseño del prototipo UX/UI

**Apartado:** 2.7 Diseño del prototipo UX/UI.

**Tipo de intervención:** añadir y actualizar parcialmente.

**Contenido afectado:** conservar las capturas previas como antecedente; distinguir el prototipo DEMO de las pantallas institucionales persistentes. Añadir evidencias posteriores únicamente cuando existan capturas sanitizadas.

**Contenido propuesto:**

La interfaz institucional mantiene navegación lateral y paneles por rol, con enlaces coherentes con los permisos del servidor. El menú compartido reduce inconsistencias entre módulos; durante el cambio obligatorio de contraseña se restringen las opciones de navegación. El panel IT incorpora indicadores y listado paginado de cuentas con búsqueda y filtros; los paneles académicos muestran datos persistidos y estados vacíos cuando no existen registros.

La Fase 07 añade Mi perfil a los cuatro roles, con identidad de solo lectura y contacto editable. La Fase 07.1 integra identidad y contacto en la edición IT y reutiliza un componente de campos personales en altas y registros académicos. Los tipos DNI, CE y PASAPORTE y los países se seleccionan mediante listas. El país representa al emisor del documento; no es un nuevo atributo de nacionalidad. DNI utiliza Perú, CE corresponde al formato peruano y el pasaporte admite países ISO con validación estructural. Los mensajes se muestran junto al campo; los errores conservan entradas permitidas y excluyen contraseñas y tokens. Los formularios disponen de dos columnas adaptables y acciones Guardar/Cancelar.

La confirmación adicional se presenta cuando se detecta una modificación de identidad existente; el alta inicial de ficha administrativa y las actualizaciones de contacto no repiten esa verificación. Esta simplificación está implementada y cubierta por pruebas aisladas, pero aún requiere comprobación visual autenticada y validación de guardado con datos reales. No se presenta una prueba de DOM simulado como evaluación de usabilidad con usuarios.

El inventario de capturas pendientes comprende: panel IT y filtros; alta/administración de cuenta; formulario unificado y confirmación de corrección; error junto al campo con retención; Mi perfil; panel Director y configuración; panel Docente, evaluación/publicación y asistencia; panel Estudiante y simulador; reportes filtrados y boleta provisional/definitiva. Las capturas deben utilizar exclusivamente datos ficticios autorizados, ocultar identificadores, contactos, credenciales y factores de autenticación, y especificar versión, rol y entorno. No se generaron imágenes ficticias ni se interrumpió el navegador del titular.

**Evidencia:** `web/WEB-INF/tags/{menu-institucional,campos-persona}.tag`, vistas institucionales, `web/assets/js/institucional.js`, `tests/js/personas-test.js`, `FormulariosPersonaTest.java`; `docs/incidentes/BUG-IT-002.md`, `docs/FASE071.md`. Capturas previas: `docs/screenshots/`, sin atribuirles cobertura de 07.1.

**Estado:** implementado; navegación anterior verificada en TEST. Nuevas vistas 07.1 compiladas offline y frontend probado con DOM simulado; capturas y validación visual autenticada pendientes.

### 2.8 Diseño de reportes

**Apartado:** 2.8 Diseño de reportes.

**Tipo de intervención:** actualizar parcialmente.

**Contenido afectado:** reemplazar el tiempo futuro y la afirmación de que PDF/Excel no están disponibles; conservar la finalidad de supervisión y las tablas filtradas. Precisar CSV frente a XLSX y boleta frente a certificado.

**Contenido propuesto:**

El centro de reportes implementa 25 opciones: ocho administrativas —padrón por matrícula, docentes, matrículas, retirados, traslados, capacidad/ocupación, asignaciones/carga y apoderados—; diez académicas —notas por estudiante, notas por curso/sección, consolidado trimestral, aprobados/desaprobados, riesgo, evaluaciones pendientes, anual, cierres, correcciones y recuperaciones—; y siete de asistencia —individual, curso, sección, periodo, ausencias, tardanzas y sesiones pendientes—. La boleta individual es un documento adicional, no una opción duplicada para incrementar ese conteo.

Los filtros dependen del reporte: año, trimestre, grado, sección, curso, docente, estudiante y fechas. El servidor valida su pertinencia y coherencia. Los indicadores incluyen ocupación y vacantes, carga docente, rendimiento publicado, notas pendientes y asistencia. El riesgo provisional inferior a 12 se diferencia del resultado oficial. El indicador de asistencia utiliza presentes y tardanzas respecto de presentes, tardanzas y ausencias injustificadas; justificados y pendientes se muestran por separado.

La consulta dispone de HTML, CSV UTF-8 compatible con Excel, PDF e impresión. CSV conserva documentos con ceros iniciales y neutraliza entradas interpretables como fórmulas; no constituye un libro XLSX. El PDF se genera mediante `ExportadorReportes` y OpenPDF e incluye institución, título, filtros, fecha, encabezados y paginación. CSV y PDF se producen en memoria, sin almacenar una copia del reporte en MySQL.

Las boletas presentan tres trimestres, anual original, recuperación aprobada, nota definitiva, tutor y resumen de asistencia. El Director selecciona estudiante/año y el estudiante solo consulta su propia boleta; el docente no accede a boletas completas. La boleta es definitiva únicamente con cierre global vigente; al reabrir el año deja de ostentar ese carácter. Los resultados ausentes se identifican como pendientes y no se inventan notas cero. Ninguna boleta emitida constituye certificación MINEDU.

**Evidencia:** `ReporteService.java` —catálogo `TITULOS`, filtros y boleta—; `PortalFiltros.java`, `Reporte.java`, `ExportadorReportes.java`, `Promedios.java`; `docs/FASE03.md`, `docs/FASE04.md`; pruebas `PortalIntegrationTest.java` y `ExportadorEtiquetasTest.java`.

**Estado:** implementado y verificado en TEST y pruebas aisladas conforme a actas previas; no se afirma ejecución pública completa de las 25 opciones.

### 2.9 Documentación técnica

**Apartado:** 2.9 Documentación técnica.

**Tipo de intervención:** actualizar parcialmente y añadir.

**Contenido afectado:** complementar la tabla de capas; evitar identificar `Conectar` y DAO legados como acceso institucional vigente. Corregir referencias a tres roles y SHA-256 simple mediante coordinación con Codex 2. Conservar la arquitectura Java/JSP/Servlet/DAO/MySQL, sin repetir sus definiciones.

**Contenido propuesto:**

La arquitectura conserva MVC y añade una capa explícita de servicios entre controladores y persistencia. Los Servlets interpretan las acciones y seleccionan las vistas; los servicios revalidan rol, propiedad, estados y reglas de negocio, y controlan la transacción. `IdentityDao`, `AcademicoDao` y `AuditDao` ejecutan acceso parametrizado mediante conexiones de `Database`. Los paquetes legados `Modelo`, `DAO`, `Servlet` y `Conexion` permanecen en el repositorio como antecedentes; su presencia no acredita que sus rutas antiguas estén habilitadas en el flujo institucional.

La organización actual distingue `src/java/Institucional` para la aplicación persistente; `src/java/Demo` para el escenario ilustrativo independiente; `web/WEB-INF/vistas/institucional` y `web/WEB-INF/tags` para vistas y componentes; `web/assets` para recursos; `db/migrations` para evolución del esquema; y `tests/java`, `tests/js` y `tests/browser` para verificaciones de distinta naturaleza. La DEMO no acredita persistencia ni resultados institucionales.

Las operaciones multirregistro se confirman junto con su auditoría o se revierten. Los servicios académicos utilizan bloqueos y el mutex operativo para evitar decisiones incompatibles de cupo, horario o cierre concurrente. Las versiones de rúbrica y política y los historiales de notas/resultados separan el estado vigente de sus antecedentes. `Promedios` constituye un motor decimal compartido entre cálculo y simulación, evitando fórmulas divergentes.

La edición de perfiles se integra por `PerfilServlet`/`PerfilService` y la delegación desde `ITService`. La Fase 07.1 incorpora comparación de identidad bajo bloqueo, confirmación condicional y actualización atómica del contacto y la identidad. `ValidacionCampo` y `FormulariosPersona` permiten errores asociados a campos y retención limitada de entradas; el token de seguridad y las contraseñas no se reinyectan como datos retenidos. Los mensajes de error funcionales se diferencian de errores de disponibilidad; el controlador de perfiles responde con un mensaje de actualización no confirmada ante errores SQL, sin exponer consultas internas. La navegación usa destinos explícitos y el patrón POST/redirección/GET en operaciones exitosas donde corresponde.

La fuente `docs/diagramas/diagrama-arquitectura.mmd` se conserva como antecedente de capas; su representación de transporte local y su lista de componentes no reflejan todos los cambios posteriores. El complemento de perfiles de la figura A-10 documenta la ampliación funcional. La arquitectura de acceso remoto, autenticación y configuración del servidor debe integrarse desde el aporte de Codex 2, evitando reutilizar como vigente el límite histórico de acceso exclusivamente local.

**Evidencia:** controladores y servicios institucionales, `Database.java`, DAO citados, `Promedios.java`, `PerfilService.java`, `FormulariosPersona.java`, `ValidacionCampo.java`; `docs/ARQUITECTURA-BD.md`, incidentes BUG-IT-001/002 y `docs/FASE071.md`.

**Estado:** implementado; servicios y capas con verificación automatizada registrada. No se ejecutaron compilación ni pruebas durante esta tarea documental.

## 3. Propuesta de capítulo nuevo: Implementación, pruebas y resultados

Insertar este capítulo después de 2.9 y antes de las referencias bibliográficas. Las fases técnicas siguientes no sustituyen los sprints ni modifican el cronograma académico.

### 3.1 Evolución de la implementación

**Apartado:** 3.1 Evolución de la implementación.

**Tipo de intervención:** añadir.

**Contenido afectado:** contenido nuevo; conservar planificación y metodología previas.

**Contenido propuesto:**

**Tabla A-06**  
*Evolución de la aplicación por fases técnicas*

| Fase | Objetivo | Funcionalidades incorporadas | Resultado alcanzado y evidencia |
|---|---|---|---|
| 01 | Consolidar núcleo académico | Año/trimestres, secciones, ofertas, apoderados, matrícula y responsables históricos | V002, 22 tablas; 65 comprobaciones académicas registradas. `FASE01.md`, commit `cac3400`. |
| 02 | Implementar operaciones | Horarios, rúbricas, notas/publicación, simulación, asistencia, cierres, corrección y recuperación anual | V003, 40 tablas; 78 comprobaciones de operaciones registradas. `FASE02.md`, `3bc6e26`. |
| 03 | Integrar portal y documentos | Paneles persistentes, comunicados versionados, reportes y boletas | V004, 44 tablas; exportación CSV/PDF/impresión y pruebas de portal. `FASE03.md`, `2442638`. |
| 04 | Completar ciclo académico | Cierre global, boleta definitiva, reapertura, anulación y reingreso | V005, 48 tablas; validaciones específicas en TEST. `FASE04.md`, `e8393f9`. |
| 05 | Separar autoridad tecnológica | IT, gestión transversal de cuentas y auditoría central | V006 sin tablas nuevas; 323 comprobaciones finales de IT. `FASE05.md`, `b824033`. |
| 06 | Completar panel IT | Eliminación individual protegida, indicadores, paginación y continuidad de IT | Validación acotada sobre copia temporal y comprobaciones de presentación; 48 tablas. `FASE06.md`, `72e0465`. |
| 07 | Incorporar perfiles personales | Identidad de consulta, contacto propio y edición IT | 52 comprobaciones aisladas registradas y despliegue confirmado. `FASE07.md`, `0ea4e56`, `cd95417`. |
| 07.1 | Simplificar formularios personales | Identidad/contacto unificados, confirmación condicional, listas y errores por campo con retención | 57 comprobaciones específicas, frontend/retención/JSP y despliegue institucional. `FASE071.md`, `5396ea2`. Visual autenticado y guardado real pendientes. |

*Nota.* Elaboración propia a partir de las actas de fase. Los números son comprobaciones internas, no casos de prueba independientes ni cifras sumables entre regresiones. Los cambios de autenticación/transporte asociados a Fase 06 se explican en la documentación de infraestructura.

**Evidencia:** documentos de fase, migraciones y commits señalados; `EVIDENCIAS_APLICACION.md`.

**Estado:** implementado y verificado en los ámbitos registrados; pendientes de 07.1 delimitados.

### 3.2 Reglas de negocio implementadas

**Apartado:** 3.2 Reglas de negocio implementadas.

**Tipo de intervención:** añadir.

**Contenido afectado:** reglas nuevas o explicitadas; no sustituye historias ni objetivos.

**Contenido propuesto:**

**Tabla A-07**  
*Reglas de matrícula, asignación, evaluación y asistencia*

| Área | Regla implementada |
|---|---|
| Matrícula | Un registro por estudiante/año, aun retirado; exige apoderado principal vinculado y activo. Registrar una persona o cuenta no equivale a matricularla. |
| Capacidad | Se comprueban sección y capacidad física, incluidas aulas de horarios activos. El sobrecupo requiere autorización y motivo, no altera la capacidad oficial ni permite superar el límite físico. Bloqueos y unicidad protegen carreras concurrentes. |
| Traslado y reingreso | Traslado dentro del mismo grado/año, finalizando adscripción e insertando otra. Reingreso de retirada conserva matrícula y retiro, comprueba cuenta/apoderado/cupo y genera adscripción/evento. |
| Asignación y tutoría | Una asignación vigente por oferta y tutoría vigente por sección. El reemplazo conserva fechas y motivo; se impide finalizar asignación con horarios activos sin tratarlos previamente. |
| Horarios | Validación por año/día e intervalos [inicio, fin). No se admiten cruces de docente, aula o sección. Bloques contiguos sí son compatibles. |
| Rúbrica | Ponderaciones versionadas que suman 100; cada acta conserva su versión de apertura. La configuración inicial es 30 % tareas, 30 % prácticas y 40 % exámenes. Cambiar la vigente no recalcula actas anteriores. |
| Evaluación | Escala 0–20 y hasta dos decimales; igual peso entre evaluaciones de una misma categoría. Las evaluaciones anuladas se excluyen del cálculo sin borrar notas. |
| Pendiente y publicación | NULL/PENDIENTE es distinto de cero. En proyección aporta cero y permanece en el denominador de su categoría; una categoría sin evaluaciones aporta cero provisional. El estudiante solo recibe notas publicadas; borradores se presentan sin su valor privado. |
| Redondeo y aprobación | `BigDecimal`; presentación a dos decimales HALF_UP y oficial entero HALF_UP desde ese valor. Aprobación oficial desde 12; no se utiliza redondeo siempre hacia arriba. |
| Simulación | Solo estudiante y acta propia; reemplaza hipótesis sobre pendientes existentes. Comparte rúbrica/motor, muestra actual/simulado/máximo/nota uniforme necesaria y no guarda hipótesis ni simula evaluaciones futuras inexistentes. |
| Asistencia | Sesión por horario/fecha, día correcto y dentro del trimestre; no anticipada. La lista se obtiene de adscripciones históricas al inicio de clase. Estados pendiente, presente, tardanza, ausente y justificado; justificación docente con motivo mínimo de cinco caracteres. |
| Indicador de asistencia | (Presentes + tardanzas) / (presentes + tardanzas + ausentes injustificados) × 100. Justificados y pendientes se excluyen y se informan separados. Sin denominador: «Sin registros computables». |

*Nota.* Elaboración propia; `AcademicoService`, `OperacionesService`, `EstabilizacionService`, `Promedios` y migraciones V002–V005. Las validaciones de fecha no equivalen a una planificación automática del calendario.

Ejemplo de proyección: con tareas 14 y pendiente, práctica 16 y examen 12, el promedio es `(14 + 0) / 2 × 0,30 + 16 × 0,30 + 12 × 0,40 = 11,70`; su oficial proyectado sería 12. El pendiente continúa identificado y bloquea el cierre; alcanzar una proyección aprobatoria no oficializa el acta. Si la hipótesis del pendiente es 18, la simulación alcanza `16 × 0,30 + 16 × 0,30 + 12 × 0,40 = 14,40`, sin escritura en la base.

El doble redondeo distingue `11,494 → 11,49 → 11` de `11,495 → 11,50 → 12`. Para un ejemplo de nota uniforme necesaria, con tareas 14, práctica 12 y un examen pendiente, el aporte conocido es 7,80; se requiere `(11,495 − 7,80) / 0,40 = 9,2375`, por lo que el simulador propone 9,24 y verifica que alcance la aprobación oficial. Estos ejemplos ilustran el motor y no representan calificaciones reales.

**Tabla A-08**  
*Reglas de cierre, recuperación y perfiles*

| Área | Regla implementada |
|---|---|
| Cierre trimestral | Acta ABIERTO → SOLICITADO → CERRADO; exige categorías con ponderación positiva cubiertas, alumnado y todas las notas publicadas/no pendientes. La solicitud congela cambios; el Director revalida y aprueba o rechaza. Retiro/rechazo justificado devuelve el flujo abierto según operación. |
| Corrección posterior | No hay edición directa de un acta cerrada. Solicitud captura valor anterior, propuesta y motivo; aprobación comprueba vigencia, registra historial y recalcula trimestre/anual de manera transaccional. |
| Anulación/reapertura | Docente solicita anulación y Director resuelve. No se borran notas; se recalculan resultados conservando restricciones. Reapertura extraordinaria del acta conserva resultados previos y los marca no vigentes hasta nuevo cierre. |
| Anual | Requiere tres oficiales trimestrales correspondientes a la adscripción al terminar cada trimestre; igual peso. Con 11, 12 y 14: anual 12,33 y oficial 12. No existe interfaz pública de ponderaciones trimestrales distintas. |
| Recuperación | Exclusivamente anual, tras finalizar el año y ante anual oficial original desaprobada. El Director configura política y autoriza con plazo individual; docente presenta y Director aprueba/rechaza. La política queda congelada en la recuperación. |
| Políticas A/B/C | A reemplaza por oficial de recuperación. B promedia anual oficial original y recuperación con doble HALF_UP. C fija 12 si la recuperación aprueba; si no, conserva la anual desaprobada original. |
| Vencimiento/revisión | El vencimiento se presenta como PENDIENTE_REVISION sin registrar cero. La reprogramación conserva historial. Correcciones del anual pueden invalidar una recuperación y exigir revisión. Aprobar administrativamente un resultado desaprobado no lo convierte en aprobado. |
| Cierre anual | Director verifica año finalizado, tres trimestres, matrículas/ofertas, cierres y anuales vigentes y ausencia de solicitudes pendientes; todas las recuperaciones existentes deben estar APROBADAS, por lo que también bloquean las rechazadas o en revisión. Año cerrado bloquea escrituras académicas relativas a él; boleta definitiva solo con cierre vigente. |
| Reapertura anual | Decisión distinta de reapertura del acta, exige motivo y auditoría; conserva historia y requiere nueva validación antes de recuperar el carácter definitivo. |
| Perfil propio | Identidad de solo lectura; solo contacto propio editable. Cuenta sin persona debe completarse por IT, sin inventar identidad ni vincular documentos duplicados. |
| Edición IT, 07.1 | Alta inicial y contacto: sesión autorizada y motivo automático. Corrección de identidad existente: detección bajo bloqueo, primer envío sin escritura, justificación y contraseña; confirmación vuelve a validar. Identidad/contacto se guardan juntos o se revierten. |
| Documento y errores | DNI de ocho dígitos, CE peruano de 6–12 caracteres alfanuméricos y pasaporte de 6–20 con país ISO; validación estructural y documento compuesto único. Nacimiento no futuro; mensajes por campo y retención permitida sin secretos. |

*Nota.* Fuentes: servicios operativos y de estabilización, `PerfilService`, `PersonaInput`, `Documentos`, `FormulariosPersona`, V003/V005 y `FASE071.md`. La política 07.1 sustituye los requisitos manuales repetidos de la Fase 07 inicial; no se presenta la política anterior como vigente.

Ejemplo de recuperación: para anual original 10 y nota de recuperación 16, A produce 16, B produce 13 y C produce 12. Si C recibe una recuperación oficial desaprobada, conserva 10. Son ejemplos explicativos del motor, no resultados adicionales de pruebas ni datos de estudiantes.

**Evidencia:** clases citadas, `PromediosTest.java`, `AcademicoIntegrationTest.java`, `OperacionesIntegrationTest.java`, `EstabilizacionIntegrationTest.java`, `PerfilTest.java` y documentos de fase.

**Estado:** implementado; reglas verificadas en pruebas existentes con límites de entorno. Guardado humano de perfiles 07.1 pendiente.

### 3.3 Pruebas y validación

**Apartado:** 3.3 Pruebas y validación.

**Tipo de intervención:** añadir.

**Contenido afectado:** matriz representativa de evidencias existentes. No constituye una nueva ejecución ni un conteo exhaustivo de casos únicos.

**Contenido propuesto:**

La validación combina pruebas unitarias del motor y validadores, integración contra MySQL aislado, flujos funcionales HTTP, navegación real mediante Chrome y verificaciones manuales acotadas. Las pruebas con JDBC/DOM simulados se distinguen de la integración real. Los resultados siguientes se recuperan de las actas de fase; no se suman regresiones repetidas ni comparaciones de filas como casos independientes. «Aprobado registrado» indica un resultado documentado previamente, no repetido durante esta revisión.

**Tabla A-09**  
*Matriz representativa de validación por funcionalidad y entorno*

| Caso documental | Tipo y entorno | Funcionalidad / resultado esperado | Resultado obtenido registrado | Estado y respaldo |
|---|---|---|---|---|
| PA-01 | Integración, TEST | Matrícula única y cupos concurrentes: un único éxito en una plaza o alta anual. | Carreras reales con un éxito; duplicado y exceso rechazados. | Aprobado registrado; `AcademicoIntegrationTest`, `FASE01.md`. |
| PA-02 | Integración, TEST | Traslado/retiro preservan historial; apoderado y capacidad válidos. | Historial conservado y validaciones rechazadas cuando corresponde. | Aprobado registrado; misma suite/acta. |
| PA-03 | Unitaria, sin MySQL | Doble redondeo, pendientes y recuperación A/B/C. | Casos de umbral y políticas aprobados. | Aprobado registrado; `PromediosTest`, `FASE02.md`/`FASE04.md`. |
| PA-04 | Integración, TEST | Horarios incompatibles rechazados y una sola aceptación concurrente de aula. | Colisiones y carrera verificadas. | Aprobado registrado; `OperacionesIntegrationTest`, `FASE02.md`. |
| PA-05 | Funcional HTTP, TEST | Simulador propio sin filtración de borrador ni persistencia. | 200 autorizado; acceso ajeno rechazado; notas/historial sin cambios. | Aprobado registrado; suite de operaciones, `FASE02.md`. |
| PA-06 | Integración, TEST | Notas/asistencia masivas atómicas. | Rollback real por fallo de auditoría o justificación inválida. | Aprobado registrado; misma suite/acta. |
| PA-07 | Integración, TEST | Cierre único, corrección y recálculo; recuperación previa en revisión. | Una aprobación concurrente; versiones preservadas; A/B/C y vencimiento sin cero. | Aprobado registrado; misma suite/acta. |
| PA-08 | Integración y HTTP, TEST | Comunicados segmentados/versionados, reportes, exportaciones y controles. | Filtros, privacidad, versiones/lecturas, HTTP 200 permitido y 403 indebido. | Aprobado registrado; `PortalIntegrationTest`, `FASE03.md`. |
| PA-09 | Manual acotada y automatizada, datos ficticios | PDF legible multipágina y CSV con formatos/escape. | PDF renderizado con tildes/paginación; BOM, escape, fórmulas y ceros comprobados. | Aprobado registrado; `FASE03.md`. |
| PA-10 | Integración, TEST; lectura de metadatos | Cierre global, boleta definitiva, bloqueo, reapertura y reingreso. | 11 comprobaciones específicas finales; esquema y cierre contrastados por lectura. | Aprobado registrado; `EstabilizacionIntegrationTest`, `EntregaReadOnlyTest`, `FASE04.md`. |
| PA-11 | Unitaria/funcional aislada | Rótulos de boleta provisional/definitiva en CSV/PDF. | Etiquetas comprobadas sin MySQL. | Aprobado registrado; `ExportadorEtiquetasTest`, `FASE04.md`. |
| PA-12 | Integración y HTTP, TEST | IT administra cuentas, preserva límites por rol y auditoría. | 323 comprobaciones de la pasada final, incluidas comparaciones de cuentas. | Aprobado registrado; `ITIntegrationTest`, `FASE05.md`. |
| PA-13 | Funcional, Chrome real; TEST e institucional con QA autorizado histórico | Formularios IT publican al destino correcto sin 405. | 51 comprobaciones por entorno; QA nuevas inactivadas. | Aprobado registrado; `BugIT001BrowserTest`, `BUG-IT-001.md`. |
| PA-14 | Funcional, Chrome real, TEST | Navegación de cuatro roles y menú móvil coherentes. | 213 comprobaciones; accesos indebidos/CSRF rechazados; 390 px sin desbordamiento. | Aprobado registrado; `BugIT002BrowserTest`, `BUG-IT-002.md`. |
| PA-15 | Validación acotada, copia temporal | Eliminación sin historial; rechazos por confirmación, autoeliminación e historial. | Operaciones verificadas con rollback en copia; sin recorrido autenticado completo en producción. | Aprobado en alcance indicado; `Fase06DeleteTest`, `FASE06.md`. |
| PA-16 | Servicio con JDBC simulado | Perfil en cuatro roles, identidad restringida, duplicados y rollback. | 52 comprobaciones registradas de Fase 07. | Aprobado histórico; `PerfilTest` de `0ea4e56`, `FASE07.md`. |
| PA-17 | Servicio con JDBC simulado | Flujo 07.1: alta/contacto sin fricción y corrección condicional atómica. | 57 comprobaciones específicas aprobadas. | Aprobado registrado; `PerfilTest` de `5396ea2`, `FASE071.md`. Sustituye la ejecución anterior, no suma 52 + 57. |
| PA-18 | Frontend con DOM simulado, Java aislado y compilación JSP offline | Mensajes/documentos/países, retención sin secretos y vistas válidas. | JS real probado; retención y cuatro JSP/componente traducidos y compilados. | Aprobado registrado; `personas-test.js`, `FormulariosPersonaTest`, `FASE071.md`. Sin cifra adicional inventada. |
| PA-19 | Disponibilidad institucional, sin edición autenticada | Artefacto 07.1 desplegado y recursos accesibles. | Compilación/despliegue confirmados; login y JS recibidos por HTTPS, perfil anónimo redirige al login. | Verificado en alcance técnico; `FASE071.md` y confirmación del responsable. |
| PA-20 | Manual autenticada, institucional | Inspección visual y guardado con datos reales de 07.1. | No realizados; navegador reservado al titular. | Pendiente de validación; no se infiere de PA-17/18/19. |

*Nota.* Elaboración propia a partir de actas y pruebas del repositorio. Los códigos PA son referencias de esta matriz, no nombres de métodos ni casos históricos originales. El agregado histórico de 2.202 comprobaciones de Fase 03 incluye regresiones previas; no se reutiliza como número de casos únicos ni como prueba integral de 07.1.

**Evidencia:** `EVIDENCIAS_APLICACION.md`, fuentes de pruebas y actas citadas en cada fila.

**Estado:** pruebas existentes aprobadas en los alcances registrados; revisión visual y guardado real 07.1 pendientes. No se ejecutaron pruebas masivas ni acotadas en esta tarea documental.

### 3.4 Incidencias y soluciones

**Apartado:** 3.4 Incidencias y soluciones.

**Tipo de intervención:** añadir.

**Contenido afectado:** contenido nuevo de diagnóstico, con separación de fallas del producto y del arnés de pruebas.

**Contenido propuesto:**

**Tabla A-10**  
*Incidencias relevantes y validación de sus soluciones*

| Incidencia | Problema y causa técnica | Solución implementada | Resultado documentado |
|---|---|---|---|
| BUG-IT-001 | POST 405 en Administrar/Crear. Un forward conservaba `/institucional/panel` y nueve formularios sin action enviaban al controlador genérico. | Redirección a ruta canónica IT y destinos explícitos, preservando rechazo de POST desconocidos. | Chrome real: 51 comprobaciones por entorno TEST/institucional; flujos correctos y permisos/CSRF conservados. |
| BUG-IT-002 | Menú académico visible a IT en cambio voluntario y navegación duplicada; 48 formularios institucionales dependían de URL visible. | Tag de menú por rol, navegación restringida durante cambio obligatorio y action explícito en formularios afectados. | 213 comprobaciones Chrome en TEST para cuatro roles, móvil y accesos indebidos; institucional con comprobaciones de disponibilidad. |
| Presentación JSP/EL | Marcadores numéricos SQL comparados como Boolean provocaban incompatibilidad de renderizado. | Comparación explícita acorde al tipo numérico; conservación de títulos esperados por regresión. | Pantallas/regresión aprobadas en las fases 01 y 03; no se asigna un conteo nuevo al ajuste. |
| Bootstrap IT | Bloqueo FOR UPDATE sobre roles requería privilegios adicionales y produjo error 1142. | Reutilización del mutex operativo existente, sin ampliar permisos sobre roles. | Alta administrativa posterior completada; primer intento no creó cuenta ni guardó contraseña. |
| Arnés HTTP de pruebas | Prueba de privacidad recibió 403 al reutilizar token CSRF anterior al login. | Actualización del cliente para obtener el token rotado; sin debilitar el servidor. | Regresión final de operaciones aprobada. Se identifica como incidencia del test. |
| Selección de fixtures | Prueba de cierre seleccionaba alumnado de todo el grado y un año compartido con ofertas incompletas. | Filtro al alumno específico y año de ensayo separado, preservando el rechazo válido del año incompleto. | 11 comprobaciones finales de cierre/reapertura/reingreso aprobadas; sin forzar resultados ni modificar credenciales. |

*Nota.* Fuentes: `docs/incidentes/BUG-IT-001.md`, `BUG-IT-002.md`, `FASE01.md`, `FASE02.md`, `FASE03.md`, `FASE04.md` y `FASE05.md`. Las mejoras de ergonomía 07.1 se presentan como evolución del producto, sin atribuirles incidencias no documentadas.

**Evidencia:** documentos citados; commits `d63e993`, `155ce39`, suites y controladores correspondientes.

**Estado:** corregido y verificado según las actas; no se reprodujeron los fallos durante esta tarea.

### 3.5 Resultados del último avance

**Apartado:** 3.5 Resultados del último avance.

**Tipo de intervención:** añadir.

**Contenido afectado:** contenido nuevo; distinguir resultados de beneficios esperados.

**Contenido propuesto:**

**Tabla A-11**  
*Resultados comprobados y beneficios sujetos a evaluación*

| Dimensión | Resultado respaldado | Alcance o beneficio esperado |
|---|---|---|
| Persistencia | 48 tablas en seis migraciones; historiales y restricciones en DDL. | Se espera facilitar trazabilidad; no se midió reducción de incidencias institucionales. |
| Operación académica | Matrícula, capacidad, horarios, evaluación, asistencia, cierres y recuperación con pruebas en TEST. | Se espera reducir tareas manuales; no se cuantificaron tiempos ni productividad. |
| Información | 25 reportes, boletas y exportaciones HTML/CSV/PDF/impresión verificadas en pruebas previas. | Apoyo esperado a supervisión; no se midió impacto en decisiones reales. |
| Autoridad | IT separado de Director; permisos comprobados por servicios, HTTP y navegación. | Mayor delimitación funcional; no equivale a auditoría exhaustiva de seguridad. |
| Perfiles 07.1 | Formulario unificado, listas, confirmación condicional, mensajes por campo y retención; 57 comprobaciones y pruebas adicionales registradas. | Simplificación esperada de captura; no se realizó estudio de usabilidad ni guardado real autenticado. |
| Entrega 07.1 | Compilación/JSP y despliegue institucional completados; sin migraciones ni cambios TEST/DEMO. | Disponibilidad técnica, con validación visual autenticada y persistencia humana pendientes. |

*Nota.* Elaboración propia a partir de esquema, servicios y actas. Las cifras describen artefactos y comprobaciones, no métricas de adopción o eficiencia. No se declara que todas las operaciones académicas se hayan probado en el entorno público.

**Evidencia:** migraciones, fuentes y actas 01–07.1; confirmación del responsable sobre commit `5396ea2`.

**Estado:** resultados técnicos verificados en los ámbitos indicados; beneficios organizacionales esperados, aún no medidos.

### 3.6 Conclusiones y recomendaciones

**Apartado:** 3.6 Conclusiones y recomendaciones.

**Tipo de intervención:** añadir.

**Contenido afectado:** conclusiones nuevas del último avance; conservar objetivos y conclusiones previas que sigan siendo válidos.

**Contenido propuesto:**

El último avance consolidó la transición desde un modelo académico inicial hacia procesos persistentes con validaciones de integridad y trazabilidad. La matrícula anual, los responsables históricos, las versiones de rúbrica y los historiales de notas y resultados permiten distinguir el estado vigente de sus antecedentes. Las pruebas disponibles respaldan reglas representativas de capacidad, publicación, cierres, corrección y recuperación en entornos delimitados.

La separación entre IT y Director estableció responsabilidades tecnológicas y académicas diferentes. La incorporación de perfiles y la simplificación 07.1 mantienen esa separación: el titular actualiza contacto propio e IT administra identidad, con confirmación adicional cuando corrige datos de identidad existentes. Las pruebas aisladas y el despliegue acreditan la entrega técnica; la experiencia autenticada y el guardado con datos reales requieren validación posterior.

Los reportes y boletas complementan la supervisión con filtros y exportaciones implementadas. La condición provisional o definitiva depende del cierre académico y no de la apariencia del documento. No se ha demostrado todavía una mejora cuantitativa de productividad, satisfacción o calidad de decisiones institucionales.

Se recomienda completar primero la comprobación visual autenticada y el guardado autorizado de 07.1, registrar resultados sin exponer información personal y capturar evidencias sanitizadas. Posteriormente, conviene evaluar rendimiento de reportes, accesibilidad, compatibilidad y actualización de plataforma; definir excepciones académicas para expedientes incompletos y mejorar el tratamiento de anulaciones rechazadas. Toda ampliación debe preservar historias y evitar la creación automática de notas para completar cierres.

**Evidencia:** resultados y limitaciones de `docs/FASE01.md`–`docs/FASE071.md`; matrices anteriores.

**Estado:** conclusiones sustentadas en evidencia registrada; recomendaciones pendientes de ejecución.

## 4. Conservación y coordinación editorial

**Apartado:** portada; 1.2 Contexto de la organización y misión/visión; 1.3 Descripción del Problema; 1.5.1 Objetivo General; 1.5.2 Objetivos Específicos; 1.7 Justificación; 1.8 Estado del Arte; Modelo Lean Canvas; Project Charter; 2.1 Planteamiento de alternativas de solución; 2.2 Análisis de la solución; 2.6 Diagrama de Gantt; metodología, presupuesto, planificación y referencias bibliográficas.

**Tipo de intervención:** conservar.

**Contenido afectado:** contenido académico esencial existente.

**Contenido propuesto:** Conservar sin modificaciones. No reescribir ni eliminar sus tablas, figuras o referencias. En 1.5.2, mantener los objetivos esenciales y añadir la ampliación de roles en los apartados de alcance, sin sustituirlos.

**Evidencia:** instrucción de conservación del equipo y lectura del informe compartido.

**Estado:** verificado como restricción de esta entrega; el archivo original no fue modificado.

**Coordinación puntual:** existen menciones repetidas de SHA-256 y tres roles en 1.1, 2.1.2, la comparación de alternativas y 2.9. Codex 2 debe proponer el ajuste técnico mínimo a PBKDF2 y controles vigentes, conservando el análisis histórico y las alternativas. No se reescribe el capítulo de alternativas por esta discrepancia. Las figuras originales continúan como antecedentes y se complementan solo si ya no representan el modelo actual.

**Tabla A-12**  
*Control de pendientes para la integración académica*

| Pendiente | Tratamiento requerido |
|---|---|
| Visual autenticado 07.1 y guardado real | Mantener «pendiente de validación» hasta confirmación y evidencia autorizada; no repetir suites por este motivo. |
| Capturas académicas | Obtener con datos ficticios/autorizados y sanitización; no reutilizar screenshots antiguos como evidencia 07.1. |
| Diagramas nuevos | Renderizado y revisión visual completados: 20 PNG/SVG. Comprobar tamaño y paginación final al insertar en Google Docs. |
| Numeración APA | Sustituir A-01… por números correlativos definitivos de tablas/figuras; mantener títulos y notas de fuente. |
| Arquitectura y autenticación | Conciliar con Codex 2 referencias antiguas a localhost, SHA-256 y componentes de seguridad, sin duplicar su documentación. |
| Bibliografía | Conservar entradas actuales; contrastar metadatos y formato en revisión final. No se añadieron referencias externas no consultadas. |
| Datos institucionales | No confundir fixtures históricos TEST con población actual ni inventariar identidades/cuentas reales en el informe. |

*Nota.* Elaboración propia. El cierre de Fase 07.1 ya fue confirmado; no queda pendiente la implementación ni el despliegue, sino las dos comprobaciones humanas identificadas.
