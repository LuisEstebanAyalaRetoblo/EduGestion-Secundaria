> Estado actual: las operaciones de Fase 02 y V003 se documentan en FASE02.md. La seguridad de identidad descrita aquí se conserva.

# Estado posterior: V002 y núcleo académico

El núcleo V001 descrito aquí está implementado. La Fase 01 añade catorce tablas y gestión académica: ver [FASE01.md](FASE01.md). Las restricciones y procedimientos de identidad se conservan.

# Núcleo institucional privado

## Estado y alcance

Esta entrega incorpora un núcleo de identidad independiente de las once pantallas de demostración. El código real utiliza `/WebEducativa/institucional/*`; el ficticio conserva `/WebEducativa/demo/*` sin cambios de catálogo.

La propuesta de 37 tablas continúa siendo un diseño futuro. V001 contiene ocho tablas: seis de identidad/auditoría y dos de soporte. V002 implementa matrícula y asignaciones; notas, cierres y recuperaciones siguen pendientes.

La validación ejecutada se registra separadamente en `PRUEBAS_IDENTIDAD.md`. La presencia de código no implica una prueba aprobada.

## Arquitectura implementada

```mermaid
flowchart LR
 Navegador --> InstitutionFilter
 InstitutionFilter --> InstitutionServlet
 InstitutionServlet --> CoreService
 CoreService --> IdentityDao
 CoreService --> AuditDao
 IdentityDao --> MySQL
 AuditDao --> MySQL
 InstitutionServlet --> JSP
```

El filtro valida localhost y Host, rechaza cabeceras de proxy no confiables, limita las rutas y métodos, valida CSRF y revalida la sesión contra la cuenta activa y su versión de autenticación. La demo y los DAO antiguos no se utilizan para autenticar ni registrar personas.

El servicio controla una sola conexión y una transacción para persona, cuenta, perfil y auditoría. Los DAO no hacen commit. Un fallo revierte las cuatro operaciones; no se crea una matrícula para simplificar el alta.

## Datos y relaciones

```mermaid
erDiagram
 personas ||--o| usuarios : identifica
 roles ||--o{ usuarios : autoriza
 personas ||--o| estudiantes : perfil
 personas ||--o| docentes : perfil
 usuarios ||--o| estudiantes : cuenta
 usuarios ||--o| docentes : cuenta
 usuarios o|--o{ auditoria_eventos : actor
```

- `personas`: nombre, documento con tipo y país, nacimiento y contactos; documento único.
- `roles`: DIRECTOR, DOCENTE y ESTUDIANTE, sin un rol apoderado inventado.
- `usuarios`: nombre único insensible a mayúsculas, hash autocontenido, cambio obligatorio, cuenta activa y versión para revocar sesiones. El Director inicial no necesita un documento personal.
- `estudiantes` / `docentes`: perfil, persona y cuenta únicos, código generado mediante un ID autoincremental confirmado. Docente incluye especialidad.
- `auditoria_eventos`: actor, fecha, acción, entidad, cambios permitidos y motivo. La cuenta operativa solo tiene INSERT en esta tabla.
- `schema_migrations`: versión/checksum de DDL.
- `auth_intentos`: cinco fallos por nombre normalizado en quince minutos; se aplica también a nombres inexistentes. La clave es un digest, no una contraseña.

No se vincula automáticamente un documento existente a una cuenta nueva: se rechaza como duplicado, evitando apropiación de identidades o sobrescritura. Un flujo de múltiples perfiles requerirá una entrega específica.

## Documentos

DNI: exactamente ocho dígitos, guardados como texto para conservar ceros. CE: política estructural local de 6–12 caracteres alfanuméricos. Pasaporte: 6–20 caracteres alfanuméricos más país emisor de dos letras. Los formatos de CE/pasaporte no prueban vigencia ni identidad legal y deben ajustarse a las variantes institucionales aprobadas antes de producción. No hay consulta a RENIEC, Migraciones ni fuentes externas.

## Contraseñas y entrega única

PBKDF2-HMAC-SHA256, 600 000 iteraciones, sal aleatoria de 128 bits y derivado de 256 bits. Cada hash codifica algoritmo, coste, sal y derivado; no se admite SHA-256 simple en el núcleo nuevo.

Las temporales provienen de SecureRandom (192 bits). Los nombres de usuario usan un identificador aleatorio sin DNI; las colisiones se rechazan por UNIQUE y se reintentan con otro candidato. Los códigos usan IDs generados por MySQL, nunca MAX(id)+1.

