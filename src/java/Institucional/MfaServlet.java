package Institucional;

import java.io.IOException;
import java.sql.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Alta local o inicial remota autorizada; recuperación local y pendiente sin privilegios. */
@WebServlet("/institucional/mfa")
public class MfaServlet extends HttpServlet {
 private final MfaStore store=new MfaStore();
 private static final class Enrollment implements java.io.Serializable {
  private static final long serialVersionUID=1L;
  final transient String secret=Totp.secret(),recovery=Totp.secret();
 }
 private final CoreService core=new CoreService();
 static void pending(HttpServletRequest req,HttpServletResponse res,Cuenta c){HttpSession s=req.getSession();req.changeSessionId();s.removeAttribute("cuentaReal");s.removeAttribute(MfaSession.STAMP);s.setAttribute(MfaSession.PENDING,c);s.setAttribute(MfaSession.UNTIL,System.currentTimeMillis()+300000);s.setAttribute("origenAutenticado",OrigenSolicitud.PUBLICO);s.setAttribute("csrfReal",Passwords.temporal());InstitutionFilter.cookie(req,res,s.getId(),false);}
 @Override protected void doGet(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{try{render(req,res);}catch(SecurityException e){res.sendError(403);}catch(Exception e){unavailable(res);}}
 @Override protected void doPost(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{
  HttpSession s=req.getSession();Cuenta pending=(Cuenta)s.getAttribute(MfaSession.PENDING);Cuenta account=(Cuenta)req.getAttribute("cuenta");
  try{
   if(pending!=null){
    Cuenta live=core.vigente(pending.getId());if(!MfaSession.pendingValid(pending,live,(Long)s.getAttribute(MfaSession.UNTIL),System.currentTimeMillis())){s.invalidate();res.sendError(401);return;}
    if("cancelar".equals(req.getParameter("op"))){s.invalidate();InstitutionFilter.cookie(req,res,"",true);res.sendRedirect(req.getContextPath()+"/institucional/login");return;}
    if(store.stamp(live.getId())==null){remoteEnrollment(req,res,live);return;}
    if(!"verificar".equals(single(req,"op")))throw new IllegalArgumentException("Operación no válida.");
    String stamp=store.verify(live.getId(),single(req,"codigo"),System.currentTimeMillis(),action->audit(live.getId(),action));
    if(stamp==null)throw new IllegalArgumentException("Código no válido, reutilizado o temporalmente bloqueado.");
    finish(req,res,live,stamp);return;
   }
   if(account==null||!"IT".equals(account.getRol()))throw new SecurityException();
   String op=single(req,"op");
   if("autorizar".equals(op)){
    password(account,single(req,"actual"));String reason=single(req,"motivo").trim();if(reason.length()<5)throw new IllegalArgumentException("Indica un motivo de 5 a 128 caracteres.");
    Cuenta target;try(Connection c=Database.open()){IdentityDao dao=new IdentityDao();target=dao.cuenta(c,dao.buscarUsuario(c,ITService.nombre(single(req,"usuario_destino"))),false);}
    if(target==null||!"IT".equals(target.getRol()))throw new IllegalArgumentException("Selecciona una cuenta IT activa.");
    final int targetId=target.getId();req.setAttribute("autorizacionMfa",store.invite(targetId,target.getVersion(),System.currentTimeMillis(),action->auditAuthorization(account.getId(),targetId,action,reason)));
   }else if(OrigenSolicitud.publico(req))throw new SecurityException();
   else if("iniciar".equals(op)){
    password(account,single(req,"actual"));if(store.stamp(account.getId())!=null)throw new IllegalArgumentException("El factor ya está vinculado.");
    s.setAttribute("mfaEnrollment",new Enrollment());s.setAttribute("mfaEnrollUntil",System.currentTimeMillis()+300000);s.setAttribute("mfaEnrollTries",0);
   }else if("confirmar".equals(op)){
    Long until=(Long)s.getAttribute("mfaEnrollUntil");Integer tries=(Integer)s.getAttribute("mfaEnrollTries");
    Enrollment enrollment=(Enrollment)s.getAttribute("mfaEnrollment");
    if(enrollment==null||enrollment.secret==null||until==null||until<System.currentTimeMillis()||tries==null||tries>=5){clearEnrollment(s);throw new IllegalArgumentException("Alta vencida. Vuelve a confirmar tu contraseña.");}
    s.setAttribute("mfaEnrollTries",tries+1);
    store.enroll(account.getId(),enrollment.secret,enrollment.recovery,single(req,"codigo"),System.currentTimeMillis(),action->audit(account.getId(),action));
    clearEnrollment(s);s.setAttribute("csrfReal",Passwords.temporal());req.setAttribute("csrf",s.getAttribute("csrfReal"));req.setAttribute("mensaje","Factor confirmado. Conserva tu código de recuperación fuera del equipo.");
   }else if("recuperar".equals(op)){
    password(account,single(req,"actual"));store.recover(account.getId(),single(req,"recuperacion"),System.currentTimeMillis(),action->audit(account.getId(),action));clearEnrollment(s);s.setAttribute("csrfReal",Passwords.temporal());req.setAttribute("csrf",s.getAttribute("csrfReal"));req.setAttribute("mensaje","Factor revocado y código de recuperación consumido. Configura uno nuevo localmente. Las sesiones IT remotas anteriores quedan revocadas.");
   }else throw new IllegalArgumentException("Operación no válida.");
   render(req,res);
  }catch(CoreService.AccesoDenegado|IllegalArgumentException e){res.setStatus(400);req.setAttribute("error",e.getMessage());try{render(req,res);}catch(Exception x){unavailable(res);}}
  catch(SecurityException e){res.sendError(403);}
  catch(Exception e){unavailable(res);}
 }
 private void remoteEnrollment(HttpServletRequest req,HttpServletResponse res,Cuenta live)throws Exception{
  HttpSession s=req.getSession();String op=single(req,"op"),claim=(String)s.getAttribute("mfaClaim");long now=System.currentTimeMillis();
  if("autorizar_alta".equals(op)){
   claim=store.claim(live.getId(),live.getVersion(),single(req,"autorizacion"),now,action->audit(live.getId(),action));
   if(claim==null)throw new IllegalArgumentException("Autorización no válida, vencida, consumida o bloqueada.");
   clearEnrollment(s);s.setAttribute("mfaClaim",claim);s.setAttribute(MfaSession.UNTIL,now+300000);req.changeSessionId();s.setAttribute("csrfReal",Passwords.temporal());req.setAttribute("csrf",s.getAttribute("csrfReal"));InstitutionFilter.cookie(req,res,s.getId(),false);
   if(!live.isCambio())startEnrollment(s);
  }else{
   if(!store.claimValid(live.getId(),claim,live.getVersion(),now))throw new IllegalArgumentException("Autorización vencida o revocada. Solicita una nueva a IT.");
   if("clave_inicial".equals(op)){
    if(!live.isCambio())throw new IllegalArgumentException("La contraseña temporal ya fue cambiada.");
    String newer=single(req,"nueva");if(!newer.equals(single(req,"confirmar")))throw new IllegalArgumentException("La confirmación no coincide.");
    char[] old=single(req,"actual").toCharArray();Cuenta updated;try{updated=core.cambiarClave(live.getId(),old,newer);}finally{Arrays.fill(old,'\0');}
    store.advanceClaim(live.getId(),claim,live.getVersion(),updated.getVersion(),now,action->audit(updated.getId(),action));s.setAttribute(MfaSession.PENDING,updated);req.changeSessionId();s.setAttribute("csrfReal",Passwords.temporal());req.setAttribute("csrf",s.getAttribute("csrfReal"));InstitutionFilter.cookie(req,res,s.getId(),false);startEnrollment(s);
   }else if("confirmar_alta".equals(op)){
    if(live.isCambio())throw new SecurityException();Enrollment enrollment=enrollment(s);
    store.enrollRemote(live.getId(),claim,live.getVersion(),enrollment.secret,enrollment.recovery,single(req,"codigo"),now,action->audit(live.getId(),action));
    String stamp=store.stamp(live.getId());if(stamp==null)throw new SecurityException();clearEnrollment(s);s.removeAttribute("mfaClaim");finish(req,res,live,stamp);return;
   }else throw new IllegalArgumentException("Operación no válida.");
  }
  render(req,res);
 }
 private static void startEnrollment(HttpSession s){s.setAttribute("mfaEnrollment",new Enrollment());s.setAttribute("mfaEnrollUntil",System.currentTimeMillis()+300000);s.setAttribute("mfaEnrollTries",0);}
 private static Enrollment enrollment(HttpSession s){Long until=(Long)s.getAttribute("mfaEnrollUntil");Integer tries=(Integer)s.getAttribute("mfaEnrollTries");Enrollment e=(Enrollment)s.getAttribute("mfaEnrollment");if(e==null||e.secret==null||until==null||until<System.currentTimeMillis()||tries==null||tries>=5){clearEnrollment(s);throw new IllegalArgumentException("Alta vencida. Solicita una nueva autorización.");}s.setAttribute("mfaEnrollTries",tries+1);return e;}
 private static void finish(HttpServletRequest req,HttpServletResponse res,Cuenta live,String stamp)throws IOException{HttpSession s=req.getSession();s.removeAttribute(MfaSession.PENDING);s.removeAttribute(MfaSession.UNTIL);s.setAttribute(MfaSession.STAMP,stamp);InstitutionServlet.authenticated(req,res,live);res.sendRedirect(req.getContextPath()+(live.isCambio()?"/institucional/clave":"/institucional/it/panel"));}
 private void auditAuthorization(int actor,int target,String action,String reason)throws SQLException{try(Connection c=Database.open()){new AuditDao().registrar(c,actor,action,"usuarios",Integer.toString(target),"{}",reason);}}
 private static String single(HttpServletRequest r,String name){String[] v=r.getParameterValues(name);if(v==null||v.length!=1||v[0].length()>128)throw new IllegalArgumentException("Formulario no válido.");return v[0];}
 private void password(Cuenta c,String raw)throws SQLException{char[] chars=raw.toCharArray();try{Cuenta checked=core.autenticar(c.getUsuario(),chars,false);if(checked.getId()!=c.getId()||checked.getVersion()!=c.getVersion()||!"IT".equals(checked.getRol()))throw new SecurityException();}finally{Arrays.fill(chars,'\0');}}
 private void audit(int id,String action)throws SQLException{try(Connection c=Database.open()){new AuditDao().registrar(c,id,action,"usuarios",Integer.toString(id),"{}","Segundo factor IT; sin secretos");}}
 private static void clearEnrollment(HttpSession s){for(String k:Arrays.asList("mfaEnrollment","mfaRecovery","mfaEnrollUntil","mfaEnrollTries"))s.removeAttribute(k);}
 private void render(HttpServletRequest req,HttpServletResponse res)throws Exception{HttpSession s=req.getSession();Cuenta pending=(Cuenta)s.getAttribute(MfaSession.PENDING);Cuenta account=(Cuenta)req.getAttribute("cuenta");if(pending==null&&(account==null||!"IT".equals(account.getRol())))throw new SecurityException();req.setAttribute("desafioMfa",pending!=null);if(pending!=null){req.setAttribute("altaRemotaMfa",store.stamp(pending.getId())==null);req.setAttribute("autorizadoMfa",store.claimValid(pending.getId(),(String)s.getAttribute("mfaClaim"),pending.getVersion(),System.currentTimeMillis()));req.setAttribute("claveInicialMfa",pending.isCambio());}req.setAttribute("localMfa",!OrigenSolicitud.publico(req));if(account!=null)req.setAttribute("mfaConfigurado",store.stamp(account.getId())!=null);Long until=(Long)s.getAttribute("mfaEnrollUntil");Enrollment enrollment=(Enrollment)s.getAttribute("mfaEnrollment");if(enrollment!=null&&enrollment.secret!=null&&until!=null&&until>System.currentTimeMillis()){req.setAttribute("semillaMfa",enrollment.secret);req.setAttribute("recuperacionMfa",enrollment.recovery);}req.getRequestDispatcher("/WEB-INF/vistas/institucional/mfa.jsp").forward(req,res);}
 private static void unavailable(HttpServletResponse res)throws IOException{res.setStatus(503);res.setContentType("text/plain;charset=UTF-8");res.getWriter().write("Segundo factor no disponible. No se concede acceso IT remoto. Utiliza el canal local para revisar la configuración.");}
}
