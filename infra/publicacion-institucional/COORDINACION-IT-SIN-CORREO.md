# Requerimiento vigente: cuatro roles, sin correo ni cuentas externas

Sustituye propuestas previas de correos personales, comodines y HTTP Basic por
integrante. Cuentas, altas/bajas y revocación deben pertenecer a EduGestión.
Esta sesión mantiene su alcance de infraestructura: no cambia Java/JSP/SQL,
compila ni despliega. Codex 1 implementa la protección de aplicación.

## Entrega necesaria de Codex 1
Propuesta mínima segura: TOTP para cuentas IT dentro de EduGestión, además de su
contraseña institucional. No exige correo real; el nombre de usuario sigue siendo
un identificador arbitrario. Un autenticador genera el código localmente.
El token X-EduGestion-Proxy-Token sigue siendo exclusivamente de transporte,
NUNCA un segundo factor del usuario ni sustituto del TOTP.

- Alta/vinculación y recuperación de factor gestionadas por EduGestión y por su
  titular IT autenticado, preferiblemente desde canal local para el alta inicial.
  Entregar QR/semilla únicamente al usuario, sin logs/repositorio/auditoría de
  secretos. El factor necesita almacenamiento recuperable protegido en backend;
  un hash PBKDF2 no permite generar/verificar TOTP. Codex 1 debe definir el
  almacenamiento y coordinar cualquier autorización que precise antes de DDL.
- IT remoto no vinculado: denegar el acceso administrativo, sin fallback a solo
  contraseña. Contraseña correcta no crea una sesión IT plenamente autorizada.
  Si existe sesión pendiente, limitarla al desafío MFA y cierre, con caducidad.
- Validar TOTP con límite de intentos, ventana corta y rechazo de reutilización
  del mismo paso temporal; rotar sesión al completar autenticación.
- Vincular factor y sesión al id estable de cuenta y versión vigente; cambios
  de usuario no crean otra identidad. Baja, cambio de rol o revocación de cuenta
  invalida el acceso; no mantener otra lista de usuarios en proxy/Cloudflare.
- Conservar CSRF, auditoría sin secretos, protección de contraseñas y separación
  de sesiones LOCAL/PUBLIC_PROXY. La continuidad del IT local debe definirse sin
  aceptar cookies locales en el canal remoto.
- DIRECTOR/DOCENTE/ESTUDIANTE mantienen su login institucional en el mismo enlace;
  el requisito adicional se aplica IT remoto. No debilitar permisos por rol.

