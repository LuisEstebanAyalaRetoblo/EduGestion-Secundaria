# EduGestión Secundaria — 15 preguntas para la exposición grupal

Respuestas breves para practicar, en primera persona del plural. Responde primero la persona indicada; otra complementa solo si hace falta. No necesitamos abrir documentos ni abandonar la aplicación para contestar. Son explicaciones de la implementación hasta Fase 07.1, no resultados de pruebas realizadas durante la preparación del guion.

| Responsable | Especialidad en la exposición | Preguntas |
|---|---|---|
| Richard | Arquitectura, tecnologías, modelo de datos y gestión académica | 1–7 |
| Fernando | Evaluación, Docente, Estudiante y simulador | 8–11 |
| Luis | Usuarios, seguridad, publicación, pruebas y límites | 12–15 |

Leonardo mantiene exclusivamente sus dos párrafos fijados; no se le asigna discurso ni respuestas adicionales en este guion. Las preguntas técnicas anteriores pasan a Richard.

## Richard — Arquitectura y tecnologías

### 1. ¿Dónde se aplica MVC en el sistema que acabamos de ver?

> En las JSP presentamos la información; los Servlets reciben las solicitudes y los servicios aplican las reglas de negocio. Los DAO encapsulan el acceso mediante JDBC. Así, el formulario visible no decide por sí solo quién puede modificar datos. El modelo incluye identidades, validaciones y cálculos; no exigimos una clase Java por cada tabla.

**Si piden un ejemplo:** el perfil utiliza PerfilServlet y PerfilService, y accede a la estructura de personas/usuarios con DAO.

### 2. ¿Por qué usaron Java EE, JSP y GlassFish en lugar de otra plataforma?

> Partimos del proyecto y de su entorno académico: Java 8, Java EE 7 y paquetes javax. JSP y Servlets nos permiten presentar vistas y controlar solicitudes; GlassFish ejecuta el WAR y Ant lo construye. Mantuvimos esa compatibilidad, pero no afirmamos que GlassFish 4.1.1 sea una recomendación actual para una instalación nueva de producción.

**Si piden versiones:** Java 8, Java EE 7, GlassFish 4.1.1 y Ant 1.10.18, según las dependencias documentadas.

### 3. ¿Por qué JDBC y cómo evitan mezclar SQL con las pantallas?

> Utilizamos JDBC para trabajar explícitamente con consultas y transacciones. Las consultas parametrizadas están en los DAO y servicios correspondientes, no en los campos del formulario. Los servicios coordinan la operación y su auditoría. No utilizamos un ORM; eso nos exige mantener cuidadosamente el SQL y sus validaciones, pero hace explícito qué se consulta y cuándo se confirma.

## Richard — Base de datos y gestión académica

### 4. ¿Por qué evolucionaron de 17 a 48 tablas?

> Al implementar el alcance separamos cuenta, persona, matrícula, periodos, asignaciones, solicitudes, resultados e historiales. Son entidades con ciclos de vida distintos. Las agrupamos en cuatro áreas para comprenderlas sin describir cada tabla. La cantidad por sí sola no demuestra calidad; justificamos cada separación por la integridad y la trazabilidad que permite. Perfiles 07.1 reutiliza la estructura.

### 5. ¿Cómo garantizan integridad referencial y evitan documentos duplicados?

> En MySQL usamos claves primarias y foráneas, restricciones UNIQUE y CHECK. El documento es único por tipo, país emisor y número. Validamos antes para dar un mensaje comprensible, pero la restricción de la base también protege frente a dos solicitudes concurrentes. No vinculamos automáticamente otra persona ni sobrescribimos su ficha al encontrar un duplicado.

### 6. ¿Qué sucede si falla una parte del guardado?

> Utilizamos transacciones para que los cambios relacionados y la auditoría se confirmen juntos. Si una restricción o la auditoría falla, hacemos rollback. Así evitamos, por ejemplo, crear una persona y dejar incompleto su enlace con la cuenta. Las pruebas de perfiles incluyen un fallo de auditoría simulado para comprobar que no se confirme la operación parcial.

### 7. ¿Qué controles tienen matrícula, asignaciones y cierre académico?

> La matrícula pertenece a un año y conserva los traslados en un historial. Las asignaciones delimitan curso, sección y docente, y controlamos conflictos de horario. Para oficializar, el Docente solicita el cierre trimestral y Dirección lo resuelve. El cierre global exige resultados y cierres completos y pendientes resueltos; no inventamos ceros para poder cerrar.

**Si preguntan por el año 2000:** es un ensayo ficticio documentado como cerrado, no un año real de operación escolar del equipo.

## Fernando

### 8. ¿Cómo calculan los promedios y por qué utilizan BigDecimal?

> La rúbrica pondera tareas, prácticas y exámenes y debe sumar cien por ciento. Promediamos las evaluaciones de cada categoría y aplicamos su peso. BigDecimal evita depender de la representación binaria de double. Diferenciamos promedio visible a dos decimales y nota oficial entera, con HALF_UP; la aprobación oficial parte de doce. El anual actual utiliza tres cierres trimestrales con igual peso.

