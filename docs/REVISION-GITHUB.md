# Revisión previa a publicación — V1.0

No se realizó push ni reescritura de historial. La publicación aún requiere una decisión de privacidad sobre un antecedente histórico.

## Verificado

- Revisados 126 blobs textuales históricos accesibles desde las referencias locales, más los archivos nuevos de entrega.
- No se detectaron patrones de tokens GitHub/AWS, claves privadas, contraseñas en URL JDBC ni credenciales literales no vacías en DriverManager.getConnection. También se revisaron ubicaciones de configuración e inicializadores. Es una revisión acotada, no una garantía de ausencia de cualquier secreto posible.
- Sin JAR/WAR, certificados/truststores, respaldos SQL comprimidos ni DOCX académicos rastreados. Los binarios se obtienen externamente; sus versiones/hashes/licencias están documentados.
- El SQL de docs/diagramas contiene únicamente CREATE TABLE y comentarios; no filas personales, cuentas, contraseñas ni hashes de usuarios. Las migraciones contienen semillas técnicas de roles/rúbrica/institución, no registros institucionales.
- .gitignore excluye compilación, configuraciones locales, .env, certificados, almacenes, respaldos, datos, informes y adjuntos privados. La configuración real está fuera del árbol.
- README y manuales usan rutas portables. Se eliminó del archivo actual nbproject/project.properties una referencia absoluta personal de Windows, sustituyéndola por EDUGESTION_JDBC_JAR. El build oficial es build-vscode.xml.

## Hallazgo histórico pendiente

La versión inicial `d008365` conserva una ruta personal en nbproject/project.properties. No es una contraseña, pero es un dato innecesario para una publicación pública. Cambiar el archivo actual no elimina esa copia del historial. No se reescribió historia sin aprobación, especialmente porque podría afectar referencias compartidas.

**Estado:** árbol de trabajo preparado para clonar/reproducir; publicación pública del historial completo condicionada a resolver esa ruta. Opciones: aprobar saneamiento coordinado del historial o publicar una instantánea limpia en un repositorio nuevo sin el historial anterior. Ninguna se ejecutó ni se hizo push. Se conserva la identidad normal de autores de commits; si el equipo requiere anonimato académico, debe definirlo antes de publicar.

No se detectaron registros institucionales personales en los archivos de entrega revisados. Los datos DEMO y sus capturas se documentan como ficticios. No subir respaldos, configuración privada ni el informe original por añadir una excepción a .gitignore.
