# EduGestión Secundaria — Secuencia grupal de ejecución

**Duración total: 11:15.** Cuatro voces, un recorrido continuo, solo la aplicación como recurso visual. El discurso literal está en [GUION_EXPOSICION.md](GUION_EXPOSICION.md); las respuestas asignadas, en [PREGUNTAS_Y_RESPUESTAS.md](PREGUNTAS_Y_RESPUESTAS.md).

Esta guía no ejecuta preparativos ni certifica disponibilidad actual. No se han modificado datos, cuentas, servicios ni configuraciones para redactarla.

## 1. Ventanas y entornos preparados antes de proyectar

Preparar las sesiones personalmente, fuera de proyección, y dejarlas en las pantallas indicadas. No basta con varias pestañas del mismo perfil: comparten cookies. Utilizar perfiles independientes del navegador; nunca cerrar la sesión de otro compañero para cambiar de rol.

| Ventana/perfil | Responsable | Entorno y sesión | Pantalla preparada |
|---|---|---|---|
| A · Entrada | Leonardo y comienzo de Richard | Institucional sin autenticar, separado del IT de Luis | Login con nombre del sistema y campos Usuario/Contraseña. |
| B · Dirección | Richard | TEST: `demof03-director` | Mi panel, año ficticio y reporte localizados. |
| C · Docente | Fernando | TEST: `demof03-d1` | Calificaciones y simulador, acta elegida; sesión de asistencia existente localizada. |
| D · Estudiante | Fernando | TEST: `demof03-e1a` | Mi panel o Calificaciones y simulador, acta con algún pendiente. |
| E · IT | Luis | Institucional: cuenta IT real autorizada del equipo, ya autenticada con contraseña y TOTP | Panel IT/Usuarios. Cuenta administrable elegida solo si no expone datos sensibles. |

No se incluyen contraseñas. El IT ficticio `it-demof05` está documentado en TEST, pero **no se usa para atribuirle perfiles 07.1, TOTP o enrolamiento institucionales**: TEST no recibió esas actualizaciones posteriores. Los tres roles académicos se muestran con el escenario ficticio previamente preparado; no asumimos datos suficientes en institucional. No utilizar `director1` como acceso institucional: fue eliminado por la limpieza autorizada.

### Direcciones

- **Institucional HTTPS, último enlace confirmado en la entrega previa:** https://saskatchewan-promoting-twiki-dream.trycloudflare.com/WebEducativa/institucional/login
- **Institucional local:** http://127.0.0.1:8080/WebEducativa/institucional/login
- **TEST local:** http://127.0.0.1:8080/WebEducativaTest/institucional/login
- **DEMO local:** http://127.0.0.1:8080/WebEducativa/demo/inicio

No hemos hecho una nueva solicitud HTTP al preparar el guion. El hostname es temporal; revisar manualmente el enlace disponible sin reiniciar el túnel. No cambiar el contexto a WebEducativaTest dentro del enlace público: no publica TEST.

### Preparativos mínimos

1. Cada integrante conoce su inicio y final: Leonardo 00:00, Richard 00:50, Fernando 04:35, Luis 07:40; cierre 11:15. Leonardo termina literalmente en «MySQL:»; Richard continúa sin añadir otra frase a su turno.
2. Abrir las cinco ventanas y comprobar manualmente su alcance mediante consultas. Autenticación/TOTP fuera de proyección; no guardar secretos en estos documentos.
3. Elegir un curso/acta ficticio accesible tanto al Docente como al Estudiante. Identificar algún campo hipotético pendiente para simular. No borrar notas ni cargar fixtures si no existe.
4. Richard localiza una matrícula, una asignación y un reporte; Fernando localiza una sesión de asistencia ya creada. No adivinar ids ni enviar acciones para preparar la actuación.
5. Luis comprueba, sin proyección, si el formulario que piensa abrir contiene documento/contactos reales. Si los contiene, mantiene el bloque plegado durante la exposición y narra su funcionamiento. No crear una cuenta ficticia en institucional ni vaciar información para conseguir una pantalla en blanco.
6. Mantener el Mac despierto y con conexión para el acceso externo. Esta tarea no cambia la energía ni inicia servidores. Si falta un servicio, utilizar la contingencia disponible, sin repararlo en mitad de la exposición.

## 2. Secuencia sincronizada

Los botones se contrastaron con `menu-institucional.tag` y las JSP actuales. Los textos de consulta académica en TEST corresponden a sus funcionalidades previas; la versión visual puede variar respecto de institucional.

