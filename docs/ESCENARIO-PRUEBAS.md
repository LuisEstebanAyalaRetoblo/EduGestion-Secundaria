# Escenario institucional de pruebas

Base: educagestion_test. Contexto: WebEducativaTest. Nunca copiar fixtures a educagestion.

La base actual conserva DEMOF03, sus cuentas y contraseñas. No ejecutar inicializadores ni crear otra vez usuarios para preparar la sustentación.

| Rol | Cuenta existente |
|---|---|
| Director | demof03-director |
| Docente | demof03-d1 |
| Estudiante | demof03-e1a |

Contraseñas elegidas en terminal local; no se incluyen aquí ni se restablecen por pruebas. Login: http://127.0.0.1:8080/WebEducativaTest/institucional/login .

## Reproducción en un entorno nuevo

Preparar una base TEST vacía con V001–V005 y configuración privada independiente, según INSTALACION.md. Ejecutar `/bin/bash scripts/escenario-test.sh` en macOS. En Windows compilar portal-classes y ejecutar Institucional.EscenarioInstitucional con classpath `;` y `-Dedugestion.config` apuntando a la configuración TEST privada. La consola solicita política ficticia A/B/C y contraseñas ocultas. Solo permite catálogo educagestion_test.

El escenario terminado no duplica registros ni sustituye contraseñas al reejecutarse. Las fechas se derivan del año actual. La carga inicial crea año anterior/actual, cinco grados/docentes, diez estudiantes, aulas, tres cursos, ofertas, apoderados, matrículas, tutorías, horarios, notas/asistencias/resultados y comunicados. El marcador ESCENARIO LISTO identifica preparación completa. Si existe una carga parcial inesperada, preservar y revisar, no borrar para empezar de cero.

## Extensión V1.0 ya ejecutada

En la base actual se completaron los cursos complementarios pendientes de DEMOF03 y se probó anulación/reapertura con historial. Un año compartido con otros fixtures incompletos no se cerró globalmente: la validación lo rechazó correctamente.

Se añadió un año de ensayo **2000**, sección V1CIERRE, con el estudiante/docente existentes y el curso Matemática existente, para verificar cierre global completo sin alterar cuentas ni forzar ofertas ajenas. Sus tres actas están cerradas y la boleta del estudiante para ese año es definitiva. Elegir explícitamente 2000 en boleta; el año actual sigue sirviendo para pendientes y operaciones abiertas.

El reingreso del estudiante se probó sobre su matrícula del año actual, conservando el mismo ID y agregando historial. La fotografía de las cuentas/credenciales se comparó en memoria antes/después: idéntica. No se imprimieron hashes ni se almacenaron en archivos.

`estabilizacion-integration` es una prueba con escrituras TEST: no es una comprobación de disponibilidad ni debe ejecutarse en cada inicio. Su modo de continuación cubre solo los casos pendientes de cierre/reingreso y añade un año libre de ensayo. El flujo completo requiere revisar el estado de las solicitudes previas; no se promete reinicio destructivo ni idempotencia del test de transiciones. El cargador de escenario sí es idempotente.

La verificación EntregaReadOnlyTest contrasta metadatos/checksums, estado de cuentas y cierre del ensayo sin crear datos. Las 2.202 comprobaciones anteriores se conservan como antecedente aprobado, no se suman como si se hubieran repetido en Fase 04.
