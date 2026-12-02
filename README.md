# EduGestión Secundaria — V1.0

Aplicación de Integrador I con **Java 8, Java EE 7 (`javax.*`), JSP, Servlets, servicios, DAO, JDBC, MySQL 8.4 y GlassFish 4.1.1**. Contexto `/WebEducativa`; compilación con Apache Ant.

## Administración IT — Fase 05

Rol IT de máxima autoridad de usuarios/seguridad, con panel privado, altas de los cuatro roles, edición, bloqueo temporal/desbloqueo, estados, restablecimiento enmascarado, revocación de sesiones y auditoría. IT no modifica operaciones académicas. V006 amplía roles; siguen **48 tablas**. Autenticación compartida y redirección automática por rol.

- [Manual IT y recuperación de director1](docs/MANUAL-IT.md).
- [Matriz de permisos](docs/ROLES-PERMISOS.md) · [entrega y pruebas Fase 05](docs/FASE05.md).
- TEST IT: `it-demof05`; contraseña elegida en terminal. No se modificaron las contraseñas existentes.

## Entrega V1.0 — Fase 04

**48 tablas** (V001–V005). Cierre global del año por Director, boletas definitivas tras cierre, anulación controlada de evaluaciones, reapertura extraordinaria auditada y reingreso conservando matrícula e historial. Mantiene la separación institucional / TEST / DEMO y el diseño existente.

- [Instalación macOS y Windows](docs/INSTALACION.md) — Windows no probado.
- [Manual de usuario por rol](docs/MANUAL-USUARIO.md).
- [Arquitectura y base de datos](docs/ARQUITECTURA-BD.md) · [diagramas](docs/diagramas/MAPA-MODULOS.md).
- [Escenario TEST y cuentas](docs/ESCENARIO-PRUEBAS.md) · [guía de sustentación](docs/GUIA-SUSTENTACION.md).
- [Trazabilidad RF/RNF](docs/TRAZABILIDAD.md) · [complemento al informe original](docs/COMPLEMENTO-INFORME.md).
- [Dependencias](docs/DEPENDENCIAS.md) · [respaldo/restauración](docs/RESPALDO-RESTAURACION.md).
- [Entrega y pruebas Fase 04](docs/FASE04.md) · [revisión previa a GitHub](docs/REVISION-GITHUB.md).

No hay credenciales predeterminadas ni datos institucionales para descargar. No ejecutar migraciones/cargas sobre una instalación existente sin revisar versión y respaldo. No se ha hecho push; la publicación pública del historial conserva un hallazgo de ruta personal pendiente de resolución.

## Núcleo administrativo — Fase 01 (conservado)

El módulo institucional privado permite:

- Autenticación por rol, PBKDF2, CSRF, sesiones versionadas, cambio obligatorio y restablecimiento seguro.
- Registrar/listar estudiantes y docentes; consultar y editar fichas y gestionar estados sin borrar historial.
- Configurar años escolares y exactamente tres trimestres ordenados sin superposición.
- Gestionar primero a quinto de secundaria, aulas, capacidades, secciones, cursos y oferta por sección.
- Registrar apoderados, vínculos secundarios y un principal por matrícula anual.
- Matricular estudiantes existentes, controlar duplicidad y vacantes concurrentemente, autorizar sobrecupo de sección y trasladar conservando historial.
- Asignar responsables docentes y tutores, conservar reemplazos y consultar carga vigente.
- Auditar las operaciones confirmadas dentro de sus transacciones.

La Fase 01 contiene 22 tablas (V001/V002); V003 añade 18 de operaciones, para un total de **40 tablas**; V004 añade cuatro tablas de portal y comunicados, alcanzando **44 tablas**. La propuesta previa de 37 tablas sigue siendo un antecedente, no una implementación automática.

La demo conserva once pantallas con datos ficticios y sin persistencia. Nunca utiliza los registros institucionales.

## Operaciones académicas — Fase 02

Horarios persistentes sin solapamientos de docente/aula/sección; rúbrica institucional versionada; evaluaciones y notas en borrador/publicadas; simulador estudiantil sin escrituras; asistencia por clase e historial; cierres y correcciones autorizados; resultados trimestrales/anuales y recuperación exclusivamente anual, con política A/B/C elegida por el Director.

Las ponderaciones iniciales de MySQL son 30 % tareas, 30 % prácticas y 40 % exámenes. Los pendientes aportan cero provisional conservando su estado; el alumno nunca recibe valores de borradores. Motor BigDecimal común: dos decimales HALF_UP y luego entero HALF_UP para oficiales. Aprobación oficial desde 12.