**Precisar:** no existe aquí un porcentaje individual configurable para cada evaluación; no describir ese modelo distinto.

### 9. ¿Qué diferencia al simulador de una consulta tradicional de notas?

> Permite explorar notas hipotéticas para evaluaciones pendientes y observar una proyección, el máximo alcanzable y una nota uniforme necesaria. Comparte el motor de cálculo, pero no escribe calificaciones. Solo utiliza notas publicadas: no revela borradores. No predice evaluaciones que aún no existen ni garantiza un resultado futuro; orienta al estudiante con los datos disponibles.

### 10. ¿Cómo se conecta lo que hace el Docente con lo que ve el Estudiante?

> El Docente trabaja con los grupos de su alcance y distingue borrador de publicación. El Estudiante consulta únicamente su propia información publicada, resultados y simulación. La asistencia se registra por sesión. Los permisos se validan en el servidor: cambiar un identificador o conocer otra URL no debería ampliar el alcance de la cuenta.

### 11. ¿Se puede corregir o anular una nota cerrada? ¿Cómo funciona la recuperación?

> Una corrección o anulación requiere el flujo autorizado y deja historial. Anular no borra las notas: excluye la evaluación del cálculo y recalcula cuando corresponde. Reabrir un acta conserva resultados anteriores, pero deja de presentarlos como vigentes hasta revalidar el cierre. La recuperación implementada es anual, con autorización y plazo individual; vencer no produce un cero automático.

**Precisar:** no prometemos recuperación trimestral ni aprobación automática de todas las excepciones académicas.

## Luis

### 12. ¿Qué puede hacer IT y cómo se protegen los datos personales?

> IT administra usuarios y seguridad, pero no modifica calificaciones por tener ese rol. Cada titular puede editar su contacto; solo IT corrige identidad. En 07.1 el alta inicial y contacto usan la sesión autorizada; una corrección de identidad existente pide justificación y confirmación al guardar. Conservamos ids, credenciales e historial, y auditamos campos modificados sin copiar sus valores sensibles.

**Precisar:** el nombre de usuario no necesita ser un correo. Las validaciones documentales son estructurales, no una consulta a RENIEC.

### 13. ¿Qué diferencia existe entre PBKDF2, TOTP y el token del proxy?

> PBKDF2 permite verificar contraseñas mediante hash con sal, sin guardarlas recuperables. TOTP es el segundo factor del IT remoto: la contraseña correcta solo crea una sesión pendiente sin privilegios. El token privado del proxy identifica el transporte, no al usuario. Son controles diferentes. La semilla TOTP necesita almacenamiento recuperable cifrado; nunca la guardamos como una contraseña visible ni la mostramos en auditoría.

**Si preguntan por el alta remota:** IT emite una autorización individual de 15 minutos y un uso. Tras canjearla, el alta tiene cinco minutos y exige cambiar la contraseña temporal cuando corresponde y confirmar TOTP. No reemplaza un factor previo; la recuperación sigue protegida y local.

### 14. ¿Qué publica Cloudflare y qué pasa si se cae Internet?

> El túnel llega a un proxy con una lista explícita de rutas institucionales. Conservamos HTTPS, la marca autenticada del proxy y sesiones locales/externas separadas; no exponemos MySQL ni la consola administrativa por esa lista. Si falla Internet o el túnel, podemos continuar localmente mientras el Mac y sus servicios sigan activos. El enlace temporal no garantiza disponibilidad permanente.

**Complemento de seguridad:** las consultas parametrizadas, CSRF, permisos de backend y cookies protegidas siguen siendo necesarios aunque exista HTTPS.

### 15. ¿Qué probaron y qué falta para escalar o usarlo permanentemente?

> Tenemos evidencia de 2.202 comprobaciones iniciales y pruebas específicas posteriores; en 07.1 pasaron 57 del servicio, además de frontend y retención de entradas. No sumamos repeticiones como casos independientes. Falta ampliar validación humana, carga y evaluación de seguridad y plataforma. El Mac y el túnel no ofrecen alta disponibilidad; el mutex académico limita concurrencia. Windows tiene guía, pero no lo presentamos como probado.

**Cierre si piden certificación:** es un proyecto académico funcional, no un servicio permanente certificado ni una integración oficial con MINEDU.

## Regla común para responder

Si una pregunta exige un dato que no comprobamos, respondemos: «Ese punto no está validado con la evidencia que tenemos; podemos explicar el comportamiento implementado, pero no afirmar un resultado que no medimos». No abrimos la base, cambiamos permisos ni ejecutamos pruebas para improvisar una respuesta.

**Fuentes consultadas para redactar:** servicios, Servlets y JSP actuales; `docs/FASE071.md`, `docs/ESCENARIO-PRUEBAS.md`, `docs/ARQUITECTURA-BD.md` y documentación técnica previa. Son respaldo de preparación, no recursos visuales que deban abrirse al exponer.
