# Matriz de trazabilidad V1.0

Fuente: Informe_Tecnico_EduGestion_Avance2.docx disponible localmente, leído sin modificar. Los textos siguientes resumen sus requisitos identificados; no sustituyen el documento original. El alcance adicional aprobado en conversación se documenta en ARQUITECTURA-BD y FASE04.

| Requisito | Implementación real | Evidencia / límite |
|---|---|---|
| RF-01 Autenticar usuario/contraseña | CoreService, IdentityDao, InstitutionServlet | PBKDF2, sesiones; QA de identidad aprobada. |
| RF-02 Redirigir según rol | InstitutionFilter, PanelService, portal.jsp | Paneles/servicios por rol; propiedad comprobada. |
| RF-03 Director administra registros CRUD | AcademicoService, CoreService, formularios académicos | Altas/consultas/cambios/bajas lógicas; no borrado físico que destruya historial. |
| RF-04 Docente gestiona evaluaciones/notas/asistencia asignadas | OperacionesService y EstabilizacionService | Cierres/correcciones/anulación controlados; datos históricos conservados. |
| RF-05 Estudiante consulta solo registros propios | OperacionesService, ReporteService, PanelService | Notas publicadas, boleta propia; no borradores ajenos. |
| RF-06 Publicar/filtrar anuncios | PortalService, comunicados/versiones/lecturas | Solo Director emite; segmentación, fecha, prioridad e historial. |
| RF-07 Reportes consolidados de dirección | ReporteService / ExportadorReportes | 25 reportes, CSV/PDF/impresión y boletas; sin certificación MINEDU. |
| RF-08 Cambiar clave validando actual | CoreService.cambiarClave | Flujo obligatorio y voluntario; restablecimiento administrativo separado. |
| RNF-01 Java 8 sobre GlassFish | build-vscode.xml / despliegue | Java 8 ARM64 y GlassFish 4.1.1 local validados. |
| RNF-02 MySQL con PK/FK | Migraciones V001–V005 | 48 tablas; DDL real contrastado entre TEST e institucional. |
| RNF-03 Vistas dentro de WEB-INF | web/WEB-INF/vistas | JSP institucionales protegidas; index.jsp público es entrada, no ficha privada. |
| RNF-04 CSS/JS/iconos desde assets públicos | web/assets | Recursos locales; no se requiere CDN. |
| RNF-05 Sin contraseñas en texto plano | Passwords, utilidades locales | Hash PBKDF2; configuración técnica privada fuera de Git, acceso mínimo. |
| RNF-06 Clara, responsiva, español | JSP/CSS existentes | QA móvil de Fase 03; no auditoría completa de accesibilidad ni todos los dispositivos. |
| RNF-07 Separar Modelo/DAO/Servlet/JSP | Capas Institucional y legado preservado | Servicios transaccionales y modelos/mapas; diagrama anterior de clases requiere actualización. |

## Reglas adicionales aprobadas

Matrícula anual, tres trimestres, cinco grados, un apoderado principal, asignaciones vigentes únicas, traslados/reingresos con historial, capacidad y horarios sin conflictos, promedios ponderados, aprobación desde 12, cierre docente/Director, correcciones auditadas, recuperación anual con política explícita y vencimiento sin cero automático, cierre global/reapertura extraordinaria y boletas definitivas tras cierre.

Los flujos conservadores no convierten automáticamente faltantes justificados en notas ni cierran un año incompleto. La recuperación trimestral no forma parte de la implementación vigente: la política aprobada en Fase 02/03 es anual. El informe debe actualizar esa distinción si describe otro flujo.

## Extensión aprobada Fase 05

IT añade administración de usuarios/seguridad sin sustituir los RF académicos originales. RF-01/02/08 mantienen la misma autenticación/cambio de clave; RF-03 conserva el ámbito Director sobre docentes/estudiantes, con autoridad IT para todos los usuarios. Las facultades IT no forman parte del texto original del informe y se documentan como ampliación solicitada. No se modifica el informe original ni se atribuye retrospectivamente este rol a sus diagramas.
