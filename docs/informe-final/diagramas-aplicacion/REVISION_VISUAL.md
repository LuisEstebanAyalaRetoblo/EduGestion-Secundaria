# 1. Revisión visual y preparación de figuras académicas

**Corte:** 2 de diciembre de 2026; aplicación hasta Fase 07.1, commit 5396ea2. **Resultado:** 20 figuras renderizadas en PNG y SVG, con fuentes Mermaid editables conservadas.

## 1.1 Resultado y archivos

El catálogo está en `png/CATALOGO.md`; dimensiones y SHA-256 de imágenes y fuentes están en `png/MANIFIESTO.json`. Se incluyen ocho procesos, un complemento de clases, arquitectura funcional, ER completo, resumen modular y ocho láminas ER por áreas. Las hojas de contacto están en `revision-visual/` y sirven para revisión, no sustituyen los PNG individuales para insertar.

Los PNG tienen fondo blanco, Arial/Helvetica, trazos neutros y metadatos de 300 ppp. Los procesos, arquitectura y clases se exportaron a escala 3; el ER completo, a escala 2 por su extensión. El ER completo mide 16.672 × 7.366 píxeles y debe consultarse con zoom o en anexo amplio. No es legible si se reduce a una página corriente; para el cuerpo del informe se dispone de resumen modular y láminas parciales.

## 1.2 Cambios derivados de la revisión

- Se compactaron los flujos originalmente demasiado altos, se redujo el espaciado y se abreviaron textos conservando decisiones y responsables.
- Se corrigió la ruta de contacto propio para pasar por validación, la visibilidad de notas después del guardado y la reprogramación/autorización previa a presentar recuperación vencida.
- Se diferenció el rechazo del horario de la asignación docente ya registrada; se mantuvieron confirmaciones, historial y restricciones.
- Se actualizó la arquitectura funcional con Perfil y MFA sin inventar infraestructura ni modificar la vista original de arquitectura.
- Se redujeron etiquetas del complemento de clases para evitar cruces y se conservaron sus dependencias reales. Las firmas son abreviadas; ConfirmacionIdentidad pertenece a PerfilService.
- Se sustituyeron etiquetas internas de restricciones por sus campos FK derivados del DDL. El ER completo conserva 48 tablas, 316 atributos y 88 relaciones/cardinalidades de la fuente original.
- El resumen modular agrupa seis áreas. Las ocho láminas detalladas reparten las 48 tablas sin repetir entidades primarias; núcleo y evaluación se dividen para mejorar lectura. Muestran atributos seleccionados y relaciones internas; las relaciones externas se consultan en el ER completo.

## 1.3 Comprobaciones realizadas

Se inspeccionaron las hojas de contacto de los ocho procesos y las figuras técnicas/modulares, además de detalles del ER completo a resolución nativa. Se revisaron tipografía, contraste, distribución, flechas y coherencia con servicios y migraciones. La comprobación automatizada de límites SVG incluyó elementos text y foreignObject: no detectó textos fuera del área de las 20 figuras. Esta comprobación no demuestra ausencia matemática de todo cruce de líneas; el ER completo conserva la densidad propia de 88 relaciones.

Se contrastaron nombres y atributos del ER derivado contra la fuente original y se verificó cobertura modular sin duplicación. Las imágenes finales tienen dimensiones verificadas, fondo blanco en los márgenes y 300 ppp. Las fuentes no contienen valores personales, correos reales, números documentales, tokens, semillas TOTP ni credenciales: únicamente identificadores del esquema y componentes. La búsqueda de patrones de datos sensibles y la revisión de contenido no encontraron valores de esa naturaleza.

## 1.4 Inserción académica y límites

Colocar número de figura, título en cursiva y nota de fuente fuera de la imagen; la numeración definitiva corresponde al documento maestro. Usar páginas horizontales para clases, arquitectura y resumen modular cuando sea necesario; conservar proporciones y texto legible, evitando bajar de 8 pt. Las láminas ER densas requieren página propia o anexo. La revisión de archivos exportados está completada; la paginación, tamaño y calidad tras insertar en Google Docs deben verificarse en el documento final.

El renderizado usó Mermaid 11.17.2 descargado a una carpeta temporal y Chrome headless con perfil aislado, sin instalar dependencias en la aplicación ni utilizar la sesión del titular. `renderizar.cjs` conserva el procedimiento; requiere Playwright, Chrome y la ruta MERMAID_BUNDLE a un paquete local de Mermaid. No contiene rutas personales. No se modificaron fuentes originales de `docs/diagramas/`, aplicación, MySQL, configuraciones ni servicios.

## 1.5 Acceso a conectores

Se confirmó búsqueda en Google Drive y lectura de metadatos de un documento nativo con Google Docs. Posteriormente se leyó el documento maestro autorizado, identificado por su revisión vigente. Estas comprobaciones no cambiaron permisos ni contenido. La integración directa se realiza únicamente tras la autorización expresa posterior del titular.
