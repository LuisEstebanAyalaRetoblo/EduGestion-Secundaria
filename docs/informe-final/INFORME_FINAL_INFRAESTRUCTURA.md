# Complemento del informe final: infraestructura, seguridad y publicación remota de EduGestión Secundaria

**Fecha de corte documental:** 2 de diciembre de 2026.  
**Ámbito:** entorno institucional y acceso remoto temporal.  
**Criterio de integración:** títulos, tablas y figuras poseen numeración provisional, correlativa dentro de este complemento. La numeración definitiva, tipografía, interlineado y ubicación de notas se ajustarán en Google Docs al informe general y a APA 7.ª edición.

## 1. Propósito y delimitación

Este documento describe la infraestructura de ejecución, las fronteras de seguridad y la publicación remota implementadas durante el último avance. Complementa la documentación de la aplicación; no reproduce su arquitectura MVC, modelo de datos, funcionalidades, reglas de negocio ni pruebas académicas por rol.

La elaboración utiliza código, scripts e informes existentes. No se ejecutaron nuevas pruebas, consultas a servicios operativos, compilaciones, despliegues o cambios de configuración para producir estos archivos. Por tanto, las afirmaciones de funcionamiento corresponden a las evidencias fechadas del avance, no a una nueva certificación de disponibilidad.

El estado final documentado es un Quick Tunnel de Cloudflare sin PIN por correo, dirigido a un proxy restringido en el Mac servidor. Los cuatro roles utilizan el mismo enlace y las cuentas se administran en EduGestión. IT remoto exige contraseña y TOTP. El acceso IT con ambos factores fue confirmado personalmente por el titular mediante el proxy; el acceso público al formulario fue comprobado separadamente por HTTPS. El inventario de evidencias identifica los límites de cada comprobación (EduGestión Secundaria, 2026a).

## 2. Infraestructura y tecnologías de ejecución

### 2.1. Componentes y responsabilidades

**Tabla 1**  
*Componentes de la infraestructura documentada*

| Componente | Tecnología o versión registrada | Responsabilidad |
|---|---|---|
| Equipo de ejecución | macOS, Apple Silicon | Aloja servicios y procesos de publicación temporal. |
| Máquina virtual | Java 8, distribución Azul Zulu | Ejecuta el servidor y la aplicación Java EE. El nivel exacto de parche no se certificó en el diagnóstico. |
| Contenedor | GlassFish 4.1.1; Java EE 7 y Servlet 3.1 | Atiende el contexto institucional; conserva la administración en acceso local. |
| Persistencia | MySQL 8.4 y JDBC | Mantiene los datos institucionales con conexión local y TLS verificado por CA. |
| Construcción | Apache Ant, `build-vscode.xml` | Produce el artefacto WAR; se distingue del proceso de publicación del túnel. |
| Proxy inverso | Python 3, biblioteca estándar | Restringe rutas, identifica el canal público y adapta cookies y redirecciones. |
| Conector externo | `cloudflared` 2026.10.5 | Establece un túnel saliente hacia Cloudflare y proporciona una dirección HTTPS temporal. |
| Control de versiones | Git; repositorio en GitHub | Conserva fuentes y documentación. Publicar el servicio no implica realizar un push. |

*Nota.* Elaboración propia a partir de los registros de publicación y de la guía de instalación. Las versiones describen el entorno registrado y no una recomendación de versiones permanentes. Fuente: EduGestión Secundaria (2026a, 2026b).

### 2.2. Puertos y alcance de escucha

**Tabla 2**  
*Puertos internos y frontera de exposición*

| Puerto TCP | Servicio | Alcance registrado | Publicación |
|---|---|---|---|
| 18080 | Proxy institucional | `127.0.0.1` | Único origen HTTP del túnel institucional. |
| 18081 | Métricas del conector | `127.0.0.1` | No se publica mediante el túnel. |
| 8080 | GlassFish HTTP | `127.0.0.1` | El proxy solo reenvía rutas institucionales autorizadas. |
| 8181 | Listener HTTPS de GlassFish | `127.0.0.1` | No utilizado como origen del túnel documentado. |
| 4848 | Administración de GlassFish | `127.0.0.1` | Excluida del acceso externo. |
| 3700 | Servicio interno de GlassFish | `127.0.0.1` | Excluido del acceso externo. |
| 3306 | MySQL | `127.0.0.1` | Sin publicación ni acceso directo de usuarios remotos. |

