# EduGestión Secundaria — Guion grupal definitivo

**Duración:** 11 minutos y 15 segundos. **Recurso visual único:** EduGestión Secundaria. Guion autónomo, sin necesidad de abrir el informe académico. Las citas son el discurso literal; los bloques de navegación son instrucciones y **no se leen**. Los tiempos incluyen clics, cambios de ventana y pausas: no deben llenarse hablando sin parar.

| Integrante | Identificación | Turno | Duración |
|---|---|---|---|
| PERCY LEONARDO CHIARA HILARES | U21313042 | 00:00–00:50 | 0:50 |
| RICHARD DEIBY CRUZ LLAJA | U22241351 | 00:50–04:35 | 3:45 |
| FERNANDO JOSÉ DANIEL ELÍAS TÁVARA | U21305537 | 04:35–07:40 | 3:05 |
| LUIS ESTEBAN AYALA RETOBLO | 1632096 | 07:40–11:15 | 3:35 |

**Referencia de implementación:** Fase 07.1, commit `5396ea2`, y evidencias del repositorio. No se han comprobado ahora servicios, credenciales ni registros. En TEST se utilizan los procesos académicos y fixtures previamente documentados; perfiles 07.1, TOTP y enrolamiento remoto se explican desde institucional. No suponemos que TEST tenga esas actualizaciones posteriores.

Preparación y alternativas: [SECUENCIA_DEMOSTRACION.md](SECUENCIA_DEMOSTRACION.md). Preguntas asignadas: [PREGUNTAS_Y_RESPUESTAS.md](PREGUNTAS_Y_RESPUESTAS.md).

---

## 1. Leonardo — Discurso fijado literalmente

**Tiempo asignado:** 00:00–00:50, aproximadamente cincuenta segundos. No se prolonga su turno con explicaciones o transiciones habladas adicionales.

**Pantalla inicial:** login institucional sin autenticar, `/WebEducativa/institucional/login`. La sesión IT de Luis permanece en otro perfil del navegador.

**Acción / navegación — no leer:** mantener visibles el encabezado y los campos de acceso. No introducir credenciales ni enviar el formulario.

**Discurso literal completo — no añadir ni reformular:**
> Buenos días / buenas tardes. Hoy presentaré EduGestión, una plataforma web institucional desarrollada en Java EE diseñada para centralizar la administración académica, docente y estudiantil de un colegio secundario. El objetivo del sistema es reemplazar los registros manuales mediante un entorno seguro con acceso diferenciado por roles: Director, Docente y Estudiante.

> A nivel técnico, el proyecto está construido bajo el patrón de arquitectura Modelo-Vista-Controlador (MVC) conectado a una base de datos relacional MySQL:

**Botones/opciones:** ninguno.

**Resultado esperado:** login visible durante las dos frases.

**Pantalla final:** el mismo login; Richard continúa desde esa pantalla.

**Entrega — instrucción, no discurso de Leonardo:** al terminar «MySQL:», Richard toma inmediatamente la palabra con la continuación técnica indicada abajo. Leonardo no añade despedida, presentación del equipo ni explicación del cuarto rol. Luis explicará posteriormente esa incorporación.

---

## 2. Richard — Arquitectura, problema, base de datos y Director

**Tiempo asignado:** 00:50–04:35, tres minutos y cuarenta y cinco segundos.

**Pantalla inicial:** el login institucional que deja Leonardo. La ventana Director TEST, `demof03-director`, `/WebEducativaTest/institucional/panel`, queda preparada para activarla a las 02:00. Utilizar el año del escenario ya localizado, sin crear datos.

### 00:50–02:00 · Continuación técnica y problemática

**Navegación — no leer:** seguir en el login y señalar sus campos y el botón Iniciar sesión, sin pulsarlo. Al terminar el bloque, activar la ventana Director TEST.

**Discurso literal:**
> En esa arquitectura, la vista se construye con JSP y JSTL. Al enviar un formulario, un Servlet recibe la solicitud; los servicios aplican las reglas y los DAO acceden a MySQL mediante JDBC. Así evitamos mezclar presentación, permisos y consultas en una sola página. Utilizamos Java 8, Java EE 7, GlassFish y Apache Ant para construir el archivo WAR. Esta separación responde a un problema concreto: cuando matrícula, asistencia y notas se llevan por separado, pueden aparecer duplicados, pendientes y cambios sin explicación. Buscamos integrar esos procesos y definir quién consulta, registra o autoriza cada operación. Ahora veremos cómo se refleja en Dirección, con información ficticia de TEST.

