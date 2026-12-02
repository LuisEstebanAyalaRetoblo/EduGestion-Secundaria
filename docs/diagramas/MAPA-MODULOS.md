# Módulos reales del esquema

## identidad

auditoria_eventos, auth_intentos, docentes, estudiantes, personas, roles, schema_migrations, usuarios

## administracion_academica

anios_escolares, apoderados, asignaciones_docentes, aulas, autorizaciones_cupo, cursos, estudiante_apoderado, grados, historial_secciones, matriculas, ofertas_academicas, secciones, trimestres, tutorias

## operaciones_academicas

actas, anuales_historial, anulaciones_evaluaciones, asistencias_clase, asistencias_historial, cierres_anuales, configuracion_operativa, evaluaciones_academicas, eventos_academicos, horarios_clase, notas_academicas, notas_historial, politicas_recuperacion, recuperaciones_anuales, recuperaciones_historial, resultados_anuales, resultados_historial, resultados_trimestrales, revisiones_actas, rubricas, sesiones_asistencia, solicitudes_academicas

## integracion_institucional

comunicados, comunicados_lecturas, comunicados_versiones, institucion

El ER completo contiene atributos, PK/FK/UK y nulabilidad. DBML y esquema-bd.sql conservan tipos, índices, CHECK, columnas generadas y acciones FK reales. Las reglas temporales y de autorización son transaccionales, no cardinalidades adicionales inventadas.