Las credenciales temporales solo existen en memoria durante la respuesta POST exitosa. No se guardan en sesión, auditoría ni URL. Se aplica no-store y se rota el token de formulario para rechazar reenvíos. Volver al listado no permite recuperarlas; se emite una nueva temporal si se necesita.

La contraseña personal debe tener 12–128 caracteres y ser distinta de la anterior. Se recomienda una frase única y un gestor de contraseñas. Restablecer o cambiar contraseña incrementa auth_version y revoca otras sesiones.

## Permisos

- Director: registrar/listar estudiantes y docentes, restablecer sus temporales y consultar panel administrativo.
- Docente: panel/perfil propio y contraseña. Sin asignaciones académicas ficticias.
- Estudiante: panel/perfil propio y contraseña. Sin matrícula ficticia.
- Cambio pendiente: solo formulario de contraseña y cierre de sesión.

No existen endpoints que acepten un ID para consultar perfiles ajenos. El filtro y el servicio verifican los permisos. Las rutas antiguas `/app/*` y `/login` conservan su bloqueo.

## Sesiones y red

ID de sesión regenerado al autenticar y cambiar contraseña. Cookies HttpOnly, SameSite=Strict y Secure cuando el contenedor recibe HTTPS directo. No se confía en X-Forwarded-Proto de un visitante. El transporte por URL se deshabilita y las sesiones caducan a los veinte minutos.

El acceso HTTP de esta fase solo se permite desde loopback, con Host localhost/127.0.0.1. No es un despliegue institucional público. El túnel y su proxy no se amplían; solo permiten las rutas ficticias existentes. Habilitar datos reales por Internet requiere autorización y revisión independientes.

MySQL debe escuchar solo en 127.0.0.1 y tener el protocolo X deshabilitado. JDBC usa TLS VERIFY_CA con la CA del servidor local, sin desactivar validación. La cuenta `edugestion_app` exige SSL y no dispone de CREATE/DROP/GRANT/DELETE ni de UPDATE/DELETE sobre auditoría. Root se utiliza únicamente en el inicializador local.

## Inicialización y migración

1. Revisar `db/migrations/V001__identidad.sql` y respaldar cualquier instalación que ya tenga datos.
2. Iniciar MySQL privado con TLS y CA válida; no ejecutar una inicialización de datos si ya existe un datadir.
3. Compilar `identity-classes` con las mismas variables del build.
4. Ejecutar `scripts/setup-identidad.sh /ruta/al/ca.pem` desde una terminal real.
5. Introducir la contraseña de root en el aviso oculto; elegir el usuario y contraseña inicial del Director y confirmar.
6. El inicializador verifica que educagestion no tenga tablas y que no exista la cuenta operativa. En cualquier conflicto se detiene sin borrar información.
7. Crea el esquema, registra checksum, crea Director con cambio obligatorio y concede privilegios mínimos al usuario operativo.
8. La configuración operativa y truststore se guardan fuera del repositorio, por defecto en `~/.config/edugestion/`. En macOS tienen permisos 600 y directorio 700. No se deben copiar al proyecto.

El archivo privado contiene exclusivamente el secreto de conexión del usuario técnico y los parámetros TLS, protegidos por permisos; **no contiene la contraseña de root ni la contraseña del Director o titulares**. En entornos de producción debe sustituirse por gestión de secretos del sistema/servidor. Ninguna credencial se versiona.

El DDL de MySQL hace commits implícitos. Una falla durante la migración puede dejar estructura parcial: no se promete rollback del DDL ni se elimina automáticamente. Se requiere diagnóstico antes de reintentar. El rollback transaccional descrito aplica a los registros institucionales, no a CREATE TABLE/CREATE USER.

## Ejecutar localmente

Configura JDK 8, Ant, GlassFish y EDUGESTION_JDBC_JAR conforme a README. Opcionalmente usa `-Dedugestion.config=/ruta/privada/database.properties` o EDUGESTION_CONFIG (solo ruta, no contraseña). La ruta predeterminada funciona cuando GlassFish corre con el mismo usuario del inicializador.

```sh
"$JAVA8_HOME/bin/java" -jar "$ANT_HOME/lib/ant-launcher.jar" -f build-vscode.xml identity-test demo-test war
"$GLASSFISH_HOME/bin/asadmin" --interactive=false --host 127.0.0.1 --port 4848 deploy --upload=true --force=true --name WebEducativa --contextroot /WebEducativa "$PWD/dist-vscode/WebEducativa.war"
```

