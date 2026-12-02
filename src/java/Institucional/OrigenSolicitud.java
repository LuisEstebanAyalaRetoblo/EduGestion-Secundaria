package Institucional;
import java.io.*;import java.nio.file.*;import java.nio.charset.StandardCharsets;import java.security.MessageDigest;import java.util.*;import javax.servlet.http.HttpServletRequest;
/** Marca autenticada de transporte entre procesos locales confiables; nunca identidad del visitante. */
public final class OrigenSolicitud{
 public static final String ATRIBUTO="edugestion.origen",LOCAL="LOCAL",PUBLICO="PUBLIC_PROXY",CABECERA="X-EduGestion-Proxy-Token";
 private OrigenSolicitud(){}
 public static String clasificar(HttpServletRequest r)throws IOException{List<String> values=Collections.list(r.getHeaders(CABECERA));if(values.isEmpty())return LOCAL;Properties p=new Properties();try(InputStream in=Files.newInputStream(Paths.get(System.getProperty("user.home"),".config/edugestion/proxy.properties"))){p.load(in);}return validar(values,p.getProperty("EDUGESTION_PROXY_TOKEN"));}
 static String validar(List<String> values,String esperado){if(values.isEmpty())return LOCAL;if(values.size()!=1||esperado==null||!esperado.matches("[a-f0-9]{64}")||!values.get(0).matches("[a-f0-9]{64}")||!MessageDigest.isEqual(esperado.getBytes(StandardCharsets.US_ASCII),values.get(0).getBytes(StandardCharsets.US_ASCII)))throw new SecurityException();return PUBLICO;}
 static boolean sesionPermitida(String origen,String guardado,String rol){return rolPermitido(rol,PUBLICO.equals(origen))&&origen.equals(guardado==null?LOCAL:guardado);}
 public static boolean publico(HttpServletRequest r){return PUBLICO.equals(r.getAttribute(ATRIBUTO));}
 static boolean rolPermitido(String role,boolean publico){return (publico?Arrays.asList("DIRECTOR","DOCENTE","ESTUDIANTE"):Arrays.asList("IT","DIRECTOR","DOCENTE","ESTUDIANTE")).contains(role);}
}
