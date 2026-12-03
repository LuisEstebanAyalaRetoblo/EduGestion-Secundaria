# 1. Inventario de tipos Java para corregir el diagrama de clases

**Método:** lectura estática de archivos y declaraciones superiores con nombre coincidente. No es un conteo de clases compiladas: no incluye todos los tipos internos ni dependencias externas. No se compiló ni probó la aplicación.

| Tipo declarado | Archivo | Alcance documental |
|---|---|---|
| `Conexion.Conectar` | `src/java/Conexion/Conectar.java` | Legado; no acreditar como flujo institucional activo |
| `DAO.AcademicoDAO` | `src/java/DAO/AcademicoDAO.java` | Legado; no acreditar como flujo institucional activo |
| `DAO.AnuncioDAO` | `src/java/DAO/AnuncioDAO.java` | Legado; no acreditar como flujo institucional activo |
| `DAO.CrudDAO` | `src/java/DAO/CrudDAO.java` | Legado; no acreditar como flujo institucional activo |
| `DAO.DashboardDAO` | `src/java/DAO/DashboardDAO.java` | Legado; no acreditar como flujo institucional activo |
| `DAO.PerfilDAO` | `src/java/DAO/PerfilDAO.java` | Legado; no acreditar como flujo institucional activo |
| `DAO.ReporteDAO` | `src/java/DAO/ReporteDAO.java` | Legado; no acreditar como flujo institucional activo |
| `DAO.UsuarioSistemaDAO` | `src/java/DAO/UsuarioSistemaDAO.java` | Legado; no acreditar como flujo institucional activo |
| `Demo.DatosDemo` | `src/java/Demo/DatosDemo.java` | DEMO; no representa operación persistente institucional |
| `Filtro.AccesoFilter` | `src/java/Filtro/AccesoFilter.java` | Filtro; distinguir cabeceras/codificación de bloqueos de rutas legadas |
| `Filtro.CodificacionFilter` | `src/java/Filtro/CodificacionFilter.java` | Filtro; distinguir cabeceras/codificación de bloqueos de rutas legadas |
| `Institucional.AcademicoDao` | `src/java/Institucional/AcademicoDao.java` | Institucional |
| `Institucional.AcademicoService` | `src/java/Institucional/AcademicoService.java` | Institucional |
| `Institucional.AcademicoServlet` | `src/java/Institucional/AcademicoServlet.java` | Institucional |
| `Institucional.AuditDao` | `src/java/Institucional/AuditDao.java` | Institucional |
| `Institucional.CoreService` | `src/java/Institucional/CoreService.java` | Institucional |
| `Institucional.Cuenta` | `src/java/Institucional/Cuenta.java` | Institucional |
| `Institucional.Database` | `src/java/Institucional/Database.java` | Institucional |
| `Institucional.Documentos` | `src/java/Institucional/Documentos.java` | Institucional |
| `Institucional.EliminarUsuario` | `src/java/Institucional/EliminarUsuario.java` | Institucional |
| `Institucional.EstabilizacionService` | `src/java/Institucional/EstabilizacionService.java` | Institucional |
| `Institucional.ExportadorReportes` | `src/java/Institucional/ExportadorReportes.java` | Institucional |
| `Institucional.FormulariosPersona` | `src/java/Institucional/FormulariosPersona.java` | Institucional |
| `Institucional.ITService` | `src/java/Institucional/ITService.java` | Institucional |
| `Institucional.ITServlet` | `src/java/Institucional/ITServlet.java` | Institucional |
| `Institucional.IdentityDao` | `src/java/Institucional/IdentityDao.java` | Institucional |
| `Institucional.MfaServlet` | `src/java/Institucional/MfaServlet.java` | Institucional |
| `Institucional.MfaSession` | `src/java/Institucional/MfaSession.java` | Institucional |
| `Institucional.MfaStore` | `src/java/Institucional/MfaStore.java` | Institucional |
| `Institucional.OperacionesService` | `src/java/Institucional/OperacionesService.java` | Institucional |
| `Institucional.OperacionesServlet` | `src/java/Institucional/OperacionesServlet.java` | Institucional |
| `Institucional.OrigenSolicitud` | `src/java/Institucional/OrigenSolicitud.java` | Institucional |
| `Institucional.PanelService` | `src/java/Institucional/PanelService.java` | Institucional |
| `Institucional.Passwords` | `src/java/Institucional/Passwords.java` | Institucional |
| `Institucional.PerfilService` | `src/java/Institucional/PerfilService.java` | Institucional |
| `Institucional.PerfilServlet` | `src/java/Institucional/PerfilServlet.java` | Institucional |
| `Institucional.PersonaInput` | `src/java/Institucional/PersonaInput.java` | Institucional |
| `Institucional.PortalFiltros` | `src/java/Institucional/PortalFiltros.java` | Institucional |
| `Institucional.PortalService` | `src/java/Institucional/PortalService.java` | Institucional |
| `Institucional.PortalServlet` | `src/java/Institucional/PortalServlet.java` | Institucional |
| `Institucional.PrivilegiosSetup` | `src/java/Institucional/PrivilegiosSetup.java` | Utilidad administrativa local, fuera del flujo HTTP |
| `Institucional.Promedios` | `src/java/Institucional/Promedios.java` | Institucional |
| `Institucional.Reporte` | `src/java/Institucional/Reporte.java` | Institucional |
| `Institucional.ReporteService` | `src/java/Institucional/ReporteService.java` | Institucional |
| `Institucional.SetupLocal` | `src/java/Institucional/SetupLocal.java` | Utilidad administrativa local, fuera del flujo HTTP |
| `Institucional.Totp` | `src/java/Institucional/Totp.java` | Institucional |
| `Institucional.ValidacionCampo` | `src/java/Institucional/ValidacionCampo.java` | Institucional |
| `Modelo.Campo` | `src/java/Modelo/Campo.java` | Legado; no acreditar como flujo institucional activo |
| `Modelo.Columna` | `src/java/Modelo/Columna.java` | Legado; no acreditar como flujo institucional activo |
| `Modelo.Dashboard` | `src/java/Modelo/Dashboard.java` | Legado; no acreditar como flujo institucional activo |
| `Modelo.Modulo` | `src/java/Modelo/Modulo.java` | Legado; no acreditar como flujo institucional activo |
| `Modelo.Opcion` | `src/java/Modelo/Opcion.java` | Legado; no acreditar como flujo institucional activo |
| `Modelo.UsuarioSistema` | `src/java/Modelo/UsuarioSistema.java` | Legado; no acreditar como flujo institucional activo |
| `Servlet.AnuncioServlet` | `src/java/Servlet/AnuncioServlet.java` | Legado; no acreditar como flujo institucional activo |
| `Servlet.AsistenciaServlet` | `src/java/Servlet/AsistenciaServlet.java` | Legado; no acreditar como flujo institucional activo |
| `Servlet.CalificacionServlet` | `src/java/Servlet/CalificacionServlet.java` | Legado; no acreditar como flujo institucional activo |
| `Servlet.CambiarClaveServlet` | `src/java/Servlet/CambiarClaveServlet.java` | Legado; no acreditar como flujo institucional activo |
| `Servlet.CrudServlet` | `src/java/Servlet/CrudServlet.java` | Legado; no acreditar como flujo institucional activo |
| `Servlet.DashboardServlet` | `src/java/Servlet/DashboardServlet.java` | Legado; no acreditar como flujo institucional activo |
| `Servlet.EstudianteAsistenciasServlet` | `src/java/Servlet/EstudianteAsistenciasServlet.java` | Legado; no acreditar como flujo institucional activo |
| `Servlet.EstudianteNotasServlet` | `src/java/Servlet/EstudianteNotasServlet.java` | Legado; no acreditar como flujo institucional activo |
| `Servlet.EvaluacionServlet` | `src/java/Servlet/EvaluacionServlet.java` | Legado; no acreditar como flujo institucional activo |
| `Servlet.HorarioServlet` | `src/java/Servlet/HorarioServlet.java` | Legado; no acreditar como flujo institucional activo |
| `Servlet.LoginServlet` | `src/java/Servlet/LoginServlet.java` | Legado; no acreditar como flujo institucional activo |
| `Servlet.LogoutServlet` | `src/java/Servlet/LogoutServlet.java` | Legado; no acreditar como flujo institucional activo |
| `Servlet.ReporteServlet` | `src/java/Servlet/ReporteServlet.java` | Legado; no acreditar como flujo institucional activo |
| `Util.Catalogo` | `src/java/Util/Catalogo.java` | Legado; no acreditar como flujo institucional activo |
| `Util.Seguridad` | `src/java/Util/Seguridad.java` | Legado; no acreditar como flujo institucional activo |

## 1.1 Lectura correcta de la vista de clases existente

La figura 17 contiene 14 tipos reales de administración/perfiles y dependencias efectivas. Es una vista parcial vigente; no sustituye un diagrama global por sí sola. ConfirmacionIdentidad es interna de PerfilService. La figura 16 dibuja tipos de dominio y herencia que no corresponden a estas declaraciones: no debe mantenerse como modelo implementado.

El archivo histórico docs/diagramas/diagrama-clases.puml contiene 62 declaraciones de una instantánea anterior y mezcla paquetes legados. No debe sustituir la figura 16 automáticamente como si representara 07.1. La corrección inmediata reutiliza la figura 17, explicita su alcance y añade la tabla de responsabilidades institucionales del plan; la ampliación global se mantiene como necesidad identificada, sin generar otro gráfico en esta auditoría.
