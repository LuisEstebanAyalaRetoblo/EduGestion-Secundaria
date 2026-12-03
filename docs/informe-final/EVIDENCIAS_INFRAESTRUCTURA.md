# Evidencias de infraestructura, seguridad y publicación remota

**Fecha de corte documental:** 2 de diciembre de 2026.  
**Documento asociado:** [INFORME_FINAL_INFRAESTRUCTURA.md](INFORME_FINAL_INFRAESTRUCTURA.md).  
**Convención editorial:** numeración de secciones y tablas provisional y local a este archivo; los códigos E-01 a E-12 son identificadores de trazabilidad, no números definitivos de tablas o figuras del informe universitario.

## 1. Método y alcance de la evidencia

Este inventario reutiliza registros técnicos y confirmaciones del avance. No se generaron pruebas, capturas, consultas a bases de datos o comprobaciones de disponibilidad durante su redacción. Tampoco se alteraron configuración, procesos o enlace público.

Se distinguen cuatro tipos de respaldo: observación técnica registrada; prueba específica automatizada previamente ejecutada; confirmación humana comunicada por el titular; e implementación descrita en código o documentación. Esta clasificación evita presentar una funcionalidad implementada como si hubiera sido validada integralmente en Internet.

No se incorporan nombres de usuario personales, correos, identificadores de sesión, contraseñas, hashes de cuentas, tokens, semillas, códigos TOTP o de recuperación. Los números de eventos referidos son localizadores de auditoría, no credenciales. Los archivos privados no se adjuntan.

## 2. Matriz de evidencias reutilizadas

**Tabla 1**  
*Inventario de evidencias técnicas del avance*

| Código | Evidencia y resultado registrado | Naturaleza y procedencia | Alcance o límite |
|---|---|---|---|
| E-01 | GlassFish y MySQL escuchaban en loopback; conector y proxy institucionales utilizaron puertos exclusivos. | Diagnóstico mediante listeners y procesos, conservado en `infra/publicacion-institucional/INFORME.md`. | Instantánea del diagnóstico; no observación nueva ni garantía frente a futuros cambios. |
| E-02 | Cloudflared 2026.10.5 ya estaba instalado. Se identificó otro túnel con origen 3004 y se preservó. | Registro de instalación y lectura del proceso existente en el mismo informe. | No se enumeraron túneles de una cuenta Cloudflare ni se reutilizaron secretos de otro proyecto. |
| E-03 | La suite inicial rechazó 21 destinos ajenos o manipulados; comprobó límites de cuerpo y framing, recursos permitidos y redirección anónima. | Resultado histórico de `verificar.py`, registrado como satisfactorio durante Etapa A. | Incluía bloqueo IT de la política inicial. Ese resultado no describe las rutas IT permitidas tras el cambio TOTP; la suite no se repitió como si fuera validación final. |
| E-04 | Marca privada válida aceptada; marca incorrecta rechazada; marcas falsas, duplicadas y alias del cliente descartados; una única marca legítima llegó al backend. | `verificar-integracion.py` y registro de su ejecución satisfactoria. | Prueba de transporte; no sustituye autenticación por rol. |
| E-05 | Configuración privada inválida produjo 503 sin fallback local; el token no apareció en la respuesta inspeccionada. | Prueba específica de integración con fallo de carga simulado y captura controlada de cabeceras salientes. | No representa una auditoría universal de ausencia de filtraciones. |
| E-06 | POST de login con sesión y CSRF recorrió el backend y devolvió 401 por contraseña deliberadamente mayor de 128 caracteres. | Prueba de integración documentada. | El rechazo ocurrió antes de llamar a autenticación persistida; no verificó una contraseña real ni generó un intento contra una cuenta. |
| E-07 | Sesión IT local válida: 200 directo; misma sesión presentada como cookie pública mediante proxy: 403; sesión local conservada: 200. | Receptor temporal loopback y sesión real del navegador, con resultado registrado. | Cookie solo en memoria, sin captura ni almacenamiento; receptor detenido. Evidencia del aislamiento de canales, no de un login remoto TOTP. |
| E-08 | Factor TOTP, almacenamiento y transiciones de sesión cuentan con pruebas específicas informadas por Codex 1. | `docs/FASE06.md`: 46 comprobaciones del factor, pruebas de sesión con mocks y ocho casos de autenticación con JDBC simulado. | Resultados de la entrega de aplicación; no se ejecutaron de nuevo desde infraestructura. |
| E-09 | El titular confirmó acceso al panel IT por puerto 18080 con contraseña y TOTP introducidos personalmente. | Confirmación humana del avance, incorporada al registro operativo; integración asociada a `792163b`. | No existe grabación de credenciales ni captura del código. No se declara una segunda autenticación IT pública instrumentada. |
| E-10 | Quick Tunnel sin PIN conectado; login público respondió HTTPS 200 directo, certificado validado y cookie pública Secure/HttpOnly. | Salida de cloudflared y comprobación HTTPS sin credenciales, registradas el 2 de diciembre, aproximadamente a las 17:28 de Lima. | Verifica publicación y formulario. No equivale a un recorrido funcional completo por los cuatro roles ni a una prueba desde una red móvil independiente. |
| E-11 | Enrolamiento inicial remoto implementado con autorización individual, caducidad y canje; recuperación local preservada. | Ampliaciones de `docs/SEGURIDAD_ENTREGA.md`, `docs/MANUAL-IT.md` y `docs/FASE06.md`; esta última informa 26 comprobaciones de invitación/canje y regresión del almacén afectado. | La documentación consultada mantiene pendiente la validación humana real del alta remota. No se deduce su éxito solo por existir la implementación. |
| E-12 | `stop.py` limita la terminación a procesos identificados por puerto y comando; recibo sin PIN externo al repositorio y con modo privado. | Inspección documental de scripts y registro de creación del recibo después de la confirmación humana. | La parada integral final no se ejecutó durante esta documentación. El recibo es una guardia administrativa, no una prueba criptográfica del backend. |