*Nota.* Elaboración propia a partir del diagnóstico registrado. No se abrieron puertos del router. El túnel preexistente de otro proyecto, con origen en el puerto 3004, permaneció independiente y no se detuvo ni modificó. Fuente: EduGestión Secundaria (2026a).

## 3. Separación de ambientes

**Tabla 3**  
*Separación operativa de los ambientes*

| Ambiente | Identificación | Tratamiento en la publicación |
|---|---|---|
| Institucional | Contexto `/WebEducativa`; catálogo `educagestion`; configuración privada institucional | Único ambiente alcanzable por las rutas autorizadas del proxy. |
| TEST | Contexto `/WebEducativaTest`; catálogo `educagestion_test`; configuración privada independiente | Excluido del túnel. Sus cuentas, despliegue y datos no se actualizaron durante la preparación de infraestructura. |
| DEMO | Vistas y recursos de simulación; escenario sin persistencia institucional | Sus rutas no se publican. Algunos recursos estáticos compartidos, como `demo.css`, son necesarios para las vistas institucionales y están expresamente permitidos. |

*Nota.* La separación se establece mediante contextos, configuraciones y listas de rutas; no representa tres máquinas o redes físicamente independientes. El nombre de un recurso compartido no determina el ambiente que se publica. Fuente: código de configuración y registros del proyecto.

## 4. Proxy inverso, túnel y comunicación segura

### 4.1. Topología de infraestructura

**Figura 1**  
*Fronteras de comunicación de la publicación institucional*

```mermaid
flowchart TB
    U["Navegador remoto<br/>Cuatro roles"] -->|"HTTPS público"| CF["Borde de Cloudflare<br/>Certificado HTTPS"]
    CF <-->|"Túnel cifrado<br/>Conexión iniciada desde el Mac"| T
    subgraph MAC["Mac servidor: servicios internos en loopback"]
        T["cloudflared<br/>Quick Tunnel institucional"] -->|"HTTP 127.0.0.1:18080"| P["Proxy inverso Python<br/>Lista cerrada de rutas"]
        P -->|"HTTP 127.0.0.1:8080<br/>Marca privada obligatoria"| A["GlassFish / WebEducativa<br/>Autenticación, TOTP y sesiones"]
        A -->|"JDBC con TLS y validación CA"| DB["MySQL 8.4<br/>127.0.0.1:3306"]
        A --> MFA["Almacén MFA cifrado<br/>Fuera del WAR y del repositorio"]
        CFG["Configuración privada<br/>Fuera del repositorio"] -.-> P
        CFG -.-> A
        INT["Administración GlassFish<br/>TEST y rutas DEMO<br/>Sin rutas públicas autorizadas"]
    end
    classDef external fill:#EAF0F6,stroke:#36546D,color:#172B3A;
    classDef internal fill:#F6F7F8,stroke:#536471,color:#172B3A;
    class U,CF external;
    class T,P,A,DB,MFA,CFG,INT internal;
```

*Nota.* Elaboración propia, adaptada del componente de ejecución de `docs/diagramas/diagrama-arquitectura.mmd` y de los scripts de publicación. Se omiten las capas MVC para evitar duplicación con el informe de aplicación. El nodo de servicios excluidos expresa ausencia de rutas publicadas, no una red física adicional. Cloudflare termina el HTTPS público; los dos saltos HTTP de origen están confinados a loopback. Fuente: EduGestión Secundaria (2026a).

### 4.2. Restricciones del proxy

El proxy no publica indiscriminadamente el puerto 8080. Compara literalmente el contexto y la ruta contra una lista de destinos institucionales, incluidos los tres accesos IT, el endpoint MFA y sus recursos estáticos necesarios. Rechaza rutas de otros contextos, escapes porcentuales, segmentos de recorrido, parámetros de ruta, consultas y variantes no canónicas. La comparación del destino original evita que la normalización inicial de dobles barras del servidor Python altere la decisión de acceso.

