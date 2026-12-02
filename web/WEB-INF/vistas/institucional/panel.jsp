<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Acceso institucional · EduGestión</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/demo.css"><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/institucional.css"></head>
<body class="real-body">
<header class="real-header"><a href="${pageContext.request.contextPath}/institucional/panel" class="real-brand">E <strong>EduGestión Secundaria</strong></a><span class="tag green">Institucional · Datos persistidos</span><c:if test="${not empty cuenta}"><span><c:out value="${cuenta.usuario}"/> · <c:out value="${cuenta.rol}"/></span><form action="${pageContext.request.contextPath}/institucional/salir" method="post"><input type="hidden" name="csrf" value="${csrf}"><button class="button" type="submit">Cerrar sesión</button></form></c:if></header>
<main class="real-container">
<div class="real-banner">Acceso privado desde este equipo. Esta sección utiliza MySQL y está separada de la demostración ficticia.</div>
<c:if test="${not empty error}"><div class="real-error" role="alert"><c:out value="${error}"/></div></c:if>
<c:if test="${not empty cuenta && cuenta.rol == 'DIRECTOR' && !cuenta.cambio}"><nav class="real-nav" aria-label="Gestión institucional"><a href="${pageContext.request.contextPath}/institucional/panel">Panel Director</a><a href="${pageContext.request.contextPath}/institucional/estudiantes">Estudiantes</a><a href="${pageContext.request.contextPath}/institucional/docentes">Docentes</a><a href="${pageContext.request.contextPath}/institucional/clave">Cambiar contraseña</a></nav></c:if>
<c:choose>
<c:when test="${paginaReal == 'login'}">
<section class="card auth-card"><p class="eyebrow">ACCESO INSTITUCIONAL PRIVADO</p><h1>Bienvenido a EduGestión</h1><p>Utiliza tu cuenta institucional. La demo no necesita credenciales y no permite acceder a esta sección.</p>
<form action="${pageContext.request.contextPath}/institucional/login" method="post"><input type="hidden" name="csrf" value="${csrf}">
<label>Usuario<input name="usuario" required maxlength="40" autocomplete="username" autocapitalize="none" spellcheck="false"></label>
<label>Contraseña<input name="password" type="password" required maxlength="128" autocomplete="current-password"></label><button class="button primary" type="submit">Iniciar sesión</button></form>
<p class="muted">Los intentos repetidos se bloquean temporalmente. Nunca compartas tu contraseña.</p><a href="${pageContext.request.contextPath}/demo/inicio">Explorar demo con datos ficticios →</a></section>
</c:when>
<c:when test="${paginaReal == 'clave'}">
<section class="card auth-card"><p class="eyebrow">SEGURIDAD DE TU CUENTA</p><h1>${cuenta.cambio ? 'Cambia tu contraseña temporal' : 'Cambiar contraseña'}</h1><p>${cuenta.cambio ? 'Debes completar este paso antes de acceder al panel. También puedes cerrar sesión.' : 'Esta operación revoca las demás sesiones de la cuenta.'}</p>
<form action="${pageContext.request.contextPath}/institucional/clave" method="post"><input type="hidden" name="csrf" value="${csrf}">
<label>Contraseña actual o temporal<input name="actual" type="password" required maxlength="128" autocomplete="current-password"></label>
<label>Nueva contraseña<input name="nueva" type="password" required minlength="12" maxlength="128" autocomplete="new-password"></label>
<label>Confirma la nueva contraseña<input name="confirmar" type="password" required minlength="12" maxlength="128" autocomplete="new-password"></label>
<p>Elige una frase única de al menos 12 caracteres. No reutilices la contraseña temporal.</p><button class="button primary" type="submit">Actualizar contraseña</button></form></section>
</c:when>
<c:when test="${paginaReal == 'credenciales'}">
<section class="card auth-card"><span class="tag green">Operación confirmada en MySQL</span><h1>Entrega de credenciales</h1><p>Se muestran únicamente en esta respuesta. No se guardan en texto plano ni se pueden recuperar después. Entrégalas de forma privada al titular.</p>
<label>Usuario generado<code id="generated-user"><c:out value="${generadas.usuario}"/></code></label>
<label>Contraseña temporal<input id="temp-password" type="password" readonly value="${generadas.temporal}" autocomplete="off"></label><button class="button" id="revealTemporary" type="button">Mostrar contraseña temporal</button>
<p class="real-warning">No recargues ni captures esta pantalla en una transmisión pública. El primer acceso obliga a cambiar la contraseña.</p><a class="button primary" href="${pageContext.request.contextPath}/institucional/panel">Finalizar entrega y volver al panel</a></section>
</c:when>
<c:when test="${paginaReal == 'estudiantes' || paginaReal == 'docentes'}">
<c:set var="esDocente" value="${paginaReal == 'docentes'}"/>
<div class="page-heading"><div><p class="eyebrow">REGISTROS REALES</p><h1>${esDocente ? 'Docentes' : 'Estudiantes'}</h1><p>Los registros permanecen después de reiniciar el servidor.</p></div></div>
<section class="card"><h2>Registrar ${esDocente ? 'docente' : 'estudiante'}</h2><p>${esDocente ? 'El alta no asigna cursos, secciones ni horarios.' : 'El alta crea identidad y cuenta. No genera matrícula, grado, sección ni apoderado ficticio.'}</p>
<form action="${pageContext.request.contextPath}/institucional/${paginaReal}" method="post" class="real-form"><input type="hidden" name="csrf" value="${csrf}">
<label>Nombres *<input name="nombres" required maxlength="100" autocomplete="given-name"></label><label>Apellidos *<input name="apellidos" required maxlength="100" autocomplete="family-name"></label>
<label>Tipo de documento *<select name="tipo" id="documentType"><option value="DNI">DNI peruano</option><option value="CE">Carné de extranjería</option><option value="PASAPORTE">Pasaporte</option></select></label>
<label>Número de documento *<input name="numero" id="documentNumber" type="text" required maxlength="30" pattern="[0-9]{8}" title="DNI: ocho dígitos, incluidos ceros iniciales" autocomplete="off"></label>
<label>País emisor (pasaporte)<input name="pais" value="PE" minlength="2" maxlength="2" pattern="[A-Za-z]{2}" title="Dos letras, por ejemplo PE"></label>
<label>Fecha de nacimiento ${esDocente ? '' : '*'}<input name="nacimiento" type="date" ${esDocente ? '' : 'required'}></label>
<label>Correo ${esDocente ? '*' : '(opcional)'}<input name="correo" type="email" maxlength="254" ${esDocente ? 'required' : ''} autocomplete="email"></label>
<label>Teléfono ${esDocente ? '*' : '(opcional)'}<input name="telefono" maxlength="25" ${esDocente ? 'required' : ''} autocomplete="tel"></label>
<label class="wide">Dirección (opcional)<input name="direccion" maxlength="255" autocomplete="street-address"></label>
<c:if test="${esDocente}"><label class="wide">Especialidad académica *<input name="especialidad" required maxlength="150"></label></c:if>
<p class="wide muted">Los documentos se validan estructuralmente; no se consulta RENIEC ni Migraciones. Un documento existente se rechaza sin alterar su persona o cuenta.</p>
<div class="wide"><button class="button primary" type="submit">Registrar y generar credenciales una vez</button></div></form></section>
<section class="card"><h2>Registros persistidos</h2><p>Las contraseñas no forman parte de los listados. Total: ${registros.size()}.</p><div class="table-wrap"><table id="real-records"><thead><tr><th>Código</th><th>Persona</th><th>Usuario</th><c:if test="${esDocente}"><th>Especialidad</th></c:if><th>Cuenta</th><th>Restablecer contraseña</th></tr></thead><tbody>
<c:forEach items="${registros}" var="r"><tr><td><c:out value="${r.codigo}"/></td><td><strong><c:out value="${r.nombres}"/> <c:out value="${r.apellidos}"/></strong></td><td><c:out value="${r.usuario}"/></td><c:if test="${esDocente}"><td><c:out value="${r.especialidad}"/></td></c:if><td><span class="tag ${r.activo ? 'green' : 'red'}">${r.activo ? 'Activa' : 'Inactiva'}</span><small>${r.cambio ? 'Cambio obligatorio pendiente' : 'Contraseña personal configurada'}</small></td><td><c:if test="${r.activo}"><form action="${pageContext.request.contextPath}/institucional/restablecer" method="post"><input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="id" value="${r.id}"><label>Motivo (sin secretos)<input name="motivo" required minlength="5" maxlength="500" autocomplete="off"></label><button class="button small" type="submit">Emitir nueva temporal</button></form></c:if></td></tr></c:forEach>
<c:if test="${empty registros}"><tr><td colspan="6">Todavía no hay registros de este perfil. Utiliza el formulario superior.</td></tr></c:if></tbody></table></div></section>
</c:when>
<c:otherwise>
<div class="page-heading"><div><p class="eyebrow">SESIÓN AUTENTICADA</p><h1>Panel ${cuenta.rol == 'DIRECTOR' ? 'de Dirección' : cuenta.rol == 'DOCENTE' ? 'del Docente' : 'del Estudiante'}</h1><p>Datos institucionales persistidos · Sin contenido ficticio</p></div><span class="tag green">Cuenta verificada</span></div>
<c:choose><c:when test="${cuenta.rol == 'DIRECTOR'}"><section class="stats"><a class="stat" href="${pageContext.request.contextPath}/institucional/estudiantes"><strong>${totalEstudiantes}</strong><span>Estudiantes registrados</span><small>Registro separado de matrícula</small></a><a class="stat" href="${pageContext.request.contextPath}/institucional/docentes"><strong>${totalDocentes}</strong><span>Docentes registrados</span><small>Sin asignación automática</small></a></section><section class="card"><h2>Gestión de identidades y accesos</h2><p>Registra una persona, entrega su usuario y contraseña temporal una sola vez y solicita al titular que cambie su contraseña.</p><div class="quick-grid"><a href="${pageContext.request.contextPath}/institucional/estudiantes">Registrar o consultar estudiantes →</a><a href="${pageContext.request.contextPath}/institucional/docentes">Registrar o consultar docentes →</a></div></section></c:when>
<c:otherwise><section class="card"><h2>Mi perfil</h2><div class="detail-grid"><div><small>Nombres y apellidos</small><strong><c:out value="${perfil.nombres}"/> <c:out value="${perfil.apellidos}"/></strong></div><div><small>Código institucional</small><strong><c:out value="${perfil.codigo}"/></strong></div><div><small>Correo</small><strong><c:out value="${perfil.correo}" default="No registrado"/></strong></div><div><small>Teléfono</small><strong><c:out value="${perfil.telefono}" default="No registrado"/></strong></div><c:if test="${cuenta.rol == 'DOCENTE'}"><div><small>Especialidad</small><strong><c:out value="${perfil.especialidad}"/></strong></div></c:if></div><p>${cuenta.rol == 'DOCENTE' ? 'No se han integrado asignaciones académicas reales. El registro de tu cuenta no asigna cursos ni secciones.' : 'Tu cuenta está registrada. La matrícula es un proceso posterior; aquí no se crean secciones, notas ni asistencias ficticias.'}</p><a class="button" href="${pageContext.request.contextPath}/institucional/clave">Cambiar mi contraseña</a></section></c:otherwise></c:choose>
<section class="card"><h2>Alcance actual</h2><p>Matrículas, asignaciones, notas, cierres y recuperaciones reales son etapas posteriores. No se presentan como implementadas. Puedes cerrar sesión para ingresar con otra cuenta.</p></section>
</c:otherwise>
</c:choose>
<footer class="demo-footer"><span>EduGestión Secundaria · Núcleo de identidad</span><a href="${pageContext.request.contextPath}/demo/inicio">Abrir demo ficticia por separado</a></footer>
</main><script src="${pageContext.request.contextPath}/assets/js/institucional.js"></script></body></html>
