# 1. Inventario de evidencias de la aplicación

**Fecha de corte:** 2 de diciembre de 2026. **Versión incluida:** Fase 07.1 confirmada y desplegada, commit `5396ea2`.

Este inventario respalda `INFORME_FINAL_APLICACION.md`. Las rutas parten de la raíz del repositorio. Se realizó revisión de código, migraciones, documentación e historial mediante operaciones de lectura. No se ejecutaron pruebas, migraciones, consultas de datos, compilaciones, despliegues ni reinicios. Los estados «aprobado» corresponden a resultados registrados por los responsables de implementación; no a nuevas ejecuciones de esta tarea documental.

## 1.1 Procedencia y límites

1. **Implementación:** código, vistas y validaciones muestran la existencia de una funcionalidad; su presencia no acredita por sí sola un flujo completo exitoso.
2. **Resultado registrado:** actas FASE01–FASE071 e incidentes describen resultados, entorno y limitaciones. No se adjuntaron volcados privados, credenciales ni registros con datos personales.
3. **Confirmación del responsable:** la actualización recibida confirma 07.1, 57 comprobaciones específicas, pruebas adicionales y despliegue institucional; conserva dos verificaciones humanas pendientes.
4. **Comprobación documental actual:** se contaron sentencias CREATE TABLE y se contrastaron nombres, rutas, clases y referencias. No se volvió a consultar MySQL.
5. **Informe original:** lectura por conector de Google Drive del enlace proporcionado. La respuesta lo identifica como documento Word con texto y tablas extraíbles. No se modificó ni se copió su portada con datos personales al repositorio. Las imágenes embebidas no recibieron revisión visual exhaustiva.

La matriz PA-01–PA-20 del informe es representativa. Sus códigos son identificadores documentales de esta entrega, no un nuevo catálogo de pruebas ejecutadas. No se suman pasadas iniciales/finales ni regresiones compartidas.

## 2. Evidencias de pruebas y resultados

### 2.1 Pruebas unitarias y aisladas

| Evidencia | Objeto | Respaldo de resultado y límites |
|---|---|---|
| `tests/java/Institucional/CoreUnitTest.java` | Contraseñas y documentos | Actas de identidad/fases posteriores registran aprobación. No acredita sesión de navegador ni integración pública. |
| `tests/java/Institucional/PromediosTest.java` | BigDecimal, redondeo, pendientes, anual, recuperación y simulación | FASE02/04 registran aprobación del motor. `Promedios.java` respalda la fórmula y umbral 11,495. |
| `tests/java/Institucional/ExportadorEtiquetasTest.java` | Rótulos provisional/definitivo en CSV/PDF | FASE04 registra aprobación sin MySQL. No equivale a nueva inspección visual de cada reporte. |
| `tests/java/Institucional/PerfilTest.java` | Perfil propio, permisos, edición IT y transacciones | Fase 07: 52 comprobaciones con JDBC simulado en versión histórica; 07.1: 57 en versión actual. La cifra vigente sustituye a la anterior como pasada del servicio y no se informa como 109 casos. |
| `tests/java/Institucional/FormulariosPersonaTest.java` | Retención permitida y exclusión de secretos | FASE071 registra aprobación adicional sin cifra de casos publicada; no se inventa un número. |
| `tests/js/personas-test.js` | JS real con DOM simulado: documentos, países, roles, celular y mensajes | FASE071 registra aprobación. No constituye prueba visual con Chrome ni estudio de usabilidad. |
| Cuatro JSP y tag compartido de personas | Traducción JSP y compilación Java offline | FASE071 registra aprobación y precompilación institucional; valida compilabilidad, no guardado autenticado. |

*Nota.* Índice técnico de respaldo, no tabla numerada para el cuerpo del informe. Las pruebas puras y las que simulan JDBC/DOM se mantienen diferenciadas.

### 2.2 Integración y pruebas funcionales registradas

