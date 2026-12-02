# Instalación reproducible V1.0 — macOS y Windows

macOS Apple Silicon se ha validado localmente. Windows es una guía de instalación pendiente de validación; no se afirma que haya sido probado. No se distribuyen JDK, servidor, controladores ni datos institucionales dentro del repositorio.

## Dependencias y preparación

Consultar [DEPENDENCIAS.md](DEPENDENCIAS.md). Obtener JDK 8 de Azul, GlassFish Web Profile 4.1.1 de su archivo oficial, MySQL 8.4, Ant y los dos JAR desde fuentes oficiales. Verificar SHA-256 fijados en build-vscode.xml. No usar Connector/J 5.1.16 del proyecto legado.

Instalar fuera del repositorio. Mantener GlassFish (8080, 8181, 4848, 3700) y MySQL (3306) exclusivamente en 127.0.0.1; X Plugin deshabilitado. Proteger root mediante terminal, no argumentos ni archivos del proyecto. MySQL debe exigir TLS y disponer de CA válida. No usar root como cuenta de aplicación. No configurar inicio automático sin decisión del responsable.

## macOS

Rutas sugeridas: `~/tools/edugestion/`, JDK en `/Library/Java/JavaVirtualMachines/zulu-8.jdk/Contents/Home`.

```sh
export JAVA8_HOME="$(/usr/libexec/java_home -v 1.8)"
export JAVA_HOME="$JAVA8_HOME"
export GLASSFISH_HOME="$HOME/tools/edugestion/glassfish-4.1.1/glassfish4/glassfish"
export EDUGESTION_JDBC_JAR="$HOME/tools/edugestion/jdbc/mysql-connector-j/26.10.0/mysql-connector-j-26.10.0.jar"
export EDUGESTION_PDF_JAR="$HOME/tools/edugestion/pdf/openpdf/1.3.43/openpdf-1.3.43.jar"
ant -f build-vscode.xml verify identity-classes portal-classes
```

Ejecutar desde la raíz clonada. Alternativa a variables: copiar `config/development.local.properties.example` a `config/development.local.properties`, con rutas locales sin contraseñas.

## Windows (no probado)

Instalar JDK 8 x64 para CPU Windows x64, MySQL 8.4 x64 y Ant; GlassFish y JAR son independientes de la arquitectura. No instalar un binario macOS ARM64 en Windows.

Ejemplo PowerShell, sustituyendo rutas:

```powershell
$env:JAVA8_HOME='C:\tools\jdk8'
$env:JAVA_HOME=$env:JAVA8_HOME
$env:GLASSFISH_HOME='C:\tools\edugestion\glassfish4\glassfish'
$env:EDUGESTION_JDBC_JAR='C:\tools\edugestion\mysql-connector-j-26.10.0.jar'
$env:EDUGESTION_PDF_JAR='C:\tools\edugestion\openpdf-1.3.43.jar'
ant -f build-vscode.xml verify identity-classes portal-classes
```

Configurar PATH para Ant y JDK. En archivos .properties usar `/` o escapar `\\`. Antes de crear configuración privada, restringir mediante ACL de Windows el directorio `$HOME/.config/edugestion` al usuario propietario y administradores. Los permisos POSIX 600/700 no existen allí; el inicializador no sustituye una revisión de ACL. Los scripts .sh son comodidad macOS; en Windows ejecutar las clases Java directamente con classpath separado por `;`.

## Inicialización NUEVA, no sobre bases existentes

1. Iniciar manualmente MySQL con escucha local y TLS, según la instalación oficial. Verificar permisos administrativos CREATE DATABASE/TABLE/USER y GRANT. No ejecutar sobre instalaciones ajenas sin revisión.
2. Compilar `identity-classes`. Ejecutar el inicializador existente V001 en una terminal local. Primero inspeccionar y después, solo para una base vacía aprobada, inicializar. CA es un archivo externo de MySQL:

```sh
sh scripts/setup-identidad.sh /ruta/privada/ca.pem --inspect
sh scripts/setup-identidad.sh /ruta/privada/ca.pem --initialize-approved
```

Este proceso solicita root y Director de forma oculta, crea la cuenta técnica con secreto aleatorio privado y entrega una configuración fuera del repositorio. No hay contraseña predeterminada. La configuración contiene secretos operativos y debe conservarse con permisos privados. No copiar el truststore ni sus propiedades a Git.

