package Institucional;
import java.sql.*;import java.util.*;
/** Eliminación conservadora: cualquier FK histórica bloquea; no borra auditoría. */
public final class EliminarUsuario{
 private final AcademicoDao d=new AcademicoDao();
 private boolean referencias(Connection c,String parent,int id,Set<String> omit)throws SQLException{for(Map<String,Object> r:d.rows(c,"SELECT TABLE_NAME tabla,COLUMN_NAME columna FROM information_schema.KEY_COLUMN_USAGE WHERE REFERENCED_TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME=?",parent)){String table=String.valueOf(r.get("tabla")),col=String.valueOf(r.get("columna"));if(omit.contains(table))continue;if(!table.matches("[a-z_]+")||!col.matches("[a-z_]+"))throw new SecurityException();if(((Number)d.one(c,"SELECT COUNT(*) n FROM `"+table+"` WHERE `"+col+"`=?",id).get("n")).longValue()>0)return true;}return false;}
 /** El llamador debe poseer transacción y mutex; también revalida IT y objetivo aquí. */
 public void ejecutar(Connection c,int actor,int id,String confirm,String reason)throws SQLException{
  Cuenta a=new IdentityDao().cuenta(c,actor,false);if(a==null||a.isCambio()||!a.getRol().equals("IT"))throw new SecurityException();if(actor==id)throw new IllegalArgumentException("No puedes eliminar tu propia cuenta.");Map<String,Object> u=d.one(c,"SELECT u.id,u.usuario,u.id_persona,u.activo,r.codigo rol FROM usuarios u JOIN roles r ON r.id=u.id_rol WHERE u.id=? FOR UPDATE OF u",id);if(!String.valueOf(u.get("usuario")).equals(confirm))throw new IllegalArgumentException("Confirma escribiendo exactamente el usuario.");if(u.get("rol").equals("IT")&&((Number)d.one(c,"SELECT COUNT(*) n FROM usuarios u JOIN roles r ON r.id=u.id_rol WHERE r.codigo='IT' AND u.activo=1").get("n")).intValue()<=1&&Boolean.TRUE.equals(u.get("activo")))throw new IllegalArgumentException("Debe permanecer un IT activo.");
  if(referencias(c,"usuarios",id,new HashSet<>(Arrays.asList("docentes","estudiantes"))))throw new IllegalArgumentException("Historial protegido: utiliza desactivación.");
  for(String table:Arrays.asList("docentes","estudiantes"))for(Map<String,Object> profile:d.rows(c,"SELECT id FROM "+table+" WHERE id_usuario=?",id))if(referencias(c,table,((Number)profile.get("id")).intValue(),Collections.emptySet()))throw new IllegalArgumentException("Ficha con historial protegido: utiliza desactivación.");
  for(String table:Arrays.asList("docentes","estudiantes"))d.update(c,"DELETE FROM "+table+" WHERE id_usuario=?",id);
  d.update(c,"DELETE FROM usuarios WHERE id=?",id);d.update(c,"DELETE FROM auth_intentos WHERE clave=?",CoreService.digest(String.valueOf(u.get("usuario"))));
  if(u.get("id_persona")!=null){int person=((Number)u.get("id_persona")).intValue();if(!referencias(c,"personas",person,Collections.emptySet()))d.update(c,"DELETE FROM personas WHERE id=?",person);}
  new AuditDao().registrar(c,actor,"IT_ELIMINAR","usuarios",String.valueOf(id),"{\"eliminado\":true,\"sesiones_revocadas\":true}",reason);
 }
}