| Fuente | Entorno y resultados registrados | Uso académico |
|---|---|---|
| `CoreIntegrationTest.java`; `docs/FASE01.md`/`FASE02.md` | 141 comprobaciones de identidad en TEST. | Antecedente de autenticación y permisos; no sumar cada regresión repetida. |
| `AcademicoIntegrationTest.java`; `docs/FASE01.md` | 65 comprobaciones académicas TEST, con carreras reales de cupo y duplicidad, historial, capacidad y rollback. | Matrícula y controles transaccionales. |
| `OperacionesIntegrationTest.java`; `docs/FASE02.md` | 78 comprobaciones TEST; horarios, notas, cierres/correcciones, A/B/C, simulador HTTP sin persistencia, rollback y persistencia tras redespliegue. | Evaluación y ciclo académico con ámbito acreditado. |
| `PortalIntegrationTest.java`; `docs/FASE03.md` | 1.918 comprobaciones en pasada final de portal, incluidas verificaciones por fila/fixtures. HTTP de reportes, filtros, privacidad, comunicados y exportaciones. | No denominar «1.918 casos independientes». El agregado histórico 2.202 incluye 141 + 65 + 78 previas. |
| `EstabilizacionIntegrationTest.java`; `docs/FASE04.md` | Pruebas específicas y continuación final de 11 comprobaciones sobre cierre completo, boleta, bloqueo/reapertura/revalidación y reingreso en TEST. | No presentar 11 como total exhaustivo de toda la Fase 04. |
| `EntregaReadOnlyTest.java`; `docs/FASE04.md` | Comparación de 48 tablas/checksums, cuentas y cierre TEST por lectura. | Respaldo histórico de esquema; no es consulta actual a producción. |
| `ITIntegrationTest.java`; `docs/FASE05.md` | Pasada final de 323 comprobaciones en TEST; inicial de 312 superada. Incluye comparaciones por cuenta, permisos y HTTP. | Usar 323 como pasada final, no sumar 312 + 323. |
| `Fase06DeleteTest.java`; `docs/FASE06.md` | Eliminación sin historial, confirmación incorrecta, autoeliminación y bloqueo por historial sobre copia temporal; rollback. | No afirmar borrado real de usuarios institucionales en esa prueba ni recorrido autenticado completo de producción. |

*Nota.* Los archivos Java de esta tabla están en `tests/java/Institucional/`. No se realizaron operaciones sobre los catálogos ni reejecución de targets.

### 2.3 Navegación real y comprobaciones manuales

| Fuente | Evidencia registrada | Límite |
|---|---|---|
| `docs/incidentes/BUG-IT-001.md`; `BugIT001BrowserTest.java`; `tests/browser/bug-it-001.js` | Chrome real por CDP: 51 comprobaciones por contexto TEST/institucional, sobre cuentas QA nuevas históricamente autorizadas e inactivadas al finalizar. | Registro histórico, no autorización para crear nuevas QA ahora; no se ejecutó. |
| `docs/incidentes/BUG-IT-002.md`; `BugIT002BrowserTest.java`; `tests/browser/bug-it-002.js` | Chrome real: 213 comprobaciones en TEST, cuatro roles, menú/cambio de clave, navegación, móvil 390 × 844 y escritorio. | Institucional recibió el mismo artefacto; solo disponibilidad, sin afirmar allí el mismo recorrido autenticado. |
| `docs/FASE03.md` | PDF ficticio multipágina renderizado; tildes, paginación y texto extraíble; CSV con BOM/escape/formulas/ceros. HTML TEST sanitizado y revisión móvil. | No es certificación de todos los dispositivos ni de accesibilidad completa. |
| `docs/FASE06.md` | Indicadores CSS: cuatro columnas a 1280 y una a 390; DOM aislado y redirección sin sesión. | No acredita validación autenticada completa del panel. |
| `docs/FASE07.md` | Despliegue y redirecciones anónimas; sesión de navegador cerrada tras redespliegue. | Sin guardado real autenticado. |
| `docs/FASE071.md`; confirmación expresa del responsable | Compilación y despliegue institucional con JSP precompiladas; recursos JS recibidos por HTTPS y redirección de perfil anónimo al login. | Visual autenticado y guardado real pendientes; no hubo migraciones, reinicios ni cambios TEST/DEMO. |