Solo se reenvían GET y POST permitidos. Se controlan tamaño y tipo de cuerpo, duplicidad de `Content-Length`, codificación de transferencia y solicitudes de actualización de protocolo. Las cabeceras salientes se construyen desde cero: el visitante no puede imponer `Host`, `Forwarded`, `X-Forwarded-*` ni una marca de proxy legítima. Las redirecciones quedan limitadas a destinos autorizados; las direcciones absolutas locales admitidas se convierten en relativas.

### 4.3. Identificación autenticada del canal

El proxy carga un token privado de configuración externa e inyecta exactamente una cabecera `X-EduGestion-Proxy-Token` en cada petición reenviada. La lectura exige un archivo regular del propietario, permisos 0600 y formato válido. Una configuración inválida impide el arranque o produce rechazo, sin reintentar omitiendo la marca.

Java verifica unicidad, formato y coincidencia del token mediante comparación constante. La clasificación resultante distingue `LOCAL` y `PUBLIC_PROXY`, incluso en forwards internos. Una marca inválida no se interpreta como tráfico local. La ausencia de marca solo identifica el canal local porque el proxy legítimo nunca debe omitirla.

Este token autentica el transporte entre procesos; no es un factor de usuario, no concede permisos y no sustituye TOTP. La frontera confía en el sistema operativo y en los procesos autorizados del Mac. No protege frente a un atacante que controle ese mismo usuario local.

### 4.4. HTTPS, cookies y servicios internos

El navegador se comunica por HTTPS con Cloudflare; el conector mantiene el transporte cifrado hacia su red. No se afirma que exista TLS directo de extremo a extremo hasta GlassFish: el conector y el proxy utilizan HTTP de loopback. Por separado, JDBC exige TLS con validación de CA para MySQL.

La sesión pública se presenta como `EDUGESTION_PUBLIC`, con `Secure`, `HttpOnly`, `SameSite=Strict` y ámbito `/WebEducativa`; el proxy la traduce a `JSESSIONID` para el backend. No reenvía automáticamente la cookie local homónima. Se conservan CSP, prohibición de marcos, política de referencia y prevención de interpretación MIME; las respuestas institucionales utilizan restricciones de caché. La cookie separada complementa la validación de canal en Java, pero no la reemplaza.

## 5. Controles de autenticación y seguridad de sesiones

### 5.1. Contraseñas y control de acceso

EduGestión acepta nombres de usuario que no tienen que ser direcciones de correo. Contraseñas y cuentas se administran en la aplicación; no se requiere registro en Cloudflare. `Passwords.java` utiliza PBKDF2-HMAC-SHA256, 600 000 iteraciones, sal aleatoria de 16 bytes y derivación de 256 bits. La verificación usa comparación constante y valida los parámetros del formato almacenado. Estos valores describen la implementación; no certifican la fortaleza de una contraseña humana concreta.

La autenticación limita intentos y aplica bloqueo temporal. Las decisiones de autorización se verifican en servidor. Las consultas de identidad y auditoría utilizan parámetros preparados. Estos mecanismos se mencionan como fronteras de seguridad, sin reproducir las reglas funcionales de cada rol.

### 5.2. TOTP obligatorio para IT remoto

TOTP utiliza un secreto compartido y el tiempo para producir códigos efímeros (M’Raihi et al., 2011). La implementación del proyecto emplea SHA-1, secreto aleatorio de 160 bits, seis dígitos e intervalos de 30 segundos, con tolerancia de un intervalo a cada lado. Se conserva el último intervalo consumido para evitar reutilización; el acceso al almacén se serializa mediante mutex y bloqueo de archivo. Cinco fallos bloquean el factor durante 15 minutos.

Una contraseña IT válida por el canal remoto crea una sesión pendiente, sin identidad administrativa completa, durante cinco minutos. Solo después de verificar el factor se concede la sesión autorizada. Se rotan identificador y CSRF. En solicitudes posteriores se comprueban cuenta vigente, canal y revisión del factor.