### 02:00–02:40 · Diseño y evolución de los datos

**Navegación — no leer:** mostrar el panel y sus cursos/secciones. Si hace falta, elegir el año del escenario y pulsar **Aplicar filtros**. No recitar indicadores numéricos antes de verlos.

**Discurso literal:**
> Lo que vemos en este panel se apoya en una base relacional que evolucionó de un diseño inicial de 17 tablas a 48 tablas implementadas. Las agrupamos en identidad, administración académica, operaciones e integración institucional. No necesitamos revisar cada tabla: aquí vemos su propósito. Una cuenta pertenece a un rol, una persona puede tener una ficha académica y una matrícula relaciona al estudiante con un año y su historial de sección. Las claves y restricciones mantienen conectada esa información.

### 02:40–03:30 · Matrículas y asignaciones

**Navegación — no leer:** seleccionar **matriculas** en el menú; señalar una fila ficticia y su año/estado. Después seleccionar **asignaciones**, señalando una relación curso–sección–docente. Son los nombres en minúsculas del menú académico actual. No pulsar botones de creación, retiro o finalización.

**Discurso literal:**
> Desde Dirección configuramos el año escolar y sus tres trimestres, y administramos la matrícula anual. Si un estudiante cambia de sección, conservamos su historial en lugar de sustituir toda la información anterior. Las asignaciones relacionan a cada docente con un curso, una sección y un año. El control de horarios impide conflictos de docente, aula o sección. Así, las relaciones de la base no son solamente un diseño técnico: delimitan quién trabaja con cada grupo y preservan la continuidad académica.

### 03:30–04:15 · Reportes

**Navegación — no leer:** seleccionar **Centro de reportes**, elegir un **Reporte** disponible y filtros del escenario; pulsar **Consultar**. Si queda tiempo, **Exportar PDF** y mostrar brevemente el documento ficticio; si tarda, conservar la vista del reporte. No cambiar la configuración para obtener otra salida.

**Discurso literal:**
> Los reportes reúnen información que de otro modo tendríamos que buscar en varios registros. Podemos aplicar filtros y exportar una salida. Diferenciamos un resultado provisional de uno definitivo: cerrar un año exige cierres y resultados completos, además de resolver los pendientes que lo impidan. Tenemos un ensayo ficticio del año 2000 documentado como cerrado. La exportación del proyecto no equivale a una certificación oficial del MINEDU.

### 04:15–04:35 · Relación con el trabajo docente

**Navegación — no leer:** dejar la consulta del reporte visible. Fernando activa su ventana Docente TEST. No ejecutar Cerrar globalmente, Reabrir extraordinariamente ni una aprobación para preparar el siguiente turno.

**Transición literal:**
> Dirección configura y supervisa, pero no reemplaza el trabajo diario del docente. Para mostrar esa conexión, Fernando continuará con el registro de evaluaciones y la información publicada que finalmente recibe el estudiante.

**Botones/opciones:** **Aplicar filtros**, **matriculas**, **asignaciones**, **Centro de reportes**, **Consultar**, **Exportar PDF** opcional.

**Resultado esperado:** registros ficticios relacionados y reporte consultable. Un indicador vacío no se presenta como un error ni se rellena artificialmente.

**Pantalla final:** Fernando en **Calificaciones y simulador**, Docente TEST `demof03-d1`, con el acta localizada.

---

## 3. Fernando — Docente, Estudiante y simulador

**Tiempo asignado:** 04:35–07:40, tres minutos y cinco segundos.

**Pantalla inicial:** Docente TEST, `demof03-d1`, `/WebEducativaTest/institucional/operaciones/calificaciones`. Preparar además otra ventana Estudiante TEST, `demof03-e1a`, con la misma acta o curso de su alcance. No intercambiar esas sesiones dentro del mismo perfil del navegador.

### 04:35–05:50 · Del trabajo docente a la publicación

**Navegación — no leer:** en **Calificaciones y simulador**, elegir **Acta: año · trimestre · curso · sección** y pulsar **Consultar acta**. Señalar evaluaciones, nota 0–20 y estado Borrador/Publicada. Después abrir **Asistencia**, elegir una sesión existente y pulsar **Consultar sesión**. No abrir una clase nueva ni guardar asistencia.

**Discurso literal:**
> Nuestro objetivo es facilitar el seguimiento del estudiante y conservar la explicación de los cambios. Trabajamos de primero a quinto de secundaria: cada participante necesita información diferente, sin recibir permisos que no le corresponden. El docente accede a los grupos de su alcance. En cada acta encontramos las evaluaciones y las calificaciones, entre cero y veinte. Diferenciamos guardar un borrador de publicar una nota: el estudiante no debe recibir información que todavía no se ha publicado. La asistencia también se organiza por sesión de clase y distingue estados como presente, tardanza o ausencia. Aquí consultamos registros ficticios existentes; no cambiamos notas ni asistencia para realizar la exposición.

