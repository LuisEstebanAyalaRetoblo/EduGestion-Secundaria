package Institucional;

import java.sql.*;
import java.util.*;

/** Perfil propio y correcciones IT; ninguna operación altera credenciales o historial académico. */
public final class PerfilService {
 private final CoreService.Conexiones conexiones;private final AuditDao audit;private final IdentityDao identity=new IdentityDao();private final AcademicoDao dao=new AcademicoDao();
 public PerfilService(){this(Database::open,new AuditDao());}
 PerfilService(CoreService.Conexiones conexiones,AuditDao audit){this.conexiones=conexiones;this.audit=audit;}
 private Cuenta actor(Connection c,int id)throws SQLException{Cuenta a=identity.cuenta(c,id,false);if(a==null||a.isCambio()||!Arrays.asList("IT","DIRECTOR","DOCENTE","ESTUDIANTE").contains(a.getRol()))throw new SecurityException();return a;}
 private Map<String,Object> ficha(Connection c,int id,boolean lock)throws SQLException{return dao.one(c,"SELECT u.id,u.id_persona,u.usuario,r.codigo rol,p.nombres,p.apellidos,p.tipo_documento tipo,p.numero_documento numero,p.pais_emisor pais,p.fecha_nacimiento nacimiento,p.correo,p.telefono,p.direccion FROM usuarios u JOIN roles r ON r.id=u.id_rol LEFT JOIN personas p ON p.id=u.id_persona WHERE u.id=?"+(lock?" FOR UPDATE OF u":""),id);}
 public Map<String,Object> propio(int id)throws SQLException{try(Connection c=conexiones.abrir()){actor(c,id);return ficha(c,id,false);}}
 static Map<String,String> contacto(Map<String,String> v){Map<String,String> out=new LinkedHashMap<>();for(String k:Arrays.asList("direccion","telefono","correo")){String s=v.getOrDefault(k,"");s=s==null?"":s.trim();int max=k.equals("direccion")?255:k.equals("correo")?254:25;if(s.length()>max||s.chars().anyMatch(Character::isISOControl))throw new IllegalArgumentException("Revisa el campo "+k+".");if(k.equals("correo")&&!s.isEmpty()&&!s.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))throw new IllegalArgumentException("Correo no válido; también puedes dejarlo vacío.");if(k.equals("telefono")&&!s.isEmpty()&&!s.matches("[+0-9() .-]{6,25}"))throw new IllegalArgumentException("Celular no válido.");out.put(k,s);}return out;}
 static void soloContacto(Map<String,String> v){if(!new HashSet<>(Arrays.asList("direccion","telefono","correo")).containsAll(v.keySet()))throw new SecurityException("La identidad solo puede corregirla IT.");}
 public void guardarContacto(int actor,Map<String,String> v)throws SQLException{soloContacto(v);guardar(actor,actor,v,null,false,false);}
 public int guardarIT(int actor,int target,Map<String,String> v,char[] password,boolean identidad)throws SQLException{guardar(actor,target,v,password,true,identidad);return target;}
 private void guardar(int actor,int target,Map<String,String> v,char[] password,boolean admin,boolean identidad)throws SQLException{
  try(Connection c=conexiones.abrir()){c.setAutoCommit(false);try{
   Cuenta a=actor(c,actor);if(admin&&!"IT".equals(a.getRol())||!admin&&actor!=target)throw new SecurityException();
   String reason=admin?EstabilizacionService.motivo(v):"Actualización del contacto propio";
   if(identidad){if(password==null||!Passwords.verify(password,identity.hash(c,actor)))throw new IllegalArgumentException("No se pudo verificar la contraseña actual de IT.");if(!Arrays.asList("PRESENCIAL","VIDEOLLAMADA").contains(v.get("verificacion"))||!"1".equals(v.get("identidad_verificada")))throw new IllegalArgumentException("Verifica adicionalmente la identidad del titular y registra el método.");}
   Map<String,Object> before=ficha(c,target,true);if(identidad&&!String.valueOf(before.get("usuario")).equals(v.get("confirmar_usuario")))throw new IllegalArgumentException("Confirma el usuario destinatario exacto.");
   Object person=before.get("id_persona");if(person!=null)dao.one(c,"SELECT id FROM personas WHERE id=? FOR UPDATE",person);
   List<String> fields=new ArrayList<>();
   if(identidad){
    PersonaInput p=new PersonaInput(v,false,true);List<Map<String,Object>> duplicate=dao.rows(c,"SELECT id FROM personas WHERE tipo_documento=? AND pais_emisor=? AND numero_documento=? AND id<>?",p.tipo,p.pais,p.numero,person==null?0:person);
    if(!duplicate.isEmpty())throw new IllegalArgumentException("Documento ya registrado. No se vinculan ni sobrescriben personas automáticamente.");
    Map<String,Object> next=new LinkedHashMap<>();next.put("nombres",p.nombres);next.put("apellidos",p.apellidos);next.put("tipo",p.tipo);next.put("numero",p.numero);next.put("pais",p.pais);next.put("nacimiento",p.nacimiento.toString());fields=changed(before,next);
    if(person==null){if(!Arrays.asList("IT","DIRECTOR").contains(before.get("rol")))throw new IllegalArgumentException("Ficha académica incompleta; requiere revisión de integridad.");
     // Solo se inserta identidad real aportada. El contacto se completa por separado.
     Map<String,String> creation=new HashMap<>(v);for(String k:Arrays.asList("correo","telefono","direccion"))creation.put(k,"");person=identity.persona(c,new PersonaInput(creation,false,true));if(dao.update(c,"UPDATE usuarios SET id_persona=? WHERE id=? AND id_persona IS NULL",person,target)!=1)throw new SQLException("Ficha modificada concurrentemente.","40001");
    }else dao.update(c,"UPDATE personas SET nombres=?,apellidos=?,tipo_documento=?,numero_documento=?,pais_emisor=?,fecha_nacimiento=? WHERE id=?",p.nombres,p.apellidos,p.tipo,p.numero,p.pais,p.nacimiento.toString(),person);
   }else{
    if(person==null)throw new IllegalArgumentException("IT debe completar primero la identidad real de esta cuenta. No se inventan fichas.");Map<String,String> contact=contacto(v);fields=changed(before,new LinkedHashMap<String,Object>(contact));dao.update(c,"UPDATE personas SET direccion=?,telefono=?,correo=? WHERE id=?",nullable(contact.get("direccion")),nullable(contact.get("telefono")),nullable(contact.get("correo")),person);
   }
   List<String> names=new ArrayList<>();for(String k:fields)names.add("\""+k+"\"");String changes="{\"campos_modificados\":["+String.join(",",names)+"]"+(identidad?",\"verificacion\":\""+v.get("verificacion")+"\"":"")+"}";
   audit.registrar(c,actor,identidad?"IT_CORREGIR_IDENTIDAD":admin?"IT_EDITAR_CONTACTO":"PERFIL_CONTACTO","usuarios",Integer.toString(target),changes,reason);c.commit();
  }catch(SQLException|RuntimeException e){c.rollback();if(e instanceof SQLException&&((SQLException)e).getErrorCode()==1062)throw new IllegalArgumentException("Documento duplicado. No se confirmó ningún cambio.");throw e;}}
 }
 private static Object nullable(String s){return s.isEmpty()?null:s;}
 private static List<String> changed(Map<String,Object> before,Map<String,Object> after){List<String> out=new ArrayList<>();for(String k:after.keySet()){String old=before.get(k)==null?"":before.get(k).toString(),next=after.get(k)==null?"":after.get(k).toString();if(!old.equals(next))out.add(k);}return out;}
}