**Figura 2**  
*Proceso de autenticación remota IT y enrolamiento inicial autorizado*

```mermaid
flowchart TB
    A["Login institucional<br/>Mismo enlace HTTPS"] --> B{"¿Contraseña y cuenta válidas?"}
    B -->|"No"| R["Rechazo genérico<br/>Control de intentos y auditoría"]
    B -->|"Sí"| C{"¿Rol IT por canal remoto?"}
    C -->|"No"| S["Sesión autorizada<br/>Según permisos existentes"]
    C -->|"Sí"| D["Sesión pendiente: cinco minutos<br/>Sin acceso administrativo"]
    D --> E{"¿Factor vinculado?"}
    E -->|"Sí"| F["Introducir TOTP personalmente"]
    E -->|"No"| G{"¿Autorización individual<br/>de alta inicial válida?"}
    G -->|"No"| H["Denegar privilegios<br/>Solicitar autorización a IT"]
    G -->|"Sí"| I["Canje de un uso<br/>Cambiar clave temporal si corresponde"]
    I --> J["Vincular y confirmar autenticador<br/>Dentro del plazo del canje"]
    J --> K{"¿Confirmación válida?"}
    F --> K
    K -->|"No"| L["Sin privilegios<br/>Límites de intentos y caducidad"]
    K -->|"Sí"| M["Rotar sesión y CSRF<br/>Registrar validación sin secretos"]
    M --> N["Panel IT autorizado<br/>Revalidación en cada solicitud"]
    classDef process fill:#F6F7F8,stroke:#536471,color:#172B3A;
    classDef decision fill:#EAF0F6,stroke:#36546D,color:#172B3A;
    class A,R,S,D,F,H,I,J,L,M,N process;
    class B,C,E,G,K decision;
```

*Nota.* Elaboración propia a partir de los controles MFA y de la ampliación de enrolamiento remoto documentada por el proyecto. La figura representa comportamiento implementado; no implica que todas las ramas hayan sido recorridas por personas en el enlace público. TOTP no reemplaza contraseña, CSRF, permisos ni revocación. Fuentes: EduGestión Secundaria (2026c) y M’Raihi et al. (2011).

### 5.3. Enrolamiento, recuperación y almacenamiento del factor

El alta local exige IT autenticado, contraseña actual y confirmación del autenticador. La ampliación posterior permite que un IT plenamente autenticado emita una autorización individual para una cuenta IT activa sin factor previo: se liga a ID y versión, vence en 15 minutos y se muestra una sola vez. El destinatario la canjea por una autorización de sesión de cinco minutos; debe cambiar su contraseña temporal, si corresponde, antes de confirmar el factor. Una nueva autorización invalida la anterior. No se entregan privilegios durante el proceso.

La recuperación de un factor previo continúa siendo local y exige contraseña más código de recuperación de un uso. No existe recuperación remota basada únicamente en contraseña. Las autorizaciones de alta se entregan privadamente y separadas de la contraseña; nunca se colocan en URL, documentación o auditoría.

Los factores se conservan fuera de MySQL, del WAR y de Git, en un directorio privado con permisos 0700 y archivos 0600. Se cifran con AES-GCM, clave maestra AES-128, nonce aleatorio y asociación al identificador de cuenta. Los códigos de recuperación y autorizaciones se almacenan como derivados, no como valores utilizables en texto plano. La clave maestra y los factores requieren respaldo conjunto. El cifrado no protege frente al control completo del usuario del sistema operativo (EduGestión Secundaria, 2026c, 2026d).

### 5.4. Sesiones, CSRF y auditoría

Las sesiones se vinculan al canal local o público y se revalidan contra cuenta, estado y versión. Una sesión local no se convierte en remota por presentar su cookie al proxy. La configuración utiliza seguimiento por cookies y caducidad de sesión de 20 minutos; el pendiente MFA tiene su plazo independiente, menor.

