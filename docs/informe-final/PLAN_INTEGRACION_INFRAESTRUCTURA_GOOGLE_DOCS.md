# Estrategia de incorporación de infraestructura y seguridad al documento maestro

**Fecha de preparación:** 2 de diciembre de 2026.  
**Estado:** preparada localmente; escritura remota no autorizada todavía.  
**Dependencia editorial:** Codex 3 integra primero la documentación funcional. Esta sesión espera su finalización y la autorización expresa posterior del titular. No se creará otro maestro.

## 1. Documento de destino y límites

- Maestro único: https://docs.google.com/document/d/1EySN-ciL3WtDrM7BkqNm5nqUFTb3ffjW7QhJ5Ywgo68
- Identificador: `1EySN-ciL3WtDrM7BkqNm5nqUFTb3ffjW7QhJ5Ywgo68`.
- Respaldo Word: se conserva intacto; no es destino de edición.
- Fuentes de esta incorporación: `INFORME_FINAL_INFRAESTRUCTURA.md` y `EVIDENCIAS_INFRAESTRUCTURA.md`.
- Reserva de Codex 3: aplicación, MVC, base de datos, funcionalidades, roles y permisos funcionales, reglas de negocio y validaciones académicas.
- Reserva de esta sesión: ejecución, ambientes, transporte, proxy, autenticación técnica, MFA, sesiones, CSRF, operación de publicación, reversión y evidencias específicas de infraestructura.

La estrategia se basa en la propuesta local de Codex 3 y en el registro del maestro. No se leyó ni escribió Google Docs durante esta preparación: los títulos de destino son **anclas semánticas provisionales**, no posiciones ni numeraciones definitivas. Tras la integración funcional se inspeccionará la estructura real para decidir si conviene complementar una sección existente o insertar una subsección nueva.

## 2. Distribución propuesta

**Tabla 1**  
*Mapa provisional de incorporación y límites de contenido*

| Bloque de origen | Destino semántico preferente | Tratamiento de incorporación | Control de duplicación |
|---|---|---|---|
| Infraestructura y tecnologías de ejecución; puertos | Documentación técnica del capítulo de diseño, actualmente propuesta como 2.9 | Añadir subsección «Infraestructura de ejecución y publicación». Conservar tablas resumidas de componentes y puertos. | Referenciar MVC; no repetir controladores, servicios, DAO ni dependencias ajenas al despliegue. |
| Separación institucional/TEST/DEMO | Misma subsección de infraestructura | Incorporar tabla de contextos, configuración y frontera pública. | No repetir esquema relacional, migraciones o fixtures funcionales; aclarar que el aislamiento no es físico. |
| Proxy, túnel, token de transporte y HTTPS | Después de la separación de ambientes | Insertar figura de infraestructura y explicar los saltos de transporte y servicios excluidos. | No duplicar el diagrama general de arquitectura ni atribuir TLS directo hasta GlassFish. |
| Contraseñas, MFA, sesiones, CSRF | Subapartado técnico «Seguridad del acceso remoto», junto a documentación técnica | Incorporar controles técnicos y figura TOTP. En el apartado de roles incluir solo una remisión breve si Codex 3 no la añadió. | No repetir la matriz de permisos, administración de perfiles ni reglas académicas. |
| Enrolamiento inicial remoto y recuperación | Dentro del subapartado de MFA | Explicar autorización individual, plazos, ausencia de privilegios pendientes y recuperación local. | No presentar un recorrido humano pendiente como validado ni repetir el manual operativo completo. |
| Publicación, despliegue y reversión | Documentación técnica: «Operación y recuperación» | Incluir comandos mínimos de proxy/túnel, distinguir despliegue WAR y retirada de exposición; remitir al procedimiento técnico completo. | No incluir instalación desde cero ni atribuir recompilaciones a la publicación. |
| Resultados e incidencias de infraestructura | Capítulo de implementación/pruebas añadido por Codex 3; subsección propia | Incorporar síntesis de evidencias E-01…E-12 y solo las incidencias de transporte/autenticación afectadas. | No sumar resultados a los totales de pruebas funcionales ni repetir sus matrices. |
| Matriz detallada y artefactos | Anexo técnico de infraestructura, si el informe permite anexos | Incorporar tabla de trazabilidad y límites de evidencia, con referencias al cuerpo. | Evitar copiar nuevamente el informe completo o la cronología operativa acumulativa. |
| Limitaciones y recomendaciones | Apartado de limitaciones técnicas y conclusiones existentes | Añadir disponibilidad temporal, hostname cambiante, actualización de plataforma y respaldo MFA. | Conservar las conclusiones funcionales de Codex 3; no sustituirlas. |
| Referencias | Lista bibliográfica única del maestro | Conciliar entradas existentes y añadir únicamente las necesarias, consultadas y ausentes. | No crear dos bibliografías ni duplicar entradas por variaciones de título. |

