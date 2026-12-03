# Publicación institucional — preparación e integración
Fecha: 2 de diciembre de 2026, America/Lima.

## Estado vigente — integración posterior al commit 2238a13
Integración del token completada en el proxy y verificada localmente. Login POST
habilitado únicamente con configuración privada válida. No se activó cloudflared
ni se generó enlace externo. Sin cambios Java/JSP/SQL, cuentas, compilación,
despliegue, reinicio o intervención en el túnel 3004.

El usuario indicó dejar PENDIENTE la validación con cuentas/sesiones reales.
Por tanto no se ha demostrado extremo a extremo el rechazo de un login IT real,
la reutilización de una sesión IT local ni acceso autenticado DIRECTOR/DOCENTE/
ESTUDIANTE. Las pruebas Java de Codex 1 constan más abajo como evidencia separada.
La infraestructura técnica está preparada; la validación completa de acceso por
rol y el permiso de publicación siguen pendientes. La limpieza de datos y lista
de correos autorizados tampoco se presumen completadas.

Las secciones de Etapa A y coordinación previa que siguen son registro histórico;
sus referencias al bloqueo de POST/start quedaron superadas por esta integración.
No se repitieron sus pruebas satisfactorias.

## Infraestructura observada
- cloudflared 2026.10.5, /opt/homebrew/bin/cloudflared.
- Túnel existente PID 19466, origen http://127.0.0.1:3004, configuración exclusiva
  de FunkosWorld. Identificado por lectura del proceso; no tocado.
- GlassFish 4.1.1, PID 63828: 8080, 8181, 4848 y 3700 en 127.0.0.1.
- MySQL PID 60500: 3306 en 127.0.0.1.
- Proxy nuevo: 127.0.0.1:18080. Puerto libre antes de las pruebas.
- Métricas futuras de túnel: 127.0.0.1:18081, libre al diagnóstico.
- No se enumeraron túneles de cuentas Cloudflare ni se leyeron sus secretos.
  Los PID son una instantánea, no identificadores para detener procesos.

## Solución preparada
Python 3 estándar ya instalado, sin dependencias nuevas. Proxy HTTP loopback
hacia 127.0.0.1:8080, con lista literal de rutas institucionales no IT y nueve
recursos estáticos específicos. No sirve archivos del disco ni reenvía todo 8080.
La lista se tomó del filtro y vistas institucionales actuales: debe revisarse
si la otra sesión añade rutas o recursos.

Rechaza queries, escapes porcentuales, traversal, dobles barras, barras inversas,
parámetros de ruta, variantes de mayúsculas, otros contextos, rutas IT y recursos
DEMO ajenos a la lista. demo.css es un recurso compartido requerido por las vistas
institucionales; no se publica el entorno DEMO. Solo GET/POST; métodos adicionales
los rechaza el servidor. Rechaza Transfer-Encoding, Content-Length duplicado,
Upgrade, cuerpos grandes y tipos de formulario no previstos.

No reenvía cabeceras de identidad/forwarding del visitante. Usa Host local porque
InstitutionFilter rechaza Host externo y Forwarded/X-Forwarded-For.
No se ha eliminado ni modificado esa comprobación Java. Esto permite preparar el
transporte, pero el backend verá loopback: NO constituye identificación segura
del origen remoto y exige resolver el bloqueo descrito más abajo.

Cookies públicas EDUGESTION_PUBLIC, traducidas a JSESSIONID hacia el backend,
con Secure, HttpOnly, SameSite=Strict y Path=/WebEducativa. No reenvía la cookie
JSESSIONID local. Esta separación evita reutilización accidental, pero NO es
control suficiente para denegar el rol IT. Las cookies Secure requieren HTTPS
en navegador; las pruebas HTTP locales inspeccionan las cabeceras.
Preserva CSP, frame policy, nosniff y referrer policy; elimina identificación
GlassFish de cabeceras. Reescribe Location absoluto local como relativo, rechaza
destinos fuera de lista (incluidos IT), aplica no-store y noindex.
CSRF, PBKDF2, auditoría, revocación y bloqueo existentes no se modifican; no se
afirma haberlos probado integralmente ni autenticado roles.

Quick Tunnel independiente planificado en tunnel.plan.txt, todavía no ejecutado.
La versión instalada soporta --allowed-mail para PIN por correo. Recomendación:
lista explícita de compañeros; PIN de Cloudflare más login institucional. Falta
recibir esa lista antes de configurar Etapa B. No asumir que conocer URL restringe
el acceso, ni que el correo autenticado por Cloudflare equivale a un rol del sistema.