### 05:50–06:15 · Reglas que dan sentido al cálculo

**Navegación — no leer:** mantener la consulta docente visible; no crear otra versión de rúbrica.

**Discurso literal:**
> La rúbrica pondera tareas, prácticas y exámenes, y sus porcentajes deben sumar cien. Calculamos con BigDecimal para controlar la precisión y el redondeo. La aprobación oficial parte de doce. El docente solicita el cierre trimestral y Dirección lo resuelve; los pendientes o borradores sin publicar impiden cerrarlo. Las recuperaciones que implementamos son anuales.

### 06:15–07:25 · Estudiante y simulador

**Navegación — no leer:** activar la ventana Estudiante TEST. Desde **Mi panel**, pulsar **Abrir simulador de calificaciones**, o usar **Calificaciones y simulador**. Elegir el acta preparada y **Consultar acta**. En una evaluación **(hipotética)** pendiente, introducir 15 y pulsar **Calcular simulación**. Señalar Actual/Simulado/Máximo alcanzable; **Restablecer** es opcional. No anunciar un resultado numérico fijo.

**Discurso literal:**
> Ahora vemos la información desde el estudiante: únicamente sus notas publicadas y sus resultados. El valor diferencial está en que no solo consultamos el pasado; también podemos explorar qué necesitaríamos en las evaluaciones pendientes. Introducimos una nota hipotética y calculamos la simulación. Se muestra la proyección, el máximo alcanzable y una nota uniforme necesaria para aprobar. Es orientación matemática, no una promesa del resultado final. Compartimos el motor de cálculo con las notas oficiales, pero esta operación no las modifica ni revela borradores. A diferencia de una consulta tradicional, permite analizar escenarios sin alterar el registro académico.

### 07:25–07:40 · Entrega a Luis

**Navegación — no leer:** dejar visible la simulación. Luis activa su ventana IT institucional, ya autenticada con TOTP antes de proyectar.

**Transición literal:**
> Hemos conectado la planificación, el trabajo del docente y la consulta del estudiante. Luis cerrará mostrando cómo protegemos las cuentas y cómo publicamos el sistema sin confundir el acceso con los permisos.

**Botones/opciones:** **Calificaciones y simulador → Consultar acta**, **Asistencia → Consultar sesión**, cambio de ventana, **Abrir simulador de calificaciones → Consultar acta → Calcular simulación**.

**Resultado esperado:** consulta docente y simulación personal con datos ficticios. Si el acta no tiene pendientes, no inventar campos: usar la alternativa de la secuencia operativa.

**Pantalla final:** **Panel IT** institucional, sesión de Luis preparada; la ventana Estudiante conserva su simulación.

---

## 4. Luis — IT, perfiles, seguridad y cierre

**Tiempo asignado:** 07:40–11:15, tres minutos y treinta y cinco segundos.

**Pantalla inicial:** **Panel IT** institucional, `/WebEducativa/institucional/it/panel`, sesión legítima ya autenticada por el enlace externo. No proyectar una contraseña ni abrir un enrolamiento que muestre semilla o recuperación.

### 07:40–08:00 · Equipo e incorporación del cuarto rol

**Navegación — no leer:** mantener Panel IT visible. No abrir una autenticación ni otro recurso visual.

**Discurso literal:**
> Nuestro equipo está formado por Leonardo, Richard, Fernando y Luis. Además de los tres roles académicos mencionados al inicio, en los últimos avances incorporamos un cuarto rol: IT. Con él separamos la administración de usuarios y seguridad de las decisiones académicas.

### 08:00–08:40 · Administración de usuarios

**Navegación — no leer:** seleccionar **Usuarios**; utilizar **Rol/Estado** o la búsqueda y pulsar **Buscar**. Elegir únicamente una cuenta cuya vista no exponga datos personales sensibles.

**Discurso literal:**
> IT es la autoridad de usuarios y seguridad, no un docente con acceso libre a las notas. Administramos cuentas, estados y recuperación de acceso, manteniendo los permisos de cada rol. El listado admite búsqueda y filtros. También protegemos la última cuenta IT activa y evitamos la eliminación de usuarios con historial protegido. Estas decisiones se registran en auditoría sin guardar contraseñas ni secretos.

