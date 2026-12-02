# Registro de pruebas del núcleo de identidad

## Entorno disponible

macOS Apple Silicon, Zulu Java 8, Ant 1.10.18, GlassFish 4.1.1, Connector/J 26.10.0 y MySQL 8.4.13. No hay un entorno Windows conectado: sus instrucciones están documentadas, no probadas.

## Ejecutadas

- `identity-classes`: compilación del inicializador y núcleo correcta.
- `identity-test`: PBKDF2, sales distintas, contraseña incorrecta, algoritmo no admitido, formatos negativos, fecha futura y preservación de ceros iniciales; BUILD SUCCESSFUL.
- `demo-test`: catálogo ficticio, tres trimestres, ponderación, provisional sin cero, coherencia de horario e inmutabilidad; BUILD SUCCESSFUL.
- `war`: fuentes Java 8 compiladas y WAR generado/desplegado.
- GET de login institucional: HTTP 200, JSP renderizada, CSRF y una cookie HttpOnly/SameSite=Strict, cabecera no-store.
- POST sin CSRF: HTTP 403.
- Host no permitido: HTTP 403.
- Las once pantallas originales de demo: HTTP 200 tras el despliegue nuevo.
- El proxy público rechaza tanto `/institucional/login` como su CSS con HTTP 403; no se amplió la exposición.

## Pruebas de integración ejecutadas

Inicialización completada por el propietario. Cuenta inicial `director1`, activa, rol DIRECTOR y cambio obligatorio pendiente. No se utilizó su contraseña en las pruebas automáticas: se emplearon cuentas sintéticas TEST, inactivadas al finalizar sin borrar registros ni auditoría.

`identity-integration`: **BUILD SUCCESSFUL, 116 comprobaciones** contra MySQL y el WAR real. Se ejecutó después un reinicio real de GlassFish y `--verify-persisted`: estudiante y docente conservados. Login vuelve a responder HTTP 200. La prueba manual del propietario con `director1` queda pendiente.

| Prueba solicitada | Resultado |
|---|---|
| 1. Director inicia sesión | Aprobada con Director TEST |
| 2–4. Registro, persistencia y credenciales de estudiante | Aprobadas |
| 5–8. Login, cambio obligatorio, panel propio y logout de estudiante | Aprobadas |
| 9–12. Registro, login, cambio y panel de docente | Aprobadas |
| 13–15. Separación de roles y permisos administrativos | Aprobadas, incluido acceso directo e identificadores por query rechazados |
| 16. Documento duplicado | Rechazado sin alterar registros existentes |
| 17. Rollback completo | Aprobado con fallo de auditoría inyectado localmente |
| 18. Secretos en respuestas posteriores y server.log | Secretos efímeros de la prueba ausentes; no implica inspección exhaustiva de todos los logs posibles |
| 19. Persistencia tras reinicio de GlassFish | Aprobada: verificación JDBC de los perfiles después del reinicio |
| 20. Once pantallas de demo | Aprobadas por HTTP |

También: JDBC con TLS; cookies institucionales HttpOnly/SameSite; regeneración de sesión; CSRF; cambio obligatorio; restablecimiento y revocación; ausencia de UPDATE/DELETE sobre auditoría. Se ejercitaron seis intentos rechazados; no se afirma una prueba independiente exhaustiva de concurrencia o resistencia a fuerza bruta.

El proxy local del túnel devuelve 403 para login, panel y CSS institucionales y 200 para demo/inicio. MySQL 3306 y GlassFish 8080/4848 escuchan únicamente en 127.0.0.1; X Plugin continúa deshabilitado. No se publicaron funciones reales ni se hizo commit/push.

### Incidencias corregidas

- Bloqueo `FOR UPDATE` del JOIN de roles requería permisos innecesarios: se usa `FOR UPDATE OF u`, bloqueando solo usuarios.
- Connector/J heredaba el keystore de servidor de GlassFish: `fallbackToSystemKeyStore=false` evita autenticación TLS cliente accidental. Se mantiene `VERIFY_CA` y el almacén CA privado.
- El comprobador de cookies se aplica a rutas institucionales; la demo no usa sesiones autenticadas y el proxy elimina Set-Cookie.

La presencia de las ocho tablas se contrastó con sus archivos InnoDB; JDBC validó roles, Director y operaciones del núcleo. La cuenta operativa no tiene SELECT en schema_migrations por diseño. No se volvió a solicitar root para leer esa tabla.

## Ejecución reproducible