Windows, desde terminal interactiva, equivalente:

```powershell
& "$env:JAVA8_HOME/bin/java.exe" -cp ".dev-build/identity-classes;$env:EDUGESTION_JDBC_JAR" Institucional.SetupLocal db/migrations/V001__identidad.sql C:/ruta/privada/ca.pem --inspect
# Tras revisar, sustituir --inspect por --initialize-approved.
```

3. Realizar y verificar respaldo/restauración antes de migrar una base con información. Compilar `portal-classes`; ejecutar `Institucional.MigrarLocal --inspect` y después `--apply`. Solicita root oculto y confirmación literal de respaldo restaurado. Verifica checksums, aplica V002–V006 pendientes en orden y concede privilegios por tabla; no DELETE ni privilegios globales. Para una instalación recién inicializada también se exige una copia verificada antes de avanzar.

```sh
"$JAVA8_HOME/bin/java" -cp ".dev-build/identity-classes:.dev-build/identity-test:$EDUGESTION_JDBC_JAR" Institucional.MigrarLocal --inspect
# La misma invocación con --apply realiza cambios persistentes.
```

En Windows reemplazar `:` del classpath por `;`. El helper no está ejecutado automáticamente por Ant ni por el servidor. DDL MySQL no es transaccional: ante error o versión parcial, detenerse, preservar y revisar; no reejecutar ciegamente ni borrar tablas.

4. Para TEST nuevo, `MigrarLocal --prepare-test` crea exclusivamente una base TEST inexistente, aplica V001–V006 y configura privilegios/configuración privada TEST. Si TEST ya existe, se detiene sin sobrescribirlo. No copia personas ni cuentas institucionales. Revisar ACL antes en Windows. Este flujo de instalación nueva se entrega compilado; no se ha reejecutado sobre la instalación actual para simular una instalación limpia.
5. Reproducir escenario según [ESCENARIO-PRUEBAS.md](ESCENARIO-PRUEBAS.md). No cargar fixtures en producción.

## Compilar y desplegar

```sh
ant -f build-vscode.xml verify war
"$GLASSFISH_HOME/bin/asadmin" deploy --upload=true --force=true --name WebEducativa --contextroot /WebEducativa dist-vscode/WebEducativa.war
```

Iniciar un dominio solo después de verificar sus listeners locales y su JDK 8. No reiniciar un dominio activo innecesariamente. Configurar temporalmente AS_JAVA/JAVA_HOME; no depender del JDK del editor. Si macOS bloquea acceso a Documents, copiar únicamente el WAR a un temporal privado y subirlo con `--upload=true`; no desactivar protecciones.

Para TEST desplegar el mismo WAR con nombre/contexto WebEducativaTest; Database selecciona su configuración privada independiente. Login institucional y TEST en README. La consola administrativa nunca se publica.

VS Code es editor; el build oficial es build-vscode.xml. El proyecto NetBeans legado se conserva como referencia y no sustituye esta secuencia. No reutilizar credenciales, rutas personales ni datos del equipo del autor.

## Primera cuenta IT — Fase 05

Aplicar V006 solo después de respaldo verificado. Compilar portal-classes; ejecutar en una terminal local `Institucional.BootstrapIT --institutional usuario-autorizado` con el mismo classpath de MigrarLocal. Solicita contraseña y confirmación ocultas; no hay clave predeterminada. Requiere catálogo institucional configurado y cero cuentas IT existentes. No sobrescribe ni restablece otras cuentas. Para TEST independiente utilizar `--test it-demof05`; jamás reutilizar la cuenta institucional. En Windows usar classpath `;`, pendiente de validación.

MigrarLocal actualizado concede SELECT/INSERT de auditoría, sin UPDATE/DELETE. No se necesita UPDATE sobre roles; el bloqueo transaccional reutiliza configuracion_operativa. Tras el primer IT, las demás cuentas IT/Director se crean desde el panel con autorización de IT, no desde un endpoint de bootstrap.

Recuperación de Director: iniciar como IT, seleccionar director1 y restablecer mediante formulario enmascarado con confirmación/motivo; obliga cambio posterior y revoca sesiones. Ver MANUAL-IT.md. La utilidad de primera cuenta no debe usarse para recuperar/reemplazar un IT existente.
