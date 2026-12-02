package Institucional;

import java.io.IOException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;

/** Frontera privada: localhost, lista cerrada de rutas, sesión revalidada y CSRF. */
@WebFilter("/institucional/*")
public class InstitutionFilter implements Filter {
    private final CoreService service=new CoreService();
    @Override public void init(FilterConfig c){ Database.contexto(c.getServletContext().getContextPath()); }
    /** Rechaza roles desconocidos y operaciones ajenas antes de invocar el controlador. */
    @Override public void doFilter(ServletRequest raw,ServletResponse output,FilterChain chain)throws IOException,ServletException {
        raw.setCharacterEncoding("UTF-8");
        HttpServletRequest req=(HttpServletRequest)raw;HttpServletResponse res=(HttpServletResponse)output;
        res.setHeader("Cache-Control","no-store, max-age=0");res.setHeader("Pragma","no-cache");res.setHeader("X-Robots-Tag","noindex, nofollow");
        String host=req.getHeader("Host");
        boolean local="127.0.0.1".equals(req.getRemoteAddr()) || "0:0:0:0:0:0:0:1".equals(req.getRemoteAddr()) || "::1".equals(req.getRemoteAddr());
        if(!local || host==null || !host.matches("(?:localhost|127\\.0\\.0\\.1)(?::[0-9]+)?") || req.getHeader("Forwarded")!=null || req.getHeader("X-Forwarded-For")!=null){res.sendError(403);return;}
        try{req.setAttribute(OrigenSolicitud.ATRIBUTO,OrigenSolicitud.clasificar(req));}catch(IOException|SecurityException e){res.sendError(403);return;}
        req.setAttribute("paisesPersona",Documentos.paises());
        String path=req.getRequestURI().substring(req.getContextPath().length());
        if(!path.matches("/institucional/(?:login|panel|perfil|mfa|it/(?:panel|usuarios|auditoria)|estudiantes|docentes|clave|salir|restablecer|portal/(?:panel|comunicados|reportes|boleta|configuracion|ciclo)|operaciones/(?:horarios|rubrica|evaluaciones|calificaciones|asistencia|solicitudes|resultados|recuperaciones)|academico/(?:configuracion|secciones|cursos|ofertas|apoderados|matriculas|asignaciones|tutorias|fichas))")){res.sendError(404);return;}
        if(!"GET".equals(req.getMethod()) && !"POST".equals(req.getMethod())){res.setHeader("Allow","GET, POST");res.sendError(405);return;}
        if((path.endsWith("/salir") || path.endsWith("/restablecer")) && !"POST".equals(req.getMethod())){res.sendError(405);return;}
        if(req.getQueryString()!=null){
            if("GET".equals(req.getMethod()) && path.endsWith("/login") && req.getParameterMap().size()==1 && req.getParameterValues("utm_source")!=null && req.getParameterValues("utm_source").length==1 && req.getParameter("utm_source").matches("[A-Za-z0-9._-]{1,100}")){
                res.sendRedirect(req.getContextPath()+"/institucional/login");return;
            }
            res.sendError(400);return;
        }
        if(req.getContentLengthLong()>(path.equals("/institucional/portal/comunicados")?131072:16384)){res.sendError(413);return;}
        HttpSession session=req.getSession(true);
        if(session.getAttribute("csrfReal")==null)session.setAttribute("csrfReal",Passwords.temporal());
        cookie(req,res,session.getId(),false);
        if("POST".equals(req.getMethod())){
            String sent=req.getParameter("csrf"),expected=(String)session.getAttribute("csrfReal");
            if(sent==null || !MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),sent.getBytes(StandardCharsets.UTF_8))){res.sendError(403,"Formulario vencido. Recarga la pantalla.");return;}
        }
        Cuenta cuenta=(Cuenta)session.getAttribute("cuentaReal");
        Cuenta pendiente=(Cuenta)session.getAttribute(MfaSession.PENDING);
        if(pendiente!=null){
            if(!OrigenSolicitud.PUBLICO.equals(req.getAttribute(OrigenSolicitud.ATRIBUTO))||!OrigenSolicitud.PUBLICO.equals(session.getAttribute("origenAutenticado"))){res.sendError(403);return;}
            try{if(!MfaSession.pendingValid(pendiente,service.vigente(pendiente.getId()),(Long)session.getAttribute(MfaSession.UNTIL),System.currentTimeMillis())){session.invalidate();cookie(req,res,"",true);res.sendRedirect(req.getContextPath()+"/institucional/login");return;}}catch(SQLException e){res.sendError(503);return;}
            if(!path.equals("/institucional/mfa")){res.sendRedirect(req.getContextPath()+"/institucional/mfa");return;}
            req.setAttribute("csrf",session.getAttribute("csrfReal"));chain.doFilter(req,res);return;
        }
        try {
            if(cuenta!=null){Cuenta live=service.vigente(cuenta.getId());if(live==null || live.getVersion()!=cuenta.getVersion()){session.invalidate();cookie(req,res,"",true);res.sendRedirect(req.getContextPath()+"/institucional/login");return;}if(!OrigenSolicitud.sesionPermitida((String)req.getAttribute(OrigenSolicitud.ATRIBUTO),(String)session.getAttribute("origenAutenticado"),live.getRol())){res.sendError(403);return;}try{if(!MfaSession.verified((String)req.getAttribute(OrigenSolicitud.ATRIBUTO),live,(String)session.getAttribute(MfaSession.STAMP),OrigenSolicitud.publico(req)&&"IT".equals(live.getRol())?new MfaStore().stamp(live.getId()):null)){res.sendError(403);return;}}catch(Exception e){res.sendError(503);return;}cuenta=live;session.setAttribute("cuentaReal",live);}
            if(!path.endsWith("/login") && cuenta==null){res.sendRedirect(req.getContextPath()+"/institucional/login");return;}
            if(cuenta!=null && cuenta.isCambio() && !path.endsWith("/clave") && !path.endsWith("/salir")){res.sendRedirect(req.getContextPath()+"/institucional/clave");return;}
            if(cuenta!=null&&path.startsWith("/institucional/it/")&&!"IT".equals(cuenta.getRol())){res.sendError(403);return;}
            if(cuenta!=null&&"IT".equals(cuenta.getRol())&&!(path.startsWith("/institucional/it/")||path.matches("/institucional/(?:login|panel|perfil|clave|salir|mfa)"))){res.sendError(403);return;}
            if(cuenta!=null && (path.endsWith("/estudiantes") || path.endsWith("/docentes") || path.endsWith("/restablecer") || path.contains("/academico/")) && !"DIRECTOR".equals(cuenta.getRol())){res.sendError(403);return;}
            if(cuenta!=null)req.setAttribute("institucion",new PortalService().configuracion());
            req.setAttribute("cuenta",cuenta);req.setAttribute("csrf",session.getAttribute("csrfReal"));chain.doFilter(req,res);
        }catch(SQLException e){res.setStatus(503);res.setContentType("text/plain;charset=UTF-8");res.getWriter().write("Servicio institucional no disponible. La demo permanece independiente.");}
    }
    /** Cookie de sesión explícita: sin transporte por URL; Secure solo en HTTPS directo. */
    public static void cookie(HttpServletRequest req,HttpServletResponse res,String id,boolean expire){
        res.setHeader("Set-Cookie","JSESSIONID="+id+"; Path="+req.getContextPath()+"; HttpOnly; SameSite=Strict"+(req.isSecure()?"; Secure":"")+(expire?"; Max-Age=0":""));
    }
    @Override public void destroy(){ }
}
