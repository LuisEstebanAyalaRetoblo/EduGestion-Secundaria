# 1. Fuentes de figuras para integración académica

Los identificadores A-01–A-10 son provisionales y correlativos dentro de esta entrega. ChatGPT asignará números definitivos al integrarlos. En Google Docs colocar «Figura N» en negrita, título descriptivo en cursiva encima y nota/fuente debajo, respetando el formato existente y APA 7.ª edición. No introducir la numeración provisional dentro del gráfico.

## 1.1 Figuras y atribución

| Identificador provisional | Título propuesto | Fuente editable | Nota de fuente para integrar |
|---|---|---|---|
| Figura A-01 | Modelo entidad-relación consolidado de EduGestión Secundaria | `../../diagramas/modelo-er-completo.mmd` | Modelo del proyecto obtenido de metadatos MySQL según ARQUITECTURA-BD.md; 48 tablas. Fuente física: esquema-bd.sql. |
| Figura A-02 | Administración tecnológica de cuentas y perfiles personales | `01-cuentas-perfiles.mmd` | Elaboración propia a partir de ITService, CoreService y PerfilService, commit 5396ea2. La creación de cuenta y el alta inicial de ficha personal son operaciones distintas. |
| Figura A-03 | Matrícula, traslado y reingreso con control de capacidad | `02-matricula-capacidad.mmd` | Elaboración propia a partir de AcademicoService, EstabilizacionService y V002/V005. Cualquier rechazo de validación impide confirmar cambios. |
| Figura A-04 | Asignación docente y validación de horarios | `03-asignacion-horarios.mmd` | Elaboración propia a partir de AcademicoService y OperacionesService. Intervalos contiguos permitidos; solapamientos de docente, sección o aula rechazados. |
| Figura A-05 | Evaluación, publicación y simulación de calificaciones | `04-evaluacion-publicacion.mmd` | Elaboración propia a partir de OperacionesService, Promedios y EstabilizacionService. La simulación no persiste; la anulación exige resolución y no elimina notas. |
| Figura A-06 | Registro y justificación de asistencia | `05-asistencia.mmd` | Elaboración propia a partir de OperacionesService y V003. El alumnado procede de adscripción histórica; validaciones y escritura son transaccionales. |
| Figura A-07 | Cierre trimestral y corrección autorizada | `06-cierre-trimestral.mmd` | Elaboración propia a partir de OperacionesService y V003. No existe edición directa posterior al cierre. |
| Figura A-08 | Recuperación anual con política versionada | `07-recuperacion-anual.mmd` | Elaboración propia a partir de OperacionesService, Promedios y V003. Una aprobación administrativa no garantiza nota aprobatoria; el vencimiento no genera cero. |
| Figura A-09 | Cierre global y reapertura del año académico | `08-cierre-anual.mmd` | Elaboración propia a partir de EstabilizacionService y V005. Reabrir año y acta son decisiones separadas. |
| Figura A-10 | Complemento de clases de administración de cuentas y perfiles, Fases 06–07.1 | `09-clases-perfiles.mmd` | Elaboración propia a partir de código del commit 5396ea2. Vista parcial; firmas abreviadas y dependencias, sin inventario total de clases. |

*Nota.* Este cuadro es un índice de producción de figuras, no una tabla propuesta para el cuerpo del informe. Las fuentes originales permanecen intactas. Las fuentes nuevas son diagramas de flujo y una vista de clases Mermaid; no se presentan como BPMN formal.

## 1.2 Renderizado y versiones listas para insertar

La revisión visual está completada y documentada en `REVISION_VISUAL.md`. Los 20 PNG individuales con fondo blanco y 300 ppp y sus SVG están en `png/`; `png/CATALOGO.md` contiene enlaces y dimensiones. Se conservan todas las fuentes .mmd y los diagramas originales.

La figura A-01 dispone de la copia editable compactada `11-er-completo.mmd` y PNG de 16.672 × 7.366 píxeles; conserva 48 tablas, 316 atributos y 88 relaciones. El resumen `12-er-modular.mmd` y ocho fuentes `12-01`–`12-06`, con divisiones 02a/02b y 03a/03b, reparten las 48 tablas sin repetirlas y mejoran su lectura. Las láminas muestran atributos seleccionados y relaciones internas; no sustituyen el esquema completo.

La arquitectura funcional actualizada está en `10-arquitectura-aplicacion.mmd`. Es un complemento de la vista original, con perfiles y controladores actuales; no sustituye la arquitectura de infraestructura de Codex 2. Para nuevas figuras, continuar la numeración definitiva del maestro; no introducir identificadores provisionales en los gráficos.

Reutilizar además `../../diagramas/modelo-er.dbml`, `esquema-bd.sql` y `MAPA-MODULOS.md` como respaldo. El archivo `../../diagramas/diagrama-clases.puml` mantiene sus 62 declaraciones históricas; el complemento Mermaid de clases representa la ampliación de perfiles hasta 07.1. No se afirma un nuevo total global de clases.

Insertar los PNG individuales, conservar proporciones y comprobar la paginación final. No reducir el ER completo a una página de texto; utilizar la versión modular en el cuerpo y reservar la completa para consulta/anexo. Las hojas de contacto de `revision-visual/` son instrumentos de revisión y no figuras finales del informe.
