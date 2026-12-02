# Guía breve de sustentación

1. Explicar el problema y los roles; mostrar TRAZABILIDAD.md con RF/RNF, sin afirmar funciones futuras.
2. Mostrar arquitectura real y cuatro módulos del ER; justificar el crecimiento de 17 a 48 tablas por identidad, temporalidad, versiones, auditoría y permisos. Conservar ANTES/DESPUÉS del informe.
3. Abrir WebEducativaTest con demof03-director; introducir la contraseña fuera de proyección. Mostrar panel, institución, matrícula, apoderado, asignación y reportes.
4. Abrir sesión Docente separada (demof03-d1), mostrar solo sus cursos, notas/publicación/asistencia y solicitud de cierre. No cambiar contraseñas para una demostración.
5. Abrir Estudiante (demof03-e1a), mostrar su perfil, notas publicadas, simulador, comunicados y boleta. Contrastar el año actual provisional con **2000**, cerrado globalmente y con boleta definitiva.
6. Explicar la anulación registrada y sus notas conservadas; mostrar historial/auditoría mediante vistas autorizadas, sin editar registros desde SQL. Explicar reapertura extraordinaria y pérdida temporal de vigencia de resultados.
7. Exportar CSV/PDF con datos ficticios; mostrar filtros, fecha, provisional/definitivo, páginas y aviso no MINEDU. No abrir configuración privada ni archivos de respaldo en la exposición.
8. Mostrar versión Git local y resultados de pruebas por fase. Windows y acceso público institucional no están validados. Finalizar con límites y mejoras futuras, sin empezar nuevas funcionalidades.

Antes: comprobar Mac despierta, servicios locales activos y URLs del README; no instalar ni migrar durante la sustentación. Preparar capturas/PDF ficticios como contingencia. No modificar cloudflared ni mostrar consola administrativa, contraseñas, hashes o archivos privados. La DEMO original puede ilustrar UX sin tocar MySQL, pero no debe presentarse como persistencia real.
