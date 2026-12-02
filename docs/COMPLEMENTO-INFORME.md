# Complemento técnico al Informe — versión implementada V1.0

El Informe_Tecnico_EduGestion_Avance2.docx original se conserva intacto fuera del repositorio. No se reemplazan sus diagramas ni se publican los datos personales de sus autores. Este documento propone ajustes para una edición académica posterior.

| ANTES: informe de avance | DESPUÉS: evidencia implementada |
|---|---|
| ER original de 17 tablas (página 11) | 48 tablas reales, V001–V005; fuentes completas y modulares en docs/diagramas. Conservar el original como antecedente y añadir una versión nueva fechada. |
| Diagrama de clases original (página 24) | Firmas de 60 clases de aplicación compiladas, servicios transaccionales y modelos/mapas; utilidades locales fuera de HTTP. No afirmar una entidad Java por tabla. |
| Prototipos UX/UI | Separar expresamente DEMO ficticia sin MySQL de módulos institucionales persistentes por rol. Mantener capturas ANTES y generar capturas DESPUÉS únicamente con TEST y sin credenciales. No se sustituyeron imágenes originales. |
| Arquitectura Java 8/JSP/Servlet/DAO/GlassFish/MySQL | Se conserva; añadir filtros, servicios, TLS, configuración privada, auditoría, entorno TEST y exportaciones. No presentarla como despliegue público moderno. |
| RF-01–RF-08 y RNF-01–RNF-07 | Matriz TRAZABILIDAD.md basada en textos presentes del informe, con evidencia y límites. |

Actualizar modelo de identidad/documentos/roles, año/trimestres, matrículas e historial de secciones, apoderados, ofertas/responsables/tutorías, evaluación/publicación/cierres/correcciones, resultados/recuperación, comunicados/versiones/lecturas y ciclo extraordinario. El nombre real de base sigue siendo educagestion; educagestion_test es exclusivamente de pruebas.

Documentar baja lógica frente a eliminación física, notas provisionales frente a oficiales, recuperación exclusivamente anual y aprobación del Director, cierre global y pérdida temporal de carácter definitivo al reabrir, cuentas por ID y auditoría sin secretos. No afirmar que los diagramas originales eran suficientes para generar SQL exacto.

Los diagramas nuevos son complementos editables, no reemplazos silenciosos. El repositorio no contiene el DOCX por privacidad. La extracción de requisitos no implica una validación visual exhaustiva de cada figura del informe ni la afirmación de que todo el prototipo original esté implementado literalmente.

Windows se describe como guía no probada. Las 2.202 comprobaciones previas y las nuevas pruebas específicas se informan por separado. La versión 1.0 es una entrega académica local con límites operativos explícitos; no un sistema certificado MINEDU ni una auditoría de seguridad exhaustiva.
