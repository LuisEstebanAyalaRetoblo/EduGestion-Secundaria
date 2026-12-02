# Administración IT — Fase 05

IT es la máxima autoridad de identidad y seguridad. No reemplaza al Director en decisiones académicas y no puede modificar calificaciones, asistencia, cierres ni resultados.

## Acceso y panel

Entrar por `/WebEducativa/institucional/login`. La misma autenticación PBKDF2 y sesión versionada redirige automáticamente al panel IT. Acceso directo: `/WebEducativa/institucional/it/panel`; usuarios: `/institucional/it/usuarios`; auditoría: `/institucional/it/auditoria` (anteponer el contexto).

TEST usa `/WebEducativaTest/institucional/login` y la cuenta ficticia **it-demof05**, con contraseña elegida en terminal. La cuenta institucional fue creada con el usuario solicitado por su titular; no se publica su identificador personal en el repositorio. No hay contraseñas predeterminadas. Las cuentas previas y sus contraseñas se conservaron.

Dashboard: usuarios totales, activos, inactivos y bloqueados temporalmente. Bloqueados puede solaparse con activo/inactivo; no son cuatro grupos disjuntos. Buscar por usuario o nombre, filtrar rol/estado y seleccionar página. Listado de 20 filas, orden estable por ID. No aparecen hashes ni contraseñas.

## Gestión

- Crear IT/Director: usuario y contraseña inicial enmascarada, confirmación y motivo. Se utiliza cuenta administrativa sin persona obligatoria; no inventar DNI, nombre o nacimiento.
- Crear Docente/Estudiante: completar persona/documento/país/nacimiento y datos exigidos por su ficha. Reutiliza el alta compartida de CoreService/IdentityDao para mantener persona, usuario y perfil, sin matrícula ni asignación automática. Debe cambiar su contraseña inicial al ingresar.
- Seleccionar cuenta para cambiar usuario, actualizar datos de una persona existente, activar/desactivar, bloquear/desbloquear, revocar sesiones o restablecer contraseña. Motivo de 5–500 caracteres obligatorio.
- Usuarios: 3–40 caracteres ASCII, letras/números/@/./_ /+/-; comparación insensible a mayúsculas. Referencias por ID, no por nombre. Un cambio revoca sesiones; si había bloqueo se conserva en el nuevo nombre. Para modificar tu propio usuario, confirmar contraseña actual; después volver a ingresar con el nuevo usuario.
- No hay cambio de rol. La eliminación física solo está disponible para cuentas sin dependencias históricas protegidas, con confirmación exacta del usuario y motivo; no permite autoeliminación ni dejar sin IT activo. Con historial, usar desactivación. Para separar responsabilidades crear otra cuenta con aprobación, sin reconvertir fichas ni destruir historial.
- Bloquear usa el mecanismo existente de **15 minutos**, no un bloqueo permanente. Revoca sesiones; desbloquear limpia intentos y revoca sesiones igualmente. Desactivar es una restricción persistente, separada del bloqueo temporal. No se permite auto-bloqueo ni auto-desactivación.
- Debe permanecer al menos un IT activo; las operaciones se serializan con el mutex operativo existente. Se prohíbe auto-desactivarse incluso cuando haya otros IT.
- La cuenta IT personal cambia su contraseña desde «Mi contraseña», validando la actual. No se restablece a sí misma desde el formulario administrativo. Las cuentas administrativas sin persona no tienen datos documentales ficticios para editar.

## Recuperar director1 desde IT

1. Ingresar como IT en el entorno institucional, no en TEST.
2. Ir a Usuarios, buscar `director1`, verificar rol DIRECTOR y seleccionar Administrar.
3. Usar «Restablecer contraseña temporal»: introducir y confirmar una nueva contraseña de 12–128 caracteres en campos enmascarados; escribir motivo sin secretos y confirmar.
4. La operación exige cuenta activa, genera sal/hash PBKDF2 nuevo, activa cambio obligatorio, desbloquea intentos, revoca sesiones y audita sin contraseña.
5. Entregar el secreto por un canal privado; el Director ingresa y cambia su contraseña provisional antes del panel académico.

La Fase 05 **no ejecutó ese restablecimiento sobre director1**. El procedimiento queda disponible para su titular; no se solicitan contraseñas en el chat. No usar la cuenta real para pruebas automatizadas.

## Auditoría

Consulta paginada de actor, fecha, acción, entidad/cuenta afectada, cambios y motivo. Solo lectura, sin edición del historial. Los identificadores derivados de intentos de autenticación se omiten de la vista; no se muestran hashes de credenciales. Los cambios de usuario/estado detallan valores anteriores/nuevos; los cambios personales registran campos modificados, no secretos ni copias indiscriminadas de datos personales.

