package Institucional;
import java.sql.*;import java.time.*;import java.util.*;

/** Configuración y comunicados. Lectura individual, segmentación y auditoría atómicas. */
public final class PortalService{
 private final AcademicoDao d=new AcademicoDao();private final AuditDao audit;
 public PortalService(){this(new AuditDao());}public PortalService(AuditDao a){audit=a;}
 Cuenta cuenta(Connection c,int actor)throws SQLException{Cuenta a=new IdentityDao().cuenta(c,actor,false);if(a==null||a.isCambio()||!Arrays.asList("DIRECTOR","DOCENTE","ESTUDIANTE").contains(a.getRol()))throw new SecurityException();return a;}
 void director(Cuenta a){if(!"DIRECTOR".equals(a.getRol()))throw new SecurityException();}
 int id(Map<String,String> v,String k,boolean optional){String s=v.get(k);if(optional&&(s==null||s.isEmpty()||s.equals("0")))return 0;try{int i=Integer.parseInt(s);if(i>0)return i;}catch(Exception e){ }throw new IllegalArgumentException("Selecciona "+k+".");}
 private String txt(Map<String,String> v,String k,int max,boolean required){String s=v.getOrDefault(k,"").trim();if((required&&s.isEmpty())||s.length()>max||s.chars().anyMatch(c->Character.isISOControl(c)&&c!='\n'&&c!='\r'&&c!='\t'))throw new IllegalArgumentException("Revisa "+k+".");return s;}
 public Map<String,Object> configuracion()throws SQLException{try(Connection c=Database.open()){return d.one(c,"SELECT * FROM institucion WHERE id=1");}}
 public Map<String,Object> configuracion(Connection c)throws SQLException{return d.one(c,"SELECT * FROM institucion WHERE id=1");}
 private String scope(Cuenta a){
  if("DIRECTOR".equals(a.getRol()))return "1=1";
  if("DOCENTE".equals(a.getRol()))return "co.estado='PUBLICADO' AND co.fecha<=? AND co.destino IN ('INSTITUCION','DOCENTES')";
  return "co.estado='PUBLICADO' AND co.fecha<=? AND (co.destino IN ('INSTITUCION','ESTUDIANTES') OR EXISTS(SELECT 1 FROM matriculas m JOIN estudiantes e ON e.id=m.id_estudiante JOIN historial_secciones h ON h.id_matricula=m.id AND h.fin IS NULL JOIN secciones s ON s.id=h.id_seccion WHERE e.id_usuario=? AND m.estado='ACTIVA' AND m.id_anio=COALESCE((SELECT id_anio_activo FROM institucion WHERE id=1),(SELECT mm.id_anio FROM matriculas mm JOIN anios_escolares yy ON yy.id=mm.id_anio WHERE mm.id_estudiante=e.id AND mm.estado='ACTIVA' ORDER BY yy.anio DESC LIMIT 1)) AND (co.destino='GRADO' AND s.id_grado=co.id_grado OR co.destino='SECCION' AND s.id=co.id_seccion)))";
 }
 private Object[] scopeArgs(Cuenta a){if("DIRECTOR".equals(a.getRol()))return new Object[]{};String today=LocalDate.now(ZoneId.of("America/Lima")).toString();return "DOCENTE".equals(a.getRol())?new Object[]{today}:new Object[]{today,a.getId()};}
 public List<Map<String,Object>> comunicados(Connection c,Cuenta a)throws SQLException{
  List<Object> args=new ArrayList<>();args.add(a.getId());args.addAll(Arrays.asList(scopeArgs(a)));
  return d.rows(c,"SELECT co.*,EXISTS(SELECT 1 FROM comunicados_lecturas l WHERE l.id_comunicado=co.id AND l.version=co.version AND l.id_usuario=?) leido FROM comunicados co WHERE "+scope(a)+" ORDER BY FIELD(co.prioridad,'URGENTE','IMPORTANTE','NORMAL'),co.fecha DESC,co.id DESC",args.toArray());
 }
 public List<Map<String,Object>> comunicados(int actor)throws SQLException{try(Connection c=Database.open()){return comunicados(c,cuenta(c,actor));}}
 public Map<String,Object> detalle(int actor,int id)throws SQLException{try(Connection c=Database.open()){Cuenta a=cuenta(c,actor);for(Map<String,Object> row:comunicados(c,a))if(((Number)row.get("id")).intValue()==id)return row;throw new SecurityException();}}
 private String json(String s){return s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r").replace("\t","\\t");}
 public int ejecutar(int actor,String op,Map<String,String> v)throws SQLException{
  try(Connection c=Database.open()){c.setAutoCommit(false);try{Cuenta a=cuenta(c,actor);int result;
   if("leer".equals(op)){
    result=id(v,"id",false);Map<String,Object> target=null;for(Map<String,Object> row:comunicados(c,a))if(((Number)row.get("id")).intValue()==result)target=row;if(target==null)throw new SecurityException();
    d.one(c,"SELECT id FROM comunicados WHERE id=? AND version=? FOR UPDATE",result,target.get("version"));
    List<Map<String,Object>> old=d.rows(c,"SELECT id_usuario FROM comunicados_lecturas WHERE id_comunicado=? AND version=? AND id_usuario=?",result,target.get("version"),actor);
    if(old.isEmpty()){d.update(c,"INSERT INTO comunicados_lecturas(id_comunicado,version,id_usuario) VALUES(?,?,?)",result,target.get("version"),actor);audit.registrar(c,actor,"LEER_COMUNICADO","comunicados",String.valueOf(result),"{\"version\":"+target.get("version")+"}","Lectura individual confirmada");}
   }else{
    director(a);
    if("configurar".equals(op)){
     Map<String,Object> old=d.one(c,"SELECT * FROM institucion WHERE id=1 FOR UPDATE");String nombre=txt(v,"nombre",150,true),codigo=txt(v,"codigo_modular",20,false),dir=txt(v,"direccion",250,false),tel=txt(v,"telefono",30,false),email=txt(v,"correo",254,false),name=txt(v,"director",150,false);int year=id(v,"id_anio_activo",true);
     if(!email.isEmpty()&&!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))throw new IllegalArgumentException("Correo institucional no válido.");if(year>0)d.one(c,"SELECT id FROM anios_escolares WHERE id=?",year);
     d.update(c,"UPDATE institucion SET nombre=?,codigo_modular=?,direccion=?,telefono=?,correo=?,director=?,id_anio_activo=? WHERE id=1",nombre,codigo,dir,tel,email,name,year==0?null:year);
     StringBuilder changes=new StringBuilder("{");for(String key:Arrays.asList("nombre","codigo_modular","direccion","telefono","correo","director","id_anio_activo")){if(changes.length()>1)changes.append(',');Object next=key.equals("id_anio_activo")?(year==0?null:year):v.getOrDefault(key,"").trim();changes.append('"').append(key).append("\":{\"anterior\":\"").append(json(String.valueOf(old.get(key)))).append("\",\"nuevo\":\"").append(json(String.valueOf(next))).append("\"}");}String change=changes.append('}').toString();
     audit.registrar(c,actor,"CONFIGURAR_INSTITUCION","institucion","1",change,"Configuración institucional actualizada");result=1;
    }else if("comunicado".equals(op)){
     result=id(v,"id",true);String title=txt(v,"titulo",180,true),body=txt(v,"contenido",12000,true),priority=txt(v,"prioridad",12,true),state=txt(v,"estado",12,true),dest=txt(v,"destino",15,true);LocalDate date;try{date=LocalDate.parse(v.get("fecha"));}catch(Exception e){throw new IllegalArgumentException("Fecha de comunicado no válida.");}
     if(!Arrays.asList("NORMAL","IMPORTANTE","URGENTE").contains(priority)||!Arrays.asList("BORRADOR","PUBLICADO","ARCHIVADO").contains(state)||!Arrays.asList("INSTITUCION","DOCENTES","ESTUDIANTES","GRADO","SECCION").contains(dest))throw new IllegalArgumentException("Estado, prioridad o destinatario no válido.");
     Integer grade=null,section=null;if("GRADO".equals(dest)){grade=id(v,"id_grado",false);d.one(c,"SELECT id FROM grados WHERE id=?",grade);}if("SECCION".equals(dest)){section=id(v,"id_seccion",false);d.one(c,"SELECT id FROM secciones WHERE id=?",section);}
     int version=1;if(result==0)result=d.insert(c,"INSERT INTO comunicados(titulo,contenido,fecha,prioridad,estado,destino,id_grado,id_seccion,id_actor) VALUES(?,?,?,?,?,?,?,?,?)",title,body,date.toString(),priority,state,dest,grade,section,actor);
     else{Map<String,Object> old=d.one(c,"SELECT version FROM comunicados WHERE id=? FOR UPDATE",result);version=((Number)old.get("version")).intValue()+1;d.update(c,"UPDATE comunicados SET titulo=?,contenido=?,fecha=?,prioridad=?,estado=?,destino=?,id_grado=?,id_seccion=?,version=?,id_actor=?,actualizado=CURRENT_TIMESTAMP(6) WHERE id=?",title,body,date.toString(),priority,state,dest,grade,section,version,actor,result);}
     d.update(c,"INSERT INTO comunicados_versiones(id_comunicado,version,titulo,contenido,fecha,prioridad,estado,destino,id_grado,id_seccion,id_actor) VALUES(?,?,?,?,?,?,?,?,?,?,?)",result,version,title,body,date.toString(),priority,state,dest,grade,section,actor);
     audit.registrar(c,actor,"GUARDAR_COMUNICADO","comunicados",String.valueOf(result),"{\"version\":"+version+",\"estado\":\""+state+"\",\"destino\":\""+dest+"\"}","Versión institucional conservada");
    }else throw new IllegalArgumentException("Operación de portal no disponible.");
   }c.commit();return result;
  }catch(SQLException|RuntimeException e){c.rollback();if(e instanceof SQLException&&"23000".equals(((SQLException)e).getSQLState()))throw new IllegalArgumentException("Relación no válida o modificación concurrente. Recarga el formulario.");throw e;}}
 }
}