Entrada privada: `http://127.0.0.1:8080/WebEducativa/institucional/login`.

Los listados y perfiles muestran solo datos reales; la demo mantiene su catálogo sintético separado. La existencia del registro en MySQL no habilita matrícula ni asignaciones.

## Windows

No se modifican servicios de Windows desde esta entrega. No se han ejecutado pruebas en Windows: el entorno disponible es macOS ARM64.

1. Instalar JDK 8, Ant, GlassFish 4.1.1 y MySQL 8.4 únicamente con autorización del propietario.
2. Configurar MySQL solo en loopback, protocolo X deshabilitado y TLS; usar la CA de esa instalación.
3. Crear una carpeta privada para configuración y restringir su ACL al usuario que ejecutará GlassFish antes del inicializador. No basta asumir permisos POSIX en Windows.
4. Definir JAVA8_HOME, JAVA_HOME, AS_JAVA, ANT_HOME, GLASSFISH_HOME y EDUGESTION_JDBC_JAR con rutas reales. No versionar rutas personales.
5. Compilar identity-classes y ejecutar desde PowerShell:

```powershell
& "$env:JAVA8_HOME/bin/java.exe" -cp ".dev-build/identity-classes;$env:EDUGESTION_JDBC_JAR" Institucional.SetupLocal db/migrations/V001__identidad.sql C:/ruta/privada/ca.pem
```

6. El separador de classpath en Windows es `;`. Proteger `%USERPROFILE%/.config/edugestion` o configurar una ruta privada explícita. Ejecutar GlassFish bajo ese mismo usuario.
7. Seguir el despliegue de README y comprobar rutas privadas, sesiones, TLS y persistencia antes de la exposición.

## Comparación académica

Se conserva el informe original. El diagrama de implementación de esta entrega representa composición persona/cuenta/perfiles y la capa de servicios; no afirma la herencia de entidades del diagrama conceptual antiguo. RNF-05 se mejora con derivación de contraseña con sal. RF-01, RF-02, RF-03 (altas/listados de este núcleo) y RF-08 tienen implementación nueva; los procesos académicos restantes permanecen pendientes.

El usuario Director no puede editar nombres de usuario ni cambiar roles desde esta entrega; esas funciones de la propuesta ampliada no se presentan como realizadas. Los restablecimientos implementados se limitan a cuentas activas de Docente y Estudiante. Una recuperación administrativa del Director requerirá un procedimiento local adicional autorizado.

## Diagrama de clases del núcleo

```mermaid
classDiagram
 class InstitutionFilter
 class InstitutionServlet
 class CoreService {
  autenticar()
  registrar()
  cambiarClave()
  restablecer()
  listar()
  perfil()
 }
 class IdentityDao
 class AuditDao
 class Database
 class Passwords
 class Cuenta
 class PersonaInput
 InstitutionFilter --> CoreService : revalida
 InstitutionServlet --> CoreService : operaciones
 InstitutionServlet --> PersonaInput : valida formulario
 CoreService --> IdentityDao : conexión compartida
 CoreService --> AuditDao : misma transacción
 CoreService --> Database : abre conexión
 CoreService --> Passwords : deriva y verifica
 CoreService --> Cuenta : devuelve identidad sin hash
```

### Reintentos de inicialización

El inicializador acepta `--inspect` después de la ruta CA: solicita root mediante entrada oculta y consulta existencia de la base, nombres de tablas, número de cuentas operativas y número de Directores. No consulta ni imprime hashes o contraseñas. La inspección crea únicamente un almacén de confianza local nuevo, nunca cambia datos MySQL.

Las contraseñas iniciales inválidas se vuelven a solicitar antes de ejecutar DDL. Un reintento sobre una base vacía puede continuar; si hay tablas o cuentas existentes sin configuración privada, se detiene preservando todo para revisar una recuperación específica. No se asume que un DDL parcialmente ejecutado pueda repetirse con seguridad. Una configuración privada existente nunca se sobrescribe. El lanzador local reutiliza únicamente el proceso MySQL aislado cuyo PID y argumentos coinciden íntegramente; no lo reinicia ni lo detiene.

### Diagnóstico de X Plugin y autorización de escritura

Con X Plugin deshabilitado, la lectura directa de `@@mysqlx_port` puede producir error de variable desconocida. El diagnóstico reproduce esa consulta de solo lectura y muestra únicamente el mensaje exacto si corresponde al error 1193 y al formato de variable desconocida; otros mensajes no se imprimen indiscriminadamente porque podrían contener secretos. Las comprobaciones operativas usan `SHOW GLOBAL VARIABLES`, que admite ausencia de la variable, y verifican X Plugin inactivo y cifrado TLS negociado.