*Nota.* «Perfil anónimo redirige al login» no significa acceso anónimo permitido a datos personales. El HTTP 200 final corresponde a la página de login tras la redirección.

## 3. Incidencias corregidas y evidencias

### 3.1 BUG-IT-001: envío a controlador incorrecto

- **Problema:** Administrar/Crear devolvían 405 desde la URL genérica del panel.
- **Causa:** forward interno y formularios sin action explícito; el navegador publicaba contra la URL visible.
- **Solución:** ruta canónica IT mediante redirección y destinos explícitos de formularios, sin habilitar POST genérico permisivo.
- **Validación:** 51 comprobaciones Chrome por entorno registradas; controles de permisos y CSRF conservados.
- **Respaldo:** `docs/incidentes/BUG-IT-001.md`, `InstitutionServlet.java`, `web/WEB-INF/vistas/institucional/it.jsp`, commit `d63e993`.

### 3.2 BUG-IT-002: navegación inconsistente por rol

- **Problema:** IT veía enlaces académicos en cambio voluntario; navegación duplicada y 48 formularios sin destino explícito.
- **Causa:** bloques de menú repetidos e insuficientemente diferenciados por rol/estado de sesión.
- **Solución:** `menu-institucional.tag`, enlaces por rol, restricción durante cambio obligatorio y destinos explícitos.
- **Validación:** 213 comprobaciones Chrome TEST para cuatro roles, accesos indebidos y móvil. No se presenta como repetición de todas las operaciones de negocio.
- **Respaldo:** incidente homónimo, tag y plantillas institucionales, commit `155ce39`.

### 3.3 Tipos numéricos en JSP/EL

- **Problema:** indicador SQL de tipo Integer tratado como Boolean en marcadores de presentación.
- **Solución:** comparación numérica explícita y corrección de presentación compatible con regresión.
- **Validación:** fases 01/03 registran pantallas y regresiones finales correctas.
- **Respaldo:** `docs/FASE01.md`, `docs/FASE03.md`.

### 3.4 Privilegios en bootstrap IT

- **Problema:** error MySQL 1142 al bloquear roles durante la creación inicial IT.
- **Solución:** usar el mutex operativo existente, conservando permisos limitados de roles.
- **Validación:** primer intento sin cuenta creada; bootstrap posterior completado según FASE05.
- **Respaldo:** `docs/FASE05.md`, herramienta `scripts/java/Institucional/BootstrapIT.java` si se requiere ampliar el detalle de operación local. No ejecutar para documentación.

### 3.5 Incidencias del arnés de pruebas

La prueba HTTP que reutilizaba el CSRF anterior al login se corrigió leyendo el token rotado; no se relajó la protección del producto. La selección de alumnado del test de cierre se acotó al alumno específico y se utilizó año de ensayo separado, preservando el rechazo correcto del año compartido incompleto. Fuentes: `FASE02.md` y `FASE04.md`. Estas incidencias no se presentan como defectos de autorización resueltos debilitando el servidor.

## 4. Archivos técnicos de respaldo

### 4.1 Migraciones y esquema

- `db/migrations/V001__identidad.sql`: 8 tablas.
- `db/migrations/V002__nucleo_academico.sql`: 14 adicionales; 22 acumuladas.
- `db/migrations/V003__operaciones_academicas.sql`: 18 adicionales; 40 acumuladas.
- `db/migrations/V004__portal_comunicados.sql`: 4 adicionales; 44 acumuladas.
- `db/migrations/V005__estabilizacion.sql`: 4 adicionales; 48 acumuladas.
- `db/migrations/V006__administracion_it.sql`: amplía roles, 0 tablas nuevas.
- `docs/diagramas/esquema-bd.sql`: 48 sentencias CREATE TABLE con nombres únicos; conteo directo durante esta revisión.

