# Fase 03 — Portal institucional, comunicados y reportes

Implementación sobre `3bc6e26`. Conserva Java 8, Java EE 7 (`javax.*`), JSP, Servlets, servicios/DAO/JDBC, Ant, MySQL 8.4 y GlassFish 4.1.1. No se hizo push ni se modificó cloudflared.

## A. Alcance implementado

- Paneles persistentes de Director, Docente y Estudiante, sin indicadores sintéticos en la base institucional.
- Comunicados con borrador/publicación/archivo, segmentación, versiones y lecturas individuales.
- Centro de 25 reportes con filtros tipados y boletas individuales.
- Consulta HTML, CSV UTF-8 para Excel, PDF e impresión.
- Configuración institucional persistente, integrada en navegación, paneles, comunicados y documentos.
- Escenario reproducible exclusivamente en `educagestion_test`.

La demo original sigue separada, ficticia y sin escrituras institucionales. Las funciones de Fases 01/02 se conservan.

## B. Migración, respaldo e integridad

V004 añade cuatro tablas, sin alterar destructivamente las 40 anteriores:

| Tabla | Propósito y restricciones |
|---|---|
| institucion | Fila única id=1, nombre predeterminado EduGestión Secundaria, datos de contacto opcionales, FK a año activo. |
| comunicados | Estado actual; estados BORRADOR/PUBLICADO/ARCHIVADO, prioridades NORMAL/IMPORTANTE/URGENTE, destino validado mediante CHECK y FK. |
| comunicados_versiones | Instantánea por (comunicado, versión), actor y fecha. La cuenta de aplicación no tiene UPDATE/DELETE. |
| comunicados_lecturas | Una lectura por (comunicado, versión, usuario), FK compuesta a versión; sin UPDATE/DELETE para aplicación. |

Privilegios nuevos: institucion SELECT/UPDATE; comunicados SELECT/INSERT/UPDATE; versiones y lecturas SELECT/INSERT. No se añadieron privilegios globales ni DELETE.

Respaldo privado verificado: `~/tools/edugestion/backups/fase03-20261202-125746/educagestion-antes.sql.gz`. Se realizó volcado consistente, restauración aislada y comparación de las 40 tablas. La copia de restauración se conserva. El respaldo contiene información privada y nunca debe entrar en Git.

V004 se probó primero en TEST. El asistente privilegiado aplicó después V004 a `educagestion`; su recibo confirma 44 tablas y comprobaciones idénticas de las 39 tablas de datos anteriores, excluyendo schema_migrations por su nueva versión. Se conserva el checksum SHA-256 de la migración en schema_migrations. No volver a ejecutar el SQL sobre una base inicializada; requiere revisión previa de versión/checksum.

La lectura posterior confirmó 10 personas, 20 usuarios, cinco estudiantes y cinco docentes. director1 sigue DIRECTOR activo, cambio obligatorio desactivado y auth_version=3. La base institucional no recibió años, matrículas, actas, notas, asistencias ni comunicados ficticios.

## C. Paneles y reglas de visualización

| Rol | Información |
|---|---|
| Director | Cuentas activas globales; matrículas por año/grado/sección; capacidad oficial/aula/ocupación/vacantes/sobrecupo; cursos, ofertas, asignaciones y carga; asistencia; resultados y riesgo; solicitudes y recuperaciones; comunicados. |
| Docente | Ofertas y horarios autorizados, próximas clases/evaluaciones, notas sin calificar/en borrador, asistencia pendiente, rendimiento, solicitudes propias y recuperaciones autorizadas. |
| Estudiante | Perfil y matrícula propios, tutor, clases/evaluaciones, notas publicadas recientes, resultados, pendientes, asistencia, recuperación y acceso al simulador. |

Por defecto se usa el año activo; se puede filtrar año/trimestre. Los contadores globales de cuentas/cursos se identifican como globales. Horarios, matrículas y carga se filtran por año; las notas/asistencia/solicitudes admiten trimestre. La información que no existe muestra un estado vacío.

El riesgo usa el promedio provisional publicado inferior a 12 y presenta los pendientes por separado. Los cálculos reutilizan Promedios/OperacionesService; no se introduce otra fórmula ni se convierte una ausencia de nota en un registro de cero. La proyección existente computa los pendientes como aporte cero provisional, conservando su estado pendiente. Los resultados oficiales son independientes de esa proyección.

