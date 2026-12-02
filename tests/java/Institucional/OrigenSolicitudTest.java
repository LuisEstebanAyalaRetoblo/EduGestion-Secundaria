package Institucional;
import java.util.*;
/** Política de transporte sin base de datos ni credenciales humanas. */
public class OrigenSolicitudTest {
 public static void main(String[] args) {
  String token=String.join("",Collections.nCopies(64,"a"));
  if(!OrigenSolicitud.validar(Collections.emptyList(),null).equals("LOCAL"))throw new AssertionError();
  if(!OrigenSolicitud.validar(Arrays.asList(token),token).equals("PUBLIC_PROXY"))throw new AssertionError();
  for(List<String> v:Arrays.asList(Arrays.asList(""),Arrays.asList("false"),Arrays.asList(token,token),Arrays.asList(String.join("",Collections.nCopies(64,"b"))))) {
   try{OrigenSolicitud.validar(v,token);throw new AssertionError();}catch(SecurityException ok){}
  }
  try{OrigenSolicitud.validar(Arrays.asList(token),null);throw new AssertionError();}catch(SecurityException ok){}
  for(String role:Arrays.asList("IT","DIRECTOR","DOCENTE","ESTUDIANTE")) {
   for(boolean remote:new boolean[]{false,true})if(!OrigenSolicitud.rolPermitido(role,remote))throw new AssertionError();
   for(String channel:Arrays.asList(OrigenSolicitud.LOCAL,OrigenSolicitud.PUBLICO)) {
    if(!OrigenSolicitud.sesionPermitida(channel,channel,role))throw new AssertionError();
    String other=channel.equals(OrigenSolicitud.LOCAL)?OrigenSolicitud.PUBLICO:OrigenSolicitud.LOCAL;
    if(OrigenSolicitud.sesionPermitida(channel,other,role))throw new AssertionError();
   }
   if(!OrigenSolicitud.sesionPermitida(OrigenSolicitud.LOCAL,null,role)||OrigenSolicitud.sesionPermitida(OrigenSolicitud.PUBLICO,null,role))throw new AssertionError();
  }
  if(OrigenSolicitud.rolPermitido("UNKNOWN",false)||OrigenSolicitud.rolPermitido("UNKNOWN",true))throw new AssertionError();
  for(String username:Arrays.asList("admin01","director01","docente01","estudiante01"))if(!ITService.nombre(username).equals(username))throw new AssertionError();
  System.out.println("OK: cuatro roles locales/remotos, sesiones separadas, marcas inválidas rechazadas y usuarios sin correo.");
 }
}
