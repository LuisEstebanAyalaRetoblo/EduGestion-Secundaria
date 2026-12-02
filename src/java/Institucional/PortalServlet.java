package Institucional;
import java.io.*;import java.sql.*;import java.util.*;import javax.servlet.*;import javax.servlet.annotation.WebServlet;import javax.servlet.http.*;
/** Portal privado; las exportaciones recalculan autorización en cada solicitud. */
@WebServlet("/institucional/portal/*")
public final class PortalServlet extends HttpServlet{
 private final PortalService portal=new PortalService();private final ReporteService reports=new ReporteService();
 @SuppressWarnings("unchecked") private Map<String,String> filtros(HttpServletRequest r,String page){Object v=r.getSession().getAttribute("portalFiltros:"+page);return v instanceof Map?new HashMap<>((Map<String,String>)v):new HashMap<>();}
 @Override protected void doGet(HttpServletRequest r,HttpServletResponse s)throws IOException,ServletException{view(r,s,"vista");}
 private void view(HttpServletRequest r,HttpServletResponse s,String format)throws IOException,ServletException{
  Cuenta a=(Cuenta)r.getAttribute("cuenta");String page=r.getPathInfo().substring(1);
  try{
   if((page.equals("reportes")||page.equals("configuracion"))&&!a.getRol().equals("DIRECTOR")||page.equals("boleta")&&a.getRol().equals("DOCENTE"))throw new SecurityException();
   Map<String,String> f=filtros(r,page);r.setAttribute("seleccion",f);r.setAttribute("moduloPortal",page);r.setAttribute("institucion",portal.configuracion());r.setAttribute("opciones",reports.opciones(a.getId()));r.setAttribute("titulosReportes",ReporteService.TITULOS);r.setAttribute("filtrosReportes",ReporteService.FILTROS);
   Reporte report=null;
   if(page.equals("ciclo"))r.setAttribute("ciclo",new EstabilizacionService().consultar(a.getId()));
   else if(page.equals("panel"))r.setAttribute("panel",new PanelService().consultar(a.getId(),f));
   else if(page.equals("comunicados")){r.setAttribute("comunicados",portal.comunicados(a.getId()));Object id=r.getSession().getAttribute("comunicadoPortal");if(id instanceof Integer){try{r.setAttribute("detalle",portal.detalle(a.getId(),(Integer)id));}catch(SecurityException e){r.getSession().removeAttribute("comunicadoPortal");}}}
   else if(page.equals("reportes")){String code=f.getOrDefault("reporte","ESTUDIANTES");report=reports.generar(a.getId(),code,new PortalFiltros(f));}
   else if(page.equals("boleta")){if(a.getRol().equals("ESTUDIANTE")||new PortalFiltros(f).id("estudiante")>0){try{report=reports.boleta(a.getId(),new PortalFiltros(f));}catch(IllegalArgumentException e){r.setAttribute("aviso",e.getMessage());}}}
   else if(!page.equals("configuracion"))throw new IllegalArgumentException("Módulo no disponible.");
   if(report!=null){r.setAttribute("reporte",report);if(format.equals("csv")||format.equals("pdf")){byte[] bytes;if(format.equals("csv")){bytes=ExportadorReportes.csv(report);s.setContentType("text/csv;charset=UTF-8");}else{try{bytes=ExportadorReportes.pdf(report);}catch(com.lowagie.text.DocumentException e){throw new IOException("No se pudo generar PDF",e);}s.setContentType("application/pdf");}s.setHeader("X-Content-Type-Options","nosniff");s.setHeader("Content-Disposition","attachment; filename=\"edugestion-"+report.getCodigo().toLowerCase(Locale.ROOT)+"."+format+"\"");s.setContentLength(bytes.length);s.getOutputStream().write(bytes);return;}}
   Object success=r.getSession().getAttribute("portalExito");r.getSession().removeAttribute("portalExito");r.setAttribute("exito",success);
   r.getRequestDispatcher(format.equals("imprimir")?"/WEB-INF/vistas/institucional/reporte-impresion.jsp":"/WEB-INF/vistas/institucional/portal.jsp").forward(r,s);
  }catch(SecurityException e){s.sendError(403);}catch(IllegalArgumentException e){s.setStatus(400);s.setContentType("text/plain;charset=UTF-8");s.getWriter().write(e.getMessage());}catch(SQLException e){fail(s,e);}
 }
 @Override protected void doPost(HttpServletRequest r,HttpServletResponse s)throws IOException,ServletException{
  Map<String,String> v=new HashMap<>();for(Map.Entry<String,String[]> e:r.getParameterMap().entrySet()){if(e.getValue().length!=1){s.sendError(400);return;}v.put(e.getKey(),e.getValue()[0]);}String page=r.getPathInfo().substring(1),op=v.get("op");Cuenta a=(Cuenta)r.getAttribute("cuenta");
  try{
   if("filtrar".equals(op)){new PortalFiltros(v);v.remove("csrf");v.remove("op");v.remove("formato");r.getSession().setAttribute("portalFiltros:"+page,v);view(r,s,r.getParameter("formato")==null?"vista":r.getParameter("formato"));return;}
   if(page.equals("ciclo")){new EstabilizacionService().ejecutar(a.getId(),op,v);r.getSession().setAttribute("csrfReal",Passwords.temporal());r.getSession().setAttribute("portalExito","Operación extraordinaria confirmada y auditada.");s.sendRedirect(r.getRequestURI());return;}
   if(!page.equals("comunicados")&&!page.equals("configuracion"))throw new SecurityException();
   if("editar".equals(op)){if(!"DIRECTOR".equals(a.getRol()))throw new SecurityException();int id=portal.id(v,"id",true);if(id>0)portal.detalle(a.getId(),id);if(id==0)r.getSession().removeAttribute("comunicadoPortal");else r.getSession().setAttribute("comunicadoPortal",id);view(r,s,"vista");return;}
   if(page.equals("configuracion")&&!"configurar".equals(op)||page.equals("comunicados")&&!Arrays.asList("leer","comunicado").contains(op))throw new SecurityException();
   int id=portal.ejecutar(a.getId(),op,v);if(page.equals("comunicados"))r.getSession().setAttribute("comunicadoPortal",id);r.getSession().setAttribute("csrfReal",Passwords.temporal());r.getSession().setAttribute("portalExito","Operación confirmada y auditada.");s.sendRedirect(r.getRequestURI());
  }catch(SecurityException e){s.sendError(403);}catch(IllegalArgumentException e){r.setAttribute("error",e.getMessage());s.setStatus(400);view(r,s,"vista");}catch(SQLException e){fail(s,e);}
 }
 private void fail(HttpServletResponse s,SQLException e)throws IOException{getServletContext().log("Portal SQLState="+e.getSQLState()+", código="+e.getErrorCode());s.setStatus(503);s.setContentType("text/plain;charset=UTF-8");s.getWriter().write("Servicio institucional temporalmente no disponible. No se confirmó la operación.");}
}
