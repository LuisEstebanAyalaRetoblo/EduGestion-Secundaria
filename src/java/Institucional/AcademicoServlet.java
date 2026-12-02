package Institucional;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Formularios institucionales específicos; el filtro y servicio exigen Director. */
@WebServlet("/institucional/academico/*")
public final class AcademicoServlet extends HttpServlet{
    private final AcademicoService service=new AcademicoService();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{
        Cuenta a=(Cuenta)req.getAttribute("cuenta");
        try{req.setAttribute("academia",service.consultar(a.getId()));req.setAttribute("modulo",req.getPathInfo().substring(1));
            Object message=req.getSession().getAttribute("exitoAcademico");req.getSession().removeAttribute("exitoAcademico");req.setAttribute("exito",message);
            req.getRequestDispatcher("/WEB-INF/vistas/institucional/academico.jsp").forward(req,res);
        }catch(SQLException e){fail(res,e);}
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{
        Cuenta a=(Cuenta)req.getAttribute("cuenta");Map<String,String> v=new HashMap<>();
        for(Map.Entry<String,String[]> e:req.getParameterMap().entrySet()){
            if(e.getValue().length!=1){res.sendError(400);return;}v.put(e.getKey(),e.getValue()[0]);
        }
        String op=v.get("op");
        try{
            if("ficha".equals(op)){
                int id;try{id=Integer.parseInt(v.get("id"));}catch(Exception e){throw new IllegalArgumentException("Selecciona un registro.");}
                req.setAttribute("ficha",service.ficha(a.getId(),v.get("rol"),id));req.setAttribute("rolFicha",v.get("rol"));doGet(req,res);return;
            }
            int id=service.ejecutar(a.getId(),op,v);
            req.getSession().setAttribute("exitoAcademico","Operación confirmada en MySQL. Referencia interna: "+id+". Historial conservado.");
            req.getSession().setAttribute("csrfReal",Passwords.temporal());res.sendRedirect(req.getRequestURI());
        }catch(IllegalArgumentException e){res.setStatus(400);req.setAttribute("error",e.getMessage());FormulariosPersona.error(req,v,e);doGet(req,res);}
        catch(SecurityException e){res.sendError(403);}
        catch(SQLException e){fail(res,e);}
    }
    private void fail(HttpServletResponse res,SQLException e)throws IOException{
        getServletContext().log("Fallo académico SQLState="+e.getSQLState()+", código="+e.getErrorCode());
        res.setStatus(503);res.setContentType("text/plain;charset=UTF-8");res.getWriter().write("No se confirmó la operación. Recarga e inténtalo otra vez. No se muestran datos internos.");
    }
}