La relación de nombres de tablas del esquema exportado coincide con la unión de nombres de las migraciones. El total incluye tablas técnicas; no se reduce a las 17 entidades del informe inicial. Las Fases 07/07.1 no introducen migraciones.

### 4.2 Reglas, controladores y persistencia

| Área | Clases en `src/java/Institucional/` | Evidencia que aportan |
|---|---|---|
| Núcleo y matrícula | `AcademicoServlet`, `AcademicoService`, `CoreService` | Configuración, apoderados, matrícula/capacidad, historial y permisos. |
| Operación académica | `OperacionesServlet`, `OperacionesService`, `Promedios` | Evaluación, publicación, asistencia, cierres, anual/recuperación y simulación. |
| Ciclo extraordinario | `EstabilizacionService` | Cierre/reapertura anual y acta, anulación, reingreso, revisión de vigencia. |
| Portal y reportes | `PortalServlet`, `PortalService`, `PanelService`, `ReporteService`, `PortalFiltros`, `Reporte`, `ExportadorReportes` | Paneles, comunicados, catálogo de 25 reportes, filtros, boletas y formatos. |
| Administración IT | `ITServlet`, `ITService`, `EliminarUsuario` | Cuentas, sesiones, auditoría y eliminación condicionada. |
| Perfiles y formularios | `PerfilServlet`, `PerfilService`, `PersonaInput`, `Documentos`, `FormulariosPersona`, `ValidacionCampo` | Contacto propio, edición IT unificada, confirmación condicional, formatos y retención. |
| Persistencia y control transversal | `IdentityDao`, `AcademicoDao`, `AuditDao`, `Database`, `InstitutionFilter` | SQL parametrizado, conexión, auditoría y control de solicitudes; detalles de seguridad coordinados con Codex 2. |

*Nota.* Resumen de responsabilidades del código; no implica que cada clase tenga una tabla propia ni que las clases legadas sean el flujo institucional activo.

### 4.3 Vistas y manuales

- `web/WEB-INF/vistas/institucional/{it,perfil,academico,operaciones,portal,panel}.jsp`: plantillas de módulos y estados por rol.
- `web/WEB-INF/tags/menu-institucional.tag`: navegación autorizada compartida.
- `web/WEB-INF/tags/campos-persona.tag` y `web/assets/js/institucional.js`: campos de identidad/contacto, listas y validación frontend.
- `docs/MANUAL-USUARIO.md`, `MANUAL-IT.md`, `ROLES-PERMISOS.md`: uso por rol, con prioridad de `FASE071.md` para sustituir la política inicial 07.
- `docs/ARQUITECTURA-BD.md`, `TRAZABILIDAD.md`, `COMPLEMENTO-INFORME.md`: antecedentes técnicos; sus cifras históricas de clases no se extrapolan al estado 07.1.
- `docs/ESCENARIO-PRUEBAS.md`, `FASE01.md`–`FASE071.md`: escenarios, decisiones y resultados registrados. No ejecutar utilidades de carga ni reproducción como parte de esta entrega.

### 4.4 Historial de referencia, exclusivamente leído

| Commit | Aporte |
|---|---|
| `4d34acb` | Identidad y accesos consolidados. |
| `cac3400` | Núcleo académico y matrícula. |
| `3bc6e26` | Operaciones académicas y resultados. |
| `2442638` | Portal, comunicados y reportes. |
| `e8393f9` | Ciclo académico y boletas V1.0. |
| `b824033` | Administración IT. |
| `d63e993` / `155ce39` | Corrección de POST IT / navegación por rol. |
| `72e0465` | Panel IT y eliminación individual protegida. |
| `0ea4e56` / `cd95417` | Preparación / confirmación documental de despliegue de perfiles Fase 07. |
| `5396ea2` | Formularios simplificados y documentos/países, Fase 07.1. |