El estudiante no recibe notas en borrador ni resultados de recuperación aún no aprobados. Los docentes se restringen a asignaciones vigentes autorizadas. Los resultados trimestrales/anuales proceden de los cierres de Fase 02.

## D. Comunicados y configuración

Solo Director crea/edita/publica/archiva. Cada edición crea una versión; archivar no elimina el historial. Publicaciones futuras no se muestran anticipadamente. La edición de una publicación hace que su versión nueva vuelva a figurar no leída. Leer repetidamente la misma versión no duplica registros ni auditoría.

Destinos: institución, docentes, estudiantes, grado o sección. Grado/sección se evalúan sobre matrícula activa del año institucional activo; sin año activo se usa el último año de matrícula activa del propio estudiante. Una matrícula histórica de otro año no habilita comunicados del grado anterior. Una selección de comunicado que deje de estar autorizada se descarta de la sesión.

Contenido de texto escapado en JSP, sin interpretación HTML. No hay correo, WhatsApp ni notificaciones externas. Los archivos/versiones se conservan en MySQL; no hay pantalla de edición del historial.

Configuración del Director: nombre, código modular opcional, dirección, teléfono, correo, nombre del Director y año activo. Las modificaciones se auditan con valores anteriores y nuevos, sin credenciales.

## E. Reportes y boletas

25 opciones:

- Administrativos: estudiantes por matrícula, docentes, matrículas, retirados, traslados, capacidad/ocupación, asignaciones/carga y apoderados.
- Académicos: notas por estudiante, notas por curso/sección, consolidado trimestral, aprobados/desaprobados oficiales, riesgo provisional, evaluaciones pendientes, consolidado anual, estado de todas las actas/cierres y su última solicitud, correcciones y recuperaciones.
- Asistencia: individual, por curso, por sección, por periodo, ausencias justificadas/injustificadas, tardanzas y sesiones pendientes.

Filtros pertinentes: año, trimestre, grado, sección, curso, docente, estudiante y fechas. La interfaz deshabilita los no aplicables; el servicio utiliza una lista explícita por reporte y describe únicamente los aplicados. Los documentos traducen los IDs de filtros a etiquetas legibles. Se validan rango de fechas y coherencia año/trimestre/sección/grado. Sesiones pendientes exige un año; se calcula sobre horarios vigentes, días lectivos dentro de los tres trimestres y sesiones pasadas que faltan, sin crear registros en GET.

Los reportes académicos usan notas publicadas. Los consolidados anuales muestran resultados existentes, no inventan anuales para cursos sin tres cierres. El padrón por matrícula puede contener más de una fila por estudiante cuando se consultan varios años. El reporte de traslados conserva también la sección de origen.

CSV: UTF-8 con BOM, CRLF, comillas y escape de comillas/saltos, neutralización de fórmulas que empiezan con =/+/-/@ después de espacios/controles; conserva documentos con ceros iniciales como texto. Los números tipados conservan su tipo lógico.

PDF: OpenPDF **1.3.43**, rama compatible con Java 8, empaquetado únicamente el JAR principal externo. Biblioteca con licencia dual MPL 2.0 / LGPL 2.1 o posterior; conserva avisos/licencias del JAR. Se utiliza la fuente LiberationSans incluida, embebida para tildes y ñ. Los caracteres no disponibles se representan explícitamente como [U+...], no se eliminan silenciosamente. No se procesan PDFs/HTML externos.

- Procedencia: https://repo.maven.apache.org/maven2/com/github/librepdf/openpdf/1.3.43/openpdf-1.3.43.jar
- Documentación de la rama/licencia: https://github.com/LibrePDF/OpenPDF
- Ruta externa: `~/tools/edugestion/pdf/openpdf/1.3.43/openpdf-1.3.43.jar`
- SHA-256: `fbee3e47ee897e81d4459b26f34d9870155c1a63d8885460a6dab440ebde416f`
- Ant verifica integridad; se admite `EDUGESTION_PDF_JAR` o `-Dpdf.jar=...`. No se introduce Maven. El paquete fonts-extra descargado durante evaluación no se utiliza ni se incluye en el WAR.

Los documentos incluyen institución, título, periodo/filtros, fecha America/Lima, tablas, total de filas, etiquetas de tipo y páginas X de Y. Tablas PDF con encabezados repetidos y orientación horizontal cuando corresponde. CSV/PDF se generan en memoria, no se guardan en el servidor ni en MySQL. Impresión con hoja de estilo específica y sin navegación.

