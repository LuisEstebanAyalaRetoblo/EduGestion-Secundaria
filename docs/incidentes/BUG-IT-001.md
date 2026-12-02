# BUG-IT-001 — POST 405 desde el panel IT

Estado: corregido y desplegado localmente en WebEducativa y WebEducativaTest. Base: 426e920, Fase 05.

## Causa raíz y reproducción

El login/cambio de clave enviaba al alias `/institucional/panel`. InstitutionServlet reenviaba internamente mediante forward a ITServlet, dejando el alias en la barra del navegador. Nueve formularios IT carecían de action explícito y el navegador publicaba contra la URL visible. InstitutionServlet.doPost no implementa acciones IT sobre /panel y devolvía 405.

Se reprodujeron **Administrar** y **Crear** en ambos entornos antes de modificar la aplicación. Se utilizó Chrome real headless mediante CDP, login JSP y cambio inicial de la cuenta QA, llenado de formularios y clics de botones reales. Ambos devolvieron 405 con `/institucional/panel` visible. No se sustituyó la navegación por un cliente HTTP que eligiera manualmente el endpoint correcto.

## Corrección mínima

- InstitutionServlet: destino canónico IT `/institucional/it/panel` tras login, cambio de contraseña o acceso al login con sesión. El alias GET /panel redirige a esa ruta para IT. Director/Docente/Estudiante conservan su navegación anterior.
- it.jsp: los nueve formularios del módulo tienen action explícito a `/institucional/it/${moduloIT}` con contexto correcto. El décimo formulario (salir) conserva exclusivamente `/institucional/salir`. Todos usan POST; no se modifican estructura visual, CSS ni campos de seguridad.
- Se mantiene el 405 para operaciones POST desconocidas en el controlador genérico; no se crea un puente permisivo ni se relajan filtros, CSRF o permisos.
- ITIntegrationTest actualiza la expectativa del alias: redirección a URL canónica, seguida de GET al panel.

## Verificación relacionada

Chrome real: **51 comprobaciones DOM/navegación por entorno**, ambas pasadas finales correctas:

- Login y cambio inicial QA, destino canónico y redirección del alias antiguo.
- Crear Docente QA desde el formulario, buscarlo y Administrar desde su fila.
- Editar ficha, cambiar usuario QA, desactivar/reactivar, bloquear/desbloquear y revocar sesiones.
- Restablecer contraseña exclusivamente de una cuenta creada en esa ejecución y completar su cambio obligatorio desde JSP.
- Cuenta personal IT, consulta/paginación de auditoría y cierre de sesión.
- POST sin CSRF rechazado con 403; Docente QA no accede al panel IT (403).
- Auditoría de las operaciones QA comprobada. Comparación en memoria de ID/estado/auth_version/hash de todas las cuentas anteriores: sin cambios; no se imprimen ni guardan hashes.

Revisión estática: diez formularios con un único action explícito; nueve hacia el controlador IT y uno hacia salir. Durante la corrección, esa revisión/caso de salida detectó y eliminó un action duplicado antes de cerrar el incidente.

Se crearon únicamente cuentas/fichas nuevas de QA marcadas TEST y con nombres aleatorios, también en institucional por la validación solicitada. Se inactivaron al finalizar, sin borrar historial. No se restableció director1, no se modificaron contraseñas de cuentas anteriores ni se ejecutó SQL DDL/migración. Las operaciones de contraseña durante el recorrido corresponden exclusivamente a cuentas QA recién creadas. La comparación no revierte cambios concurrentes ajenos: detiene la prueba si los detecta.

Compilación WAR y precompilación JSP correctas; mismo WAR desplegado en ambos contextos, sin reiniciar GlassFish ni cambiar Cloudflared. No se repitieron las baterías 2.202/323.

## Reproducción de la regresión

Requiere macOS con Chrome instalado y Node con WebSocket nativo (sin npm/Playwright ni dependencias nuevas), JDK 8, Ant y configuración privada válida. Desde la raíz y con las variables de build habituales:

```sh
ant -f build-vscode.xml -Dbug.it001.qa.confirm=true bug-it-001-browser
```

El target requiere confirmación explícita porque crea nuevos QA en ambos catálogos. No ejecutarlo como comprobación rutinaria de disponibilidad. Las credenciales QA se generan y transfieren por stdin anónimo entre Java/Node, exclusivamente en memoria; no argumentos, archivos, variables de entorno ni salida. Chrome utiliza perfil temporal privado con guardado de contraseñas deshabilitado. Los perfiles no contienen credenciales de usuarios reales y sus cuentas QA quedan inactivadas.

El modo `reproduce` se conserva para comprobar una versión afectada; en la corregida debe fallar la expectativa de 405. No se debe desplegar una versión antigua ni hacer checkout para repetir una reproducción ya acreditada.

## Uso después de actualizar

Abrir nuevamente el enlace de login (o una nueva navegación GET al panel) para descartar el formulario viejo que quedó en la página 405. La URL de IT será `/WebEducativa/institucional/it/panel` o su equivalente TEST. Las contraseñas existentes se conservan.
