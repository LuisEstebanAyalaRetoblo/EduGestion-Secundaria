# Figuras de infraestructura listas para incorporación

Fecha: 2 de diciembre de 2026. Estado: renderizadas y revisadas visualmente; sin escritura en Google Docs. Numeración definitiva pendiente de la integración previa de Codex 3 y autorización expresa del titular.

## 1. Archivos finales

| Figura | PNG final | Resolución | Fuente editable |
|---|---|---|---|
| Infraestructura | [infraestructura-publicacion.png](png/infraestructura-publicacion.png) | 2868 × 2979 px | [infraestructura-publicacion.mmd](infraestructura-publicacion.mmd) |
| Autenticación TOTP | [autenticacion-totp.png](png/autenticacion-totp.png) | 3309 × 3507 px | [autenticacion-totp.mmd](autenticacion-totp.mmd) |

Se conservan además SVG vectoriales en `png/` y huellas de fuentes/imágenes en `MANIFIESTO.json`. Las dimensiones anteriores corresponden a los archivos finales, no a las primeras pruebas de distribución. El renderizador local `renderizar.cjs` reutiliza la infraestructura de renderizado documental existente, con margen de títulos de subgrupos y fondo blanco en etiquetas de conexiones. Las rutas a dependencias se reciben mediante variables de entorno; no incluye credenciales.

## 2. Revisión visual realizada

Se abrieron ambos PNG finales para inspección. Se revisaron textos acentuados, decisiones Sí/No, márgenes, flechas, conectores, título de servidor y contraste. Se corrigió la superposición inicial del título de loopback y se reorganizó TOTP en dos paneles para evitar un flujo excesivamente alto. Las etiquetas de enlaces tienen fondo blanco opaco para que las líneas no crucen las letras. La distribución final no presenta nodos cortados ni textos superpuestos.

Se usó fondo blanco, tipografía sans serif uniforme y rellenos discretos azul/gris. No hay datos personales, QR, semillas, códigos de acceso o valores de tokens. La fuente completa del proceso sigue disponible en el informe de infraestructura; la versión gráfica resume etiquetas y agrupa el alta autorizada, sin permitir acceso IT antes de la verificación.

El conector circular «A» indica continuidad desde la sesión IT pendiente del panel izquierdo al segundo factor del panel derecho. «Alta autorizada» exige la autorización individual vigente, canje de un uso, cambio de contraseña temporal cuando corresponda y vinculación/confirmación del autenticador; sus plazos y condiciones se explican en el texto asociado. La figura no representa recuperación remota ni acceso sin TOTP.

## 3. Títulos y notas listos para Google Docs

**Figura [número por asignar]**  
*Fronteras de comunicación de la publicación institucional*

*Nota.* Elaboración propia a partir de los registros de publicación y del diagrama de arquitectura del proyecto. HTTPS público termina en Cloudflare; los saltos HTTP internos se limitan a loopback. El esquema no representa aislamiento físico entre ambientes. Las conexiones discontinuas representan dependencia de configuración privada, no solicitudes de usuarios.

**Descripción accesible propuesta:** Recorrido del navegador por Cloudflare y el túnel hacia el proxy local, que reenvía solo las rutas institucionales autorizadas a GlassFish. MySQL y el almacén MFA quedan internos; administración GlassFish, TEST y rutas DEMO no se publican.

**Figura [número por asignar]**  
*Proceso de autenticación remota IT y enrolamiento inicial autorizado*

*Nota.* Elaboración propia a partir de la implementación MFA y su ampliación de enrolamiento remoto. El conector A enlaza ambos paneles. IT remoto permanece sin privilegios hasta verificar TOTP o completar el alta inicial autorizada y confirmar el factor. El algoritmo temporal se describe en M’Raihi et al. (2011), RFC 6238. La figura no acredita por sí sola pruebas humanas de todas las ramas.

**Descripción accesible propuesta:** Primer panel: validación de credenciales y distinción del canal IT remoto. Segundo panel: verificación del autenticador o alta inicial mediante autorización individual. Solo una verificación satisfactoria permite rotar sesión y CSRF y abrir el panel IT.

## 4. Incorporación posterior

Insertar los PNG originales, conservando proporción y utilizando el ancho útil de la página, sin reducirlos a miniaturas ni recortarlos. Conservar título y nota fuera de la imagen para mantener formato académico y numeración editable. La legibilidad al tamaño definitivo, el ajuste de página y la ubicación de las notas se verificarán en el PDF del maestro después de la incorporación autorizada; no se afirma que ese ajuste remoto ya esté comprobado.

La renderización utilizó Mermaid 11.17.2 y Chrome headless aislado con Playwright ya disponible, a escala 3. No se instalaron herramientas, no se modificó la sesión del navegador del titular y no se utilizaron los servicios de EduGestión. No se alteraron aplicación, configuraciones de ejecución, base de datos o enlace público. No se repitieron pruebas de la aplicación.
