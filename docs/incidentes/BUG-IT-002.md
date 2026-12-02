# BUG-IT-002 — Navegación institucional por rol

Base d63e993. Estado: corregido; validación de navegación con Chrome real en TEST y despliegue del mismo WAR en ambos contextos. No se cambian permisos ni reglas de negocio.

## Hallazgos

1. panel.jsp mostraba un bloque genérico de operaciones académicas a toda cuenta con cambio de contraseña completado. En cambio voluntario, IT veía Calificaciones/simulador y otras opciones prohibidas; el filtro respondía correctamente 403. Reproducido con Chrome real, login JSP, cambio inicial QA y clic en Calificaciones.
2. Los menús estaban duplicados entre panel.jsp, portal.jsp, operaciones.jsp, academico.jsp e it.jsp. La pantalla de contraseña no conservaba un menú coherente con el panel principal. Operaciones mostraba a Estudiante solicitudes/rúbrica que el panel principal omitía.
3. Durante el cambio obligatorio persistía el enlace de marca al panel. Aunque el backend lo devolvía a /clave, era una opción visual incompatible con la navegación restringida.
4. Había 48 formularios institucionales sin action: 21 académicos, 19 de operaciones y 8 del portal. Dependían de la URL visible, condición que originó BUG-IT-001. Los formularios IT ya tenían destinos explícitos desde ese incidente.
5. Se identificó un formulario sin action en la DEMO, exclusivamente visual: demo.js cancela submit mediante preventDefault y no persiste datos. Se conserva intacto, fuera de las operaciones institucionales. Los includes de navegación legados no se utilizan en las cinco plantillas institucionales activas y no se habilitaron rutas antiguas.

## Correcciones

- Nuevo tag compartido `web/WEB-INF/tags/menu-institucional.tag`, utilizado por las cinco plantillas. Lista cerrada de enlaces por IT, Director, Docente y Estudiante, basada en los permisos existentes.
- IT: panel, usuarios, auditoría y contraseña personal. Sin enlaces académicos. Director conserva sus módulos; Docente sus operaciones autorizadas; Estudiante sus consultas, simulador, comunicados y boleta propia.
- Cambio voluntario: mismo menú del rol, con contenedores y clases visuales existentes. Se eliminan bloques duplicados/inconsistentes y se mantiene el resaltado de opción activa.
- Cambio obligatorio: no se renderizan menús ni enlaces institucionales al panel; solo formulario de contraseña y cierre de sesión. La marca es texto en ese estado. Restricción adicional de interfaz; el filtro existente sigue imponiendo el bloqueo real.
- Los 48 formularios tienen action explícito a su controlador/módulo. Se conserva cada destino ya definido (salir, login, clave y los corregidos en BUG-IT-001), evitando atributos duplicados.
- No se modifican filtros, servlets de negocio, autorización, validaciones, CSRF, esquema, CSS ni reglas académicas.

## Pruebas específicas

`BugIT002BrowserTest` y `tests/browser/bug-it-002.js` utilizan Chrome real por CDP y un driver DOM compartido. No sustituyen enlaces/formularios JSP por solicitudes HTTP construidas manualmente.

- Reproducción previa acreditada: IT con opciones académicas en /clave voluntario y clic que termina en 403.
- Pasada de validación: **213 comprobaciones**, cuatro roles, cuentas QA nuevas exclusivamente en educagestion_test.
- Login, cambio obligatorio, intento de acceso al panel durante obligación, ausencia de enlaces de módulos, cambio de contraseña inicial y voluntario desde el formulario real.
- Menú por rol en /clave, navegación por todos sus enlaces y revisión de enlaces/formularios en cada destino, con respuesta 200.
- IT sin acceso a calificaciones; otros roles sin acceso al panel IT (403). CSRF incorrecto rechazado con 403.
- Cierre de sesión y redirección, menú móvil a 390 × 844, sin desbordamiento horizontal; prueba de escritorio a 1280 × 900.
- Comparación en memoria de ID/estado/auth_version/hash de cuentas anteriores: intactas; no se imprimen ni guardan hashes. Cuentas QA nuevas inactivadas al terminar, sin borrado de historial.
- Compilación Java 8 y precompilación JSP; el ajuste final de clase visual selected se comprobó por precompilación, sin repetir la batería completa por un cambio de presentación.

La validación autenticada de cuatro roles se realizó en TEST. Institucional recibe el mismo WAR; solo se hicieron comprobaciones GET de disponibilidad, sin cuentas QA nuevas, restablecimientos ni escrituras de datos institucionales. No se repitieron las baterías 2.202, 323 o BUG-IT-001. El alcance no equivale a repetir todas las operaciones académicas de negocio ni a una auditoría completa de accesibilidad.

## Reproducir regresión

macOS con Chrome y Node con WebSocket nativo, JDK 8 y configuración privada TEST existente:

```sh
ant -f build-vscode.xml -Dbug.it002.qa.confirm=true bug-it-002-browser
```

Crea únicamente QA TEST y requiere confirmación explícita. Contraseñas nuevas en memoria/stdin anónimo, nunca argumentos, entorno, archivos ni logs. Perfil Chrome privado con guardado de contraseñas deshabilitado. No utiliza contraseñas existentes. El modo reproduce se conserva como evidencia del fallo en una versión afectada, no debe repetirse sobre la corregida ni exige volver a desplegar una versión antigua.

## Despliegue y uso

Mismo WAR en WebEducativa y WebEducativaTest, subida local con precompilación JSP, sin reiniciar GlassFish. Abrir nuevamente el login o recargar con navegación GET para descartar páginas anteriores. Informe académico original, base de datos y configuración de Cloudflared intactos.
