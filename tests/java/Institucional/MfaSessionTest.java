package Institucional;

import java.lang.reflect.*;
import java.util.*;
import javax.servlet.http.*;

/** Transiciones reales del controlador con sesión simulada; sin SQL ni credenciales. */
public class MfaSessionTest {
 static Object zero(Class<?> c){if(c==boolean.class)return false;if(c==int.class)return 0;if(c==long.class)return 0L;return null;}
 public static void main(String[] args)throws Exception {
  Map<String,Object> values=new HashMap<>();int[] rotations={0};
  HttpSession session=(HttpSession)Proxy.newProxyInstance(MfaSessionTest.class.getClassLoader(),new Class[]{HttpSession.class},(o,m,a)->{switch(m.getName()){case "getAttribute":return values.get(a[0]);case "setAttribute":values.put((String)a[0],a[1]);return null;case "removeAttribute":values.remove(a[0]);return null;case "getId":return "test-only-session";default:return zero(m.getReturnType());}});
  HttpServletRequest req=(HttpServletRequest)Proxy.newProxyInstance(MfaSessionTest.class.getClassLoader(),new Class[]{HttpServletRequest.class},(o,m,a)->{switch(m.getName()){case "getSession":return session;case "changeSessionId":rotations[0]++;return "test-only-session";case "getAttribute":return OrigenSolicitud.PUBLICO;case "getContextPath":return "/WebEducativa";default:return zero(m.getReturnType());}});
  HttpServletResponse res=(HttpServletResponse)Proxy.newProxyInstance(MfaSessionTest.class.getClassLoader(),new Class[]{HttpServletResponse.class},(o,m,a)->zero(m.getReturnType()));
  Cuenta account=new Cuenta(1,"admin01","IT",false,8);values.put("cuentaReal",account);values.put(MfaSession.STAMP,"old-proof");values.put("csrfReal","old-csrf");
  MfaServlet.pending(req,res,account);
  if(values.containsKey("cuentaReal")||values.containsKey(MfaSession.STAMP)||values.get(MfaSession.PENDING)!=account||!(Long.valueOf(System.currentTimeMillis()+301000).compareTo((Long)values.get(MfaSession.UNTIL))>0)||!OrigenSolicitud.PUBLICO.equals(values.get("origenAutenticado"))||"old-csrf".equals(values.get("csrfReal"))||rotations[0]!=1)throw new AssertionError();
  values.remove(MfaSession.PENDING);values.remove(MfaSession.UNTIL);values.put(MfaSession.STAMP,"verified-factor-revision");String csrf=(String)values.get("csrfReal");InstitutionServlet.authenticated(req,res,account);
  if(values.get("cuentaReal")!=account||!"verified-factor-revision".equals(values.get(MfaSession.STAMP))||csrf.equals(values.get("csrfReal"))||rotations[0]!=2)throw new AssertionError();
  // La semilla de enrolamiento no debe serializarse con sesiones del contenedor.
  Class<?> enrollment=Class.forName("Institucional.MfaServlet$Enrollment");Constructor<?> ctor=enrollment.getDeclaredConstructor();ctor.setAccessible(true);Object object=ctor.newInstance();Field f=enrollment.getDeclaredField("secret");f.setAccessible(true);String secret=(String)f.get(object);java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();new java.io.ObjectOutputStream(bytes).writeObject(object);if(new String(bytes.toByteArray(),java.nio.charset.StandardCharsets.ISO_8859_1).contains(secret))throw new AssertionError();
  System.out.println("OK: pendiente sin identidad/privilegios, doble rotación de sesión y CSRF, vínculo de canal y semilla no serializable.");
 }
}