*Nota.* Elaboración propia a partir de los registros del proyecto. Las comprobaciones de infraestructura y de aplicación proceden de entregas distintas; sus cantidades no se suman como si fueran una única suite independiente. Fuentes internas: [registro operativo](../../infra/publicacion-institucional/INFORME.md), [Fase 06](../FASE06.md) y [seguridad](../SEGURIDAD_ENTREGA.md).

## 3. Incidencias y decisiones de seguridad

**Tabla 2**  
*Incidencias específicas y resolución documentada*

| Incidencia | Evidencia disponible | Acción y estado final |
|---|---|---|
| Normalización de dobles barras | La primera ejecución del proxy aceptó una variante cuyo destino fue normalizado por `BaseHTTPRequestHandler`. | Se comparó el destino original con el parseado y la prueba posterior pasó. No se amplió la lista de rutas. |
| Exclusión IT inicial incompatible con requerimiento posterior | La primera política bloqueaba IT remoto; después el titular solicitó acceso de los cuatro roles. | Se sustituyó por contraseña y TOTP obligatorios para IT remoto, preservando la separación de sesiones. El bloqueo histórico no se presenta como estado final. |
| PIN de Cloudflare no recibido | El titular informó ausencia de entrega; el destinatario configurado y el origen del túnel se comprobaron correctos. La conectividad del conector no mostraba fallos. | No se afirmó una causa SMTP exacta. La dependencia del correo se retiró únicamente después de validar la alternativa TOTP en EduGestión. |
| Lista de correo demasiado amplia | La revisión automática rechazó permitir el dominio universitario completo. | Se mantuvo inicialmente un solo destinatario. No se eludió la decisión ampliando acceso por otro medio. Posteriormente cambió el requerimiento a cuentas exclusivamente institucionales con TOTP. |
| Rechazo de login antes de MFA | Evento 172: `LOGIN_RECHAZADO`, 17:23:34; consulta puntual encontró cuenta activa y sin bloqueo. Inspección de clases desplegadas mostró IT permitido y transición a MFA; el log registró despliegue anterior al intento. | No se restableció contraseña ni se desactivó TOTP. La causa precisa de la credencial rechazada no quedó demostrada por el mensaje genérico. Un intento personal posterior alcanzó el panel con TOTP. |
| Registros de autenticación con motivo genérico | Los eventos de rechazo no distinguen contraseña incorrecta de exclusión de rol en la política inicial. | Se correlacionaron sin exponer identificadores derivados y se separó evidencia de inferencia. No se atribuyó una causa exclusiva al texto del evento. |
| Interpretación horaria de una consulta inicial | Se aplicó una conversión a una sesión cuya zona no estaba fijada, por lo que esa hora no era evidencia confiable. | Se descartó esa conversión; la correlación inicial utilizó IDs. La inspección posterior identificó la hora de sesión local. |

*Nota.* Elaboración propia a partir de la cronología del [registro operativo](../../infra/publicacion-institucional/INFORME.md). La resolución de una incidencia no constituye una evaluación general de seguridad.

## 4. Localización de los artefactos

**Tabla 3**  
*Artefactos de infraestructura y documentos de soporte*