Boletas: Director selecciona estudiante/año; estudiante solo su propia matrícula; docentes no acceden a boletas completas. Incluyen tres trimestres, anual original y definitivo, recuperación aprobada, tutor y asistencia. Los pendientes se muestran como dato sin resultado, no cero. Siempre se avisa que no son certificados del MINEDU.

**Límite explícito:** el modelo de Fases 01/02 no tiene un cierre administrativo global del año (solo PLANIFICADO/ABIERTO). No se inventa un estado cerrado: las boletas se rotulan provisionales aunque contengan notas oficiales de cursos cerrados. Un flujo de cierre global requiere diseño y migración posterior, preservando estos resultados.

## F. Escenario TEST y acceso manual

Ejecutar desde una terminal local:

```sh
/bin/bash scripts/escenario-test.sh
```

El script compila con JDK 8 y abre una consola Java. Usa la configuración privada `~/.config/edugestion/database-test.properties`; el código verifica el catálogo exacto educagestion_test antes de escribir. No requiere root.

Elegir política ficticia A/B/C y contraseñas ocultas de 12–128 caracteres. El asistente solicita primero Docente y después Director y Estudiante; permite repetir una confirmación inválida sin perder las entradas válidas de esa ejecución. No se registran contraseñas en archivos, argumentos, variables de entorno ni Git.

Usuarios manuales:

| Usuario | Rol |
|---|---|
| demof03-director | DIRECTOR ficticio |
| demof03-d1 | DOCENTE ficticio |
| demof03-e1a | ESTUDIANTE ficticio |

URL: http://127.0.0.1:8080/WebEducativaTest/institucional/login . El escenario manual quedó verificado: 16 cuentas, cinco grados, tres cursos, 12 matrículas (diez del año anterior y dos del actual) y diez resultados anuales. Las tres cuentas de acceso están activas. Las contraseñas son las elegidas en la terminal, no se documentan. Los otros personajes tienen contraseñas aleatorias no publicadas; el Director TEST puede restablecerlas mediante el flujo existente.

Contenido: año anterior y actual con tres trimestres, cinco grados, cinco docentes, diez estudiantes, aulas/secciones, tres cursos, ofertas, apoderado principal, matrículas, tutorías, asignaciones, horarios sin conflictos, evaluaciones/notas, tres cierres con resultados anuales, solicitudes de corrección, recuperación pendiente y comunicados segmentados. El año actual permite demostrar clases/evaluaciones próximas y notas pendientes; las fechas se derivan del calendario actual.

La generación usa nombres TEST, documentos ficticios de país ZZ y correos example.invalid. Los retroactivos necesarios se limitan a fixtures propios en TEST. No se insertan en producción.

Una marca BORRADOR `DEMOF03: ESCENARIO LISTO` identifica el escenario terminado. Reejecutarlo no duplica registros ni restablece contraseñas. Antes de completar esa marca, busca los registros existentes para reanudar aditivamente; si falla una regla académica inesperada, conservar la información y revisar el error. No existe limpieza destructiva automática.

Las pruebas automatizadas usan namespaces aleatorios QF..., secretos efímeros y desactivan solo sus propias cuentas al finalizar. No usan director1 ni las cuentas manuales DEMOF03.

## G. Seguridad y navegación

Se conservan localhost/Host permitido, rechazo de Forwarded y X-Forwarded-For, sesiones revalidadas, cambio obligatorio, CSRF, prepared statements, transacciones y auditoría. Las exportaciones repiten autorización de rol/propiedad y no utilizan IDs personales en URL. Menús por rol, estados vacíos y estilos móviles existentes.

Las rutas nuevas están bajo `/institucional/portal/{panel,comunicados,reportes,boleta,configuracion}`. `/institucional/panel` reenvía internamente al panel nuevo. El filtro contiene una lista cerrada de rutas. El cuerpo máximo de comunicados se amplía a 128 KiB para texto UTF-8 codificado; los demás conservan 16 KiB. No se habilitan métodos distintos a GET/POST.

GlassFish y MySQL continúan en 127.0.0.1. La conexión JDBC institucional negocia TLSv1.3 y MySQL exige transporte seguro. No se configuró un túnel ni se publicaron las rutas institucionales. Otros servicios del equipo no forman parte de esta implementación.

## H. Pruebas y evidencia

Targets: `verify`, `war`, `identity-test`, `operaciones-test`, `demo-test`, `portal-classes`, `portal-integration`, `identity-integration`, `academic-integration` y `operaciones-integration`.

