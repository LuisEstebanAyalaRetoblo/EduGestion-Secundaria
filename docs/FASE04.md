# Fase 04 — Entrega académica V1.0

Base de trabajo ffd9462. Sin push, instalación de dependencias, reinicio de servicios ni modificación de cloudflared. Se conservaron cuentas y contraseñas del escenario existente.

## Funcionalidad

Cierre global por Director de año finalizado, comprobando tres trimestres, matrículas/ofertas, actas cerradas, anuales vigentes y ausencia de solicitudes/recuperaciones pendientes. Boleta definitiva solo tras cierre global completo. Reapertura extraordinaria de año y de acta separadas, con motivos y auditoría; preservación y ocultación de resultados anteriores hasta nuevo cierre.

Solicitud docente y resolución del Director para anulación; conserva evaluaciones/notas, excluye anuladas de cálculos y recalcula oficiales/anuales con historiales. Se impide dejar un acta cerrada sin categorías ponderadas obligatorias; se utiliza reapertura/reemplazo. No se aprueba una corrección sobre nota anulada.

Reingreso de retirada con misma matrícula/año, apoderado vinculado, capacidad, unicidad y bloqueos; crea nueva adscripción y evento. Se conserva el retiro.

## Migración y esquema

V005 añade cierres_anuales, revisiones_actas, anulaciones_evaluaciones y eventos_academicos. Total 48 tablas. Respaldo consistente de las 44 previas restaurado y verificado antes de V005. Aplicación primero TEST y después institucional; recibo de producción confirma idénticas las 43 tablas anteriores de datos (schema_migrations cambia por versión).

SHOW CREATE TABLE de las 48 tablas coincide entre ambos catálogos, salvo contadores AUTO_INCREMENT normalizados. SHA-256 de V001–V005 en MySQL coinciden con archivos. La lectura final conserva 10 personas, 20 usuarios, cinco estudiantes y cinco docentes institucionales; tablas nuevas sin fixtures en producción.

## Pruebas específicas, sin repetir la batería completa

- Rechazos por rol/motivo/año sin terminar y año con ofertas incompletas.
- Reapertura de acta, ocultación de anual anterior, nuevo cierre y anulación con conservación de notas e historial, recalculando oficial.
- Se corrigió el filtro del test para seleccionar al alumno específico, no todos los fixtures de primer grado.
- El intento de cierre del año compartido fue rechazado por ofertas incompletas de otros fixtures. Se conservó ese estado en lugar de forzar su cierre.
- Continuación: 11 comprobaciones aprobadas de cierre completo, boleta definitiva, bloqueo/reapertura/revalidación y reingreso, con cuentas/credenciales idénticas. Año de ensayo separado 2000 usando las mismas cuentas. No se recrearon usuarios ni cambiaron contraseñas.
- Pruebas puras del motor BigDecimal/recuperación y DEMO aprobadas por afectación del cálculo.
- EntregaReadOnlyTest aprobado: comparación de 48 tablas/checksums, cuentas activas y consistencia del cierre TEST, sin escrituras.
- Compilación final y precompilación de todas las JSP en TEST e institucional: correctas.
- Etiquetas explícitas de boleta definitiva/provisional comprobadas en CSV/PDF con datos ficticios, sin guardar PDF ni tocar MySQL.

Las 2.202 comprobaciones aprobadas en fases previas son antecedente; no se presentan como repetidas ni como prueba exhaustiva de V1.0. La integración HTTP autenticada por rol de fases previas se conserva como evidencia previa; no se solicitaron contraseñas humanas para repetirla. La precompilación JSP no equivale a un recorrido manual de todos los formularios.

## Artefactos y manuales

Seis fuentes solicitadas en docs/diagramas: modelo-er-completo.mmd, modelo-er.dbml, modelo-er-modular.mmd, esquema-bd.sql, diagrama-clases.puml y diagrama-arquitectura.mmd. ER/DBML/DDL exportados de metadatos; diagrama de clases de 60 clases compiladas reales; modular por cuatro áreas. Fuentes no renderizadas con todas las herramientas de destino.

Manuales: INSTALACION.md (macOS/Windows), MANUAL-USUARIO.md (tres roles), ARQUITECTURA-BD.md, GUIA-SUSTENTACION.md, TRAZABILIDAD.md, ESCENARIO-PRUEBAS.md, DEPENDENCIAS.md y RESPALDO-RESTAURACION.md. COMPLEMENTO-INFORME.md conserva el informe original y propone actualizaciones ANTES/DESPUÉS, sin reemplazar sus figuras.

## Accesos

- Institucional: http://127.0.0.1:8080/WebEducativa/institucional/login
- TEST: http://127.0.0.1:8080/WebEducativaTest/institucional/login
- DEMO: http://127.0.0.1:8080/WebEducativa/demo/inicio

TEST: demof03-director, demof03-d1 y demof03-e1a. Contraseñas elegidas previamente en terminal. Para demostrar boleta definitiva, elegir año 2000; el año actual permanece operativo y provisional. Institucional conserva director1; no se utilizó en pruebas.

## Publicación, límites y estado

Ver REVISION-GITHUB.md. El archivo actual ya no contiene su ruta personal; el commit inicial todavía la conserva. La publicación pública del historial completo queda condicionada a saneamiento aprobado o publicación de una instantánea limpia. No se reescribió historia ni se hizo push.

V1.0 es una versión académica local. Windows y una instalación limpia completa no se han ejecutado en esta fase; se entregan guías/utilidades compiladas, no certificación. Sin soporte oficial MINEDU, garantía de seguridad completa, despliegue institucional público ni prueba de carga. Se mantienen límites de memoria/paginación y plataforma antigua. Años con matrículas retiradas sin resultados completos requieren criterio académico adicional antes de cierre; no se inventan excepciones ni notas. Solicitudes de anulación rechazadas no tienen reenvío automático de la misma evaluación.

No se incorporan funciones ajenas al alcance. El trabajo posterior debe partir de estos límites documentados y de la decisión de publicación, no de supuestos sobre datos o funcionalidades inexistentes.

## Cierre de entrega local — 02/12/2026

WebEducativa y WebEducativaTest desplegadas con subida del WAR y precompilación JSP, sin reiniciar GlassFish. Ambos login y DEMO inicio HTTP 200; módulo extraordinario sin sesión redirige (302); Host ajeno/Forwarded reciben 403. WAR local y archivo subido coinciden en SHA-256:

`5f9ae4135db36ee372464c130ce2a7314d5acd1625987d295000efefdb5e0e4d`

Nueva prueba reproducible `exportaciones-etiquetas-test`: aprobada, sin MySQL. Código y documentación se conservan en commits locales separados; identificadores disponibles en git log. No se ejecutó publicación ni saneamiento destructivo del historial. Árbol actual preparado; pendiente de privacidad histórica descrito en REVISION-GITHUB.

Commit de implementación V1.0: `e8393f9`. El commit posterior contiene exclusivamente documentación y diagramas de entrega.
