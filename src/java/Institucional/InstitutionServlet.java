package Institucional;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Controlador de identidad real. No utiliza el catálogo ficticio ni los DAO legados. */
@WebServlet("/institucional/*")
public class InstitutionServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    private final CoreService service=new CoreService();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException {
        String page=req.getPathInfo().substring(1);Cuenta cuenta=(Cuenta)req.getAttribute("cuenta");
        try{
            if("panel".equals(page)){if("IT".equals(cuenta.getRol())){res.sendRedirect(req.getContextPath()+panel(cuenta));return;}req.getRequestDispatcher("/institucional/portal/panel").forward(req,res);return;}
            if("login".equals(page) && cuenta!=null){res.sendRedirect(req.getContextPath()+panel(cuenta));return;}
            if("estudiantes".equals(page) || "docentes".equals(page))req.setAttribute("registros",service.listar(cuenta.getId(),"docentes".equals(page)?"DOCENTE":"ESTUDIANTE"));
            if("panel".equals(page) && "DIRECTOR".equals(cuenta.getRol())){
                Map<String,Object> data=new AcademicoService().consultar(cuenta.getId());req.setAttribute("academia",data);
                req.setAttribute("totalEstudiantes",((List<?>)data.get("estudiantes")).size());req.setAttribute("totalDocentes",((List<?>)data.get("docentes")).size());
            }
            if("panel".equals(page) && !"DIRECTOR".equals(cuenta.getRol()))req.setAttribute("perfil",service.perfil(cuenta.getId()));
            view(req,res,page);
        }catch(SQLException e){diagnostico(e);unavailable(res);}
        catch(SecurityException e){res.sendError(403);}
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException {
        String page=req.getPathInfo().substring(1);Cuenta cuenta=(Cuenta)req.getAttribute("cuenta");
        try{
            if("login".equals(page)){
                String p=req.getParameter("password");if(p==null || p.length()>128)throw new CoreService.AccesoDenegado();
                char[] password=p.toCharArray();Cuenta nueva;try{nueva=service.autenticar(req.getParameter("usuario"),password,OrigenSolicitud.publico(req));}finally{Arrays.fill(password,'\0');}
                if(OrigenSolicitud.publico(req)&&"IT".equals(nueva.getRol())){
                    MfaServlet.pending(req,res,nueva);res.sendRedirect(req.getContextPath()+"/institucional/mfa");return;
                }
                authenticated(req,res,nueva);res.sendRedirect(req.getContextPath()+(nueva.isCambio()?"/institucional/clave":panel(nueva)));return;
            }
            if("salir".equals(page)){
                try{service.salir(cuenta.getId());}finally{req.getSession().invalidate();InstitutionFilter.cookie(req,res,"",true);}
                res.sendRedirect(req.getContextPath()+"/institucional/login");return;
            }
            if("clave".equals(page)){
                String actual=req.getParameter("actual"),nueva=req.getParameter("nueva"),confirmar=req.getParameter("confirmar");
                if(actual==null || actual.length()>128 || nueva==null || !nueva.equals(confirmar))throw new IllegalArgumentException("Revisa las contraseñas y su confirmación.");
                char[] old=actual.toCharArray();Cuenta updated;try{updated=service.cambiarClave(cuenta.getId(),old,nueva);}finally{Arrays.fill(old,'\0');}
                authenticated(req,res,updated);res.sendRedirect(req.getContextPath()+panel(updated));return;
            }
            if("estudiantes".equals(page) || "docentes".equals(page)){
                Map<String,String> values=new HashMap<>();
                for(String key:Arrays.asList("nombres","apellidos","tipo","numero","pais","nacimiento","correo","telefono","direccion","especialidad")){
                    if(req.getParameterValues(key)!=null && req.getParameterValues(key).length!=1)throw new IllegalArgumentException("Campo repetido.");values.put(key,req.getParameter(key));
                }
                CoreService.Credenciales generated=service.registrar(cuenta.getId(),"docentes".equals(page)?"DOCENTE":"ESTUDIANTE",new PersonaInput(values,"docentes".equals(page)));
                req.getSession().setAttribute("csrfReal",Passwords.temporal());req.setAttribute("csrf",req.getSession().getAttribute("csrfReal"));
                req.setAttribute("generadas",generated);view(req,res,"credenciales");return;
            }
            if("restablecer".equals(page)){
                int id;try{id=Integer.parseInt(req.getParameter("id"));}catch(Exception e){throw new IllegalArgumentException("Cuenta no válida.");}
                req.setAttribute("generadas",service.restablecer(cuenta.getId(),id,req.getParameter("motivo")));
                req.getSession().setAttribute("csrfReal",Passwords.temporal());req.setAttribute("csrf",req.getSession().getAttribute("csrfReal"));view(req,res,"credenciales");return;
            }
            res.sendError(405);
        }catch(CoreService.AccesoDenegado e){res.setStatus(401);req.setAttribute("error",e.getMessage());view(req,res,"login");}
        catch(IllegalArgumentException e){res.setStatus(400);req.setAttribute("error",e.getMessage());Map<String,String> values=new HashMap<>();for(String k:Arrays.asList("nombres","apellidos","tipo","numero","pais","nacimiento","correo","telefono","direccion","especialidad"))values.put(k,req.getParameter(k));FormulariosPersona.error(req,values,e);doGet(req,res);}
        catch(SecurityException e){res.sendError(403);}
        catch(SQLException e){diagnostico(e);unavailable(res);}
    }
    /** URL canónica por rol; evita formularios sobre un alias reenviado internamente. */
    private String panel(Cuenta cuenta){return "IT".equals(cuenta.getRol())?"/institucional/it/panel":"/institucional/panel";}
    static void authenticated(HttpServletRequest req,HttpServletResponse res,Cuenta cuenta){
        req.changeSessionId();HttpSession session=req.getSession();session.setAttribute("cuentaReal",cuenta);session.setAttribute("origenAutenticado",req.getAttribute(OrigenSolicitud.ATRIBUTO));session.setAttribute("csrfReal",Passwords.temporal());InstitutionFilter.cookie(req,res,session.getId(),false);
    }
    private void view(HttpServletRequest req,HttpServletResponse res,String page)throws ServletException,IOException{req.setAttribute("paginaReal",page);req.getRequestDispatcher("/WEB-INF/vistas/institucional/panel.jsp").forward(req,res);}
    private void diagnostico(SQLException e){
        StringBuilder types=new StringBuilder();Throwable cause=e;
        for(int i=0;cause!=null && i<8;i++,cause=cause.getCause())types.append(cause.getClass().getName()).append("; ");
        getServletContext().log("Fallo institucional: SQLState="+e.getSQLState()+", codigo="+e.getErrorCode()+", tipos="+types);
    }
    private void unavailable(HttpServletResponse res)throws IOException{res.setStatus(503);res.setContentType("text/plain;charset=UTF-8");res.getWriter().write("No se pudo completar la operación institucional. No se muestran detalles internos.");}
}