## Pruebas realizadas
Ejecutadas con permiso de red local del entorno de herramientas:
- Login institucional directo: HTTP 200; cookie actual sin Secure por HTTP local.
- Proxy temporal 18080: GET login 200; CSS institucional 200.
- Panel anónimo: 302/303 hacia login relativo permitido.
- 21 rutas adversarias/ajenas bloqueadas, incluidas las tres rutas IT.
- POST login 403 sin reenviarlo, Transfer-Encoding 400, tamaño excesivo 413.
- Cookie pública con atributos esperados, cabeceras sin GlassFish.
- Corrección y repetición exitosa del caso doble barra: BaseHTTPRequestHandler
  normaliza // al parsear, por lo que se compara también el target original.
- Sintaxis shell válida. Prueba final: OK.
El servidor temporal se cerró al terminar. No queda proxy ni túnel propio activo.
No se probaron logins por rol, escrituras, todos los recursos de pantallas
autenticadas, exportaciones ni conexión externa: corresponden a Etapa B.
La implementación es de preparación, sin garantía de resistencia a abuso público;
límites de concurrencia, tiempos y revisión HTTP adicional requieren validar antes
de exposición sostenida.

## Comandos desde la raíz del proyecto
Iniciar solo el proxy local (primer plano):
    sh infra/publicacion-institucional/control.sh proxy

Detener proxy:
    Ctrl-C en esa misma terminal.

Estado:
    sh infra/publicacion-institucional/control.sh status

Instrucciones de parada:
    sh infra/publicacion-institucional/control.sh stop

Repetir pruebas, con 18080 libre:
    /usr/bin/python3 -B infra/publicacion-institucional/verificar.py

Solicitar inicio público (intencionalmente rechazado en esta etapa):
    sh infra/publicacion-institucional/control.sh start

No hay comando funcional de publicación hasta resolver los bloqueos y autorizar
Etapa B. El plan de cloudflared no es un script ejecutable ni autorización.
El proceso futuro se mantendrá en primer plano; Ctrl-C detendrá solo ese túnel,
sin killall/pkill ni archivos PID que puedan apuntar a servicios ajenos.