Los POST institucionales exigen el token CSRF de sesión con comparación constante. La rotación tras cambios de autenticación limita la reutilización de formularios anteriores. La auditoría registra operaciones y resultados sin contraseñas, semillas, códigos o valores de transporte. Un evento de validación no demuestra por sí solo que se haya creado una sesión: un fallo posterior de almacenamiento puede denegar el acceso.

## 6. Procedimientos de operación, despliegue y reversión

### 6.1. Publicación temporal

Los siguientes comandos son procedimientos documentados; **no se ejecutaron para elaborar este complemento**. Desde la raíz del proyecto, se inicia el proxy y luego el túnel en terminales independientes:

```sh
sh infra/publicacion-institucional/control.sh proxy
sh infra/publicacion-institucional/control.sh start --autorizar-publicacion --sin-pin
```

El lanzador exige configuración privada válida, comprobación de contrato con el backend y recibo privado de validación integrada IT/TOTP. Ese recibo es una guardia operativa; no constituye un factor de usuario ni una certificación automática de la versión desplegada. El proceso utiliza una configuración temporal exclusiva y no reutiliza la del túnel de otro proyecto.

Para consultar el estado y detener exclusivamente la publicación propia:

```sh
sh infra/publicacion-institucional/control.sh status
sh infra/publicacion-institucional/control.sh stop
```

`stop.py` identifica los procesos de los puertos exclusivos, verifica su comando y envía terminación; evita señales indiscriminadas. La parada incluye proxy y túnel, sin detener GlassFish o MySQL. El enlace vigente se obtiene en la salida del conector; no existe inicio automático ni promesa de disponibilidad continua.

### 6.2. Despliegue institucional

Publicar el túnel y desplegar el WAR son operaciones distintas. La guía existente establece construcción mediante Ant y carga administrativa local del artefacto:

```sh
ant -f build-vscode.xml verify war
"$GLASSFISH_HOME/bin/asadmin" deploy --upload=true --force=true \
  --name WebEducativa --contextroot /WebEducativa dist-vscode/WebEducativa.war
```

Las variables deben corresponder a la instalación privada del responsable. No se incluyen valores sensibles. Antes de desplegar se conserva un artefacto conocido y se coordina una ventana con quienes estén modificando la aplicación. La guía de instalación y el historial de entregas distinguen empaquetado WAR de precompilación JSP; no debe atribuirse esta última automáticamente al comando `war`. La publicación de infraestructura no recompiló ni redesplegó las entregas de Codex 1.

### 6.3. Reversión y recuperación

Ante un fallo crítico, la primera medida es retirar la exposición deteniendo la publicación propia. Una reversión de aplicación requiere restaurar un WAR conocido mediante administración local y comprobar compatibilidad de configuración, esquema y almacén MFA antes de publicar nuevamente. No se recomienda volver a una versión que permita IT sin factor o que ignore la marca autenticada.

El respaldo SQL no incluye factores TOTP. Deben conservarse de manera consistente la clave maestra y los archivos cifrados, con permisos y propietario. Restaurar un estado anterior puede retroceder el control antirreutilización; el procedimiento existente exige mantener el acceso remoto detenido, esperar al menos dos intervalos TOTP y revalidar antes de publicar. No se genera una clave maestra nueva sobre factores existentes. La recuperación completa de publicación/MFA no fue ensayada en este avance y se mantiene como procedimiento pendiente de validación (EduGestión Secundaria, 2026d).

## 7. Pruebas e incidencias del avance

El archivo complementario [EVIDENCIAS_INFRAESTRUCTURA.md](EVIDENCIAS_INFRAESTRUCTURA.md) presenta resultados, procedencia y alcance. Incluye: confinamiento de listeners; rechazo de rutas manipuladas; inyección obligatoria de marca y descarte de marcas del cliente; separación de cookies y canales; rechazo de una sesión IT local reutilizada; validación humana posterior de contraseña/TOTP; y respuesta pública HTTPS 200 con certificado válido.