Para integrar, usar JDK 8, GLASSFISH_HOME y el JAR JDBC externos como se describe en README. El despliegue TEST debe apuntar a la configuración privada TEST, con V001–V004 aplicadas; no se ejecutan migraciones desde targets de pruebas.

Resultados antes del despliegue institucional:

- WAR compilado con Java 8; verify correcto; sin advertencias de compilación de las clases de aplicación finales.
- Fase 03: 1.918 comprobaciones en la pasada final del portal. El número incluye filas de reportes y depende de los fixtures existentes; no equivale a 1.918 casos independientes.
- Regresión de fases previas: identidad 141, académico 65, operaciones 78, todas correctas.
- Unitarias de PBKDF2/documentos, BigDecimal/recuperación y demo correctas.
- Roles/propiedad, filtros combinados estudiante/año/grado, consistencia de columnas, privacidad de borradores y recuperación, segmentación/fechas/archivo/versiones/lecturas, rollback ante fallo de auditoría, CSRF y escape HTML.
- PDF multipágina con texto extraíble, tildes, rótulo provisional y páginas X de Y; CSV BOM/escape/fórmulas/ceros. QA visual del PDF generado con datos ficticios, renderizado mediante macOS sips.
- JSP por rol, exportaciones y vista de impresión HTTP 200 en TEST; accesos indebidos 403. Once rutas DEMO HTTP 200.
- Revisión móvil mediante Chrome/CDP sobre HTML real TEST sanitizado: viewport y scrollWidth 390, menú expandible. No equivale a prueba en todos los dispositivos ni evaluación completa de accesibilidad.

Durante la integración se corrigieron dos problemas de presentación: se conservaron los títulos del panel esperados por la regresión y se evitó comparar un indicador numérico de lectura con Boolean en JSP/EL. No se relajaron permisos ni CSRF.

## I. Despliegue y límites

El WAR probado se despliega localmente con `asadmin deploy --upload=true --force=true`, primero WebEducativaTest y después WebEducativa, sin reiniciar GlassFish. La subida evita depender del acceso del proceso del servidor a Documents en macOS.

Institucional: http://127.0.0.1:8080/WebEducativa/institucional/login . DEMO: http://127.0.0.1:8080/WebEducativa/demo/inicio . TEST usa WebEducativaTest y credenciales ficticias propias.

No se certifica acceso por Internet, Windows, gran escala ni seguridad exhaustiva. Reportes se generan en memoria y varias métricas consultan actas/filas; grandes volúmenes requieren paginación/agregación y pruebas de carga. Sesiones pendientes usa horarios vigentes; no reconstruye retrospectivamente horarios desactivados. Los totales son de filas, no sumas de notas.

Persisten advertencias históricas de la plataforma GlassFish antigua. Las pruebas no implican actualización del servidor ni desactivación de protecciones de macOS. No se promete que las funciones académicas pendientes de fases anteriores estén terminadas.

## J. Preparación para Fase 04

Revisar cierre global de año y emisión de boleta definitiva; anulación autorizada de evaluaciones y reapertura extraordinaria; paginación/rendimiento; accesibilidad y QA manual con responsables; estrategia de actualización de la plataforma y de publicación institucional segura. Conservar diagrama original del informe y documentar las versiones del modelo antes/después, sin reemplazar antecedentes.

## K. Cierre local y continuidad

- Commit de implementación: `2442638` (portal, V004, escenario y pruebas).
- README y este informe consolidan la entrega; el commit de documentación se registra en el historial local.
- En la reanudación tras el límite de uso no se repitieron respaldos, migraciones, creación de cuentas, cargas de datos ni baterías ya aprobadas.
- La ejecución adicional que fue rechazada por el límite no llegó a añadir ni iniciar nuevas pruebas. Se conservan los resultados aprobados arriba; no se presenta esa ejecución como una prueba realizada.
- Comprobación final de disponibilidad: WebEducativa y WebEducativaTest aparecen desplegadas; ambos login HTTP 200, inicio DEMO HTTP 200 y boleta sin sesión redirige al login (302).
- Puertos de GlassFish 8080/8181/4848/3700 y MySQL 3306 vinculados a 127.0.0.1; no se reiniciaron ni se expusieron servicios.
- Escenario manual DEMOF03 verificado y repetido sin duplicar registros ni sustituir contraseñas. Acceso de los tres roles detallado en F.
- Sin push y sin inicio de implementación de Fase 04. Las limitaciones de I/J siguen pendientes y no se declaran resueltas.
