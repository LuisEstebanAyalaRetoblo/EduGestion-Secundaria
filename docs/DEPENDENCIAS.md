# Dependencias V1.0

| Componente | Versión validada | Observación |
|---|---|---|
| Azul Zulu JDK | 8u512 ARM64 | Java 8; macOS Apple Silicon. Java EE usa javax.*. |
| Apache Ant | 1.10.18 | Build build-vscode.xml; JDK 8 del compilador explícito. |
| GlassFish Web Profile | 4.1.1 | Servlet 3.1, JSP/JSTL del servidor; aislado y local. |
| MySQL | 8.4.13 ARM64 | InnoDB, utf8mb4, CHECK, TLS, caching_sha2_password. |
| Connector/J | 26.10.0 | Externo; SHA-256 cef70caf532833c9ab8f41f74773ce22c08bf503fad215c9c2ee1e9db87e759e. |
| OpenPDF | 1.3.43 | Java 8; externo; SHA-256 fbee3e47ee897e81d4459b26f34d9870155c1a63d8885460a6dab440ebde416f. |
| Bootstrap | Copia local existente | Licencia conservada en web/assets/vendor/bootstrap/LICENSE. |

No se redistribuyen binarios de JDK/GlassFish/MySQL/Connector/J/OpenPDF en Git. Se obtienen de sus proveedores y se empaquetan los JAR de ejecución en el WAR local autorizado. Las API Servlet/JSP/JSTL pertenecen al servidor y no se duplican en WEB-INF/lib.

Fuentes: [Azul](https://www.azul.com/downloads/), [Apache Ant](https://ant.apache.org/), [archivo oficial GlassFish](https://download.oracle.com/glassfish/4.1.1/release/), [MySQL](https://dev.mysql.com/downloads/), [Connector/J en Maven Central](https://repo.maven.apache.org/maven2/com/mysql/mysql-connector-j/26.10.0/), [OpenPDF en Maven Central](https://repo.maven.apache.org/maven2/com/github/librepdf/openpdf/1.3.43/), [licencias OpenPDF](https://github.com/LibrePDF/OpenPDF).

OpenPDF ofrece licencia dual MPL 2.0 / LGPL 2.1 o posterior. Sus avisos y la fuente LiberationSans incluida se conservan dentro del JAR; fonts-extra no se empaqueta. Connector/J tiene condiciones propias de Oracle/GPL con excepciones; descargarlo desde su proveedor y revisar sus condiciones antes de distribuir un WAR fuera del equipo. No se atribuye a Java EE 7/GlassFish 4.1.1 soporte moderno de producción por estas pruebas locales.

Python 3 estándar y javap se usan para generar diagramas, no para ejecutar la aplicación. Mermaid/PlantUML/DBML son fuentes editables: no se instalaron renderizadores nuevos ni se afirma que se hayan renderizado todos los diagramas en esta entrega.
