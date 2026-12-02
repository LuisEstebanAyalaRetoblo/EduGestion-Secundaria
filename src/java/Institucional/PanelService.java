package Institucional;
import java.sql.*;import java.time.*;import java.util.*;import java.math.*;

/** Paneles reales por rol, reutilizando resúmenes publicados y métricas de Fase 02. */
public final class PanelService{
 final AcademicoDao d=new AcademicoDao();final PortalService portal=new PortalService();final ReporteService reports=new ReporteService();final OperacionesService ops=new OperacionesService();
 static int n(Map<String,Object> r,String k){return ((Number)r.get(k)).intValue();}
 static boolean active(Object o){return Boolean.TRUE.equals(o)||"1".equals(String.valueOf(o));}
 private int count(Connection c,String sql,Object...args)throws SQLException{return n(d.one(c,sql,args),"n");}
 private PortalFiltros filtros(Map<String,String> values,Map<String,Object> config){Map<String,String> map=new HashMap<>(values);if(!map.containsKey("anio")&&config.get("id_anio_activo")!=null)map.put("anio",config.get("id_anio_activo").toString());return new PortalFiltros(map).pertinentes("anio,trimestre");}
 @SuppressWarnings("unchecked") public Map<String,Object> consultar(int actor,Map<String,String> raw)throws SQLException{
  try(Connection c=Database.open()){
   Cuenta a=portal.cuenta(c,actor);Map<String,Object> config=portal.configuracion(c),out=new LinkedHashMap<>();PortalFiltros f=filtros(raw,config);reports.validar(c,f);out.put("filtros",f.descripcion());out.put("anioSeleccionado",f.id("anio"));out.put("trimestreSeleccionado",f.id("trimestre"));out.put("institucion",config);
   Map<String,Object> operations=ops.consultar(actor,0,0,null);out.put("operaciones",operations);out.put("perfil",new CoreService().perfil(actor));for(String key:Arrays.asList("ofertas","carga_horaria","asignaciones")){List<Map<String,Object>> filtered=new ArrayList<>();Object source=operations.get(key);if(source instanceof List)for(Map<String,Object> row:(List<Map<String,Object>>)source)if(f.id("anio")==0||n(d.one(c,"SELECT id FROM anios_escolares WHERE anio=?",row.get("anio")),"id")==f.id("anio"))filtered.add(row);out.put(key,filtered);}List<Map<String,Object>> summaries=reports.resumen(c,a,f);out.put("resumenes",summaries);
   List<Map<String,Object>> risk=new ArrayList<>(),pendingEvaluations=new ArrayList<>(),published=new ArrayList<>(),futureEvaluations=new ArrayList<>();Set<Integer> riskStudents=new HashSet<>(),pendingIds=new HashSet<>(),futureIds=new HashSet<>();int drafts=0,ungraded=0,pendingMarks=0,approved=0,failed=0;
   LocalDate today=LocalDate.now(ZoneId.of("America/Lima"));
   for(Map<String,Object> r:summaries){int pending=n(r,"pendientes");pendingMarks+=pending;if(r.get("borradores")!=null){drafts+=n(r,"borradores");ungraded+=n(r,"sin_calificar");}if(!"OFICIAL".equals(r.get("tipo"))&&((BigDecimal)r.get("promedio_provisional")).compareTo(new BigDecimal("12"))<0){risk.add(r);riskStudents.add(n(r,"id_estudiante"));}if(r.get("oficial")!=null){if(n(r,"oficial")>=12)approved++;else failed++;}
    for(Map<String,Object> note:(List<Map<String,Object>>)r.get("notas")){
     Map<String,Object> line=new LinkedHashMap<>(r);line.remove("notas");line.putAll(note);
     if(note.get("nota")==null&&pendingIds.add(n(note,"evaluacion")))pendingEvaluations.add(line);
     if(!LocalDate.parse(note.get("fecha").toString()).isBefore(today)&&futureIds.add(n(note,"evaluacion")))futureEvaluations.add(line);
     if("ESTUDIANTE".equals(a.getRol())&&note.get("nota")!=null){List<Map<String,Object>> dates=d.rows(c,"SELECT MAX(fecha) fecha_publicacion FROM notas_historial WHERE id_nota=? AND publicada_nueva=1",note.get("id_nota"));line.put("fecha_publicacion",dates.get(0).get("fecha_publicacion"));published.add(line);}
    }
   }
   futureEvaluations.sort(Comparator.comparing(x->x.get("fecha").toString()));published.sort((x,y)->String.valueOf(y.get("fecha_publicacion")).compareTo(String.valueOf(x.get("fecha_publicacion"))));out.put("riesgo",risk);out.put("estudiantesRiesgo",riskStudents.size());out.put("evaluacionesPendientes",pendingEvaluations);out.put("notasPendientes",pendingMarks);out.put("borradores",drafts);out.put("sinCalificar",ungraded);out.put("proximasEvaluaciones",futureEvaluations);out.put("publicadasRecientes",published);out.put("aprobados",approved);out.put("desaprobados",failed);
   List<Map<String,Object>> week=new ArrayList<>(),daily=new ArrayList<>(),upcoming=new ArrayList<>();
   for(Map<String,Object> h:(List<Map<String,Object>>)operations.get("horarios")){
    Map<String,Object> yy=d.one(c,"SELECT id,inicio,fin FROM anios_escolares WHERE anio=?",h.get("anio"));Map<String,Object> row=new LinkedHashMap<>(h);row.put("id_anio",yy.get("id"));if(!f.pertinentes("anio").acepta(row)||!active(h.get("activo")))continue;week.add(row);LocalDate begin=LocalDate.parse(yy.get("inicio").toString()),end=LocalDate.parse(yy.get("fin").toString());
    if(!today.isBefore(begin)&&!today.isAfter(end)&&today.getDayOfWeek().getValue()==n(h,"dia"))daily.add(row);
    LocalDate next=today.isBefore(begin)?begin:today;while(next.getDayOfWeek().getValue()!=n(h,"dia"))next=next.plusDays(1);if(next.equals(today)&&!LocalTime.now(ZoneId.of("America/Lima")).isBefore(LocalTime.parse(h.get("inicio").toString())))next=next.plusWeeks(1);
    while(!next.isAfter(end)){if(count(c,"SELECT COUNT(*) n FROM trimestres WHERE id_anio=? AND inicio<=? AND fin>=?",yy.get("id"),next.toString(),next.toString())>0){Map<String,Object> line=new LinkedHashMap<>(row);line.put("proximaFecha",next);upcoming.add(line);break;}next=next.plusWeeks(1);}
   }
   upcoming.sort(Comparator.comparing(x->x.get("proximaFecha").toString()+x.get("inicio")));out.put("horarioSemanal",week);out.put("horarioHoy",daily);out.put("proximasClases",upcoming);
   List<Map<String,Object>> attendance=reports.asistencia(c,a,f);out.put("asistencias",attendance);int present=0,tardy=0,absent=0,justified=0,pending=0;for(Map<String,Object> row:attendance){String st=row.get("estado").toString();if(st.equals("PRESENTE"))present++;else if(st.equals("TARDANZA"))tardy++;else if(st.equals("AUSENTE"))absent++;else if(st.equals("JUSTIFICADO"))justified++;else pending++;}out.put("presentes",present);out.put("tardanzas",tardy);out.put("ausentes",absent);out.put("justificados",justified);out.put("asistenciaPendiente",pending);out.put("porcentajeAsistencia",Promedios.porcentajeAsistencia(present,tardy,absent));
   if(!"ESTUDIANTE".equals(a.getRol()))out.put("sesionesPendientes",reports.sesionesPendientes(c,a,f));
   List<Map<String,Object>> requests=new ArrayList<>();int closes=0,corrections=0;
   if(operations.get("solicitudes")!=null)for(Map<String,Object> rq:(List<Map<String,Object>>)operations.get("solicitudes")){
    Map<String,Object> row=new LinkedHashMap<>(rq);Map<String,Object> term=d.one(c,"SELECT id,id_anio FROM trimestres WHERE numero=? AND id_anio=(SELECT id FROM anios_escolares WHERE anio=?)",row.get("numero"),row.get("anio"));row.put("id_anio",term.get("id_anio"));row.put("id_trimestre",term.get("id"));if(!f.acepta(row))continue;requests.add(row);if("PENDIENTE".equals(row.get("estado"))){if("CIERRE".equals(row.get("tipo")))closes++;else corrections++;}}
   out.put("solicitudes",requests);out.put("cierresPendientes",closes);out.put("correccionesPendientes",corrections);
   List<Map<String,Object>> recoveries=new ArrayList<>();int waiting=0;for(Map<String,Object> rec:(List<Map<String,Object>>)operations.get("recuperaciones")){Map<String,Object> row=new LinkedHashMap<>(rec);row.put("id_anio",d.one(c,"SELECT id FROM anios_escolares WHERE anio=?",row.get("anio")).get("id"));if(!f.pertinentes("anio").acepta(row))continue;recoveries.add(row);if(!"APROBADA".equals(row.get("estado")))waiting++;}out.put("recuperaciones",recoveries);out.put("recuperacionesPendientes",waiting);
   List<Map<String,Object>> announcements=portal.comunicados(c,a),recent=new ArrayList<>();int unread=0;for(Map<String,Object> announcement:announcements)if("PUBLICADO".equals(announcement.get("estado"))&&!LocalDate.parse(announcement.get("fecha").toString()).isAfter(today)){recent.add(announcement);if(!active(announcement.get("leido")))unread++;}out.put("comunicadosRecientes",recent);out.put("noLeidos",unread);
   List<Map<String,Object>> annual=new ArrayList<>();for(Map<String,Object> r:(List<Map<String,Object>>)operations.get("anuales")){Map<String,Object> row=new LinkedHashMap<>(r);row.put("id_anio",d.one(c,"SELECT id FROM anios_escolares WHERE anio=?",row.get("anio")).get("id"));if(f.pertinentes("anio").acepta(row))annual.add(row);}out.put("anuales",annual);
   if("DIRECTOR".equals(a.getRol())){
    out.put("estudiantesActivos",count(c,"SELECT COUNT(*) n FROM estudiantes e JOIN usuarios u ON u.id=e.id_usuario WHERE u.activo=1"));out.put("docentesActivos",count(c,"SELECT COUNT(*) n FROM docentes dc JOIN usuarios u ON u.id=dc.id_usuario WHERE u.activo=1"));
    List<Map<String,Object>> enrollments=new ArrayList<>();Map<String,Map<String,Object>> groups=new LinkedHashMap<>();for(Map<String,Object> row:reports.matriculas(c))if(row.get("id_matricula")!=null&&f.pertinentes("anio").acepta(row)){enrollments.add(row);String key=row.get("anio")+" · "+row.get("id_grado")+"° "+row.get("seccion");Map<String,Object> g=groups.get(key);if(g==null){g=new LinkedHashMap<>();g.put("grupo",key);g.put("activas",0);g.put("retiradas",0);groups.put(key,g);}String st="ACTIVA".equals(row.get("estado"))?"activas":"retiradas";g.put(st,n(g,st)+1);}
    out.put("matriculas",enrollments);out.put("matriculasPorSeccion",new ArrayList<>(groups.values()));
    List<Map<String,Object>> capacities=new ArrayList<>();for(Map<String,Object> row:(List<Map<String,Object>>)new AcademicoDao().catalogos(c).get("secciones"))if(f.pertinentes("anio").acepta(row))capacities.add(row);out.put("capacidad",capacities);
    out.put("cursosRegistrados",count(c,"SELECT COUNT(*) n FROM cursos WHERE activo=1"));
   }else if("ESTUDIANTE".equals(a.getRol())){
    List<Map<String,Object>> personal=d.rows(c,"SELECT m.id,y.anio,s.id_grado,s.nombre seccion,s.id id_seccion,m.estado,m.id_anio,(SELECT CONCAT(p.nombres,' ',p.apellidos) FROM tutorias t JOIN docentes dc ON dc.id=t.id_docente JOIN personas p ON p.id=dc.id_persona WHERE t.id_seccion=s.id AND t.fin IS NULL LIMIT 1) tutor FROM matriculas m JOIN estudiantes e ON e.id=m.id_estudiante JOIN anios_escolares y ON y.id=m.id_anio LEFT JOIN historial_secciones h ON h.id=(SELECT MAX(hh.id) FROM historial_secciones hh WHERE hh.id_matricula=m.id) LEFT JOIN secciones s ON s.id=h.id_seccion WHERE e.id_usuario=? ORDER BY y.anio DESC",actor);List<Map<String,Object>> filtered=new ArrayList<>();for(Map<String,Object> row:personal)if(f.pertinentes("anio").acepta(row))filtered.add(row);out.put("matriculasPersonales",filtered);
   }
   return out;
  }
 }
}