Se distinguen tres incidencias relevantes. Primero, la normalización de dobles barras del servidor Python exigió validar también el destino original. Segundo, la falta de entrega del PIN motivó sustituir la dependencia del correo por TOTP centralizado; no se demostró una causa SMTP exacta. Tercero, un rechazo previo a MFA se diagnosticó sin restablecer credenciales ni desactivar el factor; se descartaron bloqueo vigente y antigua exclusión IT en las clases inspeccionadas, pero el registro genérico no permitió demostrar la causa concreta del valor rechazado. Posteriormente el titular confirmó el acceso correcto.

## 8. Limitaciones y recomendaciones para infraestructura permanente

La solución satisface una publicación académica temporal; no acredita operación institucional permanente ni auditoría exhaustiva. El Mac debe permanecer despierto y conectado. Quick Tunnels asigna un hostname nuevo al reiniciar, no ofrece garantía de disponibilidad, limita a 200 solicitudes simultáneas en curso y no admite SSE (Cloudflare, 2026). No se realizó una prueba de carga del proxy.

El login es públicamente alcanzable y las cuentas autorizadas se controlan en EduGestión. No existe una lista externa de compañeros. TOTP protege IT remoto, pero no elimina riesgos de phishing, compromiso del equipo o abuso de recursos. La lectura de un registro genérico no sustituye una prueba de autenticación completa.

GlassFish 4.1.1 pertenece al archivo histórico del proyecto (GlassFish, s. f.). El túnel no corrige vulnerabilidades de componentes antiguos y el nivel de parche de Java 8 no quedó certificado. Para una instalación permanente se recomienda, por orden de prioridad:

1. Planificar actualización compatible de JDK, contenedor y dependencias, con validación separada y ventana de mantenimiento.
2. Migrar a un servidor administrado con respaldo, monitoreo y procedimientos de actualización; adoptar túnel con nombre y hostname estable bajo un dominio disponible para la institución.
3. Reemplazar o endurecer el proxy experimental con límites explícitos de concurrencia y tiempo, gestión supervisada de procesos y registros mínimos sin secretos.
4. Formalizar respaldo y restauración conjunta de SQL, configuración y MFA, con pruebas de recuperación, control de acceso y objetivos de recuperación definidos por la institución.
5. Revisar sincronización horaria, revocación de factores, alertas de seguridad y alternativas resistentes al phishing para administración remota.

Estas recomendaciones no se presentan como implementadas ni implican contratación, instalación o autorización de cambios.

## Referencias

Cloudflare. (2026, 30 de septiembre). *Quick Tunnels*. Cloudflare Docs. https://developers.cloudflare.com/tunnel/get-started/quick-tunnels/

EduGestión Secundaria. (2026a). *Publicación institucional: preparación, integración y registro operativo* [Documentación técnica interna]. [INFORME.md](../../infra/publicacion-institucional/INFORME.md).

EduGestión Secundaria. (2026b). *Instalación reproducible V1.0: macOS y Windows* [Documentación técnica interna]. [INSTALACION.md](../INSTALACION.md).

EduGestión Secundaria. (2026c). *Revisión de seguridad y ampliaciones de segundo factor IT* [Documentación técnica interna]. [SEGURIDAD_ENTREGA.md](../SEGURIDAD_ENTREGA.md).

EduGestión Secundaria. (2026d). *Respaldo y restauración* [Documentación técnica interna]. [RESPALDO-RESTAURACION.md](../RESPALDO-RESTAURACION.md).

GlassFish. (s. f.). *GlassFish* [Archivo de versiones]. https://javaee.github.io/glassfish/download

M’Raihi, D., Machani, S., Pei, M., & Rydell, J. (2011, mayo). *TOTP: Time-based one-time password algorithm* (RFC 6238). Internet Engineering Task Force. https://www.rfc-editor.org/rfc/rfc6238

*Nota editorial.* Las referencias internas identifican al proyecto como autor colectivo por ausencia de una atribución personal única en los archivos consultados; los títulos descriptivos preservan el enlace al documento real. Las letras de año y numeración se armonizarán con la bibliografía general. Los documentos históricos contienen estados superados: para publicación prevalece la última sección fechada de su registro; para enrolamiento remoto, la ampliación más reciente de seguridad y manual IT.
