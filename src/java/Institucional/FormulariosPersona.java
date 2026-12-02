package Institucional;
import java.util.*;import javax.servlet.http.HttpServletRequest;
/** Conserva solo campos de persona permitidos, nunca contraseñas ni tokens. */
final class FormulariosPersona {
 static void error(HttpServletRequest r,Map<String,String> values,IllegalArgumentException e){Map<String,String> safe=new HashMap<>();for(String key:Arrays.asList("nombres","apellidos","tipo","numero","pais","nacimiento","correo","telefono","direccion","especialidad","usuario","rol","motivo"))if(values.containsKey(key))safe.put(key,values.get(key));r.setAttribute("valoresPersona",safe);if(e instanceof ValidacionCampo)r.setAttribute("erroresPersona",Collections.singletonMap(((ValidacionCampo)e).getCampo(),e.getMessage()));else if(e.getMessage()!=null&&e.getMessage().toLowerCase(Locale.ROOT).contains("documento"))r.setAttribute("erroresPersona",Collections.singletonMap("numero",e.getMessage()));}
}
