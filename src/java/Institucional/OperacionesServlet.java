package Institucional;
import java.io.*;import java.sql.*;import java.util.*;import javax.servlet.*;import javax.servlet.annotation.WebServlet;import javax.servlet.http.*;
/** Operaciones reales por rol; selecciones en POST, nunca datos personales en URL. */
@WebServlet("/institucional/operaciones/*")
public final class OperacionesServlet extends HttpServlet{
 private final OperacionesService service=new OperacionesService();
 private int selected(HttpServletRequest r,String key){Object value=r.getSession().getAttribute(key);return value instanceof Integer?(Integer)value:0;}
 @Override protected void doGet(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{view(req,res,null);}
 private void view(HttpServletRequest req,HttpServletResponse res,Map<String,String> sim)throws ServletException,IOException{
  Cuenta a=(Cuenta)req.getAttribute("cuenta");try{
   req.setAttribute("operaciones",service.consultar(a.getId(),selected(req,"actaOperativa"),selected(req,"sesionOperativa"),sim));req.setAttribute("modulo",req.getPathInfo().substring(1));
   Object success=req.getSession().getAttribute("exitoOperativo");req.getSession().removeAttribute("exitoOperativo");req.setAttribute("exito",success);req.getRequestDispatcher("/WEB-INF/vistas/institucional/operaciones.jsp").forward(req,res);
  }catch(SecurityException e){req.getSession().removeAttribute("actaOperativa");req.getSession().removeAttribute("sesionOperativa");res.sendError(403);}
  catch(IllegalArgumentException e){res.setStatus(400);res.setContentType("text/plain;charset=UTF-8");res.getWriter().write(e.getMessage());}
  catch(SQLException e){fail(res,e);}
 }
 @Override protected void doPost(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{
  Map<String,String> v=new HashMap<>();for(Map.Entry<String,String[]> e:req.getParameterMap().entrySet()){if(e.getValue().length!=1){res.sendError(400);return;}v.put(e.getKey(),e.getValue()[0]);}String op=v.get("op");Cuenta a=(Cuenta)req.getAttribute("cuenta");
  try{
   if("seleccionar".equals(op)||"simular".equals(op)){
    if(v.containsKey("id_acta"))req.getSession().setAttribute("actaOperativa",Integer.valueOf(v.get("id_acta")));
    if(v.containsKey("id_sesion"))req.getSession().setAttribute("sesionOperativa",Integer.valueOf(v.get("id_sesion")));
    if("simular".equals(op)&&!"ESTUDIANTE".equals(a.getRol()))throw new SecurityException();view(req,res,"simular".equals(op)?v:null);return;
   }
   int id=service.ejecutar(a.getId(),op,v);
   if("abrir_acta".equals(op)||"guardar_notas".equals(op))req.getSession().setAttribute("actaOperativa",id);
   if("abrir_sesion".equals(op)||"guardar_asistencia".equals(op))req.getSession().setAttribute("sesionOperativa",id);
   req.getSession().setAttribute("csrfReal",Passwords.temporal());req.getSession().setAttribute("exitoOperativo","Operación confirmada y auditada. Referencia: "+id+".");res.sendRedirect(req.getRequestURI());
  }catch(IllegalArgumentException e){res.setStatus(400);req.setAttribute("error",e.getMessage());view(req,res,null);}
  catch(SecurityException e){res.sendError(403);}
  catch(SQLException e){fail(res,e);}
 }
 private void fail(HttpServletResponse res,SQLException e)throws IOException{getServletContext().log("Fallo operaciones SQLState="+e.getSQLState()+", código="+e.getErrorCode());res.setStatus(503);res.setContentType("text/plain;charset=UTF-8");res.getWriter().write("No se confirmó la operación académica. Recarga e inténtalo nuevamente.");}
}