Rutas `/WebEducativa/institucional/operaciones/`: `horarios`, `rubrica`, `evaluaciones`, `calificaciones`, `asistencia`, `solicitudes`, `resultados`, `recuperaciones`. Accesibles desde los paneles, con permisos y propiedad validados en el servidor.

[Modelo, reglas, respaldo, pruebas y límites de Fase 02](docs/FASE02.md).

Validación final: 141 comprobaciones de identidad, 65 administrativas y 78 de operaciones aprobadas en la base aislada; compilación y despliegue local verificados. Se preservaron las cuentas existentes. No se hizo push.

## Acceso local

- Login: http://127.0.0.1:8080/WebEducativa/institucional/login
- Panel: http://127.0.0.1:8080/WebEducativa/institucional/panel
- Gestión: `/WebEducativa/institucional/academico/` seguida de `configuracion`, `secciones`, `cursos`, `ofertas`, `apoderados`, `matriculas`, `asignaciones`, `tutorias` o `fichas`.
- Registro de identidad: `/WebEducativa/institucional/estudiantes` y `/WebEducativa/institucional/docentes`.
- Demo: http://127.0.0.1:8080/WebEducativa/demo/inicio

Los módulos académicos exigen DIRECTOR en filtro y servicio. DOCENTE y ESTUDIANTE mantienen sus paneles/perfiles; sus operaciones académicas están disponibles en Fase 02. No se publican credenciales predeterminadas.

Las URL institucionales no admiten parámetros arbitrarios. El login acepta únicamente el seguimiento `utm_source` validado para redirigir inmediatamente a su URL limpia; no relaja autenticación ni acepta IDs en URL.

## Arquitectura

`Navegador → Filtro → Servlet → Servicio transaccional → DAO → MySQL`

- `Institucional`: identidad y núcleo académico real.
- `Demo`: catálogo sintético independiente y JSP bajo WEB-INF.
- `DAO`, `Servlet`, `Conexion` antiguos: conservados para referencia; `/login` y `/app/*` siguen bloqueados. Su esquema y conexión antigua no deben habilitarse directamente.
- Recursos CSS/JS locales; las vistas institucionales reutilizan el menú azul, tarjetas y tablas de la demo sin conectarla a MySQL.

## Entorno validado

macOS ARM64, Zulu `1.8.0_512`, Ant `1.10.18`, GlassFish `4.1.1 Web Profile`, MySQL `8.4.13` y Connector/J `26.10.0`. No se instaló ningún framework nuevo. Windows se documenta en `docs/IDENTIDAD_REAL.md`; no se afirma haberlo probado.

```sh
export JAVA8_HOME="$(/usr/libexec/java_home -v 1.8)"
export JAVA_HOME="$JAVA8_HOME"
export AS_JAVA="$JAVA8_HOME"
export ANT_HOME="/opt/homebrew/opt/ant/libexec"
export GLASSFISH_HOME="$HOME/tools/edugestion/glassfish-4.1.1/glassfish4/glassfish"
export EDUGESTION_JDBC_JAR="$HOME/tools/edugestion/jdbc/mysql-connector-j/26.10.0/mysql-connector-j-26.10.0.jar"
```

El build valida la versión y la integridad fijada del controlador externo. No descarga dependencias. No guardar contraseñas en estas variables.

## Compilación y pruebas

```sh
"$JAVA8_HOME/bin/java" -jar "$ANT_HOME/lib/ant-launcher.jar" -f build-vscode.xml verify
"$JAVA8_HOME/bin/java" -jar "$ANT_HOME/lib/ant-launcher.jar" -f build-vscode.xml identity-test demo-test operaciones-test war
```

Salida: `dist-vscode/WebEducativa.war`. El build no inicia servicios ni despliega automáticamente.

Las pruebas de integración **solo escriben en `educagestion_test` y utilizan `/WebEducativaTest`**. Requieren esa base/configuración privada y un despliegue aislado previo; no se ejecutan contra `director1`.

```sh
"$JAVA8_HOME/bin/java" -jar "$ANT_HOME/lib/ant-launcher.jar" -f build-vscode.xml -Didentity.integration.confirm=true identity-integration academic-integration operaciones-integration
```

La configuración de prueba se encuentra fuera del repositorio, en `~/.config/edugestion/database-test.properties`. Las cuentas TEST se inactivan; sus datos se preservan. Nunca usar las pruebas como inicializador de producción.

## Migraciones y despliegue