`CoreIntegrationTest` crea un Director TEST con secreto aleatorio en memoria, luego un estudiante y docente TEST. No usa la contraseña elegida por el propietario. Verifica el flujo HTTP y la existencia de perfiles en MySQL, fuerza una falla de auditoría mediante inyección local de DAO para comprobar rollback, prueba CSRF/roles/restablecimiento/revocación, controles de intentos, TLS y preservación de demo. Compara sus secretos efímeros con server.log sin imprimirlos.

Al finalizar inactiva sus cuentas y conserva sus registros identificados como TEST y su auditoría. No elimina información. No debe ejecutarse sobre una base con datos institucionales sin autorización del propietario.

Con configuración completada y WAR activo:

```sh
"$JAVA8_HOME/bin/java" -jar "$ANT_HOME/lib/ant-launcher.jar" -f build-vscode.xml -Didentity.integration.confirm=true identity-integration
```

El marcador en el directorio temporal solo guarda IDs sintéticos, no secretos. Tras reiniciar GlassFish de forma autorizada, ejecutar `CoreIntegrationTest --verify-persisted /ruta/al/marcador` con classpath de identity-classes, identity-test y Connector/J. Esa segunda prueba comprueba registros, no pretende que un hash o una página de ejemplo demuestren persistencia.

El test también confirma que la cuenta operativa no puede actualizar ni borrar auditoría. No utiliza una contraseña fija, no incorpora endpoints de pruebas al WAR y no expone datos reales por el túnel.

## Diagnóstico del acceso manual del Director — 2026-10-28

Lectura de director1: activa, rol DIRECTOR, debe_cambiar_clave=false y auth_version=1. El estado inicial verificado había sido true/0; el cambio de credencial se confirmó en la base. No se conoce ni se verificó la contraseña humana en estas pruebas. Se encontró bloqueo vigente tras cinco fallos, con vencimiento 22:08:12 America/Lima. La inspección no cambió credenciales, indicadores ni intentos de esa cuenta; no se ejecutó el restablecedor local.

Los únicos errores SQL sanitizados encontrados en server.log fueron 08000/código 0 a las 21:41:25 y 21:42:00 -0500, anteriores al acceso manual y correspondientes al diagnóstico TLS ya corregido. No se concedió SELECT de auditoría a la cuenta operativa para investigar; no se dispone aquí de la hora exacta del evento de cambio mediante consulta de auditoría.

Se amplió CoreIntegrationTest con un Director TEST que empieza con cambio obligatorio: confirmación distinta, nueva contraseña corta y actual incorrecta devuelven HTTP 400 sin cambiar versión/indicador; un cambio válido devuelve 302 al panel y confirma false/1; la contraseña temporal anterior devuelve 401 y la nueva contraseña, incluyendo caracteres UTF-8, permite reingresar al panel. La batería completa pasó **141 comprobaciones**, incluidas las once pantallas de demo. No se reprodujo un error de programación en el flujo de cambio. Se preservaron datos TEST con cuentas inactivadas. La nueva ejecución no implica un nuevo reinicio de GlassFish; la prueba de persistencia por reinicio anterior sigue siendo la registrada en la sección previa.

Para acceso manual: esperar a que venza el bloqueo sin seguir intentando, abrir el login local y usar la contraseña nueva elegida durante el cambio. Si no se recuerda, solicitar autorización expresa para la recuperación administrativa local; no reinstalar ni repetir SetupLocal sobre la base existente.

## Fase 01 — aislamiento y regresión del 2 de diciembre de 2026

Desde esta fase, CoreIntegrationTest exige educagestion_test y utiliza WebEducativaTest. La contraseña del Director institucional no se conoce ni se utiliza. La batería final pasó 141 comprobaciones de identidad y 65 académicas. Compilación, unitarias, demo y persistencia tras redespliegue también se verificaron. Véase FASE01.md para respaldos, concurrencia, rutas, fallos corregidos, datos preservados y límites del alcance. Estos resultados no sustituyen las pruebas académicas de la siguiente fase ni una auditoría de seguridad exhaustiva.

## Fase 02 — regresión del 2 de diciembre de 2026

La regresión consolidada posterior a V003 pasó 141 comprobaciones de identidad, 65 administrativas y 78 de operaciones. Además pasaron compilación, unitarias del motor, demo, comprobación de persistencia tras redespliegue y revisión visual sanitizada. Todo lo que genera datos se ejecutó en educagestion_test, nunca con director1. Los detalles, reglas nuevas y limitaciones se encuentran en FASE02.md.