### 08:40–09:35 · Perfiles Fase 07.1

**Navegación — no leer:** **Administrar → Editar datos personales**. Abrir solo una ficha sin información sensible visible; señalar usuario/rol y los grupos Identidad/Contacto. En una ficha inicial vacía previamente disponible puede abrirse **Tipo de documento** y **País emisor del documento**, sin guardar. Pulsar **Cancelar**. Señalar **Mi perfil** como acceso común de los cuatro roles; abrirlo solo si puede mostrarse sin exponer identidad/contactos reales.

Si todas las fichas contienen datos sensibles, mantener **Editar datos personales** plegado y narrar su comportamiento. No crear otra cuenta ni vaciar datos para obtener una ficha en blanco.

**Discurso literal:**
> En la fase más reciente unificamos identidad y contacto. El alta inicial y las modificaciones de contacto aprovechan la sesión autorizada, sin repetir verificaciones rutinarias. Si modificamos identidad previamente registrada, el servidor solicita justificación y una confirmación adicional al guardar. Todos los roles pueden actualizar su contacto, pero solamente IT corrige identidad. El correo es opcional y no determina el nombre de usuario. Validamos documentos, países, fechas y duplicados; si hay un error, conservamos las entradas permitidas sin conservar contraseñas.

### 09:35–10:20 · TOTP, ambientes y publicación

**Navegación — no leer:** mantener Panel IT o Usuarios; la barra muestra el dominio HTTPS. No entrar a pantallas con semillas, códigos o invitaciones. No cerrar esta sesión para intentar autenticar en directo.

**Discurso literal:**
> Para IT remoto, la contraseña no concede privilegios por sí sola: exigimos TOTP. Un nuevo integrante puede recibir una autorización individual de enrolamiento, temporal y de un solo uso. Antes de administrar debe cambiar su contraseña temporal y confirmar el factor. Los cuatro roles comparten enlace, pero institucional, TEST y DEMO siguen separados. Cloudflare conecta con un proxy de rutas explícitas y mantenemos diferenciadas las sesiones locales y externas. La DEMO ilustra el sistema sin MySQL; no la presentamos como persistencia real.

### 10:20–11:15 · Evidencia, limitaciones y conclusión

**Navegación — no leer:** dejar visible la aplicación; no abrir informes, terminales ni ejecutar pruebas. Si es seguro, conservar los indicadores de Panel IT como cierre visual.

**Discurso literal:**
> Conservamos evidencia de 2.202 comprobaciones de las fases iniciales y agregamos pruebas específicas por cada cambio. En 07.1 pasaron 57 comprobaciones del servicio, además de validaciones del frontend y retención de entradas. No sumamos pasadas repetidas como casos independientes ni confundimos una prueba aislada con un recorrido humano completo. Nuestra validación todavía debe ampliarse con usuarios y carga. El Mac y el túnel temporal no son infraestructura permanente, y la plataforma antigua necesita evaluación antes de un uso de producción. Con EduGestión integramos procesos, responsabilidades e historial; el simulador añade orientación sin alterar resultados. Muchas gracias. Quedamos atentos a sus preguntas.

**Botones/opciones:** **Usuarios → Buscar → Administrar → Editar datos personales → Cancelar**; **Mi perfil** o **Panel IT** según privacidad.

**Resultado esperado:** navegación de la versión institucional actual, formulario unificado y explicación clara de sus controles, sin cambios reales ni exposición de datos. El guion no afirma haber guardado perfiles humanos ni probado de nuevo todos los formularios.

**Pantalla final:** Panel IT o Usuarios institucional, sin formularios sensibles abiertos.

**Transición final:** no hay un quinto turno. Luis entrega la palabra al docente: «Quedamos atentos a sus preguntas». Responde primero el integrante asignado en el documento de preguntas; los demás complementan sin repetir.

---

## Señales de coordinación

- Las fronteras son **00:50, 04:35 y 07:40**. Richard continúa al finalizar los dos puntos de Leonardo, sin una frase extra de este. Los siguientes cambios se realizan al escuchar el nombre del compañero. Richard mantiene el login hasta las 02:00; después activa Director TEST.
- Se reducen clics antes que explicaciones esenciales: una fila por módulo y un solo reporte. No intentamos recorrer los 48 elementos del modelo ni todos los menús.
- Si una vista no responde en 10 segundos, utilizamos la alternativa dentro de la aplicación. Si no hay acceso a ninguna vista, continuamos verbalmente con honestidad; no fingimos una ejecución.
- No proyectamos información personal para demostrar una validación. La privacidad prevalece sobre abrir un formulario.