## Cambios Java que requieren autorización previa
InstitutionServlet.doPost(login) llama a CoreService.autenticar sin distinguir
origen y luego crea sesión incluso para IT. Bloquear /it/* o su redirección no
impide esa autenticación, especialmente cuando se exige cambio de contraseña.
InstitutionFilter permite IT también en login/panel/clave/salir.

Se requiere diseñar una señal de proxy autenticada (por ejemplo secreto aleatorio
inyectado por el proxy y verificado en servidor, sin confiar en X-Forwarded-*),
rechazar autenticación IT antes de crear/actualizar una sesión remota y rechazar
sesiones IT en TODAS las solicitudes marcadas como remotas. Mantener IT local
disponible. Revisar la transacción de autenticación para evitar registrar éxito
o actualizar estado de acceso IT antes del rechazo. No implementar una lista de
nombres IT en el proxy ni consultar MySQL desde él.
Coordinar el cambio con la otra sesión, autorizarlo, probarlo y desplegarlo antes
de retirar el bloqueo POST y habilitar start. También verificar CSRF y sesiones
con HTTPS real, redirects, cambio obligatorio de clave y cierre de sesión.

## Etapa B pendiente de autorización expresa
Además del cambio anterior: finalizar correcciones y limpieza coordinada de datos,
lista de correos, pruebas negativas IT con credenciales expresamente autorizadas,
pruebas DIRECTOR/DOCENTE/ESTUDIANTE autorizadas y comprobación en otra conexión.
No se han limpiado datos ni creado cuentas. Sin enlace HTTPS hasta activar.

Quick Tunnels cambia de hostname al reiniciarse, carece de garantía de disponibilidad,
limita a 200 solicitudes simultáneas y no soporta SSE. Adecuado para una sesión
académica temporal, no para operación institucional permanente.
El Mac debe seguir encendido, despierto y con Internet; no se cambió su energía.
Una URL estable en Cloudflare normalmente requiere un túnel con nombre y un
hostname de un dominio que ya controles; si la universidad proporciona uno,
puede evitar una compra. No prometer una dirección estable gratuita de
trycloudflare.com. Otras opciones gratuitas requieren evaluar alojamiento y
compatibilidad Java/MySQL; no se instalaron ni contrataron.

GlassFish 4.1.1 está archivado; el túnel no corrige vulnerabilidades del contenedor.
No se determinó el proveedor/parche del Java 8 que ejecuta GlassFish: Java 8 por
sí solo no permite afirmar si está actualizado. Planificar evaluación de parches
y migración compatible en trabajo separado; no actualizar durante esta tarea.

Fuentes oficiales consultadas:
- https://developers.cloudflare.com/tunnel/get-started/quick-tunnels/
- https://developers.cloudflare.com/changelog/post/2026-10-02-protected-quick-tunnels/
- https://developers.cloudflare.com/tunnel/concepts/
- https://javaee.github.io/glassfish/download
- https://glassfish.org/

## Coordinación posterior — Fase 06
Por instrucción del usuario, Codex 1 incorporará el control Java de autenticación
remota IT en Fase 06. Esta sesión conserva la infraestructura y no modifica
fuentes, compila, despliega ni repite las pruebas satisfactorias de Etapa A.
El mecanismo acordado para implementar está especificado en
[CONTRATO-PROXY-FASE06.md](CONTRATO-PROXY-FASE06.md): cabecera con secreto compartido,
sobrescrita por el proxy y validada en Java, con rechazo de marcas inválidas y
política de roles aplicada antes de autenticar y en cada solicitud.
La inyección del token en el proxy también queda pendiente de integración:
el Java por sí solo no habilita una publicación segura.
Esperar finalización de Fase 06 y autorización expresa del usuario para Etapa B.
No se activó ningún proceso ni se generó enlace externo en esta actualización.

## Codex 1 — Control Java implementado y desplegado (ampliación Fase 06)

Backend institucional compilado y desplegado, con JSP precompiladas. TEST/DEMO no se actualizaron. No se activó túnel ni proxy y no se modificaron control.sh/proxy.py/configuraciones de esta sesión.

**Integración para Codex 2:** cargar `~/.config/edugestion/proxy.properties`, propiedad `EDUGESTION_PROXY_TOKEN`. Archivo creado con token aleatorio de 32 bytes en hexadecimal (64 caracteres), permisos 0600 en carpeta privada existente; no copiar su valor al informe, Git, argumentos, URLs ni logs. GlassFish lo lee directamente por solicitud, sin variables globales ni reinicio. Mantener el nombre y cabecera del contrato: `X-EduGestion-Proxy-Token`.

Origen validado en `OrigenSolicitud` después de la frontera local existente: sin marca=LOCAL; marca única hexadecimal coincidente=PUBLIC_PROXY; vacía, incorrecta, duplicada, ausente configuración o error de lectura=403. No se interpreta X-Forwarded-* como identidad. Se usa comparación constante y atributo interno `edugestion.origen`, conservado en forwards internos (filtro REQUEST).

InstitutionServlet pasa la clasificación validada al mismo CoreService de autenticación. PUBLIC_PROXY solo admite DIRECTOR/DOCENTE/ESTUDIANTE. IT y desconocidos entran en rechazo genérico antes de LOGIN_CORRECTO, limpiar intentos o establecer/rotar sesión autenticada. Las sesiones se vinculan en `origenAutenticado`; sesiones antiguas sin marca se consideran locales. En cada solicitud se revalida el rol vivo: IT público y cruces LOCAL/PUBLIC_PROXY reciben 403, también en login/clave/salir/aliases, antes del flujo obligatorio de contraseña. El rechazo no invalida una sesión IT local válida reutilizada desde el canal público; no se degrada a local.

Pruebas específicas: clasificación válida/ausente/incorrecta/vacía/duplicada y configuración incompleta; política de sesiones cruzadas/IT/rol desconocido; ocho combinaciones rol/canal sobre la rama real de CoreService con JDBC simulado, sin cuentas ni escrituras reales, comprobando ausencia de éxito/limpieza de intentos para IT remoto. HTTP real del backend: ausencia/válida 200 en GET login, vacía/incorrecta/duplicada/malformada 403. No se probaron credenciales humanas ni se crearon QA institucionales.

**Pendiente obligatorio de Codex 2:** descartar marcas del visitante e inyectar exactamente una marca propia en TODAS las peticiones, sin fallback sin token; impedir inicio si falta configuración. El proxy actual todavía no lo hace, por lo que debe conservar sus bloqueos de POST login/start. La ausencia de cabecera solo es segura si ningún tráfico del proxy puede omitirla. Verificar integración extremo a extremo, cookies/CSRF/roles con HTTPS y autorización Etapa B antes de habilitar acceso. Esta entrega no autoriza retirar bloqueos ni activar publicación.

La limpieza masiva de Fase 06 continúa pendiente de autorización y no se ejecutó. La ampliación de seguridad requirió compilación/despliegue adicional porque Fase 06 ya había sido entregada.

## Integración realizada por esta sesión

- proxy.py carga ~/.config/edugestion/proxy.properties sin imprimirlo. Exige archivo
  regular, propietario actual, modo 0600, sin enlace simbólico final y exactamente
  una propiedad EDUGESTION_PROXY_TOKEN con 64 caracteres hexadecimales.
- Arranque exige token y backend compatibles: GET con marca válida=200 y marca
  incorrecta=403. Si falla, no inicia. Relee el secreto por solicitud; error=503
  sin contactar backend. Nunca reintenta omitiendo la marca.
- Las cabeceras salientes se construyen desde cero: cualquier marca o alias del
  cliente, duplicados y cabeceras de forwarding se descartan; se inyecta exactamente
  una X-EduGestion-Proxy-Token legítima en cada GET/POST reenviado, incluidos assets.
- Token solo en memoria/configuración privada y transporte HTTP loopback hacia el
  backend; no se coloca en repositorio, registros, argumentos o respuestas.
  Los procesos locales autorizados siguen siendo parte de la frontera de confianza.
- Se habilitó POST login. Se mantienen cookies separadas, CSRF, lista de rutas,
  bloqueo /it/* y demás restricciones de Etapa A.
- Nuevo tunnel.py prepara activación expresa, correos individuales obligatorios,
  configuración temporal exclusiva y métricas 18081. No usa configuración del
  proyecto 3004 ni configura inicio automático. La configuración temporal se
  elimina al finalizar normalmente; una terminación forzada puede dejar un archivo
  vacío sin secretos. El enlace público se muestra en la terminal de cloudflared.

### Pruebas nuevas ejecutadas, sin repetir Etapa A
verificar-integracion.py pasó contra el backend desplegado:
1. Marca válida aceptada y marca incorrecta rechazada en backend.
2. Cliente envió marca falsa, duplicada con distinta capitalización, alias con
   guiones bajos y Forwarded: captura de salida confirma descarte y marca única
   legítima; GET institucional devuelve 200.
3. Token ausente en cuerpo y cabeceras de esa respuesta.
4. POST login con cookie pública y CSRF válidos, contraseña deliberadamente mayor
   de 128 caracteres: 401 en InstitutionServlet ANTES de CoreService/autenticar.
   No se enviaron credenciales ni se registraron intentos/auditoría de login.
5. Error de carga del token simulado: 503, sin fallback local.
6. Sintaxis shell y ayuda del lanzador verificadas. No se ejecutó activación.
El servidor temporal se cerró. Estas pruebas no sustituyen pruebas con cuentas.
No se repitieron los tests Java de Codex 1, ni se recompiló nada.

### Comandos vigentes desde la raíz
Proxy local en primer plano:
    sh infra/publicacion-institucional/control.sh proxy

Solo DESPUÉS de autorización expresa, correos confirmados y resolución de
pendientes, en otra terminal:
    sh infra/publicacion-institucional/control.sh start --autorizar-publicacion --allowed-mail compañero@universidad.edu

Repetir --allowed-mail por cada correo autorizado. El ejemplo no autoriza publicar.
El lanzador comprueba backend y proxy local; NO certifica por sí mismo las pruebas
humanas por rol ni la limpieza de datos. No ejecutar hasta autorización.

Estado:
    sh infra/publicacion-institucional/control.sh status

Parada efectiva: Ctrl-C en la terminal del túnel y Ctrl-C en la del proxy.
control.sh stop solo recuerda esas instrucciones y no envía señales.

Prueba de integración (ya realizada, no repetir sin cambios):
    /usr/bin/python3 -B infra/publicacion-institucional/verificar-integracion.py

Archivos añadidos: tunnel.py y verificar-integracion.py.
Archivos actualizados: proxy.py, control.sh, INFORME.md,
CONTRATO-PROXY-FASE06.md y tunnel.plan.txt.
No se inspeccionaron contraseñas ni sesiones del navegador.

## Codex 1 — Limpieza institucional autorizada completada

El titular autorizó expresamente el plan. Se verificaron cantidades y filas contra el respaldo restaurado existente; no se repitió la restauración. COMMIT confirmado: eliminadas 24 cuentas, 11 personas, 6 docentes, 5 estudiantes, 26 intentos y 138 eventos ajenos de auditoría. Se conserva exclusivamente el IT autorizado, activo y con contraseña intacta, roles/migraciones/grados/configuración esencial y 48 tablas. Se registró auditoría de esta operación. Un evento IT nuevo respecto al respaldo fue conservado. Sin cambios TEST/DEMO, código, compilación, despliegue ni túnel durante esta limpieza.

Se leyó la actualización de Codex 2 que acredita inyección/validación del token y pruebas de transporte. La restricción Java de autenticación/sesiones IT permanece desplegada en 2238a13. No se repitieron esas pruebas. Actualmente no existen usuarios DIRECTOR/DOCENTE/ESTUDIANTE en institucional: el titular deberá crear las cuentas legítimas desde IT local antes de las pruebas humanas/remotas por rol. Esta limpieza NO autoriza activar el túnel ni omitir los demás requisitos de Etapa B.

## Autorización de publicación inmediata — comprobaciones críticas pendientes
El usuario autorizó activar el túnel sin esperar limpieza ni cuentas definitivas,
condicionado a comprobar rechazo de autenticación IT, imposibilidad de reutilizar
sesión IT local y aptitud de datos/cuentas. Las pruebas funcionales completas de
los otros roles se posponen. La autorización de exposición está concedida; el
bloqueo actual es de validación, no de falta de permiso para publicar.

Se leyó la entrega actualizada de Codex 1: limpieza institucional completada y solo
IT autorizado activo. Esa es evidencia documental previa, no una nueva consulta
ni certificación del estado actual de MySQL. No se inspeccionaron datos personales
ni hashes y no se puede certificar fortaleza de una contraseña humana solo por
estar almacenada con PBKDF2.

No hay credenciales ni sesión IT local disponibles para esta sesión; el usuario
había indicado dejar pendiente la validación con cuentas reales. No se inventaron
cuentas ni se extrajeron sesiones del navegador. Por ello no se puede afirmar que
se ejecutaron las dos comprobaciones humanas críticas solicitadas. El código y
los tests de Codex 1 son evidencia previa, no una prueba real nueva con sesión IT.
Además, autenticar mediante CoreService registra intentos/auditoría en MySQL;
no es una operación de solo lectura y no se ejecutó bajo la restricción vigente
de no modificar base de datos. No se probaron contraseñas ni posibles claves
predeterminadas contra la cuenta activa.

Resultado: activación retenida por comprobaciones críticas no verificables con
los medios disponibles y las restricciones vigentes. No se inició cloudflared,
proxy ni proceso persistente, ni se generó URL. No se repitieron pruebas anteriores,
compilaciones, despliegues o cambios de cuentas. Túnel 3004 intacto.
La infraestructura y el comando de activación permanecen preparados. Para cerrar
el bloqueo se necesitan evidencias de las pruebas IT con una sesión autorizada y
un criterio verificable sobre la credencial activa; cualquier autenticación real
requiere admitir sus escrituras normales de seguridad, sin modificar cuentas.

## Comprobaciones IT con intervención personal del titular
Autorización expresa vigente para publicación y escrituras normales de seguridad
(intentos/autenticación/auditoría), sin SQL directo, cambios de cuentas ni despliegue.
Proxy local iniciado en 127.0.0.1:18080, sesión de proceso de esta herramienta 71405.

Prueba nueva con sesión IT real ya abierta en Chrome: receptor temporal exclusivo
127.0.0.1:18082, ruta /WebEducativa/verificar-sesion-it. Recibió automáticamente
la cookie local del navegador (cookies no se separan por puerto), únicamente en
memoria y sin logs. Confirmó IT local en /institucional/it/panel=200; presentó la
misma sesión como EDUGESTION_PUBLIC al proxy en /institucional/login=403; confirmó
que el acceso IT local conservaba 200. No se expuso ni almacenó el identificador
de sesión y no se modificaron cuentas. Receptor temporal detenido al terminar.

Pendiente de interacción del titular: introducir personalmente las credenciales IT
en el login del proxy; no se leen ni se registran contraseñas por esta sesión.
El túnel aún no se activó mientras se espera el resultado de esa comprobación.

## Publicación temporal activada — 2 de diciembre de 2026
El titular confirmó que usó personalmente las mismas credenciales IT válidas:
acceso directo permitido y login por proxy rechazado. Se consultaron SOLO SELECT
en una transacción READ ONLY, con ROLLBACK, usando TLS y configuración privada.
Se correlacionaron eventos mediante el digest del usuario sin imprimir usuario,
digest, contraseña ni token: 154/158 LOGIN_RECHAZADO para IT; 156/159 LOGIN_CORRECTO
para IT. Se confirmó una sola cuenta activa, rol IT. La fecha convertida de una
consulta inicial no se usa como evidencia porque la zona de sesión no se fijó;
la correlación se basa en IDs. No hubo escrituras SQL directas.

Límite de evidencia: el motivo de auditoría es genérico (Credenciales no válidas),
no distingue credencial incorrecta de rol excluido. La atribución al control IT
combina el test humano con credenciales confirmadas, la correlación con el rol,
la política desplegada por Codex 1 y la prueba real de aislamiento de sesión 403.
No se afirma que el evento contenga una causa específica de rol.

Cloudflare Tunnel propio activo hacia http://127.0.0.1:18080:
https://sat-mines-reprints-epic.trycloudflare.com/WebEducativa/institucional/login
Inicio aproximado 16:52 America/Lima. PID túnel 48431; proxy 47219 (instantánea).
Métricas 127.0.0.1:18081; sesiones de herramienta: túnel 6192, proxy 71405.
Quick Tunnel protegido con PIN, destinatario exclusivo el correo IT del titular.
No habilita autenticación IT en EduGestión: el PIN solo permite llegar al login.
Los compañeros aún no están habilitados en la lista de correos Cloudflare.

La revisión automática rechazó permitir todo *@utp.edu.pe por exceder a los
compañeros autorizados. No se modificó el lanzador para comodines; se activó la
alternativa más restringida, solo titular. Añadir compañeros requerirá sus correos
concretos y reiniciar el túnel con --allowed-mail por cada uno; cambiará la URL.

Verificación HTTPS sin credenciales: HTTP 302 a la barrera Cloudflare Access,
verificación TLS=0 (certificado válido), conexión de túnel registrada en bog04.
Pendiente completar PIN personalmente para confirmar pantalla institucional a
través de Cloudflare; no se presenta el 302 como login institucional HTTP 200.
Sin recompilación, despliegue, cambio de contraseñas/cuentas o intervención 3004.

Parada efectiva desde la raíz:
    sh infra/publicacion-institucional/control.sh stop

stop.py identifica los procesos en puertos exclusivos y verifica su comando
antes de SIGTERM. No usa killall/pkill ni PID persistente. También se pueden
interrumpir sus terminales con Ctrl-C. No se ejecutó stop durante la entrega.
La disponibilidad depende de que el Mac siga despierto y conectado; sin autoinicio.

## Incidencia PIN y coordinación de acceso remoto de cuatro roles
El usuario informa que el PIN no llega al correo institucional ni a spam. Solicita
permitir posteriormente IT remoto (Codex 1 lo implementa), manteniendo protección
adicional, sin Java/compilación/despliegue/SQL desde esta sesión.

Diagnóstico acotado: cloudflared sigue activo; sus comprobaciones registradas de
DNS/QUIC/TCP/API pasan y no hay trazas de entrega SMTP por destinatario en su salida.
La lista configurada tiene exclusivamente el correo institucional del titular.
No hay acceso a logs del gateway universitario ni al servicio emisor de Cloudflare:
NO se puede atribuir concluyentemente el fallo a filtrado de la universidad.
Cloudflare documenta dos causas: dirección fuera de política (el formulario aun
así anuncia envío) y supresión por fallos previos; también bloqueo/limitación del
gateway. Remitente documentado noreply@notify.cloudflare.com, dominio notify.cloudflare.com.
No se cambiaron filtros ni se solicitaron permisos de correo.

Solución inmediata preferida: probar una lista explícita de correos personales
proporcionada/autorizada por el titular, sin inferir direcciones observadas en otras
apps. Solicitud de lista enviada; todavía no recibida. No usar comodines.
Cambiar --allowed-mail exige detener e iniciar Quick Tunnel; Cloudflare documenta
que cambia el hostname. Por ello se conserva el túnel y enlace actuales mientras
no exista lista o alternativa lista. No prometer conservar la URL tras ese cambio.

Alternativa gratuita sin correo propuesta (NO implementada ni activada aún):
autenticación HTTP Basic individual en el proxy, exclusivamente sobre el HTTPS
público de Cloudflare, además del login institucional. Secreto aleatorio distinto
por integrante y del token proxy/contraseña institucional; guardar solo derivado
PBKDF2 con sal en archivo privado fuera del repositorio, permisos 0600. Verificación
constante, límites de intentos/concurrencia, revocación individual y sin logs de
Authorization/credenciales; nunca reenviar Authorization al backend. Exigir el
control en TODAS las rutas incluidas assets, sin bypass por forwarding/Host.
Es una credencial adicional, NO MFA ni identidad criptográficamente vinculada al
usuario institucional. Compartirla por canal privado autorizado, nunca por informe,
Git, URL o logs. No usar una clave común para todos. Requiere implementación y
pruebas específicas antes de retirar PIN. El HTTP loopback del proxy debe seguir
privado; no introducir estas credenciales por enlaces HTTP de red externa.
Cambiar el Quick Tunnel protegido a otro sin PIN también cambiaría URL: no existe
cambio documentado en caliente para este túnel anónimo. No se ha quitado el PIN.

Para Codex 1: mantener clasificación autenticada del proxy, CSRF/roles y separación
LOCAL/PUBLIC_PROXY. Aunque Java permita IT remoto, esta sesión mantendrá /it/*
fuera de la lista del proxy hasta comprobar la nueva protección y recibir entrega
del backend. No asumir que permitir IT en Java habilita el proxy. Coordinar aquí
la entrega y test específico, sin repetir suites anteriores. El aislamiento de
sesiones entre canales debe mantenerse aunque se autoricen los cuatro roles.

Fuentes oficiales:
https://developers.cloudflare.com/cloudflare-one/troubleshooting/access/
https://developers.cloudflare.com/cloudflare-one/integrations/identity-providers/one-time-pin/
https://developers.cloudflare.com/tunnel/get-started/quick-tunnels/

## Requerimiento vigente — sin correos ni PIN externos
El usuario aclara que nombres de usuario institucionales no son necesariamente
correos. Los cuatro roles deben usar un mismo HTTPS, cuentas y revocación solo en
EduGestión, con protección adicional IT sin email. Quedan sustituidas las propuestas
de correos personales y cuentas HTTP Basic paralelas en el proxy. No se solicitarán
más direcciones ni se configurará una lista adicional de usuarios externos.

Contrato para Codex 1: [COORDINACION-IT-SIN-CORREO.md](COORDINACION-IT-SIN-CORREO.md).
Se propone contraseña institucional + TOTP para IT remoto dentro de EduGestión,
con alta/recuperación/revocación centralizadas, sin correo ni cuenta Cloudflare.
Las rutas y almacenamiento deben entregarse por Codex 1; no se cambió aplicación
ni base de datos desde esta sesión. La fuente revisada aún excluye IT remoto y no
hay una entrega nueva de factor adicional en este informe. No habilitar solo el rol
sin dicha protección. Mantener aislamiento entre sesiones locales y públicas.

Se preparó modo de arranque futuro:
    sh infra/publicacion-institucional/control.sh start --autorizar-publicacion --sin-pin

No se ejecutó publicación con ese modo: la comprobación nueva del propio bloqueo
terminó correctamente con mensaje 'Sin PIN bloqueado'. Exige recibo privado 0600
~/.config/edugestion/publicacion-sin-pin.json con it_mfa_integration_verified=true
y backend_commit documentado. El recibo NO existe y solo debe generarse tras la
validación real del flujo IT entregado; es una condición operativa del lanzador,
no un control de autenticación ni prueba automática del backend desplegado.

El proceso activo conserva su configuración anterior y no fue reiniciado; no se
retiró el PIN ni se abrió /it/*. Para cambiar a sin PIN será necesario sustituir
únicamente el Quick Tunnel institucional y obtener un nuevo hostname. El usuario
ya autorizó ese cambio una vez resuelta la protección IT. No se necesita repetir
las pruebas previas ajenas al flujo modificado. Pendiente entrega de Codex 1 y
prueba de integración acotada con el titular. Sin compilación/despliegue/SQL aquí.

## Codex 1 — Cambio de requerimiento: acceso remoto IT autorizado (02/12/2026)
**Esta sección sustituye el bloqueo IT descrito antes.** El titular solicita permitir autenticación y sesiones IT por el proxy autorizado, igual que los otros tres roles. Java conserva X-EduGestion-Proxy-Token, clasificación estricta y separación de sesiones LOCAL/PUBLIC_PROXY; IT conserva exclusivamente sus permisos existentes. No se modifica MySQL ni credenciales. Los nombres de usuario NO necesitan ser correos: admin01/director01/docente01/estudiante01 ya son válidos; no introducir validación de correo ni depender de PIN por correo.
**Acción de Codex 2:** actualizar su lista explícita para /institucional/it/panel, /institucional/it/usuarios y /institucional/it/auditoria y el CSS IT requerido; conservar métodos, cookies, CSRF, reescritura de redirecciones y token inyectado en todas las peticiones. No ampliar a todo 8080 ni a administración GlassFish. No permitir cruce de sesiones locales/públicas.
**Protección adicional solicitada, pendiente:** preparar una lista de integrantes mediante certificados de cliente individuales/mTLS en la entrada HTTPS, o VPN con claves individuales revocables si el túnel temporal no admite ese control. Ninguno requiere correos ni cambios de usuarios institucionales. No sustituirlo por cabeceras manipulables, conocer el enlace ni una lista de nombres enviada por el cliente. Si se mantiene un enlace público de túnel, acordar un mecanismo previo de acceso por integrante sin correo antes de exponer IT; no afirmar que esta defensa está implementada. No iniciar túnel desde Codex 1. Esta sesión no modifica archivos ejecutables/configuración/procesos de Codex 2.

## Integración TOTP desplegada 792163b — validación en curso
El titular confirma TOTP vinculado. Se leyó el cambio desplegado y se añadieron
SOLO /institucional/mfa, /institucional/it/panel, /institucional/it/usuarios,
/institucional/it/auditoria y /assets/css/it.css a las listas existentes del proxy.
Proxy reiniciado exclusivamente, sesión herramienta 13103; túnel con PIN conservado
mientras se valida. Backend no recompilado/redesplegado por esta sesión.
Se confirmó en código que IT con contraseña válida pasa a sesión pendiente sin
cuentaReal, con caducidad y redirección forzosa a MFA; el éxito TOTP establece sesión
IT y stamp del factor. No se inspeccionaron semillas/recuperación ni configuración
privada MFA. Se solicitó al titular introducir personalmente contraseña y TOTP
por etapas para confirmar el flujo real del proxy. No se espera el enrolamiento
remoto de otros IT. Solo se habilitará sin PIN tras esa validación crítica.

## Incidente de login previo a TOTP — evidencia para Codex 1
Consulta puntual READ ONLY, sin intentar contraseñas ni alterar cuentas:
- Último evento 172, 2026-12-02 17:23:34.535430 (sesión MySQL SYSTEM/local),
  LOGIN_RECHAZADO correlacionado con IT id 25 mediante digest sin mostrarlo.
- IT 25 activo, auth_version=0, fallos=1, bloqueado_hasta=NULL, bloqueo_vigente=0.
  IT 30 también activo, sin fallos ni bloqueo; no se usaron sus credenciales.
- Evento 170 LOGIN_CORRECTO IT a 17:21:49; logout 171 a 17:21:55.
- GlassFish real puerto 8080 PID 63828; dominio domain1 de instalación existente.
  Log: WebEducativa desplegado correctamente a 17:22:47, antes del rechazo.
- Lectura javap de CLASES DESPLEGADAS (no compilación): OrigenSolicitud.rolPermitido
  incluye IT/DIRECTOR/DOCENTE/ESTUDIANTE sin excluir canal remoto. InstitutionServlet
  invoca autenticar con origen y contiene MfaServlet.pending y /institucional/mfa.
- Proxy activo PID 52170 (sesión herramienta 13103) apunta exclusivamente a
  127.0.0.1:8080/WebEducativa, marca privada obligatoria, rutas IT/MFA actualizadas.

Conclusión sustentada: fallo anterior a MFA; sin bloqueo ni cuenta inactiva y sin
la antigua exclusión IT en las clases desplegadas. Con la rama de autenticación
actual, el evento es compatible con verificación de contraseña fallida (o
inconsistencia de cuenta al consultar); no se dispone de la contraseña enviada
ni se la capturará para distinguir valores introducidos/autocompletado. El evento
por sí solo NO contiene causa detallada y no autoriza afirmar un error humano.
No se detectó evidencia que justifique recompilar o desplegar desde infraestructura.

Se solicitó una única entrada personal adicional sin autocompletar para aislar
el flujo. Si persiste con credenciales confirmadas, Codex 1 deberá comparar la
rama real cargada de CoreService/IdentityDao/Passwords y normalización de parámetros,
sin guardar credenciales, restablecer cuenta o desactivar MFA. No modificar
proxy/token ni retirar TOTP para resolver el rechazo. Se mantiene el túnel con
PIN hasta validar contraseña -> desafío obligatorio -> TOTP -> panel IT.

## Estado vigente: publicación sin PIN operativa — 02/12/2026 17:28 Lima
El titular confirmó entrada satisfactoria al panel IT mediante proxy 18080 con su
contraseña y TOTP, introducidos personalmente. No se repitió el login ni se
capturaron secretos. Se registró recibo privado 0600 fuera del repositorio en
~/.config/edugestion/publicacion-sin-pin.json para la integración 792163b.
Se detuvo solo el Quick Tunnel anterior con PIN (sesión 6192). Proxy existente
18080 conservado. Nuevo túnel sin --allowed-mail, sesión herramienta 2253:

https://saskatchewan-promoting-twiki-dream.trycloudflare.com/WebEducativa/institucional/login

Comprobación nueva de publicación: HTTP 200 directo en ese URL, certificado TLS
validado por almacén del sistema, formulario institucional con usuario/password,
sin redirección a Cloudflare Access; cookie EDUGESTION_PUBLIC Secure/HttpOnly.
No se presenta esto como otro login IT por Internet: ese login fue validado por
el titular en el proxy y el transporte HTTPS se comprobó separadamente sin cuentas.
Los cuatro roles usan este mismo enlace; IT requiere TOTP del backend. El enlace
ya no restringe visitantes por correo: la autorización corresponde a EduGestión.
Otros IT sin factor vinculado no obtienen acceso administrativo; el enrolamiento
remoto de nuevos IT sigue siendo trabajo independiente de Codex 1.

Parada desde la raíz (solo túnel/proxy propios):
    sh infra/publicacion-institucional/control.sh stop

Reinicio futuro, primero proxy y después túnel en terminales separadas:
    sh infra/publicacion-institucional/control.sh proxy
    sh infra/publicacion-institucional/control.sh start --autorizar-publicacion --sin-pin

La dirección cambia al reiniciar el Quick Tunnel. Sin inicio automático; Mac
despierto y conectado necesario. Sin compilación, despliegue, SQL directo o cambios
de contraseña/TOTP. No se tocó el túnel 3004, TEST, DEMO ni servicios administrativos.