- V001 inicializa exclusivamente una base nueva/vacía. No repetirla sobre la instalación existente.
- V002 y V003 son aditivas y requieren respaldo consistente verificado. No contienen borrados ni reseteos de cuentas.
- La cuenta operativa no ejecuta DDL: aplicar migraciones con una cuenta administrativa desde una terminal local con entrada oculta.
- La fase añade permisos SELECT/INSERT/UPDATE por tabla; roles y migraciones solo SELECT, grados SELECT/UPDATE, auditoría solo INSERT. No concede DELETE ni GRANT OPTION a la aplicación.

Despliegue, con listeners ya restringidos a 127.0.0.1:

```sh
"$GLASSFISH_HOME/bin/asadmin" --host 127.0.0.1 --port 4848 deploy --upload=true --force=true --name WebEducativa --contextroot /WebEducativa /ruta/privada/WebEducativa.war
```

`--upload=true` evita depender del acceso del proceso GlassFish a Documents en macOS. No desactivar protecciones del sistema. No hay inicio automático configurado; el acceso público requiere un mecanismo separado aprobado. El proceso cloudflared ajeno a este proyecto no se modifica.

## Portal institucional — Fase 03

Paneles reales por rol, configuración institucional, comunicados versionados y segmentados con lecturas individuales, 25 reportes (HTML/CSV/PDF/impresión) y boletas propias. El estudiante solo recibe notas publicadas. Los documentos distinguen resultados oficiales/provisionales y no son certificados del MINEDU.

OpenPDF 1.3.43 externo para Java 8: `~/tools/edugestion/pdf/openpdf/1.3.43/openpdf-1.3.43.jar` (`EDUGESTION_PDF_JAR` o `-Dpdf.jar`). Ant verifica SHA-256; no requiere Maven. Procedencia/licencias y límites en [docs/FASE03.md](docs/FASE03.md).

- Acceso real: http://127.0.0.1:8080/WebEducativa/institucional/login
- Acceso TEST: http://127.0.0.1:8080/WebEducativaTest/institucional/login
- Escenario ficticio idempotente: `/bin/bash scripts/escenario-test.sh`; contraseñas ocultas en terminal, nunca en Git.
- QA: targets `portal-classes` y `portal-integration`; este último escribe exclusivamente en educagestion_test.

## Documentación y alcance pendiente

- [Fase 01: modelo, reglas, pruebas, respaldos y rutas](docs/FASE01.md).
- [Identidad, seguridad y configuración](docs/IDENTIDAD_REAL.md).
- [Registro histórico de pruebas](docs/PRUEBAS_IDENTIDAD.md).
- [Alcance exclusivo de la demo](docs/DEMO.md).

[Fase 03: modelo, permisos, paneles, comunicados, reportes, respaldo, QA y acceso TEST](docs/FASE03.md). Fase 04 incorpora cierre global, anulación y reapertura extraordinaria. La publicación institucional segura por Internet permanece fuera de esta entrega; revisar los límites vigentes en docs/FASE04.md. Registrar un docente no crea horarios ficticios.

El informe académico original se conserva intacto. V002/V003 desarrollan su alcance académico y preserva las mejoras posteriores: separación persona/cuenta, PBKDF2, historial y auditoría. No sustituye los diagramas originales.

Bootstrap 5.3.3 y su licencia MIT se conservan en `web/assets/vendor/bootstrap/`. El repositorio no añade una licencia general de reutilización. GitHub aloja el código, no ejecuta esta aplicación Java EE.

### IT remoto con TOTP
Los cuatro roles admiten nombres de usuario sin correo y comparten el acceso institucional. IT remoto exige contraseña **y** autenticador TOTP; primero debe vincularlo desde el Mac mediante `/WebEducativa/institucional/mfa`. Véase [manual IT](docs/MANUAL-IT.md) y [seguridad](docs/SEGURIDAD_ENTREGA.md). El proxy necesita su integración explícita y prueba personal antes de publicar; compilar Java no activa el túnel.

### Fase 07 desplegada en institucional
Mi perfil para cuatro roles y corrección de identidad exclusiva de IT. Artefacto validado `.dev-build/fase07/WebEducativa-fase07.war` desplegado por autorización expresa, conservando el enlace público. No requiere migración. Alcance, verificación humana y pruebas: [Fase 07](docs/FASE07.md).

### Fase 07.1
Formulario de personas unificado y compacto; alta inicial/contacto sin fricción y confirmación solo para corregir identidad existente. Documentación y pruebas acotadas: [Fase 07.1](docs/FASE071.md).