| Tiempo | Quién / ventana | Acción exacta | Qué debe quedar demostrado | Entrega |
|---|---|---|---|---|
| 00:00–00:50 | Leonardo / A | Mantener el login sin enviar el formulario. | Pronunciar exclusivamente los dos párrafos fijados, sin ampliación ni cuarta función añadida. | Termina en «MySQL:»; Richard continúa en la misma pantalla. |
| 00:50–02:00 | Richard / A → B | Señalar el formulario mientras continúa MVC/JSP/Servlet/servicios/DAO/JDBC, explica tecnologías y problemática. Activar B al terminar. | Relacionar la arquitectura con la aplicación y los objetivos, sin repetir el discurso de Leonardo. | Panel Director TEST preparado. |
| 02:00–02:40 | Richard / B | Mi panel; si procede, seleccionar año y Aplicar filtros. | Las 48 tablas se explican por las relaciones visibles, no enumerándolas. | Sigue Richard. |
| 02:40–03:30 | Richard / B | Menú matriculas; señalar una fila. Menú asignaciones; señalar curso/sección/docente. | Matrícula anual, historial y alcance de asignaciones. No guardar ni finalizar nada. | Sigue Richard. |
| 03:30–04:15 | Richard / B | Centro de reportes → Reporte/filtros → Consultar. Exportar PDF solo si hay tiempo. | Salida consolidada y distinción provisional/definitivo. | Sigue Richard. |
| 04:15–04:35 | Richard → Fernando | Mantener reporte; activar C al oír «Fernando». | Dirección planifica; Docente ejecuta el trabajo académico. | Acta docente localizada. |
| 04:35–05:50 | Fernando / C | Calificaciones y simulador → Acta → Consultar acta. Después Asistencia → Sesión existente → Consultar sesión. | Borrador/publicación, notas 0–20 y asistencia por sesión. No Guardar calificaciones ni Guardar asistencia transaccional. | Sigue Fernando. |
| 05:50–06:15 | Fernando / C | Mantener una consulta docente visible. | Rúbrica por categorías al 100 %, precisión, solicitud/aprobación de cierre. No configurar otra rúbrica. | Fernando cambia a Estudiante. |
| 06:15–07:25 | Fernando / D | Abrir simulador de calificaciones desde Mi panel, o menú Calificaciones y simulador → Consultar acta. Introducir 15 en un campo (hipotética) y Calcular simulación. | Cambia la proyección, no las notas oficiales; no se revelan borradores. No fijar de antemano la cifra de salida. | Mostrar resultado, no más pantallas. |
| 07:25–07:40 | Fernando → Luis | Activar E al oír «Luis». | Pasamos del proceso académico al control de seguridad. | Panel IT institucional preparado. |
| 07:40–08:00 | Luis / E | Mantener Panel IT visible. | Presentar brevemente al equipo y explicar IT como cuarto rol incorporado en los últimos avances. | Sigue Luis con Usuarios. |
| 08:00–08:40 | Luis / E | Usuarios → filtros/búsqueda → Buscar. | Administración de cuentas y separación de autoridad IT/académica. | Sigue Luis. |
| 08:40–09:35 | Luis / E | Administrar → Editar datos personales, solo si es seguro mostrarlo. Señalar grupos, selectores y Guardar cambios; pulsar Cancelar. Mi perfil solo si no expone datos sensibles. | Fase 07.1: formulario unificado, operaciones rutinarias sin fricción y confirmación condicional de identidad. No guardar cambios reales. | Sigue Luis. |
| 09:35–10:20 | Luis / E | Mantener Panel IT/Usuarios y barra HTTPS visible. | Contraseña/TOTP, autorización inicial, separación de entornos y proxy. No abrir semillas ni generar invitaciones. | Sigue Luis. |
| 10:20–11:15 | Luis / E | Conservar la aplicación visible, sin abrir documentación o terminal. | Evidencia de pruebas, límites, conclusiones y agradecimiento. | El docente toma la palabra; responden por especialidad. |

**Exportación:** se trata de una salida de la aplicación. Si abrir el PDF lleva a otro programa o consume tiempo, omitirlo y mantener el reporte consultado dentro de EduGestión.

## 3. Resultados que no debemos inventar

- Los indicadores y filas se leen como aparecen: no anunciamos cantidades, notas, curso o ids antes de verlos.
- El año de ensayo **2000** está documentado como cerrado y con boleta definitiva. Puede consultarse si ya está preparado, pero no es un paso obligatorio del recorrido. Un año actual con pendientes no se etiqueta como definitivo para que el ejemplo resulte más vistoso.
- No hay recuperación trimestral en la implementación actual. La recuperación anual tiene autorización y fecha individual, sin cero automático por vencimiento.
- La ponderación al 100 % pertenece a las categorías TAREAS/PRACTICAS/EXAMENES; no a porcentajes individuales configurables de cada evaluación.
- El guardado de perfiles 07.1 y sus rechazos se respaldan con pruebas específicas aisladas. No decimos haber corregido una identidad humana durante esta exposición.
- Los resultados de simulación no son oficiales, no incluyen evaluaciones futuras inexistentes y no garantizan aprobación.
- La disponibilidad de un menú no prueba que todos sus flujos humanos estén validados. Distinguimos código implementado, evidencia de pruebas y lo observado en pantalla.