No incluir contraseñas en motivos o campos de texto. No capturar formularios de contraseña en una exposición. Todas las rutas siguen restringidas a localhost y nunca se habilitaron en un túnel público.

## Corrección BUG-IT-001

El ingreso y el cambio de clave IT utilizan la URL canónica /institucional/it/panel. Los formularios tienen destinos POST explícitos. Si conservabas una página 405 anterior, abre de nuevo el login; no reutilices su formulario viejo. Ver docs/incidentes/BUG-IT-001.md para causa y pruebas.

## Navegación de contraseña — BUG-IT-002

Durante un cambio voluntario se conserva el menú IT (panel, usuarios, auditoría y contraseña), sin opciones académicas. Durante el cambio obligatorio solo se permite actualizar la contraseña o cerrar sesión; no se muestran accesos a módulos. El mismo componente compartido conserva los menús autorizados de Director, Docente y Estudiante. Backend y CSRF permanecen sin cambios.

## Fase 06

Administrar → Eliminar permanentemente exige escribir exactamente el usuario y el motivo. Se conservan eventos de auditoría; referencias históricas bloquean la operación. No equivale a la limpieza masiva, que sigue pendiente de autorización separada. Paginación conserva filtros/búsquedas; indicadores adaptables. Ver FASE06.md.

## Acceso remoto IT con autenticador (02/12/2026)

1. En el Mac servidor, accede localmente a `/WebEducativa/institucional/login` y abre **Segundo factor IT** (`/WebEducativa/institucional/mfa`). El usuario puede ser `admin01`; no se exige correo ni verificación por correo.
2. Confirma tu contraseña actual. Introduce manualmente la clave mostrada en una aplicación autenticadora: TOTP, SHA-1, seis dígitos, 30 segundos. Guarda el código de recuperación de un solo uso fuera del equipo y de capturas/documentos compartidos.
3. Introduce el código actual para confirmar la vinculación (cinco minutos, cinco intentos). La clave y recuperación dejan de mostrarse al confirmar. Nunca las envíes al equipo de desarrollo.
4. En el enlace externo común, inicia sesión normalmente. IT debe confirmar un código adicional antes de recibir acceso al panel, incluso si debe cambiar su contraseña. Un código consumido no se reutiliza: espera al siguiente intervalo del autenticador.
5. Si pierdes el autenticador, vuelve al acceso **local** y confirma contraseña más código de recuperación. Esto consume la recuperación, revoca el factor y las sesiones IT remotas; configura uno nuevo. No existe recuperación remota por contraseña sola. Si también pierdes el código, se requiere revisión administrativa local; no hay un bypass automático.

DIRECTOR, DOCENTE y ESTUDIANTE conservan su login normal. El campo de correo de contacto de una ficha es independiente del nombre de usuario. Las sesiones locales no se admiten como externas ni viceversa.

### Enrolamiento inicial desde la computadora del integrante
IT autenticado abre **Segundo factor IT → Autorizar enrolamiento inicial de otro IT**, indica el usuario destinatario, confirma su propia contraseña y un motivo. La cuenta destinataria debe existir, estar activa y ser IT, sin factor previo. La autorización aparece solo en esa respuesta, vence en **15 minutos**, sustituye la anterior y se entrega privadamente, separada de la contraseña temporal; nunca en una URL o chat de desarrollo.
El integrante inicia sesión desde el enlace institucional común, canjea la autorización (un solo uso), cambia su contraseña temporal si está marcada como obligatoria y vincula/confirma TOTP. Tiene **cinco minutos desde el canje**; si vence o pierde esa sesión, solicita una nueva autorización. No obtiene privilegios administrativos durante estos pasos. Si la contraseña ya cambió antes de interrumpirse el alta, debe conservar la nueva; no se revierte automáticamente.
La autorización queda ligada al ID y versión de cuenta: restablecer credenciales/revocar la cuenta invalida el alta pendiente. Un factor ya usado, incluso recuperado localmente, no admite esta vía inicial remota. Recuperación protegida sin cambios.

## Datos personales — próxima versión, pendiente de despliegue (Fase 07)
En Administrar usuario, **Editar datos personales** separará identidad restringida y contacto. Para completar o corregir identidad: contrastar al titular con documento presencialmente o por videollamada, indicar método, confirmar el usuario exacto, contraseña actual de IT y justificación sin datos sensibles. No guardar copias del documento. Este registro acredita una declaración del operador, no una consulta automática de identidad civil. Los documentos duplicados se rechazan. IT/Director sin ficha podrán completarse sin recrear usuario ni cambiar contraseña/TOTP. El contacto se edita por separado con motivo. No se modifica especialidad ni historial académico desde este formulario.