*Nota.* No se realizó checkout, commit, reset, stash, merge ni push. Los cambios de infraestructura y autenticación intermedios se mantienen en el ámbito documental de Codex 2.

## 5. Diagramas disponibles

### 5.1 Fuentes existentes conservadas

| Archivo | Uso y vigencia |
|---|---|
| `docs/diagramas/esquema-bd.sql` | DDL consolidado de 48 tablas, sin datos; respaldo físico. |
| `docs/diagramas/modelo-er.dbml` | ER editable; nombres y restricciones del esquema. |
| `docs/diagramas/modelo-er-completo.mmd` | Figura A-01 propuesta; ER completo para anexo. |
| `docs/diagramas/modelo-er-modular.mmd` | Vista de agrupaciones para exposición. |
| `docs/diagramas/MAPA-MODULOS.md` | Descripción de las agrupaciones previas. |
| `docs/diagramas/diagrama-clases.puml` | 62 declaraciones de clases históricas verificadas por conteo del archivo; no incluye perfiles 07/07.1. Se conserva y complementa. |
| `docs/diagramas/diagrama-arquitectura.mmd` | Antecedente de capas; transporte local/lista de componentes requieren conciliación con Codex 2. |

### 5.2 Complementos nuevos

En `docs/informe-final/diagramas-aplicacion/` se añaden ocho procesos Mermaid y un complemento de clases. `INDICE.md` contiene títulos, orden, notas de fuente y límites de cada figura. No se sobrescriben diagramas originales.

Las fuentes nuevas se revisaron contra código y documentación y se comprobaron referencias internas de nodos. Actualización: se completaron renderizado y revisión visual de 20 figuras; ver `diagramas-aplicacion/REVISION_VISUAL.md`, `png/CATALOGO.md` y `png/MANIFIESTO.json`. Se conservan PNG de 300 ppp, SVG y fuentes. La paginación definitiva debe comprobarse al integrar en Google Docs.

## 6. Capturas necesarias y tratamiento de información

Las capturas existentes `docs/screenshots/{inicio,calificaciones,movil}.png` son antecedentes. No se atribuye a ellas cobertura de perfiles ni de la versión 07.1; no se incorporaron ni generaron capturas nuevas en esta tarea.

| Código provisional | Pantalla y propósito | Estado |
|---|---|---|
| CA-01 | Panel IT, indicadores, búsqueda/filtros y paginación. | Captura sanitizada pendiente. |
| CA-02 | Administración de usuario y formulario unificado identidad/contacto. | Visual autenticado 07.1 pendiente. |
| CA-03 | Corrección de identidad existente: justificación y contraseña condicional, sin mostrarla. | Captura y validación humana pendientes. |
| CA-04 | Error junto al campo y conservación de entradas permitidas. | Frontend/retención aislados aprobados; captura real pendiente. |
| CA-05 | Mi perfil: identidad de lectura y contacto editable. | Captura autenticada pendiente. |
| CA-06 | Panel Director, año/trimestres y capacidad/matrícula. | Captura actualizada con datos ficticios pendiente. |
| CA-07 | Panel Docente, evaluación/notas/publicación y asistencia. | Captura actualizada con datos ficticios pendiente. |
| CA-08 | Panel Estudiante y simulador actual/simulado/máximo/necesaria. | Captura actualizada con datos ficticios pendiente. |
| CA-09 | Reporte filtrado y salidas CSV/PDF/impresión. | Captura actualizada con datos ficticios pendiente. |
| CA-10 | Boleta provisional y definitiva, cierre y reapertura. | Captura actualizada con datos ficticios pendiente. |

