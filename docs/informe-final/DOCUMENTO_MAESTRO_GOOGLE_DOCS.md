# Documento maestro nativo de Google Docs

Fecha: 2 de diciembre de 2026. Registro de coordinación entre sesiones; no es contenido incorporado al informe académico.

## Identificación definitiva

- Título: **EduGestión Secundaria — Informe técnico maestro**.
- URL: https://docs.google.com/document/d/1EySN-ciL3WtDrM7BkqNm5nqUFTb3ffjW7QhJ5Ywgo68
- ID: `1EySN-ciL3WtDrM7BkqNm5nqUFTb3ffjW7QhJ5Ywgo68`.
- Tipo verificado: `application/vnd.google-apps.document`.
- Se creó una única versión nativa mediante importación del DOCX completo, sin reconstrucción desde Markdown.
- Carpeta: la misma del Word original. No se cambió la organización del original.

## Respaldo original conservado

- URL: https://docs.google.com/document/d/1fRBsJ1z9EA_MaDT4utMKZOIx1XgUUj5_/edit
- Tipo: DOCX, no documento nativo.
- Metadatos originales antes/después: misma fecha de modificación y misma huella MD5.
- No se renombró, editó, convirtió en sitio, movió ni eliminó el original.

## Comprobación posterior a la conversión

Comparación del DOCX original con la exportación del maestro nativo:

- Texto del cuerpo y tablas: 26 856 caracteres en ambas representaciones, coincidencia exacta de la secuencia de texto y sin diferencias al normalizar espacios.
- Diez tablas en ambos archivos; contenido de las celdas coincidente al normalizar espacios.
- Doce imágenes en ambos archivos. Once coinciden exactamente tras decodificar los píxeles; una imagen fue recodificada y no coincide píxel por píxel. No se afirma identidad binaria ni ausencia de cualquier pérdida de calidad de esa imagen.
- Geometría, posicionamiento y recortes de las doce imágenes ancladas coincidentes en el OOXML exportado.
- Tamaño de página, orientación y márgenes coincidentes: carta vertical y márgenes de una pulgada.
- Google normaliza la división en fragmentos de texto y algunas propiedades de párrafo. No se afirma identidad completa de todas las propiedades de formato.
- PDF exportado del maestro: 27 páginas. Muestra visual revisada: portada, índice, página intermedia y referencias; contenido legible. La vista previa Quick Look del original utiliza un motor diferente y no permite certificar igualdad de paginación con Word. No se realizó cotejo visual exhaustivo de las 27 páginas contra una exportación de Microsoft Word.
- El texto incluye portada, secciones y referencias originales. No se añadió documentación de infraestructura ni se reescribió el informe.

## Edición por conector y permisos

- Lectura estructurada del maestro nativo completada.
- Prueba de escritura idempotente mediante `batch_update_document`, con revisión requerida: reaplicar negrita ya existente al primer carácter del encabezado de facultad. Lectura posterior confirmó el atributo. No se introdujo texto de prueba ni contenido nuevo.
- Metadatos visibles del original, carpeta y maestro: únicamente propietario; no aparecen integrantes adicionales ni permisos públicos. No se cambiaron permisos ni se emitieron invitaciones. El acceso efectivo de compañeros con otras cuentas sigue sin acreditarse y requeriría compartir con autorización específica.
- Las sesiones bajo la misma cuenta y con el conector disponible pueden utilizar este ID. No intercambiar credenciales ni tokens. Verificar herramientas/lectura en cada sesión antes de escribir.

## Coordinación siguiente

Todavía no se asignaron secciones de edición a los agentes. Usar este único maestro; no generar otras conversiones. Leer primero la estructura y la revisión vigentes, delimitar la sección asignada, aplicar cambios localizados y usar control de revisión para evitar sobrescritura concurrente. La edición por API es directa, no una sugerencia editorial. Las tablas y las imágenes no deben reemplazarse por texto plano.

Este trabajo no alteró la aplicación, la base de datos, los servicios ni el enlace de publicación de EduGestión. Los archivos de comparación y PDF permanecen en un directorio temporal privado local; no se adjuntan configuraciones o secretos.
