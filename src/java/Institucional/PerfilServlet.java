package Institucional;
import java.io.*;import java.sql.*;import java.util.*;import javax.servlet.*;import javax.servlet.annotation.WebServlet;import javax.servlet.http.*;
/** El destinatario del perfil propio siempre procede de la sesión, nunca de un parámetro. */
@WebServlet("/institucional/perfil")
public class PerfilServlet extends HttpServlet {
 private final PerfilService service=new PerfilService();
 @Override protected void doGet(HttpServletRequest r,HttpServletResponse s)throws IOException,ServletException{Cuenta a=(Cuenta)r.getAttribute("cuenta");if(a==null){s.sendError(403);return;}try{r.setAttribute("perfilPersonal",service.propio(a.getId()));r.getRequestDispatcher("/WEB-INF/vistas/institucional/perfil.jsp").forward(r,s);}catch(SecurityException e){s.sendError(403);}catch(SQLException e){unavailable(s);}}
 @Override protected void doPost(HttpServletRequest r,HttpServletResponse s)throws IOException,ServletException{Cuenta a=(Cuenta)r.getAttribute("cuenta");if(a==null){s.sendError(403);return;}try{Map<String,String> v=new HashMap<>();for(Map.Entry<String,String[]> e:r.getParameterMap().entrySet()){if(e.getValue().length!=1)throw new IllegalArgumentException("Campo repetido.");if(!e.getKey().equals("csrf"))v.put(e.getKey(),e.getValue()[0]);}service.guardarContacto(a.getId(),v);r.getSession().setAttribute("csrfReal",Passwords.temporal());s.sendRedirect(r.getContextPath()+"/institucional/perfil");}catch(SecurityException e){s.sendError(403);}catch(IllegalArgumentException e){s.setStatus(400);r.setAttribute("error",e.getMessage());doGet(r,s);}catch(SQLException e){unavailable(s);}}
 private void unavailable(HttpServletResponse s)throws IOException{s.setStatus(503);s.setContentType("text/plain;charset=UTF-8");s.getWriter().write("No se confirmó la actualización del perfil. Revisa el estado antes de reintentar.");}
}
