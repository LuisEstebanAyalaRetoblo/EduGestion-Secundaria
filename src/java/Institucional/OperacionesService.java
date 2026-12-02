package Institucional;

import java.sql.*;import java.time.*;import java.math.*;import java.util.*;

/** Operaciones de Fase 02. Una transacción incluye autorización, cambios e historial. */
public final class OperacionesService{
 final AcademicoDao d=new AcademicoDao();final AuditDao audit;
 public OperacionesService(){this(new AuditDao());}public OperacionesService(AuditDao a){audit=a;}
 private Cuenta cuenta(Connection c,int id)throws SQLException{Cuenta a=new IdentityDao().cuenta(c,id,false);if(a==null||a.isCambio()||!Arrays.asList("DIRECTOR","DOCENTE","ESTUDIANTE").contains(a.getRol()))throw new SecurityException();return a;}
 private void rol(Cuenta a,String role){if(!role.equals(a.getRol()))throw new SecurityException();}
 private int n(Map<String,Object> m,String k){return ((Number)m.get(k)).intValue();}
 private BigDecimal b(Object value){return value==null?null:new BigDecimal(value.toString());}
 private int id(Map<String,String> v,String k){try{int i=Integer.parseInt(v.get(k));if(i>0)return i;}catch(Exception e){ }throw new IllegalArgumentException("Selecciona un registro válido: "+k);}
 private int opt(Map<String,String> v,String k){return v.get(k)==null||v.get(k).isEmpty()?0:id(v,k);}
 private String text(Map<String,String> v,String k,int max){String s=v.getOrDefault(k,"").trim();if(s.isEmpty()||s.length()>max||s.chars().anyMatch(Character::isISOControl))throw new IllegalArgumentException("Revisa "+k+".");return s;}
 private String reason(Map<String,String> v){String s=text(v,"motivo",500);if(s.length()<5)throw new IllegalArgumentException("Indica un motivo de al menos cinco caracteres.");return s;}
 private BigDecimal nota(String v){if(v==null||v.trim().isEmpty())return null;try{BigDecimal n=new BigDecimal(v);if(n.scale()<=2&&n.signum()>=0&&n.compareTo(new BigDecimal("20"))<=0)return n;}catch(Exception e){ }throw new IllegalArgumentException("La nota debe estar entre 0 y 20, con hasta dos decimales.");}
 private LocalDate date(Map<String,String> v,String k){try{return LocalDate.parse(v.get(k));}catch(Exception e){throw new IllegalArgumentException("Revisa la fecha "+k+".");}}
 private boolean yes(Map<String,String> v,String k){return "1".equals(v.get(k))||"on".equals(v.get(k));}
 private int count(Connection c,String sql,Object... p)throws SQLException{return n(d.one(c,sql,p),"n");}
 private boolean docente(Connection c,int actor,int offer,boolean active)throws SQLException{
  return count(c,"SELECT COUNT(*) n FROM asignaciones_docentes ad JOIN docentes dc ON dc.id=ad.id_docente WHERE ad.id_oferta=? AND dc.id_usuario=?"+" AND ad.fin IS NULL",offer,actor)>0;
 }
 private Map<String,Object> acta(Connection c,Cuenta a,int id,boolean write)throws SQLException{
  Map<String,Object> r=d.one(c,"SELECT ac.*,o.id_seccion,o.id_curso,t.numero,t.inicio,t.fin,t.id_anio FROM actas ac JOIN ofertas_academicas o ON o.id=ac.id_oferta JOIN trimestres t ON t.id=ac.id_trimestre WHERE ac.id=?"+(write?" FOR UPDATE OF ac":""),id);
  if("DIRECTOR".equals(a.getRol()))return r;
  if("DOCENTE".equals(a.getRol())&&docente(c,a.getId(),n(r,"id_oferta"),write))return r;
  if(!write&&"ESTUDIANTE".equals(a.getRol())&&count(c,"SELECT COUNT(*) n FROM matriculas m JOIN estudiantes e ON e.id=m.id_estudiante JOIN historial_secciones h ON h.id_matricula=m.id WHERE e.id_usuario=? AND h.id_seccion=? AND m.id_anio=? AND DATE(h.inicio)<=? AND (h.fin IS NULL OR DATE(h.fin)>=?)",a.getId(),n(r,"id_seccion"),n(r,"id_anio"),r.get("fin"),r.get("inicio"))>0)return r;
  throw new SecurityException();
 }
 private void abierta(Map<String,Object> ac){if(!"ABIERTO".equals(ac.get("estado")))throw new IllegalArgumentException("Acta cerrada o con solicitud pendiente: retira la solicitud antes de modificar.");}
 private List<Map<String,Object>> roster(Connection c,Map<String,Object> ac)throws SQLException{
  return d.rows(c,"SELECT DISTINCT m.id,e.codigo,p.nombres,p.apellidos FROM matriculas m JOIN estudiantes e ON e.id=m.id_estudiante JOIN personas p ON p.id=e.id_persona JOIN historial_secciones h ON h.id_matricula=m.id WHERE h.id_seccion=? AND m.id_anio=? AND DATE(h.inicio)<=? AND (h.fin IS NULL OR DATE(h.fin)>=?) ORDER BY e.codigo",n(ac,"id_seccion"),n(ac,"id_anio"),ac.get("fin"),ac.get("inicio"));
 }
 private Map<String,BigDecimal> pesos(Connection c,Map<String,Object> ac)throws SQLException{
  Map<String,Object> r=d.one(c,"SELECT tareas,practicas,examenes FROM rubricas WHERE id=?",n(ac,"id_rubrica"));Map<String,BigDecimal> p=new LinkedHashMap<>();for(String cat:Arrays.asList("TAREAS","PRACTICAS","EXAMENES"))p.put(cat,b(r.get(cat.toLowerCase(Locale.ROOT))));return p;
 }
 private List<Map<String,Object>> notas(Connection c,int acta,int matricula,boolean publicOnly)throws SQLException{
  return d.rows(c,"SELECT ev.id evaluacion,ev.categoria,ev.titulo,ev.descripcion,ev.fecha,n.id id_nota,CASE WHEN ?=1 AND COALESCE(n.publicada,0)=0 THEN NULL ELSE n.nota END nota,COALESCE(n.publicada,0) publicada FROM evaluaciones_academicas ev LEFT JOIN notas_academicas n ON n.id_evaluacion=ev.id AND n.id_matricula=? WHERE ev.id_acta=? AND NOT EXISTS(SELECT 1 FROM anulaciones_evaluaciones ae WHERE ae.id_evaluacion=ev.id AND ae.estado='APROBADA') ORDER BY ev.fecha,ev.id",publicOnly?1:0,matricula,acta);
 }
 private List<Promedios.Item> items(List<Map<String,Object>> notes){List<Promedios.Item> list=new ArrayList<>();for(Map<String,Object> x:notes)list.add(new Promedios.Item(String.valueOf(x.get("categoria")),b(x.get("nota"))));return list;}
 public int ejecutar(int actor,String op,Map<String,String> v)throws SQLException{
  if(op==null)throw new IllegalArgumentException("Selecciona una operación.");
  try(Connection c=Database.open()){c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);c.setAutoCommit(false);try{
   Cuenta a=cuenta(c,actor);
   // Mutex institucional pequeño: serializa validación de horarios/cierres y sus escrituras.
   d.one(c,"SELECT id FROM configuracion_operativa WHERE id=1 FOR UPDATE");int result;EstabilizacionService.validarEscritura(c,op,v);
   switch(op){
    case "horario":rol(a,"DIRECTOR");result=horario(c,v);break;
    case "rubrica":rol(a,"DIRECTOR");result=rubrica(c,a,v);break;
    case "politica":rol(a,"DIRECTOR");result=politica(c,a,v);break;
    case "abrir_acta":rol(a,"DOCENTE");result=abrir(c,a,v);break;
    case "evaluacion":rol(a,"DOCENTE");result=evaluacion(c,a,v);break;
    case "guardar_notas":rol(a,"DOCENTE");result=guardarNotas(c,a,v);break;
    case "solicitar_cierre":rol(a,"DOCENTE");result=solicitarCierre(c,a,v);break;
    case "retirar_solicitud":rol(a,"DOCENTE");result=retirar(c,a,v);break;
    case "solicitar_correccion":rol(a,"DOCENTE");result=correccion(c,a,v);break;
    case "resolver_solicitud":rol(a,"DIRECTOR");result=resolver(c,a,v);break;
    case "abrir_sesion":rol(a,"DOCENTE");result=abrirSesion(c,a,v);break;
    case "guardar_asistencia":rol(a,"DOCENTE");result=asistencia(c,a,v);break;
    case "autorizar_recuperacion":rol(a,"DIRECTOR");result=autorizar(c,a,v);break;
    case "registrar_recuperacion":rol(a,"DOCENTE");result=recuperar(c,a,v);break;
    case "resolver_recuperacion":rol(a,"DIRECTOR");result=resolverRecuperacion(c,a,v);break;
    default:throw new IllegalArgumentException("Operación no disponible.");
   }
   audit.registrar(c,actor,"OPERACION_"+op.toUpperCase(Locale.ROOT),"academico",Integer.toString(result),"{\"operacion\":\""+op+"\"}",v.getOrDefault("motivo","").trim().isEmpty()?"Operación académica institucional":v.get("motivo"));c.commit();return result;
  }catch(SQLException|RuntimeException e){c.rollback();if(e instanceof SQLException&&"23000".equals(((SQLException)e).getSQLState()))throw new IllegalArgumentException("Registro duplicado o relación no válida. No se confirmó la operación.");throw e;}}
 }
 private int horario(Connection c,Map<String,String> v)throws SQLException{
  int id=opt(v,"id"),assignment=id(v,"id_asignacion"),room=id(v,"id_aula"),day=id(v,"dia");if(day>7)throw new IllegalArgumentException("Día: 1 lunes a 7 domingo.");
  LocalTime start,end;try{start=LocalTime.parse(v.get("inicio"));end=LocalTime.parse(v.get("fin"));}catch(Exception e){throw new IllegalArgumentException("Revisa las horas.");}if(!start.isBefore(end))throw new IllegalArgumentException("El bloque debe terminar después de comenzar.");
  Map<String,Object> ad=d.one(c,"SELECT ad.id,ad.id_docente,o.id_seccion,s.id_anio FROM asignaciones_docentes ad JOIN ofertas_academicas o ON o.id=ad.id_oferta JOIN secciones s ON s.id=o.id_seccion JOIN usuarios u ON u.id=(SELECT id_usuario FROM docentes WHERE id=ad.id_docente) WHERE ad.id=? AND ad.fin IS NULL AND o.activo=1 AND s.activo=1 AND u.activo=1",assignment);
  d.one(c,"SELECT id FROM aulas WHERE id=? AND activo=1",room);boolean active=yes(v,"activo");
  if(id>0)d.one(c,"SELECT id FROM horarios_clase WHERE id=? FOR UPDATE",id);
  if(active){int occupied=count(c,"SELECT COUNT(*) n FROM historial_secciones h JOIN matriculas m ON m.id=h.id_matricula WHERE h.id_seccion=? AND h.fin IS NULL AND m.estado='ACTIVA'",n(ad,"id_seccion"));if(occupied>n(d.one(c,"SELECT capacidad FROM aulas WHERE id=?",room),"capacidad"))throw new IllegalArgumentException("El aula del horario no tiene capacidad para la sección.");}
  if(active&&count(c,"SELECT COUNT(*) n FROM horarios_clase h JOIN asignaciones_docentes ad ON ad.id=h.id_asignacion JOIN ofertas_academicas o ON o.id=ad.id_oferta JOIN secciones s ON s.id=o.id_seccion WHERE h.activo=1 AND h.id<>? AND h.dia=? AND s.id_anio=? AND h.inicio<? AND h.fin>? AND (ad.id_docente=? OR o.id_seccion=? OR h.id_aula=?)",id,day,n(ad,"id_anio"),end.toString(),start.toString(),n(ad,"id_docente"),n(ad,"id_seccion"),room)>0)throw new IllegalArgumentException("Conflicto de horario: docente, sección o aula ya ocupados.");
  if(id==0)return d.insert(c,"INSERT INTO horarios_clase(id_asignacion,id_aula,dia,inicio,fin,activo) VALUES(?,?,?,?,?,?)",assignment,room,day,start.toString(),end.toString(),active);
  if(count(c,"SELECT COUNT(*) n FROM sesiones_asistencia WHERE id_horario=?",id)>0){
   Map<String,Object> old=d.one(c,"SELECT * FROM horarios_clase WHERE id=?",id);
   if(n(old,"id_asignacion")!=assignment||n(old,"id_aula")!=room||n(old,"dia")!=day||!old.get("inicio").toString().equals(java.sql.Time.valueOf(start).toString())||!old.get("fin").toString().equals(java.sql.Time.valueOf(end).toString()))throw new IllegalArgumentException("El horario tiene sesiones: desactívalo y crea otro para conservar su historial.");
  }
  d.update(c,"UPDATE horarios_clase SET id_asignacion=?,id_aula=?,dia=?,inicio=?,fin=?,activo=? WHERE id=?",assignment,room,day,start.toString(),end.toString(),active,id);return id;
 }
 private int rubrica(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  BigDecimal[] weights=new BigDecimal[3];int i=0;BigDecimal sum=BigDecimal.ZERO;
  for(String key:Arrays.asList("tareas","practicas","examenes")){try{weights[i]=new BigDecimal(v.get(key));if(weights[i].scale()>2||weights[i].signum()<0)throw new Exception();}catch(Exception e){throw new IllegalArgumentException("Ponderaciones no negativas con hasta dos decimales.");}sum=sum.add(weights[i++]);}
  if(sum.compareTo(new BigDecimal("100"))!=0)throw new IllegalArgumentException("La rúbrica debe sumar exactamente 100 %.");
  int id=d.insert(c,"INSERT INTO rubricas(tareas,practicas,examenes,id_actor) VALUES(?,?,?,?)",weights[0],weights[1],weights[2],a.getId());d.update(c,"UPDATE configuracion_operativa SET id_rubrica=? WHERE id=1",id);return id;
 }
 private int politica(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  String mode=text(v,"modalidad",1);if(!Arrays.asList("A","B","C").contains(mode))throw new IllegalArgumentException("Selecciona A, B o C.");reason(v);int id=d.insert(c,"INSERT INTO politicas_recuperacion(modalidad,id_actor) VALUES(?,?)",mode,a.getId());d.update(c,"UPDATE configuracion_operativa SET id_politica=? WHERE id=1",id);return id;
 }
 private int abrir(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  int offer=id(v,"id_oferta"),term=id(v,"id_trimestre");if(!docente(c,a.getId(),offer,true))throw new SecurityException();
  d.one(c,"SELECT o.id FROM ofertas_academicas o JOIN secciones s ON s.id=o.id_seccion JOIN trimestres t ON t.id_anio=s.id_anio WHERE o.id=? AND t.id=? AND o.activo=1 AND s.activo=1",offer,term);
  List<Map<String,Object>> old=d.rows(c,"SELECT id FROM actas WHERE id_oferta=? AND id_trimestre=?",offer,term);if(!old.isEmpty())return n(old.get(0),"id");
  return d.insert(c,"INSERT INTO actas(id_oferta,id_trimestre,id_rubrica) SELECT ?,?,id_rubrica FROM configuracion_operativa WHERE id=1",offer,term);
 }
 private int evaluacion(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  int id=opt(v,"id"),act=id(v,"id_acta");Map<String,Object> ac=acta(c,a,act,true);abierta(ac);String cat=text(v,"categoria",12);if(!Arrays.asList("TAREAS","PRACTICAS","EXAMENES").contains(cat))throw new IllegalArgumentException("Categoría no válida.");LocalDate date=date(v,"fecha");
  if(date.isBefore(LocalDate.parse(ac.get("inicio").toString()))||date.isAfter(LocalDate.parse(ac.get("fin").toString())))throw new IllegalArgumentException("La evaluación debe estar dentro del trimestre.");String title=text(v,"titulo",150),description=v.getOrDefault("descripcion","").trim();if(description.length()>1000)throw new IllegalArgumentException("Descripción demasiado larga.");
  if(id==0)return d.insert(c,"INSERT INTO evaluaciones_academicas(id_acta,categoria,titulo,descripcion,fecha) VALUES(?,?,?,?,?)",act,cat,title,description,date.toString());
  d.one(c,"SELECT id FROM evaluaciones_academicas WHERE id=? AND id_acta=? AND NOT EXISTS(SELECT 1 FROM anulaciones_evaluaciones ae WHERE ae.id_evaluacion=evaluaciones_academicas.id AND ae.estado='APROBADA')",id,act);if(count(c,"SELECT COUNT(*) n FROM notas_academicas WHERE id_evaluacion=?",id)>0)throw new IllegalArgumentException("La evaluación tiene notas: conserva categoría y fecha; crea otra evaluación si corresponde.");d.update(c,"UPDATE evaluaciones_academicas SET categoria=?,titulo=?,descripcion=?,fecha=? WHERE id=?",cat,title,description,date.toString(),id);return id;
 }
 private void notaHist(Connection c,int id,BigDecimal old,BigDecimal val,boolean oldPub,boolean pub,int actor,String reason)throws SQLException{
  d.insert(c,"INSERT INTO notas_historial(id_nota,anterior,nueva,publicada_anterior,publicada_nueva,id_actor,motivo) VALUES(?,?,?,?,?,?,?)",id,old,val,oldPub,pub,actor,reason);
 }
 private int guardarNotas(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  int ev=id(v,"id_evaluacion");if(count(c,"SELECT COUNT(*) n FROM anulaciones_evaluaciones WHERE id_evaluacion=? AND estado='APROBADA'",ev)>0)throw new IllegalArgumentException("Evaluación anulada: sus notas históricas no se modifican.");Map<String,Object> evaluation=d.one(c,"SELECT id_acta FROM evaluaciones_academicas WHERE id=?",ev);Map<String,Object> ac=acta(c,a,n(evaluation,"id_acta"),true);abierta(ac);boolean pub=yes(v,"publicar");Set<String> allowed=new HashSet<>();
  for(Map<String,Object> student:roster(c,ac))allowed.add("nota_"+n(student,"id"));for(String key:v.keySet())if(key.startsWith("nota_")&&!allowed.contains(key))throw new SecurityException();
  int saved=0;for(String key:allowed){if(!v.containsKey(key))continue;int mat=Integer.parseInt(key.substring(5));BigDecimal val=nota(v.get(key));boolean published=pub&&val!=null;
   List<Map<String,Object>> rows=d.rows(c,"SELECT * FROM notas_academicas WHERE id_evaluacion=? AND id_matricula=? FOR UPDATE",ev,mat);int id;BigDecimal old=null;boolean oldPub=false;
   if(rows.isEmpty())id=d.insert(c,"INSERT INTO notas_academicas(id_evaluacion,id_matricula,nota,publicada) VALUES(?,?,?,?)",ev,mat,val,published);
   else{Map<String,Object> r=rows.get(0);id=n(r,"id");old=b(r.get("nota"));oldPub=Boolean.parseBoolean(r.get("publicada").toString())||"1".equals(r.get("publicada").toString());if(oldPub && (val==null || old.compareTo(val)!=0))reason(v);d.update(c,"UPDATE notas_academicas SET nota=?,publicada=? WHERE id=?",val,published,id);}
   notaHist(c,id,old,val,oldPub,published,a.getId(),v.getOrDefault("motivo","").trim().isEmpty()?"Registro o publicación docente":v.get("motivo"));saved++;
  }if(saved==0)throw new IllegalArgumentException("No se enviaron calificaciones de estudiantes del acta.");return n(ac,"id");
 }
 private void completa(Connection c,Map<String,Object> ac)throws SQLException{
  List<Map<String,Object>> students=roster(c,ac);if(students.isEmpty())throw new IllegalArgumentException("No hay estudiantes en el acta.");Map<String,BigDecimal> weights=pesos(c,ac);
  for(Map.Entry<String,BigDecimal> w:weights.entrySet())if(w.getValue().signum()>0&&count(c,"SELECT COUNT(*) n FROM evaluaciones_academicas WHERE id_acta=? AND categoria=? AND NOT EXISTS(SELECT 1 FROM anulaciones_evaluaciones ae WHERE ae.id_evaluacion=evaluaciones_academicas.id AND ae.estado='APROBADA')",n(ac,"id"),w.getKey())==0)throw new IllegalArgumentException("Falta una categoría obligatoria de la rúbrica.");
  for(Map<String,Object> student:students)for(Map<String,Object> note:notas(c,n(ac,"id"),n(student,"id"),true))if(note.get("nota")==null)throw new IllegalArgumentException("Hay pendientes o borradores sin publicar. No se puede cerrar.");
 }
 private int solicitarCierre(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  Map<String,Object> ac=acta(c,a,id(v,"id_acta"),true);abierta(ac);completa(c,ac);int id=d.insert(c,"INSERT INTO solicitudes_academicas(tipo,id_acta,motivo,id_solicitante) VALUES('CIERRE',?,?,?)",n(ac,"id"),reason(v),a.getId());d.update(c,"UPDATE actas SET estado='SOLICITADO' WHERE id=?",n(ac,"id"));return id;
 }
 private int retirar(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  int id=id(v,"id_solicitud");Map<String,Object> r=d.one(c,"SELECT * FROM solicitudes_academicas WHERE id=? AND estado='PENDIENTE' FOR UPDATE",id);if(n(r,"id_solicitante")!=a.getId())throw new SecurityException();acta(c,a,n(r,"id_acta"),true);d.update(c,"UPDATE solicitudes_academicas SET estado='RETIRADA',resolucion=?,resuelta_en=CURRENT_TIMESTAMP(6) WHERE id=?",reason(v),id);if("CIERRE".equals(r.get("tipo")))d.update(c,"UPDATE actas SET estado='ABIERTO' WHERE id=?",n(r,"id_acta"));return id;
 }
 private int correccion(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  int note=id(v,"id_nota");Map<String,Object> r=d.one(c,"SELECT n.*,ev.id_acta FROM notas_academicas n JOIN evaluaciones_academicas ev ON ev.id=n.id_evaluacion WHERE n.id=?",note);Map<String,Object> ac=acta(c,a,n(r,"id_acta"),true);if(!"CERRADO".equals(ac.get("estado")))throw new IllegalArgumentException("En trimestre abierto corrige directamente.");BigDecimal proposed=nota(v.get("propuesta"));if(proposed==null)throw new IllegalArgumentException("Indica una nota propuesta.");
  return d.insert(c,"INSERT INTO solicitudes_academicas(tipo,id_acta,id_nota,anterior,propuesta,motivo,id_solicitante) VALUES('CORRECCION',?,?,?,?,?,?)",n(ac,"id"),note,r.get("nota"),proposed,reason(v),a.getId());
 }
 private int resolver(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  int id=id(v,"id_solicitud");Map<String,Object> r=d.one(c,"SELECT * FROM solicitudes_academicas WHERE id=? AND estado='PENDIENTE' FOR UPDATE",id);Map<String,Object> ac=acta(c,a,n(r,"id_acta"),true);boolean approve=yes(v,"aprobar");String reason=reason(v);
  if("CIERRE".equals(r.get("tipo"))){if(!"SOLICITADO".equals(ac.get("estado")))throw new IllegalArgumentException("La solicitud no coincide con el acta.");if(approve){completa(c,ac);d.update(c,"UPDATE actas SET estado='CERRADO' WHERE id=?",n(ac,"id"));oficializar(c,a,ac,reason);}else d.update(c,"UPDATE actas SET estado='ABIERTO' WHERE id=?",n(ac,"id"));}
  else if(approve){if(count(c,"SELECT COUNT(*) n FROM notas_academicas nn JOIN anulaciones_evaluaciones ae ON ae.id_evaluacion=nn.id_evaluacion AND ae.estado='APROBADA' WHERE nn.id=?",r.get("id_nota"))>0)throw new IllegalArgumentException("La evaluación está anulada. Rechaza la solicitud de corrección histórica.");if(!"CERRADO".equals(ac.get("estado")))throw new IllegalArgumentException("Acta no cerrada.");Map<String,Object> note=d.one(c,"SELECT * FROM notas_academicas WHERE id=? FOR UPDATE",n(r,"id_nota"));if(b(note.get("nota")).compareTo(b(r.get("anterior")))!=0)throw new IllegalArgumentException("La nota cambió desde la solicitud; se requiere otra revisión.");d.update(c,"UPDATE notas_academicas SET nota=?,publicada=1 WHERE id=?",r.get("propuesta"),n(note,"id"));notaHist(c,n(note,"id"),b(note.get("nota")),b(r.get("propuesta")),true,true,a.getId(),reason);oficializar(c,a,ac,reason);}
  d.update(c,"UPDATE solicitudes_academicas SET estado=?,id_resolutor=?,resolucion=?,resuelta_en=CURRENT_TIMESTAMP(6) WHERE id=?",approve?"APROBADA":"RECHAZADA",a.getId(),reason,id);return id;
 }
 void recalcularAnulacion(Connection c,Cuenta a,int id,String reason)throws SQLException{Map<String,Object> ac=acta(c,a,id,true);if("SOLICITADO".equals(ac.get("estado")))throw new IllegalArgumentException("Resuelve o retira primero la solicitud de cierre.");if("CERRADO".equals(ac.get("estado"))){completa(c,ac);oficializar(c,a,ac,reason);}}
 private void oficializar(Connection c,Cuenta a,Map<String,Object> ac,String reason)throws SQLException{
  d.update(c,"UPDATE revisiones_actas SET pendiente=0 WHERE id_acta=?",n(ac,"id"));
  for(Map<String,Object> student:roster(c,ac)){
   int mat=n(student,"id");BigDecimal raw=Promedios.calcular(pesos(c,ac),items(notas(c,n(ac,"id"),mat,true)));BigDecimal visible=Promedios.visible(raw);int official=Promedios.oficial(raw);
   List<Map<String,Object>> old=d.rows(c,"SELECT * FROM resultados_trimestrales WHERE id_acta=? AND id_matricula=? FOR UPDATE",n(ac,"id"),mat);int id;
   if(old.isEmpty())id=d.insert(c,"INSERT INTO resultados_trimestrales(id_acta,id_matricula,promedio_calculado,promedio_visible,oficial) VALUES(?,?,?,?,?)",n(ac,"id"),mat,raw,visible,official);
   else{Map<String,Object> r=old.get(0);id=n(r,"id");d.insert(c,"INSERT INTO resultados_historial(id_resultado,calculado,visible,oficial,id_actor,motivo) VALUES(?,?,?,?,?,?)",id,r.get("promedio_calculado"),r.get("promedio_visible"),r.get("oficial"),a.getId(),reason);d.update(c,"UPDATE resultados_trimestrales SET promedio_calculado=?,promedio_visible=?,oficial=?,revision=revision+1 WHERE id=?",raw,visible,official,id);}
   anual(c,a,mat,n(ac,"id_curso"),reason);
  }
 }
 private void anual(Connection c,Cuenta a,int mat,int course,String reason)throws SQLException{
  List<Map<String,Object>> terms=d.rows(c,"SELECT rt.oficial,t.numero,h.inicio adscripcion FROM resultados_trimestrales rt JOIN actas ac ON ac.id=rt.id_acta JOIN ofertas_academicas o ON o.id=ac.id_oferta JOIN trimestres t ON t.id=ac.id_trimestre JOIN historial_secciones h ON h.id_matricula=rt.id_matricula AND h.id_seccion=o.id_seccion WHERE rt.id_matricula=? AND o.id_curso=? AND ac.estado='CERRADO' AND h.inicio<=TIMESTAMP(t.fin,'23:59:59.999999') AND (h.fin IS NULL OR h.fin>TIMESTAMP(t.fin,'23:59:59.999999')) ORDER BY t.numero,h.inicio DESC",mat,course);
  Map<Integer,Integer> selected=new TreeMap<>();for(Map<String,Object> term:terms)selected.putIfAbsent(n(term,"numero"),n(term,"oficial"));if(selected.size()!=3)return;
  BigDecimal average=Promedios.anual(new ArrayList<>(selected.values()));int official=Promedios.oficial(average);
  List<Map<String,Object>> rows=d.rows(c,"SELECT * FROM resultados_anuales WHERE id_matricula=? AND id_curso=? FOR UPDATE",mat,course);
  if(rows.isEmpty())d.insert(c,"INSERT INTO resultados_anuales(id_matricula,id_curso,promedio,oficial_original,definitiva) VALUES(?,?,?,?,?)",mat,course,average,official,official);
  else{Map<String,Object> old=rows.get(0);if(b(old.get("promedio")).compareTo(average)==0&&n(old,"oficial_original")==official)return;
   anualHist(c,a,old,reason);d.update(c,"UPDATE resultados_anuales SET promedio=?,oficial_original=?,definitiva=?,revision=revision+1 WHERE id=?",average,official,official,n(old,"id"));
   for(Map<String,Object> recovery:d.rows(c,"SELECT * FROM recuperaciones_anuales WHERE id_anual=?",n(old,"id"))){recuperacionHist(c,a,recovery,"Resultado anual corregido: requiere revisión");d.update(c,"UPDATE recuperaciones_anuales SET estado='REVISION',resolucion='Resultado anual corregido: requiere revisión del Director' WHERE id=?",n(recovery,"id"));}
  }
 }
 private void anualHist(Connection c,Cuenta a,Map<String,Object> old,String reason)throws SQLException{d.insert(c,"INSERT INTO anuales_historial(id_anual,promedio,original,definitiva,id_actor,motivo) VALUES(?,?,?,?,?,?)",n(old,"id"),old.get("promedio"),old.get("oficial_original"),old.get("definitiva"),a.getId(),reason);}
 private Map<String,Object> session(Connection c,Cuenta a,int id,boolean write)throws SQLException{
  Map<String,Object> r=d.one(c,"SELECT ss.*,h.id_asignacion,h.inicio,h.fin,o.id_seccion,ad.id_oferta FROM sesiones_asistencia ss JOIN horarios_clase h ON h.id=ss.id_horario JOIN asignaciones_docentes ad ON ad.id=h.id_asignacion JOIN ofertas_academicas o ON o.id=ad.id_oferta WHERE ss.id=?"+(write?" FOR UPDATE OF ss":""),id);
  if("DIRECTOR".equals(a.getRol())||("DOCENTE".equals(a.getRol())&&docente(c,a.getId(),n(r,"id_oferta"),write)))return r;throw new SecurityException();
 }
 private List<Map<String,Object>> rosterSession(Connection c,Map<String,Object> ss)throws SQLException{
  return d.rows(c,"SELECT DISTINCT m.id,e.codigo,p.nombres,p.apellidos FROM matriculas m JOIN estudiantes e ON e.id=m.id_estudiante JOIN personas p ON p.id=e.id_persona JOIN historial_secciones h ON h.id_matricula=m.id WHERE h.id_seccion=? AND h.inicio<=TIMESTAMP(?,?) AND (h.fin IS NULL OR h.fin>TIMESTAMP(?,?)) ORDER BY e.codigo",n(ss,"id_seccion"),ss.get("fecha"),ss.get("inicio"),ss.get("fecha"),ss.get("inicio"));
 }
 private int abrirSesion(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  int h=id(v,"id_horario");LocalDate date=date(v,"fecha");if(date.isAfter(LocalDate.now(ZoneId.of("America/Lima"))))throw new IllegalArgumentException("La asistencia no se registra por adelantado.");
  Map<String,Object> r=d.one(c,"SELECT h.*,ad.id_oferta,o.id_seccion,s.id_anio FROM horarios_clase h JOIN asignaciones_docentes ad ON ad.id=h.id_asignacion JOIN ofertas_academicas o ON o.id=ad.id_oferta JOIN secciones s ON s.id=o.id_seccion WHERE h.id=? AND h.activo=1 AND ad.fin IS NULL",h);if(!docente(c,a.getId(),n(r,"id_oferta"),true))throw new SecurityException();if(date.getDayOfWeek().getValue()!=n(r,"dia"))throw new IllegalArgumentException("La fecha no coincide con el día semanal del horario.");
  Map<String,Object> term=d.one(c,"SELECT id FROM trimestres WHERE id_anio=? AND inicio<=? AND fin>=?",n(r,"id_anio"),date.toString(),date.toString());
  List<Map<String,Object>> old=d.rows(c,"SELECT id FROM sesiones_asistencia WHERE id_horario=? AND fecha=?",h,date.toString());if(!old.isEmpty())return n(old.get(0),"id");
  int id=d.insert(c,"INSERT INTO sesiones_asistencia(id_horario,fecha,id_trimestre) VALUES(?,?,?)",h,date.toString(),n(term,"id"));Map<String,Object> ss=session(c,a,id,true);List<Map<String,Object>> roster=rosterSession(c,ss);if(roster.isEmpty())throw new IllegalArgumentException("No hay estudiantes adscritos para esa fecha y clase.");
  for(Map<String,Object> st:roster)d.insert(c,"INSERT INTO asistencias_clase(id_sesion,id_matricula) VALUES(?,?)",id,n(st,"id"));return id;
 }
 private int asistencia(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  int id=id(v,"id_sesion");session(c,a,id,true);List<Map<String,Object>> rows=d.rows(c,"SELECT * FROM asistencias_clase WHERE id_sesion=? FOR UPDATE",id);Set<String> allowed=new HashSet<>();for(Map<String,Object> r:rows)allowed.add("estado_"+n(r,"id_matricula"));
  for(String key:v.keySet())if(key.startsWith("estado_")&&!allowed.contains(key))throw new SecurityException();int saved=0;
  for(Map<String,Object> r:rows){int mat=n(r,"id_matricula");String state=v.get("estado_"+mat);if(state==null)continue;if(!Arrays.asList("PRESENTE","TARDANZA","AUSENTE","JUSTIFICADO","PENDIENTE").contains(state))throw new IllegalArgumentException("Estado de asistencia no válido.");String reason=v.getOrDefault("motivo_"+mat,"").trim();if(reason.length()>500||("JUSTIFICADO".equals(state)&&reason.length()<5))throw new IllegalArgumentException("La justificación requiere un motivo de 5–500 caracteres.");
   d.insert(c,"INSERT INTO asistencias_historial(id_asistencia,anterior,nueva,motivo_anterior,motivo_nuevo,id_actor) VALUES(?,?,?,?,?,?)",n(r,"id"),r.get("estado"),state,r.get("motivo"),reason,a.getId());d.update(c,"UPDATE asistencias_clase SET estado=?,motivo=? WHERE id=?",state,reason,n(r,"id"));saved++;
  }if(saved==0)throw new IllegalArgumentException("No se enviaron asistencias.");return id;
 }
 private Map<String,Object> recovery(Connection c,Cuenta a,int id,boolean write)throws SQLException{
  Map<String,Object> r=d.one(c,"SELECT ra.*,an.id_matricula,an.id_curso,an.oficial_original,m.id_anio,p.modalidad FROM recuperaciones_anuales ra JOIN resultados_anuales an ON an.id=ra.id_anual JOIN matriculas m ON m.id=an.id_matricula JOIN politicas_recuperacion p ON p.id=ra.id_politica WHERE ra.id=?"+(write?" FOR UPDATE OF ra":""),id);
  if("DIRECTOR".equals(a.getRol()))return r;
  if("DOCENTE".equals(a.getRol())&&count(c,"SELECT COUNT(*) n FROM asignaciones_docentes ad JOIN docentes dc ON dc.id=ad.id_docente JOIN ofertas_academicas o ON o.id=ad.id_oferta JOIN secciones s ON s.id=o.id_seccion JOIN historial_secciones h ON h.id_seccion=s.id WHERE dc.id_usuario=? AND o.id_curso=? AND s.id_anio=? AND h.id_matricula=?"+" AND ad.fin IS NULL AND h.fin IS NULL",a.getId(),n(r,"id_curso"),n(r,"id_anio"),n(r,"id_matricula"))>0)return r;throw new SecurityException();
 }
 private void recuperacionHist(Connection c,Cuenta a,Map<String,Object> r,String reason)throws SQLException{d.insert(c,"INSERT INTO recuperaciones_historial(id_recuperacion,nota,propuesta,estado,limite,id_actor,motivo) VALUES(?,?,?,?,?,?,?)",n(r,"id"),r.get("nota"),r.get("propuesta"),r.get("estado"),r.get("limite"),a.getId(),reason);}
 private int autorizar(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  int annual=id(v,"id_anual");LocalDate limit=date(v,"limite");if(limit.isBefore(LocalDate.now(ZoneId.of("America/Lima"))))throw new IllegalArgumentException("La fecha límite no puede estar vencida.");Map<String,Object> an=d.one(c,"SELECT an.*,y.fin FROM resultados_anuales an JOIN matriculas m ON m.id=an.id_matricula JOIN anios_escolares y ON y.id=m.id_anio WHERE an.id=? FOR UPDATE OF an",annual);if(n(an,"oficial_original")>=12||!LocalDate.now(ZoneId.of("America/Lima")).isAfter(LocalDate.parse(an.get("fin").toString())))throw new IllegalArgumentException("Solo cursos desaprobados, con cierre anual y año escolar finalizado.");
  Map<String,Object> config=d.one(c,"SELECT id_politica FROM configuracion_operativa WHERE id=1");if(config.get("id_politica")==null)throw new IllegalArgumentException("El Director debe configurar antes una política A, B o C.");
  List<Map<String,Object>> old=d.rows(c,"SELECT * FROM recuperaciones_anuales WHERE id_anual=? FOR UPDATE",annual);String reason=reason(v);
  if(old.isEmpty())return d.insert(c,"INSERT INTO recuperaciones_anuales(id_anual,id_politica,limite,id_director,motivo) VALUES(?,?,?,?,?)",annual,config.get("id_politica"),limit.toString(),a.getId(),reason);
  Map<String,Object> r=old.get(0);if("APROBADA".equals(r.get("estado")))throw new IllegalArgumentException("Resultado ya aprobado: no se sobrescribe la recuperación.");recuperacionHist(c,a,r,reason);d.update(c,"UPDATE recuperaciones_anuales SET limite=?,estado='AUTORIZADA',motivo=?,id_director=? WHERE id=?",limit.toString(),reason,a.getId(),n(r,"id"));return n(r,"id");
 }
 private int recuperar(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  int id=id(v,"id_recuperacion");Map<String,Object> r=recovery(c,a,id,true);if(!Arrays.asList("AUTORIZADA","RECHAZADA").contains(r.get("estado")))throw new IllegalArgumentException("Recuperación no autorizada para registro.");if(LocalDate.now(ZoneId.of("America/Lima")).isAfter(LocalDate.parse(r.get("limite").toString())))throw new IllegalArgumentException("Fecha vencida: pendiente de revisión del Director, sin cero automático.");BigDecimal val=nota(v.get("nota"));if(val==null)throw new IllegalArgumentException("Indica la nota de recuperación.");recuperacionHist(c,a,r,reason(v));int proposed=Promedios.recuperar(String.valueOf(r.get("modalidad")),n(r,"oficial_original"),val);d.update(c,"UPDATE recuperaciones_anuales SET nota=?,propuesta=?,estado='PRESENTADA',id_docente=? WHERE id=?",val,proposed,a.getId(),id);return id;
 }
 private int resolverRecuperacion(Connection c,Cuenta a,Map<String,String> v)throws SQLException{
  int id=id(v,"id_recuperacion");Map<String,Object> r=recovery(c,a,id,true);if(!"PRESENTADA".equals(r.get("estado")) && !("REVISION".equals(r.get("estado"))&&!yes(v,"aprobar")))throw new IllegalArgumentException("Recuperación no presentada o ya resuelta. Una revisión requiere nueva autorización o rechazo.");String reason=reason(v);boolean approve=yes(v,"aprobar");recuperacionHist(c,a,r,reason);
  if(approve){Map<String,Object> annual=d.one(c,"SELECT * FROM resultados_anuales WHERE id=? FOR UPDATE",n(r,"id_anual"));anualHist(c,a,annual,reason);int grade=Promedios.recuperar(String.valueOf(r.get("modalidad")),n(annual,"oficial_original"),b(r.get("nota")));d.update(c,"UPDATE resultados_anuales SET definitiva=?,revision=revision+1 WHERE id=?",grade,n(annual,"id"));}
  d.update(c,"UPDATE recuperaciones_anuales SET estado=?,resolucion=? WHERE id=?",approve?"APROBADA":"RECHAZADA",reason,id);return id;
 }
 /** Resumen reutilizable para paneles/reportes: cálculo publicado compartido, sin escrituras. */
 public List<Map<String,Object>> resumenActa(Connection c,int actor,int actaId)throws SQLException{
  Cuenta a=cuenta(c,actor);Map<String,Object> ac=acta(c,a,actaId,false);boolean student="ESTUDIANTE".equals(a.getRol());
  Map<String,Object> meta=d.one(c,"SELECT o.id id_oferta,o.id_curso,s.id_grado,s.id id_seccion,s.nombre seccion,y.id id_anio,y.anio,cu.nombre curso,t.id id_trimestre,t.numero trimestre,(SELECT ad.id_docente FROM asignaciones_docentes ad WHERE ad.id_oferta=o.id AND ad.fin IS NULL LIMIT 1) id_docente FROM ofertas_academicas o JOIN secciones s ON s.id=o.id_seccion JOIN anios_escolares y ON y.id=s.id_anio JOIN cursos cu ON cu.id=o.id_curso JOIN trimestres t ON t.id=? WHERE o.id=?",n(ac,"id_trimestre"),n(ac,"id_oferta"));
  List<Map<String,Object>> result=new ArrayList<>();Map<String,BigDecimal> weights=pesos(c,ac);
  for(Map<String,Object> st:roster(c,ac)){
   int mat=n(st,"id");Map<String,Object> identity=d.one(c,"SELECT e.id id_estudiante,e.id_usuario FROM estudiantes e JOIN matriculas m ON m.id_estudiante=e.id WHERE m.id=?",mat);if(student&&n(identity,"id_usuario")!=actor)continue;
   Map<String,Object> row=new LinkedHashMap<>(meta);row.putAll(st);row.putAll(identity);row.remove("id_usuario");row.put("id_matricula",mat);row.put("id_acta",actaId);row.put("estado_acta",ac.get("estado"));
   List<Map<String,Object>> published=notas(c,actaId,mat,true);int pending=0;for(Map<String,Object> note:published)if(note.get("nota")==null)pending++;
   row.put("notas",published);row.put("evaluaciones",published.size());row.put("pendientes",pending);row.put("promedio_provisional",Promedios.visible(Promedios.calcular(weights,items(published))));
   row.put("tipo","CERRADO".equals(ac.get("estado"))?"OFICIAL":"PROVISIONAL");List<Map<String,Object>> official=d.rows(c,"SELECT oficial,promedio_visible FROM resultados_trimestrales WHERE id_acta=? AND id_matricula=?",actaId,mat);if("CERRADO".equals(ac.get("estado"))&&!official.isEmpty())row.putAll(official.get(0));
   if(!student){int drafts=0,missing=0;for(Map<String,Object> note:notas(c,actaId,mat,false)){if(note.get("nota")==null)missing++;else if(!"1".equals(String.valueOf(note.get("publicada"))))drafts++;}row.put("borradores",drafts);row.put("sin_calificar",missing);}
   result.add(row);
  }return result;
 }
 public Map<String,Object> consultar(int actor,int selectedActa,int selectedSession,Map<String,String> simulation)throws SQLException{
  try(Connection c=Database.open()){
   Cuenta a=cuenta(c,actor);Map<String,Object> data=new LinkedHashMap<>();String role=a.getRol();boolean director="DIRECTOR".equals(role),student="ESTUDIANTE".equals(role);
   String offerScope=director?"1=1":student?"EXISTS(SELECT 1 FROM historial_secciones hh JOIN matriculas mm ON mm.id=hh.id_matricula JOIN estudiantes ee ON ee.id=mm.id_estudiante WHERE hh.id_seccion=o.id_seccion AND ee.id_usuario=?)":"EXISTS(SELECT 1 FROM asignaciones_docentes aa JOIN docentes dd ON dd.id=aa.id_docente WHERE aa.id_oferta=o.id AND aa.fin IS NULL AND dd.id_usuario=?)";
   Object[] actorArg=director?new Object[]{}:new Object[]{actor};
   data.put("ofertas",d.rows(c,"SELECT o.id,o.horas_semanales,c.nombre curso,s.id_grado,s.nombre seccion,y.anio FROM ofertas_academicas o JOIN cursos c ON c.id=o.id_curso JOIN secciones s ON s.id=o.id_seccion JOIN anios_escolares y ON y.id=s.id_anio WHERE "+offerScope+" ORDER BY y.anio DESC,s.id_grado,c.nombre",actorArg));
   String actaScope=offerScope+(student?" AND EXISTS(SELECT 1 FROM historial_secciones hh JOIN matriculas mm ON mm.id=hh.id_matricula JOIN estudiantes ee ON ee.id=mm.id_estudiante WHERE hh.id_seccion=o.id_seccion AND ee.id_usuario=? AND DATE(hh.inicio)<=t.fin AND (hh.fin IS NULL OR DATE(hh.fin)>=t.inicio))":"");Object[] termArgs=student?new Object[]{actor,actor}:actorArg;
   data.put("actas",d.rows(c,"SELECT ac.id,ac.estado,t.numero,y.anio,c.nombre curso,s.id_grado,s.nombre seccion FROM actas ac JOIN ofertas_academicas o ON o.id=ac.id_oferta JOIN cursos c ON c.id=o.id_curso JOIN secciones s ON s.id=o.id_seccion JOIN anios_escolares y ON y.id=s.id_anio JOIN trimestres t ON t.id=ac.id_trimestre WHERE "+actaScope+" ORDER BY y.anio DESC,t.numero,c.nombre",termArgs));
   data.put("trimestres",d.rows(c,"SELECT t.*,y.anio FROM trimestres t JOIN anios_escolares y ON y.id=t.id_anio ORDER BY y.anio DESC,t.numero"));
   data.put("rubrica",d.one(c,"SELECT r.* FROM rubricas r JOIN configuracion_operativa cfg ON cfg.id_rubrica=r.id WHERE cfg.id=1"));
   data.put("politica",d.rows(c,"SELECT p.id,p.modalidad FROM politicas_recuperacion p JOIN configuracion_operativa cfg ON cfg.id_politica=p.id WHERE cfg.id=1"));
   if(!student)data.put("carga_horaria",d.rows(c,"SELECT y.anio,p.nombres docente,p.apellidos,SUM(TIMESTAMPDIFF(MINUTE,h.inicio,h.fin))/60 horas FROM horarios_clase h JOIN asignaciones_docentes ad ON ad.id=h.id_asignacion JOIN docentes dc ON dc.id=ad.id_docente JOIN personas p ON p.id=dc.id_persona JOIN ofertas_academicas o ON o.id=ad.id_oferta JOIN secciones s ON s.id=o.id_seccion JOIN anios_escolares y ON y.id=s.id_anio WHERE h.activo=1"+(director?"":" AND dc.id_usuario=?")+" GROUP BY y.anio,dc.id,p.nombres,p.apellidos ORDER BY y.anio DESC,p.apellidos",actorArg));
   data.put("horarios",d.rows(c,"SELECT h.*,c.nombre curso,s.nombre seccion,s.id_grado,y.anio,p.nombres docente,p.apellidos apellido_docente,au.codigo aula FROM horarios_clase h JOIN asignaciones_docentes ad ON ad.id=h.id_asignacion JOIN docentes dc ON dc.id=ad.id_docente JOIN personas p ON p.id=dc.id_persona JOIN ofertas_academicas o ON o.id=ad.id_oferta JOIN cursos c ON c.id=o.id_curso JOIN secciones s ON s.id=o.id_seccion JOIN anios_escolares y ON y.id=s.id_anio JOIN aulas au ON au.id=h.id_aula WHERE "+offerScope+(student?" AND h.activo=1 AND EXISTS(SELECT 1 FROM historial_secciones hh JOIN matriculas mm ON mm.id=hh.id_matricula JOIN estudiantes ee ON ee.id=mm.id_estudiante WHERE hh.id_seccion=s.id AND hh.fin IS NULL AND mm.estado='ACTIVA' AND ee.id_usuario="+actor+")":"")+" ORDER BY y.anio DESC,h.dia,h.inicio",actorArg));
   if(director){data.put("aulas",d.rows(c,"SELECT id,codigo,nombre FROM aulas WHERE activo=1"));data.put("asignaciones",d.rows(c,"SELECT ad.id,c.nombre curso,s.id_grado,s.nombre seccion,y.anio,p.nombres docente,p.apellidos FROM asignaciones_docentes ad JOIN docentes dc ON dc.id=ad.id_docente JOIN personas p ON p.id=dc.id_persona JOIN ofertas_academicas o ON o.id=ad.id_oferta JOIN cursos c ON c.id=o.id_curso JOIN secciones s ON s.id=o.id_seccion JOIN anios_escolares y ON y.id=s.id_anio WHERE ad.fin IS NULL"));}
   String annualScope=director?"1=1":student?"e.id_usuario=?":"EXISTS(SELECT 1 FROM historial_secciones hh JOIN ofertas_academicas oo ON oo.id_seccion=hh.id_seccion JOIN asignaciones_docentes aa ON aa.id_oferta=oo.id JOIN docentes dd ON dd.id=aa.id_docente WHERE hh.id_matricula=m.id AND oo.id_curso=an.id_curso AND aa.fin IS NULL AND dd.id_usuario=?)";
   data.put("anuales",d.rows(c,"SELECT an.*,e.codigo,c.nombre curso,y.anio FROM resultados_anuales an JOIN matriculas m ON m.id=an.id_matricula JOIN estudiantes e ON e.id=m.id_estudiante JOIN cursos c ON c.id=an.id_curso JOIN anios_escolares y ON y.id=m.id_anio WHERE "+annualScope+" AND "+EstabilizacionService.anualVigente("an")+" ORDER BY y.anio DESC,c.nombre",actorArg));
   data.put("recuperaciones",d.rows(c,"SELECT ra.id,ra.estado,ra.limite,ra.id_anual,ra.id_politica,ra.resolucion,CASE WHEN "+(student?"1":"0")+"=1 AND ra.estado<>'APROBADA' THEN NULL ELSE ra.nota END nota,CASE WHEN "+(student?"1":"0")+"=1 AND ra.estado<>'APROBADA' THEN NULL ELSE ra.propuesta END propuesta,an.oficial_original,an.definitiva,an.id_matricula,e.codigo,c.nombre curso,y.anio,p.modalidad,CASE WHEN ra.estado IN ('AUTORIZADA','RECHAZADA') AND ra.limite<CURRENT_DATE THEN 'PENDIENTE_REVISION' ELSE ra.estado END estado_visible FROM recuperaciones_anuales ra JOIN resultados_anuales an ON an.id=ra.id_anual JOIN matriculas m ON m.id=an.id_matricula JOIN estudiantes e ON e.id=m.id_estudiante JOIN cursos c ON c.id=an.id_curso JOIN anios_escolares y ON y.id=m.id_anio JOIN politicas_recuperacion p ON p.id=ra.id_politica WHERE "+annualScope+" AND "+EstabilizacionService.anualVigente("an")+" ORDER BY ra.id DESC",actorArg));
   if(!student)data.put("solicitudes",d.rows(c,"SELECT rq.*,t.numero,c.nombre curso,s.id_grado,s.nombre seccion,y.anio FROM solicitudes_academicas rq JOIN actas ac ON ac.id=rq.id_acta JOIN ofertas_academicas o ON o.id=ac.id_oferta JOIN cursos c ON c.id=o.id_curso JOIN secciones s ON s.id=o.id_seccion JOIN anios_escolares y ON y.id=s.id_anio JOIN trimestres t ON t.id=ac.id_trimestre WHERE "+(director?"1=1":"rq.id_solicitante=?")+" ORDER BY rq.id DESC",actorArg));
   String attendanceScope=director?"1=1":student?"e.id_usuario=?":"EXISTS(SELECT 1 FROM asignaciones_docentes aa JOIN docentes dd ON dd.id=aa.id_docente WHERE aa.id_oferta=o.id AND aa.fin IS NULL AND dd.id_usuario=?)";
   List<Map<String,Object>> history=d.rows(c,"SELECT ast.id,ast.estado,ast.motivo,ss.id id_sesion,ss.fecha,e.codigo,c.nombre curso,t.numero,y.anio,s.id_grado,s.nombre seccion FROM asistencias_clase ast JOIN sesiones_asistencia ss ON ss.id=ast.id_sesion JOIN horarios_clase h ON h.id=ss.id_horario JOIN asignaciones_docentes ad ON ad.id=h.id_asignacion JOIN ofertas_academicas o ON o.id=ad.id_oferta JOIN cursos c ON c.id=o.id_curso JOIN secciones s ON s.id=o.id_seccion JOIN trimestres t ON t.id=ss.id_trimestre JOIN anios_escolares y ON y.id=t.id_anio JOIN matriculas m ON m.id=ast.id_matricula JOIN estudiantes e ON e.id=m.id_estudiante WHERE "+attendanceScope+" ORDER BY ss.fecha DESC,ast.id",actorArg);data.put("historial_asistencia",history);Map<Integer,Map<String,Object>> sessions=new LinkedHashMap<>();for(Map<String,Object> h:history)sessions.putIfAbsent(n(h,"id_sesion"),h);data.put("sesiones",new ArrayList<>(sessions.values()));
   int present=0,tardy=0,absent=0,justified=0,pending=0;for(Map<String,Object> row:history){String state=String.valueOf(row.get("estado"));if("PRESENTE".equals(state))present++;else if("TARDANZA".equals(state))tardy++;else if("AUSENTE".equals(state))absent++;else if("JUSTIFICADO".equals(state))justified++;else pending++;}
   data.put("presentes",present);data.put("tardanzas",tardy);data.put("ausentes",absent);data.put("justificados",justified);data.put("pendientes",pending);int denominator=present+tardy+absent;
   data.put("porcentaje_asistencia",denominator==0?"Sin registros computables":Promedios.porcentajeAsistencia(present,tardy,absent).toPlainString()+" %");
   if(selectedActa>0){
    Map<String,Object> ac=acta(c,a,selectedActa,false);data.put("acta",ac);Map<String,BigDecimal> weights=pesos(c,ac);data.put("pesos_acta",weights);
    List<Map<String,Object>> students=roster(c,ac);List<Map<String,Object>> publicRows=new ArrayList<>();
    for(Map<String,Object> st:students){int mat=n(st,"id");if(student&&count(c,"SELECT COUNT(*) n FROM matriculas m JOIN estudiantes e ON e.id=m.id_estudiante WHERE m.id=? AND e.id_usuario=?",mat,actor)==0)continue;
     Map<String,Object> record=new LinkedHashMap<>(st);List<Map<String,Object>> notes=notas(c,selectedActa,mat,student);record.put("notas",notes);record.put("promedio",Promedios.visible(Promedios.calcular(weights,items(notes))));record.put("resultados",d.rows(c,"SELECT rt.promedio_calculado,rt.promedio_visible,rt.oficial FROM resultados_trimestrales rt JOIN actas va ON va.id=rt.id_acta WHERE va.estado='CERRADO' AND rt.id_acta=? AND rt.id_matricula=?",selectedActa,mat));publicRows.add(record);
     if(student){List<Promedios.Item> hypothetical=new ArrayList<>();Set<String> allowed=new HashSet<>();for(Map<String,Object> note:notes){String key="sim_"+n(note,"evaluacion");BigDecimal val=b(note.get("nota"));if(val==null){allowed.add(key);if(simulation!=null&&simulation.containsKey(key))val=nota(simulation.get(key));}hypothetical.add(new Promedios.Item(String.valueOf(note.get("categoria")),val));}if(simulation!=null)for(String key:simulation.keySet())if(key.startsWith("sim_")&&!allowed.contains(key))throw new SecurityException();data.put("simulacion",Promedios.simulacion(weights,items(notes),hypothetical));}
    }data.put("alumnos",publicRows);
    if(!student){data.put("historial_notas",d.rows(c,"SELECT nh.id,nh.id_nota,nh.anterior,nh.nueva,nh.publicada_anterior,nh.publicada_nueva,nh.id_actor,nh.motivo,nh.fecha FROM notas_historial nh JOIN notas_academicas n ON n.id=nh.id_nota JOIN evaluaciones_academicas ev ON ev.id=n.id_evaluacion WHERE ev.id_acta=? AND NOT EXISTS(SELECT 1 FROM anulaciones_evaluaciones ae WHERE ae.id_evaluacion=ev.id AND ae.estado='APROBADA') ORDER BY nh.id DESC",selectedActa));data.put("historial_resultados",d.rows(c,"SELECT rh.* FROM resultados_historial rh JOIN resultados_trimestrales rt ON rt.id=rh.id_resultado WHERE rt.id_acta=? ORDER BY rh.id DESC",selectedActa));}
    data.put("evaluaciones",d.rows(c,"SELECT * FROM evaluaciones_academicas WHERE id_acta=? ORDER BY fecha,id",selectedActa));
   }
   if(selectedSession>0){if(student)throw new SecurityException();Map<String,Object> ss=session(c,a,selectedSession,false);data.put("sesion",ss);data.put("asistencia",d.rows(c,"SELECT ast.*,e.codigo,p.nombres,p.apellidos FROM asistencias_clase ast JOIN matriculas m ON m.id=ast.id_matricula JOIN estudiantes e ON e.id=m.id_estudiante JOIN personas p ON p.id=e.id_persona WHERE ast.id_sesion=? ORDER BY e.codigo",selectedSession));}
   return data;
  }
 }
}