*Nota.* Numeración local de planificación. Los números de sección 2.9 u otros se citan solo como antecedentes; prevalecerán los encabezados reales del maestro después de Codex 3. No se ha asignado un capítulo definitivo de infraestructura.

## 3. Ajustes editoriales identificados

### 3.1. Autenticación y terminología

Codex 3 identifica referencias antiguas a «SHA-256» y a tres roles en introducción, alternativas y documentación técnica. La corrección mínima propuesta es «PBKDF2-HMAC-SHA256 con sal individual» cuando se describa **almacenamiento de contraseñas**; no reemplazar indiscriminadamente todas las menciones de SHA-256, pues también se utiliza para huellas y otros derivados. Se distinguirán el algoritmo de contraseñas, el TOTP, la marca privada de transporte y el cifrado de factores.

No se reescribirá el análisis histórico de alternativas ni se convertirán menciones a una propuesta antigua en afirmaciones de implementación actual. Cuando corresponda, se agregará una nota de evolución o una remisión al estado implementado. La enumeración de cuatro roles se conciliará con la matriz funcional que deje Codex 3.

Terminología uniforme: «entorno institucional», «proxy inverso», «túnel de Cloudflare», «canal local», «canal público», «segundo factor TOTP», «sesión pendiente» y «sesión autorizada». Se evitará usar «PIN de Cloudflare» para el código TOTP. El nombre de usuario no se describirá como correo obligatorio.

### 3.2. Estado actual y antecedentes

- Estado final de publicación documentado: enlace único sin PIN por correo; autenticación centralizada en EduGestión y TOTP obligatorio para IT remoto.
- El bloqueo IT inicial y el intento de Cloudflare Access por correo son antecedentes de incidencia, no políticas vigentes.
- La implementación de enrolamiento remoto posterior se identifica como tal. Su validación humana no se dará por completada si el expediente actualizado no aporta evidencia.
- El acceso humano IT con contraseña/TOTP por el proxy y la comprobación HTTPS del formulario son evidencias separadas. No se presentarán como prueba completa de los cuatro roles por Internet.
- Los inventarios de cuentas, cantidades de usuarios y PID históricos no se incorporarán como estado actual del informe.
- La disponibilidad del enlace no se volverá a probar por una tarea editorial; se consignará como comprobación fechada del avance.

### 3.3. Referencias internas del borrador

En Google Docs, los enlaces relativos a archivos locales se reemplazarán por una identificación bibliográfica o remisión legible al anexo técnico. Los nombres de archivos y hashes de commits podrán mantenerse como localizadores de evidencia, sin exponer configuración privada. Un enlace relativo de Markdown no se presentará como fuente navegable desde Google Docs.

## 4. Preparación de las dos figuras

Se extrajeron de los diagramas existentes en el complemento las fuentes Mermaid, sin rediseñar el sistema:

1. `diagramas-infraestructura/infraestructura-publicacion.mmd`: **Fronteras de comunicación de la publicación institucional**.
2. `diagramas-infraestructura/autenticacion-totp.mmd`: **Proceso de autenticación remota IT y enrolamiento inicial autorizado**.

Son fuentes editables locales. En la preparación inicial no se renderizaron. Por autorización posterior se generaron y revisaron los PNG; no se subieron imágenes a Google Docs. Ver `diagramas-infraestructura/REVISION_VISUAL.md`. La figura de infraestructura conserva la adaptación conceptual del diagrama general ya existente; el flujo TOTP reutiliza el contenido elaborado para este complemento.

