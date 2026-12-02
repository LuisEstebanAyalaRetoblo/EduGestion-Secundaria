# Fase 07 — Perfiles personales

Estado vigente: desplegada por autorización expresa. El detalle inicial siguiente documenta la preparación; el resultado de publicación figura al final.

## Alcance
`GET/POST /WebEducativa/institucional/perfil` ofrece Mi perfil a IT, DIRECTOR, DOCENTE y ESTUDIANTE. Identidad de solo lectura para el titular; contacto editable. El id procede siempre de la sesión. Durante cambio obligatorio o desafío/enrolamiento TOTP continúa sin acceso al perfil, conforme al filtro existente.
IT administra identidad y contacto desde **Administrar → Editar datos personales**, mediante las rutas IT existentes. El listado ya consultaba y mostraba nombres/apellidos; se conserva. Las cuentas administrativas sin persona pueden completarse con identidad real, creando exclusivamente la fila necesaria y enlazándola al usuario original. No se crean fichas académicas para IT/Director ni se vincula automáticamente una persona con documento duplicado.

## Verificación e integridad
- Corregir/completar identidad exige IT activo, contraseña actual, confirmación del usuario exacto, justificación y declaración de verificación presencial o por videollamada del titular con su documento. Es un procedimiento humano registrado; no constituye validación automática ante RENIEC ni otro padrón. No se cargan copias del documento.
- DNI/CE/pasaporte conservan las validaciones existentes, incluyendo país PE para DNI/CE y código de país de dos letras para pasaporte. **País** corresponde al `pais_emisor` existente, no a una nacionalidad/país de nacimiento nuevos. Nacimiento obligatorio al completar/corregir identidad; las fichas incompletas previas se muestran sin inventar valores.
- Documento único: comprobación explícita y UNIQUE existente `(tipo_documento,pais_emisor,numero_documento)` para las carreras concurrentes. Duplicados fallan sin vincular ni sobrescribir datos.
- Las actualizaciones de identidad/contacto y su auditoría son transaccionales; fallo de auditoría provoca rollback. Auditoría: actor, destinatario, fecha, campos modificados, método de verificación y motivo. No incluye valores de documento, nombres, contactos, contraseñas ni hashes. No introducir esos datos en el motivo.
- No se alteran id de usuario/persona existentes, username, contraseña, auth_version, TOTP, invitaciones, rol, especialidad ni relaciones/historial académico. El contacto propio no revoca sesiones.
- Se cierra la antigua edición de identidad desde el módulo académico del Director, tanto en formulario como backend; el Director consulta la ficha y conserva sus demás operaciones. La corrección se realiza por IT.
- Correo de contacto opcional también en la validación de altas existente; no es nombre de usuario ni exige verificación por correo. Dirección/celular admiten vaciado en Mi perfil y contacto IT; se validan longitudes, formato y controles.

## Datos y migraciones
No requiere DDL ni nueva migración: reutiliza personas, usuarios.id_persona nullable/único y auditoria_eventos. No se aplica SQL ni se consulta/modifica institucional/TEST/DEMO durante esta fase. Las nuevas escrituras solo ocurrirán tras el despliegue autorizado y una acción explícita del usuario.

## Compilación y pruebas aisladas
El build admite `-Dwar.output=...` manteniendo la ruta predeterminada de compilaciones anteriores. Preparación separada:

```sh
# Con JAVA8_HOME, GLASSFISH_HOME y EDUGESTION_JDBC_JAR ya configuradas:
"$JAVA8_HOME/bin/java" -jar "$ANT_HOME/lib/ant-launcher.jar" -f build-vscode.xml \
  -Dwar.output=.dev-build/fase07/WebEducativa-fase07.war war
```

Para reproducir únicamente las pruebas aisladas: `"$JAVA8_HOME/bin/java" -jar "$ANT_HOME/lib/ant-launcher.jar" -f build-vscode.xml perfil-test` (mismas dependencias locales configuradas).

`PerfilTest` usa el servicio real con JDBC simulado y datos ficticios en memoria: cuatro roles, identidad restringida, parámetros manipulados, verificación/contraseña IT, duplicados anticipados y concurrentes, vinculación administrativa real, contacto opcional, límites de escritura y rollback de auditoría. No usa MySQL ni servidores. La comprobación JSP se realiza offline, sin desplegar.

## Despliegue futuro (no ejecutado)
Requiere autorización expresa del titular. Coordinar previamente la ruta literal `/WebEducativa/institucional/perfil` con el responsable del proxy, conservando su política, token, sesiones y controles. No modificar proxy/enlace durante la presentación. Validar posteriormente las cuatro cuentas y flujo IT con intervención personal, sin recopilar datos sensibles. Las pruebas aisladas no acreditan un flujo de navegador sobre el despliegue actual.

## Resultado verificado de preparación
- Compilación Java 8 y artefacto separado: correctos.
- 52 comprobaciones de PerfilTest aprobadas, sin MySQL ni servidores.
- Cuatro JSP afectadas y tags compartidos traducidos con Jasper de GlassFish y Java generado compilado offline. Se suministró al classpath una copia temporal de la DTD local de GlassFish; no se modificó su instalación. Javac emitió únicamente una advertencia del procesador JPA de GlassFish (RELEASE_6 frente a Java 8), sin errores.
- WAR sin desplegar: `.dev-build/fase07/WebEducativa-fase07.war`.
- SHA-256: `3af2df7e9cd53ee26d864743a306844f764d0afc4a2f514c9859233dc638c644`.
- No se verificaron HTTP/Chrome contra producción para evitar intervenir la presentación. No se ejecutaron migraciones, consultas MySQL, reinicios, cambios de proxy/enlace ni despliegues; TEST/DEMO permanecen intactos.

## Despliegue autorizado — 02/12/2026
El titular autorizó el ajuste mínimo y reinicio breve del proxy. Se añadió exclusivamente `/institucional/perfil`; se conservó el Quick Tunnel y el enlace existente. El WAR validado se desplegó con JSP precompiladas, sin recompilar ni reiniciar GlassFish/MySQL. No se repitieron las 52 pruebas, ni migraciones o cambios de datos, ni despliegues TEST/DEMO. El artefacto anterior se conserva para reversión. HTTPS login=200 y perfil/MFA anónimos redirigen correctamente a login; clases/vistas de perfiles verificadas contra WAR y bytecode TOTP/enrolamiento intacto. El redespliegue cerró la sesión de Chrome: se solicitó reautenticación personal para completar la comprobación de las pantallas autenticadas. Sin credenciales humanas no se afirma haber guardado una edición real en producción.

## Política actualizada
Fase 07.1 sustituye la fricción del formulario original: alta inicial y contacto sin verificaciones repetidas; correcciones de identidad existente con justificación y contraseña únicamente al guardar. Véase [Fase 07.1](FASE071.md).
