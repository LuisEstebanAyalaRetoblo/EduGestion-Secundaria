# Arquitectura y base de datos V1.0

Java 8 / Java EE 7 (`javax.*`), GlassFish 4.1.1, JSP/JSTL, Servlets, servicios transaccionales, DAO/JDBC y MySQL 8.4. Sin ORM ni framework adicional. El módulo institucional usa Cuenta, PersonaInput y modelos de reporte/mapas de filas; no existe una clase Java de entidad por cada tabla. Las clases Modelo/DAO/Servlet legadas se conservan, pero sus rutas institucionales antiguas están bloqueadas.

La frontera privada InstitutionFilter valida localhost/Host, sesión activa/versionada, cambio obligatorio, método y CSRF antes del controlador. Los servicios repiten rol y propiedad. Los SQL usan parámetros; solo listas cerradas de nombres de tablas/columnas aparecen en utilidades de metadatos. Database usa edugestion_app y TLS con CA privada, nunca root.

## Esquema definitivo

48 tablas, V001–V006: identidad (8), administración académica (14), operaciones académicas y estabilización (22), integración institucional (4). Todos los detalles reales están en [diagramas/esquema-bd.sql](diagramas/esquema-bd.sql), [DBML](diagramas/modelo-er.dbml), [ER completo](diagramas/modelo-er-completo.mmd) y [mapa modular](diagramas/MAPA-MODULOS.md). El DDL se exporta mediante SHOW CREATE TABLE, sin registros ni secretos, ordenado por dependencias FK. No usarlo para sobrescribir instalaciones existentes; las migraciones conservan semillas y checksums.

Se compararon los 48 SHOW CREATE TABLE de TEST e institucional, normalizando únicamente el contador AUTO_INCREMENT. Coincidieron; también los SHA-256 V001–V006 de MySQL con los archivos versionados. PK, FK, UNIQUE, índices, CHECK, valores predeterminados y columnas generadas proceden de metadatos, no de una reconstrucción supuesta del informe. Las cardinalidades del ER se derivan de nulabilidad y unicidad del conjunto FK; no representan condiciones temporales adicionales.

## V005 y reglas transaccionales

- cierres_anuales: una fila por año, estado cerrado, revisión, actor, motivo y fecha.
- revisiones_actas: marca de revisión que impide presentar resultados previos como vigentes.
- anulaciones_evaluaciones: solicitud por evaluación, solicitante, Director resolutor, motivos, estado y fechas.
- eventos_academicos: historial aditivo de cierres/reaperturas/anulaciones/reingresos, con FK a entidades afectadas. Cuenta operativa sin UPDATE/DELETE sobre eventos.

La auditoría transversal conserva actor, fecha, acción, entidad y motivos; los resultados previos se conservan en sus historiales existentes. El mutex configuracion_operativa serializa modificaciones académicas y validaciones nuevas, evitando cerrar un año mientras se cambia una nota/matrícula. No es una solución de gran escala.

Cierre global: año finalizado, exactamente tres trimestres, matrículas/ofertas, cierres trimestrales y resultados anuales vigentes, ninguna solicitud pendiente ni recuperación sin aprobación final. Es conservador: un año con retirados sin resultados completos requiere revisión académica; no inventa notas ni excepciones administrativas automáticas. No se certifican notas faltantes ni se asignan ceros para forzar cierres.

Un año cerrado bloquea escrituras de matrícula, horarios, evaluaciones, notas, correcciones, asistencia y recuperación referidas a él. Las operaciones de configuración global que no cambian esos resultados conservan su alcance. Reapertura de año y acta son decisiones separadas del Director, ambas con motivo. Reabrir un acta deja sus resultados anteriores almacenados, pero no vigentes; el nuevo cierre actualiza oficiales/anuales y revisa recuperaciones cuando cambian resultados.

Anulación aprobada excluye evaluación de promedios y pendientes, sin borrar notas. Si el acta sigue cerrada, debe mantener categorías ponderadas y notas publicadas completas; recalcula trimestrales/anuales con historial. En acta abierta la proyección se actualiza y debe cerrarse otra vez. Una corrección pendiente sobre una evaluación anulada no puede aprobarse. La solicitud rechazada queda conservada; no se ofrece reenvío automático de la misma evaluación en V1.0.

Reingreso: misma matrícula y año, estado RETIRADA, cuenta activa, apoderado válido, capacidad y bloqueos comprobados; nueva fila de historial y evento. Se conserva el retiro y la unicidad estudiante/año. La autorización de sobrecupo no altera capacidades oficiales.

## Diagramas y regeneración

Compilar WAR y portal-classes. Ejecutar ExportarEsquema con configuración institucional local y luego `python3 -B scripts/generar-diagramas.py`. La primera utilidad hace únicamente lecturas de metadatos y escribe los cuatro archivos de esquema; la segunda genera clases desde javap del WAR compilado y agrupa el modelo modular. Arquitectura es una representación revisada del flujo implementado. No se instalaron renderizadores ni se declara QA visual de todas las fuentes Mermaid/PlantUML/DBML.

El diagrama de clases contiene las firmas de 62 clases de aplicación compiladas, sin valores de campos ni datos de usuarios. Las herramientas administrativas de scripts/java se documentan como utilidades locales, fuera del flujo HTTP.

## Identidad IT (Fase 05)

V006 amplía ck_rol y añade IT, sin tablas nuevas: 48 tablas. ITService/ITServlet administran identidad y auditoría sobre CoreService/IdentityDao compartidos; la autenticación no se duplica. Se genera el modelo de 62 clases de aplicación. BootstrapIT es herramienta de consola fuera de HTTP. Ver ROLES-PERMISOS.md: IT es autoridad de seguridad y no edita resultados académicos. El enum de roles es una restricción CHECK real, exportada de MySQL.