### 4.1. Presentación prevista

- Renderizar localmente, al preparar la incorporación autorizada, con una herramienta ya disponible; no instalar herramientas nuevas sin necesidad o autorización.
- Usar trazos uniformes, fondo blanco, dos tonos discretos, tipografía legible y rótulos de transporte explícitos. Ninguna figura contendrá cuentas personales, secretos, QR, códigos o valores de cabecera.
- Para Google Docs, insertar como imagen PNG de alta resolución ajustada al ancho útil. Conservar Mermaid y, si el renderizador lo permite, SVG como fuentes de mantenimiento; no asumir que Google Docs renderiza un bloque Mermaid.
- Mantener proporción y revisar el tamaño real en página. El diagrama de infraestructura irá junto a su explicación; el flujo MFA, junto a la autenticación técnica. No dividir un diagrama entre páginas ni reducirlo hasta hacer ilegibles sus textos.
- Incluir número provisional pendiente de conciliación, título descriptivo en cursiva y nota fuera de la imagen. Añadir descripción accesible si el conector permite preservar/establecer ese atributo.

### 4.2. Notas de atribución previstas

**Infraestructura:** «Nota. Elaboración propia a partir de los registros de publicación y del diagrama de arquitectura del proyecto. HTTPS público termina en Cloudflare; los saltos HTTP internos se limitan a loopback. El esquema no representa aislamiento físico entre ambientes».

**TOTP:** «Nota. Elaboración propia a partir de la implementación MFA y su ampliación de enrolamiento inicial remoto. El algoritmo temporal se describe en M’Raihi et al. (2011). La figura representa comportamiento implementado y no acredita por sí sola pruebas humanas de todas sus ramas».

La numeración final será correlativa con las figuras de Codex 3, que se incorporan primero. Los dos números locales del complemento no se trasladarán automáticamente al maestro.

## 5. Conciliación APA 7 y bibliografía

### 5.1. Formato

Se conservarán portada, estilos académicos y contenido preexistente. Los encabezados añadidos utilizarán estilos nativos de Google Docs del nivel correspondiente, imitando sus pares; la jerarquía numérica se ajustará a la estructura existente. No se impondrá una fuente, margen o interlineado global a todo el documento.

Las tablas serán nativas, con número, título descriptivo y nota según la convención del informe; no se pegarán como bloques Markdown ni se añadirán elementos decorativos. Los valores de los puertos y los comandos conservarán su exactitud. Se evitarán tablas excesivamente anchas y filas sin contexto al pasar de página.

Las figuras mantendrán número separado del título y nota explicativa. La revisión final comprobará remisiones, índice, saltos y ubicación de títulos/notas; el aspecto paginado se verificará mediante PDF, no solo por la respuesta estructurada del conector.

### 5.2. Referencias externas a conciliar

**Tabla 2**  
*Fuentes externas ya verificadas y finalidad editorial*

| Fuente | Uso previsto | Tratamiento |
|---|---|---|
| Cloudflare, *Quick Tunnels*, actualización registrada el 30 de septiembre de 2026 | Carácter temporal, cambio de hostname y límites del servicio | Añadir solo si no existe una entrada equivalente; cita autor-fecha y enlace oficial. https://developers.cloudflare.com/tunnel/get-started/quick-tunnels/ |
| M’Raihi, Machani, Pei y Rydell, RFC 6238, mayo de 2011 | Fundamento del algoritmo TOTP | Referencia completa en lista; cita en texto «M’Raihi et al. (2011)». https://www.rfc-editor.org/rfc/rfc6238 |
| GlassFish, archivo de descargas, sin fecha identificada | Evidencia de la condición histórica de GlassFish 4.1.1 | Mantener diferenciada de una referencia a la documentación actual de Eclipse GlassFish; no atribuirle fecha inventada. https://javaee.github.io/glassfish/download |

*Nota.* Fuentes consultadas durante la elaboración del complemento. No se realizó una nueva búsqueda bibliográfica en esta preparación; los datos se conciliarán con las entradas que ya deje Codex 3.

