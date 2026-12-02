package Institucional;
import java.util.*;import java.lang.reflect.*;import javax.servlet.http.*;
/** Retención de entradas sin secretos; solamente datos ficticios en memoria. */
public class FormulariosPersonaTest {
 @SuppressWarnings("unchecked") public static void main(String[] args){Map<String,Object> attrs=new HashMap<>();HttpServletRequest r=(HttpServletRequest)Proxy.newProxyInstance(FormulariosPersonaTest.class.getClassLoader(),new Class[]{HttpServletRequest.class},(o,m,a)->{if(m.getName().equals("setAttribute"))attrs.put((String)a[0],a[1]);return null;});Map<String,String> v=new HashMap<>();v.put("nombres","Nombre QA");v.put("numero","invalid");v.put("password","never-retain-test");v.put("actual","never-retain-test");v.put("csrf","never-retain-test");FormulariosPersona.error(r,v,new ValidacionCampo("numero","DNI inválido"));Map<String,String> saved=(Map<String,String>)attrs.get("valoresPersona");if(saved.size()!=2||!saved.get("numero").equals("invalid")||!((Map<?,?>)attrs.get("erroresPersona")).containsKey("numero"))throw new AssertionError();System.out.println("OK: se conservan entradas y errores por campo; contraseña y CSRF excluidos.");}
}