| Artefacto | Función y relación con la evidencia |
|---|---|
| `infra/publicacion-institucional/proxy.py` | Lista de rutas, traducción de cookie, marca de transporte y adaptación HTTP. |
| `infra/publicacion-institucional/tunnel.py` | Arranque exclusivo del conector; modo sin PIN sujeto a recibo privado y preflight. |
| `infra/publicacion-institucional/control.sh` | Interfaz de inicio, estado y parada. |
| `infra/publicacion-institucional/stop.py` | Terminación acotada de procesos propios; no detiene servicios de datos o aplicación. |
| `infra/publicacion-institucional/verificar.py` | Suite histórica de preparación; expectativas IT iniciales superadas. No ejecutar como prueba final sin revisar sus supuestos. |
| `infra/publicacion-institucional/verificar-integracion.py` | Prueba específica de marca, CSRF y transporte, ya ejecutada antes de esta documentación. |
| `infra/publicacion-institucional/INFORME.md` | Registro acumulativo; la última sección fechada distingue el estado final de políticas anteriores. |
| `infra/publicacion-institucional/COORDINACION-IT-SIN-CORREO.md` | Contrato inicial de coordinación TOTP; algunos pendientes originales fueron resueltos por entregas posteriores. |
| `docs/SEGURIDAD_ENTREGA.md` y `docs/MANUAL-IT.md` | Controles de MFA, recuperación y ampliación del enrolamiento remoto. |
| `docs/RESPALDO-RESTAURACION.md` | Respaldo SQL y tratamiento separado del almacén MFA. |
| `docs/diagramas/diagrama-arquitectura.mmd` | Diagrama existente reutilizado conceptualmente para la figura de infraestructura del complemento, sin modificar su archivo. |

*Nota.* Elaboración propia mediante inspección de archivos. Los nombres de rutas no revelan los valores privados. No se adjuntan configuraciones, bases de datos, archivos cifrados de factores ni sus claves.

## 5. Evidencia de publicación y enlace documentado

La última comprobación registrada del enlace obtuvo HTTP 200 sin redirección a Cloudflare Access. El cliente verificó el certificado con el almacén de confianza del sistema e identificó campos del formulario institucional y atributos de la cookie pública. La autenticación real IT/TOTP fue confirmada por el titular previamente en el proxy; ambas evidencias son complementarias, no una única prueba remota completa.

**Enlace documentado de la entrega:**  
https://saskatchewan-promoting-twiki-dream.trycloudflare.com/WebEducativa/institucional/login

La dirección es un dato de localización del servicio, no una credencial. No se consultó durante esta redacción y puede dejar de estar disponible si se detiene el proceso, se suspende el Mac o se pierde la conexión. El reinicio del Quick Tunnel genera otra dirección (Cloudflare, 2026).

El comando de retirada de la exposición, incluido únicamente como procedimiento, es:

```sh
sh infra/publicacion-institucional/control.sh stop
```

## 6. Evidencias no disponibles y tratamiento de capturas

No se aportan capturas nuevas. Los registros textuales y las confirmaciones conservadas son suficientes para describir lo ejecutado sin exponer pantallas de alta MFA, formularios, contactos o valores sensibles. No se inventan imágenes, firmas, resultados ni recibos de pruebas humanas.

Quedan explícitamente fuera de la evidencia disponible:

- Prueba humana completa del enrolamiento remoto de otro IT, según el estado documentado de su ampliación.
- Nuevo recorrido autenticado de los cuatro roles a través del enlace público.
- Pruebas de carga, resistencia a abuso, pentest y garantía de disponibilidad.
- Ensayo integral de reversión de WAR, SQL y factores MFA como una sola recuperación operativa.
- Certificación actual de listeners o vigencia del enlace realizada durante esta redacción.

Si se incorporan capturas existentes al informe general, deben revisarse y anonimizarse antes de su integración: omitir correos, usuarios personales, cookies, QR, semillas, recuperación y cualquier secreto en terminales o formularios. Cada imagen tendrá número provisional, título descriptivo y nota con fecha y procedencia verificables. Una captura anonimizada no debe utilizarse para afirmar una comprobación distinta de la que muestra.

## Referencias

Cloudflare. (2026, 30 de septiembre). *Quick Tunnels*. Cloudflare Docs. https://developers.cloudflare.com/tunnel/get-started/quick-tunnels/

EduGestión Secundaria. (2026). *Registros y documentación técnica del proyecto* [Fuentes internas]. [Registro operativo](../../infra/publicacion-institucional/INFORME.md), [Fase 06](../FASE06.md), [seguridad](../SEGURIDAD_ENTREGA.md), [manual IT](../MANUAL-IT.md) y [respaldo y restauración](../RESPALDO-RESTAURACION.md).

*Nota editorial.* La autoría colectiva identifica al proyecto, sin atribuir declaraciones a una persona no identificada en las fuentes. Al integrar ambos complementos, se consolidarán las referencias internas y las letras de año con la bibliografía del informe principal. Los identificadores E-01 a E-12 pueden conservarse como códigos de trazabilidad aunque cambie la numeración académica de tablas y figuras.