## 4. Contingencias sin salir del recurso visual de la aplicación

Un intento breve, máximo 10 segundos. El expositor afectado anuncia la alternativa; el siguiente conserva su turno. No recurrimos a recursos visuales externos ni ejecutamos arreglos en directo.

| Incidente | Alternativa operativa | Frase literal |
|---|---|---|
| Falla Internet | Si los servicios locales siguen activos, usar institucional local para IT/login y TEST local para la parte académica. Mantener sesiones locales preparadas si se dispone de ellas; una sesión externa no se copia al canal local. | «El acceso externo depende de la conexión. Continuamos desde el equipo servidor con los mismos procesos, manteniendo separados los canales». |
| Cae el túnel público, pero el Mac sigue activo | Usar el acceso local de EduGestión. No reiniciar Cloudflare ni prometer otro enlace durante el turno. | «La publicación externa presenta una interrupción; la aplicación local nos permite continuar la demostración». |
| La sesión pide autenticar de nuevo o falla una contraseña | Usar otra sesión legítima ya preparada del mismo rol y entorno. Si no existe, omitir su navegación y narrar el flujo con la aplicación disponible; autenticar fuera de proyección únicamente si hay tiempo. No restablecer contraseñas ni eludir TOTP. | «La sesión necesita validarse de nuevo. No proyectaremos credenciales; continuamos con el siguiente flujo preparado». |
| Una funcionalidad falla | Mantener su consulta anterior o pasar a otra consulta del mismo módulo, sin guardar. El expositor reconoce el límite y enlaza con el siguiente punto. | «Este paso requiere revisión. Conservamos la evidencia que ya observamos y continuamos sin modificar los registros para forzar el resultado». |
| No hay datos en un reporte | Probar un solo filtro previamente conocido; si sigue vacío, mostrar matrícula/asignación o panel existente. No cargar datos ni asegurar que el reporte está averiado. | «Este filtro no devuelve registros en el escenario disponible. Mostramos la relación desde los datos que sí están preparados». |
| No hay evaluaciones pendientes para simular | Consultar otra acta previamente localizada que sí tenga pendientes. Si no existe, permanecer en las notas publicadas y explicar qué entradas y salidas tendría el simulador. No crear o borrar evaluaciones. | «En esta acta las evaluaciones ya están completas. El simulador trabaja con pendientes existentes; no los crearemos artificialmente». |
| MySQL no responde y GlassFish sigue activo | DEMO local, si está disponible. Identificarla expresamente como demostración visual sin persistencia; no atribuirle TOTP ni perfiles 07.1 si esas pantallas no existen allí. | «Continuamos en la DEMO visual. Esta vista no consulta MySQL; no la presentamos como una operación institucional persistida». |
| Ningún entorno de la aplicación está accesible | Continuar verbalmente la explicación de los cuatro turnos y pasar a preguntas. No fingir una ejecución ni realizar reparaciones o mostrar otro recurso visual. | «No contamos con acceso a la aplicación en este momento. Podemos explicar el diseño y los controles implementados, distinguiéndolos de una operación que no estamos ejecutando». |
| Se reduce el tiempo a 8 minutos | Leonardo 0:50, Richard 2:20, Fernando 2:10, Luis 2:40. No recortar ni modificar los dos párrafos de Leonardo; reducir navegación de los otros turnos. Omitir PDF, asistencia consultada y detalle de asignaciones; mantener simulador, IT y conclusión. | «Nos concentraremos en los procesos que conectan los roles y en los controles que diferencian nuestra propuesta». |

## 5. Límites de la demostración y cierre operativo

No pulsar **Eliminar permanentemente**, **Cambiar estado**, **Restablecer de forma segura**, **Cerrar globalmente**, **Reabrir extraordinariamente**, **Resolver anulación** ni botones de guardado académico para ilustrar su existencia. Esas operaciones cambian registros o accesos. El principal envío interactivo previsto es **Calcular simulación**, que no escribe calificaciones; consultar/exportar reportes utiliza datos ficticios. Tampoco necesitamos abrir comunicados para marcarlos leídos.

No proyectar documentos, contactos reales, contraseñas, códigos TOTP, semillas/QR de alta, recuperaciones, autorizaciones ni tokens del proxy. No introducir secretos en motivos. No cambiar configuración ni energía, reiniciar servicios o preparar otra base durante la exposición.

Los nombres de menús y botones se contrastaron con el código de las vistas; los registros y estados concretos no se consultaron de nuevo. Las 48 tablas, las 2.202 comprobaciones iniciales y las 57 específicas 07.1 proceden de evidencia existente, no de ejecuciones realizadas para esta tarea. No certificamos carga, pentest, instalación Windows o disponibilidad permanente. No hay push, despliegue ni interferencia con Codex 2/3 en esta preparación.