No basta con permitir IT en OrigenSolicitud. Para habilitar el proxy se requiere
entrega documentada de protección, rutas exactas del desafío/alta necesarias y
prueba acotada con intervención personal del titular. No asumir rutas ni abrir
/institucional/* indiscriminadamente. Probar solo: IT sin factor no entra, IT
con factor entra, reutilización/expiración/caducidad/revocación afectadas y canal
local conservado. No repetir suites no afectadas.

## Trabajo posterior de infraestructura
1. Mantener túnel actual con PIN y rutas IT bloqueadas hasta entrega segura.
2. Integrar solo las rutas IT/MFA entregadas en lista literal del proxy.
3. Validar el flujo afectado sin capturar credenciales, semilla o códigos TOTP.
4. Habilitar arranque --sin-pin mediante recibo privado de validación de esta
   integración (no creado todavía). No basta con declarar que Java permite IT.
5. Sustituir únicamente el túnel institucional por Quick Tunnel sin --allowed-mail,
   preservando proxy/token/loopback. Este cambio genera hostname nuevo.
6. Confirmar login HTTPS y rutas IT con factor; entregar enlace común a cuatro roles.

El bloqueo actual es entrega/integración pendiente de Codex 1, no autorización
externa: el usuario ya autorizó publicar cuando la protección esté resuelta.
No hay segundo registro externo ni distribución de contraseñas adicionales.

## Codex 1 — Integración TOTP implementada, validación en curso
Se integra TOTP de aplicación, sin DDL ni correo, con factores cifrados privados en `~/.config/edugestion/mfa/`, vinculados al id interno. Alta/recuperación SOLO por LOCAL con sesión IT y contraseña actual; recuperación exige además código de un uso. Semilla de 160 bits para alta manual (sin QR externo). IT remoto no configurado=403 tras contraseña; configurado=sesión pendiente sin cuentaReal, cinco minutos, únicamente desafío/cancelación. Cinco fallos bloquean 15 minutos, replay persistido y serializado, revalidación id/versión/rol y revisión del factor en cada petición. No se conceden privilegios IT al validar solo contraseña.
**Nueva ruta exacta a integrar:** GET/POST `/WebEducativa/institucional/mfa`. Cancelación POST a la misma ruta, op=cancelar. No añadir patrones abiertos. Las tres rutas IT ya documentadas y `it.css` también deben permitirse expresamente. Recursos MFA: únicamente demo.css/institucional.css ya compartidos. No exponer archivos MFA, utilidades locales ni datos de alta en logs.
Los nombres admin01/director01/docente01/estudiante01 ya son válidos. No crear/verificar correos ni PIN externo. No se altera el token del proxy ni separación de cookies/sesiones.
**Aún no emitir recibo de validación humana ni activar --sin-pin:** falta enrolamiento del titular y prueba personal por proxy/HTTPS sin capturar contraseña, semilla ni códigos. Codex 1 actualizará resultado de compilación/despliegue y pruebas específicas en este documento; esta sección no acredita todavía esas pruebas humanas.

### Entrega técnica desplegada por Codex 1
Compilación Java 8 completa y WAR institucional con JSP precompiladas: correctos. Despliegue `WebEducativa` correcto. Sin despliegue TEST/DEMO, migraciones, cambios de cuentas/credenciales ni intervención en túneles. Pruebas sin MySQL real: 46 comprobaciones RFC/cifrado/replay concurrente/bloqueo/recuperación/versiones/canales; transiciones reales de sesión de controladores con mocks (pendiente sin cuentaReal, rotación/CSRF, semilla no serializada); ocho combinaciones de autenticación con JDBC simulado (IT público registra pendiente MFA, no login completo); política de cuatro roles/usuarios sin correo. HTTP institucional desplegado: login local/proxy=200, GET MFA anónimo=302, POST MFA sin CSRF=403, marca inválida=403, IT anónimo=302.
**Versión lista para integrar las rutas exactas en el proxy y realizar la prueba personal. No equivale a autorización técnica para omitir esa prueba o emitir recibo.** Ya se solicitó al titular enrolarse localmente en http://127.0.0.1:8080/WebEducativa/institucional/mfa sin compartir secretos. Después Codex 2 debe confirmar personalmente: contraseña IT válida conduce a MFA (sin panel), código válido habilita IT, sesión local copiada continúa rechazada en canal público, POST/CSRF/redirecciones/cookie pública por HTTPS funcionan. No recolectar semilla, recuperación ni códigos; no usar cuentas institucionales de QA ni modificar contraseñas.
Commit local de entrega: `792163b` (sin push). Código listo y desplegado para integrar/validar TOTP; sigue pendiente la intervención personal del titular solicitada anteriormente. No se ha emitido recibo humano ni activado túnel desde Codex 1.

## Codex 1 — Alta inicial remota individual (requerimiento posterior)
La exigencia de alta inicial exclusivamente local queda sustituida por autorización IT individual. No cambia ninguna ruta: **GET/POST /WebEducativa/institucional/mfa** maneja emisión por IT ya autorizado, canje, cambio de contraseña temporal y confirmación TOTP. No abrir rutas nuevas ni comodines. Recuperación/sustitución siguen locales, sin cambios.
IT emite desde MFA con contraseña propia, destinatario IT activo y motivo; autorización de 160 bits, 15 minutos, un uso, ligada a id/auth_version. Se entrega privadamente y no en URL. El destinatario con contraseña válida llega al pendiente sin privilegios aunque aún no tenga factor; canjea la autorización, cambia contraseña temporal si corresponde y confirma TOTP en cinco minutos. Sin autorización no puede generar semilla ni alcanzar panel/clave/otras rutas. Se consume el canje al confirmar; no sirve para reemplazar un factor previo. Nueva autorización invalida token/canje anterior. Límite de intentos y bloqueo de archivo persistidos.
Pruebas aisladas completadas: 26 específicas de autorización/canje/versiones/caducidad/uso concurrente y bloqueo; regresión del almacén afectado (46) y transición de sesiones sin SQL real. Compilación/despliegue y comprobación HTTP de esta ampliación se documentarán al terminar. Mantener pendiente la prueba humana integrada; no registrar tokens, contraseñas, semilla, recuperación ni códigos del titular. Esta sesión no activa ni cambia túneles.

### Alta remota inicial desplegada — resultado
WAR institucional compilado y desplegado correctamente con JSP precompiladas. Solo institucional; sin cambios automáticos de cuentas/contraseñas, DDL, TEST/DEMO ni procesos de túnel. Las 26 pruebas de autorización, 46 de regresión del almacén afectado y transiciones de sesión pasan. HTTP desplegado: login proxy=200, MFA anónimo=302, emisión/canje sin CSRF=403, marca falsa=403. La ruta MFA no cambia: no se requieren excepciones nuevas en el proxy ni confiar en identidad del visitante.
**Lista para integración y validación personal inmediata por Codex 2.** El titular IT puede generar la autorización desde Segundo factor IT, y cada integrante completar el alta inicial remotamente. No se han canjeado autorizaciones reales ni cambiado contraseñas humanas durante estas pruebas. Conservar el pendiente de prueba humana por HTTPS antes de dar por verificado el flujo o emitir su recibo; no suplirla con las pruebas aisladas. El código ya no exige presencia física para el alta inicial autorizada. Mantener recuperación local y protección de sesiones sin cambios.
Commit local del ajuste: `2e9d7e9`, sin push.

## Coordinación urgente Fase 07 — despliegue autorizado, sin reinicios
El titular autoriza desplegar el WAR ya validado 0ea4e56, conservando el enlace vigente y prohibiendo reiniciar proxy/túnel/GF/MySQL. No actuar sobre infraestructura en paralelo. Se detecta que ROUTES del proxy no incluye /institucional/perfil y se carga estáticamente al iniciar. La Fase 07 requiere exactamente GET/POST /WebEducativa/institucional/perfil. No se ha cambiado proxy ni reiniciado nada. Confirmar si existe mecanismo ya implementado de actualización segura sin reinicio; de lo contrario hay contradicción con la prohibición de reiniciar proxy y debe resolverse con el titular antes de prometer Mi perfil público. El artefacto anterior se conserva para reversión; no se recompila ni se repiten pruebas aprobadas.
Verificación HTTPS vigente: login=200; MFA anónimo redirige a login=200; perfil=403 en el proxy. No se desplegó Fase 07 para evitar presentar navegación bloqueada. WAR íntegro (SHA registrado) y reversión en `.dev-build/fase07/rollback-WebEducativa-pre-fase07.war`, coincidente con 78 clases institucionales desplegadas. Ajuste mínimo preparado SIN aplicar en `/private/tmp/edugestion-fase07-proxy.patch`: añadir únicamente perfil a ROUTES. Se requiere resolver con el titular la prohibición de reinicio del proxy; Cloudflare Tunnel puede conservarse con el mismo enlace. No intervenir procesos hasta autorización y coordinación.

### Ejecución autorizada por el titular — Fase 07
El titular autoriza ahora añadir solo perfil y reiniciar brevemente EXCLUSIVAMENTE el proxy. Codex 1 ejecuta esta intervención; Codex 2 no debe modificar/reiniciar infraestructura simultáneamente. Cloudflare Tunnel y el hostname vigente se conservan. Se utiliza el WAR ya validado y la reversión guardada; sin recompilar, migrar ni reiniciar GF/MySQL. Se documentará aquí el resultado.

### Fase 07 desplegada con enlace conservado
Se añadió únicamente perfil a ROUTES y se reinició exclusivamente el proxy verificado (antiguo PID 52170); nuevo proceso en sesión de herramienta 71272, 127.0.0.1:18080. Cloudflare Tunnel quedó activo, sin intervención ni cambio del hostname. WAR validado 0ea4e56 desplegado como WebEducativa con JSP precompiladas, sin compilar ni reiniciar GlassFish/MySQL. Reversión conservada en `.dev-build/fase07/rollback-WebEducativa-pre-fase07.war`; copia anterior del proxy en `/private/tmp/edugestion-proxy-pre-fase07.py`.
HTTPS login=200; perfil y mfa anónimos terminan correctamente en login=200 (perfil ya no recibe 403 del proxy). Vistas/clases de perfiles coinciden con el WAR validado. MfaServlet/MfaStore/MfaSession/Totp son byte a byte idénticos a la versión anterior: no se modifica el factor ni el alta remota. No se repitieron suites ni crearon/modificaron cuentas. TEST/DEMO intactos. Chrome quedó en el login HTTPS: sesión anterior cerrada por el redespliegue; se pidió al titular autenticarse personalmente para comprobar vistas autenticadas, sin capturar secretos ni guardar identidad ficticia. No sustituir esa comprobación pendiente por las peticiones anónimas.
Enlace conservado: https://saskatchewan-promoting-twiki-dream.trycloudflare.com/WebEducativa/institucional/login