Los documentos internos se consolidarán en la bibliografía general o en el catálogo de fuentes del anexo, según la convención académica existente. La atribución colectiva «EduGestión Secundaria» es provisional y debe conciliarse con la autoría del proyecto que figure en el informe. Las letras 2026a…2026d del complemento **no son definitivas**: se asignarán después de ordenar por título todas las obras del mismo autor/año en la lista conjunta. No se inventarán autores o fechas para completar campos faltantes.

La bibliografía original se conserva. Si alguna referencia requiere corrección editorial ajena a infraestructura, se señalará para el integrador sin sustituirla de manera indiscriminada.

## 6. Distribución de evidencias

El cuerpo contendrá una síntesis de los resultados relevantes: confinamiento de servicios, token obligatorio, rechazo de rutas manipuladas, aislamiento de sesiones, validación humana IT/TOTP y HTTPS 200. Se conservarán los códigos E-01…E-12 para trazabilidad, sin convertirlos en números globales de tabla.

La matriz completa, artefactos, incidencias y límites irán en el anexo. Las pruebas informadas por Codex 1 se atribuirán a su entrega y no se presentarán como ejecutadas por esta sesión. No se sumarán 46 comprobaciones MFA, 26 de invitaciones y otras suites como un único total sin comprobar solapamientos.

Las incidencias solo incluirán su conclusión sustentada: no se afirmará que la universidad bloqueó el correo ni que el titular escribió mal una contraseña. No se adjuntarán capturas nuevas ni configuraciones privadas. Si Codex 3 aporta capturas existentes, solo se reutilizarán las pertinentes con origen, fecha y anonimización verificables.

## 7. Secuencia de incorporación después de la autorización

1. Recibir confirmación de que Codex 3 terminó y autorización expresa del titular. Hasta entonces, no realizar escrituras, conversiones ni cambios de permisos.
2. Leer el maestro y sus pestañas, estructura, revisión y estilos vigentes. Resolver las anclas por encabezado/contenido; no reutilizar índices antiguos.
3. Conciliar las secciones y referencias con la entrega real. Reservar únicamente los rangos de infraestructura y acordar que otro agente no los edite al mismo tiempo.
4. Renderizar y revisar las dos figuras; preparar texto, tablas, notas y remisiones antes de la escritura remota.
5. Aplicar cambios localizados por conector con control de revisión requerido. Ante conflicto, releer y reconciliar; no sobrescribir todo el documento ni recrear portada, índice, tablas o imágenes existentes.
6. Verificar el área modificada y sus elementos nativos. Exportar PDF para comprobar legibilidad, paginación de figuras/tablas y ubicación de títulos/notas. Corregir solo las diferencias de esta incorporación.
7. Entregar el mismo enlace maestro y un resumen de secciones incorporadas, figuras, fuentes añadidas y pendientes. Mantener el Word original intacto y los permisos sin cambios.

El control de revisión evita escribir sobre un estado inesperado, pero no equivale a un bloqueo editorial permanente. Las escrituras del conector son directas, no sugerencias: se respetará la autorización y la delimitación de secciones.

## 8. Criterios de aceptación pendientes

- [ ] Codex 3 terminó la integración funcional y el titular autorizó expresamente esta escritura.
- [ ] No hay duplicación de MVC, modelo de datos, roles, reglas de negocio o pruebas funcionales.
- [ ] El estado final sustituye las políticas antiguas sin borrar su evidencia histórica pertinente.
- [ ] Las dos figuras son legibles, están atribuidas y se ubican junto a su explicación.
- [ ] Tablas/figuras/remisiones tienen numeración coherente con el maestro final.
- [ ] La bibliografía única no contiene duplicados; las letras de año fueron conciliadas.
- [ ] Las pruebas humanas, las pruebas técnicas y lo pendiente permanecen diferenciados.
- [ ] Se conservaron portada, contenido funcional, imágenes y tablas ajenas a esta incorporación.
- [ ] No se modificaron permisos, aplicación, base de datos, configuraciones, servicios o enlace público.

Esta lista es una condición de entrega futura, no una declaración de verificaciones ya ejecutadas sobre Google Docs.