*Nota.* Son identificadores de planificación, no figuras ya obtenidas. Una captura institucional con datos reales no debe publicarse sin sanitización. No mostrar documentos, contactos, contraseñas, QR/semillas TOTP, códigos de invitación ni tokens. Registrar versión, entorno y rol; ocultar identificadores y URL sensibles. No utilizar DEMO como prueba de persistencia. TEST no fue actualizado en 07.1: no rotular sus pantallas anteriores como evidencia de la nueva versión sin una actualización posterior autorizada.

## 7. Pendientes y limitaciones confirmados

### 7.1 Fase 07.1

- **Implementación y despliegue:** confirmados; no pendientes.
- **Pruebas:** 57 comprobaciones específicas aprobadas, además de frontend, retención y JSP; no se asigna conteo adicional no publicado.
- **Comprobación visual autenticada:** pendiente.
- **Guardado con datos reales:** pendiente; no se infiere de JDBC simulado ni de disponibilidad HTTPS.
- **Datos/esquema/servicios:** entrega registrada sin migraciones, reinicios, creación de QA institucional ni cambios TEST/DEMO.
- **Política vigente:** unificación de identidad/contacto y confirmación solo para corregir identidad existente. Los requisitos manuales de verificación presencial/videollamada de la Fase 07 inicial son antecedentes sustituidos, no reglas actuales.

### 7.2 Aplicación y presentación

Persisten los límites registrados de rendimiento en memoria de reportes, falta de pruebas de carga/accesibilidad exhaustivas, Windows/instalación limpia no certificados, ausencia de aplicación móvil nativa y recuperación por correo, casos de expedientes incompletos y reenvío de anulación rechazada. No se afirma soporte MINEDU ni exportación XLSX nativa.

Infraestructura, transporte, publicación y autenticación técnica se integrarán desde Codex 2. La existencia de despliegue remoto no elimina los límites de verificación funcional. Los datos/fuentes de pruebas históricos no representan un padrón institucional actual; no se realizaron conteos de personas o cuentas.

Quedan para ChatGPT la numeración definitiva de tablas/figuras, renderizado y revisión visual, conciliación con las figuras originales, revisión de referencias bibliográficas existentes e integración de ajustes mínimos sobre autenticación y roles. No se añadieron citas externas no verificadas ni bibliografía inventada.

## 8. Control de conservación y alcance de cambios

Las únicas salidas de repositorio de esta tarea son `docs/informe-final/INFORME_FINAL_APLICACION.md`, este inventario y las fuentes/índice de `docs/informe-final/diagramas-aplicacion/`. Se mantuvieron intactos código fuente, pruebas, migraciones, configuraciones, usuarios y diagramas originales. Los documentos de infraestructura y exposición creados concurrentemente por otros responsables quedan fuera de estos entregables.

Al iniciar la revisión, `git status --short` mostraba `infra/` como contenido ajeno no rastreado; no se abrió ni modificó. La inspección Git fue de lectura. En la entrega inicial no se realizó ninguna operación sobre servicios ni Google Docs. La integración posterior autorizada se registra en INTEGRACION_GOOGLE_DOCS_APLICACION.md. No se utilizaron subagentes ni se enviaron mensajes a terceros.

Las tablas del informe académico tienen identificadores provisionales A-01–A-12 y las figuras A-01–A-10, con títulos y notas para integración conforme a APA 7.ª edición. Las tablas de este inventario son índices técnicos auxiliares y no se proponen como tablas adicionales del cuerpo del informe.

## 9. Integración posterior autorizada

Se completó la integración directa en el documento maestro, sin crear otro Google Doc. Se verificaron 19 tablas nativas, 20 figuras nuevas y conservación de las 12 imágenes originales; se incorporaron 3.1–3.6 y el anexo de datos. La lectura de preservación confirmó 39 párrafos protegidos, referencias y tablas académicas esenciales. La última copia PDF temporal contiene 76 páginas y fue revisada en páginas representativas. Detalles y relevo a Codex 2: INTEGRACION_GOOGLE_DOCS_APLICACION.md.