El modo `--inspect` no ejecuta DDL ni crea cuentas. Para inicializar se requiere aprobación del administrador y la opción explícita `--initialize-approved`; omitirla impide cambios MySQL. Se conservan las ocho tablas de V001 y los privilegios mínimos documentados. Las pruebas de integración escriben registros sintéticos y deben ejecutarse después de esa autorización.

### Verificación de privilegios previa a V001

La comprobación anterior que exigía literalmente `GRANT ALL PRIVILEGES ON *.*` era insuficiente: MySQL puede enumerar privilegios. Se interpreta `SHOW GRANTS FOR CURRENT_USER` sin imprimir destinatarios: CREATE de base, CREATE en las ocho tablas, REFERENCES en roles/personas/usuarios, INSERT para datos iniciales, SELECT de roles, CREATE USER global y capacidad de delegar cada privilegio operativo mediante GRANT OPTION. Los permisos de roles o revocaciones parciales que requieran expansión se marcan para revisión, sin afirmar que falten necesariamente. También se comprueba read_only/super_read_only. No se ejecutan DDL de prueba ni se crean usuarios temporales para validar privilegios.

Plan pendiente de aprobación: crear educagestion (InnoDB en tablas, utf8mb4); ejecutar V001 en orden schema_migrations, roles, personas, usuarios, estudiantes, docentes, auditoria_eventos, auth_intentos; insertar tres roles y huella SHA-256 de V001; crear Director con hash PBKDF2, cambio obligatorio y auditoría en transacción; crear edugestion_app@127.0.0.1 con caching_sha2_password y REQUIRE SSL; conceder exclusivamente SELECT/INSERT/UPDATE en personas, usuarios, estudiantes, docentes y auth_intentos, SELECT en roles e INSERT en auditoria_eventos. No se conceden DELETE, DDL, GRANT OPTION ni edición de auditoría. Crear archivo operativo privado 0600 fuera del repositorio, con secreto técnico de conexión y almacén de CA, sin almacenar root ni contraseña humana del Director. DDL y gestión de cuentas implican commits: un fallo parcial se preserva y exige revisión, no se promete rollback global del bootstrap.

### Ajustes comprobados en GlassFish/MySQL

La lectura transaccional de cuenta usa `FOR UPDATE OF u`: solo bloquea usuarios y no exige UPDATE en roles. JDBC fija `fallbackToSystemKeyStore=false`, porque GlassFish configura un keystore de servidor que no debe usarse como identidad TLS cliente de MySQL; conserva VERIFY_CA. Pruebas locales de registro y autenticación completadas; informe en PRUEBAS_IDENTIDAD.md. El usuario inicial fue elegido como director1 por el propietario; nunca se cambió su contraseña desde las pruebas.

### Recuperación administrativa local de director1

El restablecimiento web solo acepta docentes y estudiantes. La recuperación del Director utiliza `scripts/java/Institucional/ResetDirectorLocal.java`, fuera del WAR, después de autorización explícita del propietario. El lanzador `scripts/restablecer-director-local.sh --apply` requiere JAVA8_HOME y EDUGESTION_JDBC_JAR, sin secretos en variables ni argumentos. No ejecutarlo como prueba: modifica la credencial.

Solicita nueva contraseña y confirmación mediante Console.readPassword, verifica el Director activo y reutiliza Passwords, IdentityDao.cambiarHash y AuditDao. Cambia exclusivamente credencial_hash, debe_cambiar_clave y auth_version de director1, y añade RESET_DIRECTOR_LOCAL en la misma transacción. El actor de auditoría es NULL, con origen CLI_LOCAL y motivo de recuperación autorizada: no atribuye falsamente una autenticación web al Director. La comprobación de versión existente revoca la autorización de sesiones anteriores en su siguiente solicitud institucional.

Compara en memoria los demás usuarios y las tablas legibles antes y después; no imprime ni guarda las huellas o datos. No solicita nuevos privilegios sobre auditoría ni schema_migrations: esas tablas no pueden leerse con la cuenta operativa; únicamente se inserta el evento de auditoría. No cambia auth_intentos ni elimina bloqueos temporales de acceso. La contraseña recién elegida será temporal porque se exige cambiarla al entrar. Contraseñas y hashes nunca se imprimen. Ante error o cambios concurrentes se revierte la transacción; un error de comunicación al confirmar requiere revisión antes de reintentar.
