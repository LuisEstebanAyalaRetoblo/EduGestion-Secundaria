package Institucional;

import java.sql.*;import java.util.*;import java.util.concurrent.*;import java.math.BigDecimal;

/** Integración real solo en educagestion_test. No usa director1 ni contraseñas humanas. */
public final class AcademicoIntegrationTest{
 static final AcademicoService svc=new AcademicoService();static final AcademicoDao dao=new AcademicoDao();static int actor,checks;static String nonce=UUID.randomUUID().toString().substring(0,8);static List<Integer> users=new ArrayList<>();
 static Map<String,String> m(String... p){Map<String,String> r=new HashMap<>();for(int i=0;i<p.length;i+=2)r.put(p[i],p[i+1]);return r;}
 static int op(String name,String... args)throws SQLException{return svc.ejecutar(actor,name,m(args));}
 static void ok(boolean b,String msg){if(!b)throw new AssertionError(msg);checks++;}
 static void reject(String operation,Map<String,String> v)throws SQLException{try{svc.ejecutar(actor,operation,v);throw new AssertionError("Se esperaba rechazo: "+operation);}catch(IllegalArgumentException expected){checks++;}}
 static int count(String sql,Object... args)throws SQLException{try(Connection c=Database.open()){return ((Number)dao.one(c,sql,args).get("n")).intValue();}}
 static String s(int n){return Integer.toString(n);}
 static Map<String,String> person(String label,boolean teacher){return m("nombres","TEST "+label+nonce,"apellidos","Prueba académica ficticia","tipo","PASAPORTE","numero","QA"+nonce+label,"pais","ZZ","nacimiento",teacher?"1990-01-01":"2012-01-01","correo",teacher?"qa@example.invalid":"","telefono",teacher?"000000000":"","especialidad",teacher?"Matemática":"");}
 public static void main(String[] args)throws Exception{
  try(Connection c=Database.open()){if(!"educagestion_test".equals(c.getCatalog()))throw new IllegalStateException("Solo educagestion_test");}
  if(args.length==1 && "--verify-persisted".equals(args[0])){
   java.util.Properties marker=new java.util.Properties();try(java.io.InputStream in=java.nio.file.Files.newInputStream(java.nio.file.Paths.get(System.getProperty("java.io.tmpdir"),"edugestion-academico-test.properties"))){marker.load(in);}
   ok(count("SELECT COUNT(*) n FROM matriculas WHERE id=?",Integer.parseInt(marker.getProperty("matricula")))==1,"Matrícula persiste tras redespliegue");
   ok(count("SELECT COUNT(*) n FROM historial_secciones WHERE id_matricula=?",Integer.parseInt(marker.getProperty("matricula")))==2,"Historial persiste tras redespliegue");
   System.out.println("OK persistencia académica tras redespliegue de WebEducativaTest.");return;
  }
  String adminPassword=Passwords.temporal();
  try(Connection c=Database.open()){actor=new IdentityDao().usuario(c,null,"DIRECTOR","qa-acad-"+nonce,Passwords.hash(adminPassword.toCharArray()),false);users.add(actor);}
  try{
   int year=2030;while(count("SELECT COUNT(*) n FROM anios_escolares WHERE anio=?",year)>0)year++;
   Map<String,String> dates=m("anio",s(year),"inicio",year+"-03-01","fin",year+"-12-31","estado","ABIERTO","t1_inicio",year+"-03-01","t1_fin",year+"-05-31","t2_inicio",year+"-06-01","t2_fin",year+"-08-31","t3_inicio",year+"-09-01","t3_fin",year+"-12-31");
   Map<String,String> overlap=new HashMap<>(dates);overlap.put("t2_inicio",year+"-05-31");reject("anio",overlap);
   int school=svc.ejecutar(actor,"anio",dates);ok(count("SELECT COUNT(*) n FROM trimestres WHERE id_anio=?",school)==3,"Tres trimestres");
   int room=op("aula","codigo","QA-"+nonce,"nombre","TEST aula","capacidad","3","activo","1");
   int sec=op("seccion","id_anio",s(school),"id_grado","1","id_aula",s(room),"nombre","A","capacidad","1","activo","1");
   int dest=op("seccion","id_anio",s(school),"id_grado","1","id_aula",s(room),"nombre","B","capacidad","1","activo","1");
   reject("seccion",m("id_anio",s(school),"id_grado","6","id_aula",s(room),"nombre","Z","capacidad","1","activo","1"));
   int course=op("curso","codigo","QA-"+nonce,"nombre","TEST Matemática","horas_semanales","4","activo","1");
   int offer=op("oferta","id_seccion",s(sec),"id_curso",s(course),"horas_semanales","4","activo","1");
   reject("oferta",m("id_seccion",s(sec),"id_curso",s(course),"horas_semanales","4","activo","1"));
   int guardian=svc.ejecutar(actor,"apoderado",person("GU",true));
   List<CoreService.Credenciales> students=new ArrayList<>();List<Integer> ids=new ArrayList<>();
   for(int i=0;i<8;i++){CoreService.Credenciales cr=new CoreService().registrar(actor,"ESTUDIANTE",new PersonaInput(person("S"+i,false),false));students.add(cr);users.add(cr.getId());try(Connection c=Database.open()){ids.add(((Number)dao.one(c,"SELECT id FROM estudiantes WHERE id_usuario=?",cr.getId()).get("id")).intValue());}}
   reject("matricular",m("id_estudiante",s(ids.get(0)),"id_seccion",s(sec),"id_apoderado",s(guardian)));
   for(int id:ids)op("vincular","id_estudiante",s(id),"id_apoderado",s(guardian),"parentesco","Representante");
   int enrollment=op("matricular","id_estudiante",s(ids.get(0)),"id_seccion",s(sec),"id_apoderado",s(guardian));
   reject("matricular",m("id_estudiante",s(ids.get(0)),"id_seccion",s(dest),"id_apoderado",s(guardian)));
   reject("matricular",m("id_estudiante",s(ids.get(1)),"id_seccion",s(sec),"id_apoderado",s(guardian)));
   Map<String,String> excess=m("id_estudiante",s(ids.get(1)),"id_seccion",s(sec),"id_apoderado",s(guardian),"autorizar_sobrecupo","1","motivo","Autorización TEST justificada");
   svc.ejecutar(actor,"matricular",excess);ok(count("SELECT COUNT(*) n FROM autorizaciones_cupo WHERE id_seccion=?",sec)==1,"Autorización individual persistida");
   excess.put("id_estudiante",s(ids.get(2)));svc.ejecutar(actor,"matricular",excess);excess.put("id_estudiante",s(ids.get(3)));reject("matricular",excess);
   try(Connection c=Database.open()){ok(((Number)dao.one(c,"SELECT capacidad FROM secciones WHERE id=?",sec).get("capacidad")).intValue()==1,"Capacidad oficial conservada");}
   op("trasladar","id_matricula",s(enrollment),"id_seccion",s(dest),"motivo","Traslado TEST solicitado");
   ok(count("SELECT COUNT(*) n FROM historial_secciones WHERE id_matricula=?",enrollment)==2,"Historial de traslado conservado");ok(count("SELECT COUNT(*) n FROM historial_secciones WHERE id_matricula=? AND fin IS NULL",enrollment)==1,"Una sección vigente");
   Map<String,String> changeYear=new HashMap<>(dates);changeYear.put("id",s(school));reject("anio",changeYear);
   int concurrent=op("seccion","id_anio",s(school),"id_grado","1","id_aula",s(room),"nombre","C","capacidad","1","activo","1");
   ExecutorService pool=Executors.newFixedThreadPool(2);CountDownLatch start=new CountDownLatch(1);List<Future<Boolean>> fs=new ArrayList<>();
   for(int i=4;i<6;i++){final int student=ids.get(i);fs.add(pool.submit(()->{start.await();try{svc.ejecutar(actor,"matricular",m("id_estudiante",s(student),"id_seccion",s(concurrent),"id_apoderado",s(guardian)));return true;}catch(IllegalArgumentException expected){return false;}}));}
   start.countDown();int successes=0;for(Future<Boolean> f:fs)if(f.get(20,TimeUnit.SECONDS))successes++;pool.shutdown();ok(successes==1,"Concurrencia de capacidad: una sola plaza");
   CountDownLatch duplicateStart=new CountDownLatch(1);pool=Executors.newFixedThreadPool(2);fs=new ArrayList<>();
   for(int i=0;i<2;i++)fs.add(pool.submit(()->{duplicateStart.await();try{svc.ejecutar(actor,"matricular",m("id_estudiante",s(ids.get(6)),"id_seccion",s(sec),"id_apoderado",s(guardian),"autorizar_sobrecupo","1","motivo","Excepción TEST concurrente"));return true;}catch(IllegalArgumentException expected){return false;}}));
   duplicateStart.countDown();successes=0;for(Future<Boolean> f:fs)if(f.get(20,TimeUnit.SECONDS))successes++;pool.shutdown();ok(successes==1,"Concurrencia de duplicidad anual");
   CoreService.Credenciales[] teachers=new CoreService.Credenciales[2];int[] tids=new int[2];
   for(int i=0;i<2;i++){teachers[i]=new CoreService().registrar(actor,"DOCENTE",new PersonaInput(person("D"+i,true),true));users.add(teachers[i].getId());try(Connection c=Database.open()){tids[i]=((Number)dao.one(c,"SELECT id FROM docentes WHERE id_usuario=?",teachers[i].getId()).get("id")).intValue();}}
   op("asignar","id_oferta",s(offer),"id_docente",s(tids[0]),"motivo","Responsable TEST inicial");
   reject("asignar",m("id_oferta",s(offer),"id_docente",s(tids[1]),"motivo","Reemplazo sin confirmar"));
   op("asignar","id_oferta",s(offer),"id_docente",s(tids[1]),"motivo","Reemplazo TEST justificado","reemplazar","1");
   ok(count("SELECT COUNT(*) n FROM asignaciones_docentes WHERE id_oferta=?",offer)==2,"Responsable anterior conservado");ok(count("SELECT COUNT(*) n FROM asignaciones_docentes WHERE id_oferta=? AND fin IS NULL",offer)==1,"Un responsable vigente");
   op("tutoria","id_seccion",s(sec),"id_docente",s(tids[0]),"motivo","Tutor TEST inicial");op("tutoria","id_seccion",s(sec),"id_docente",s(tids[1]),"motivo","Tutor TEST reemplazo","reemplazar","1");ok(count("SELECT COUNT(*) n FROM tutorias WHERE id_seccion=?",sec)==2,"Historial de tutoría");
   AcademicoService failing=new AcademicoService(new AuditDao(){@Override public void registrar(Connection c,Integer actor,String action,String entity,String id,String changes,String reason)throws SQLException{throw new SQLException("Falla inyectada TEST","45000");}});
   try{failing.ejecutar(actor,"curso",m("codigo","RB-"+nonce,"nombre","TEST rollback","horas_semanales","1","activo","1"));throw new AssertionError("Rollback requerido");}catch(SQLException e){ok("45000".equals(e.getSQLState()),"Falla de auditoría");}ok(count("SELECT COUNT(*) n FROM cursos WHERE codigo=?","RB-"+nonce)==0,"Rollback sin curso parcial");
   Map<String,String> edited=person("EDIT",false);edited.put("id",s(ids.get(7)));edited.put("rol","ESTUDIANTE");svc.ejecutar(actor,"editar_persona",edited);
   ok(String.valueOf(svc.ficha(actor,"ESTUDIANTE",ids.get(7)).get("nombres")).startsWith("TEST EDIT"),"Edición y ficha persistentes");
   op("estado_persona","rol","ESTUDIANTE","id",s(ids.get(7)),"activo","0","motivo","Inactivación TEST justificada");
   ok(new CoreService().vigente(students.get(7).getId())==null,"Cuenta inactiva conserva perfil");
   op("estado_persona","rol","ESTUDIANTE","id",s(ids.get(7)),"activo","1","motivo","Reactivación TEST justificada");
   reject("estado_persona",m("rol","ESTUDIANTE","id",s(ids.get(0)),"activo","0","motivo","No permitir matrícula activa"));
   // HTTP privado, sin credenciales humanas ni exposición por túnel.
   CoreIntegrationTest.Browser browser=new CoreIntegrationTest.Browser();browser.get("/institucional/login");ok(browser.post("/institucional/login",browser.form("usuario","qa-acad-"+nonce,"password",adminPassword)).status==302,"Login HTTP Director TEST");
   for(String page:Arrays.asList("configuracion","secciones","cursos","ofertas","apoderados","matriculas","asignaciones","tutorias","fichas"))ok(browser.get("/institucional/academico/"+page).status==200,"JSP académica "+page);
   browser.get("/institucional/academico/fichas");ok(browser.post("/institucional/academico/fichas",browser.form("op","ficha","rol","ESTUDIANTE","id",s(ids.get(7)))).status==200,"Ficha HTTP privada sin ID en URL");
   browser.get("/institucional/academico/cursos");ok(browser.post("/institucional/academico/cursos",browser.form("op","curso","codigo","HTTP-"+nonce,"nombre","TEST HTTP","horas_semanales","2","activo","1")).status==302,"POST HTTP académico");ok(count("SELECT COUNT(*) n FROM cursos WHERE codigo=?","HTTP-"+nonce)==1,"POST HTTP persistido");
   ok(browser.post("/institucional/academico/cursos",m("op","curso")).status==403,"CSRF académico");
   for(CoreService.Credenciales cr:Arrays.asList(students.get(7),teachers[0])){
    String newPassword=Passwords.temporal();new CoreService().cambiarClave(cr.getId(),cr.getTemporal().toCharArray(),newPassword);
    CoreIntegrationTest.Browser denied=new CoreIntegrationTest.Browser();denied.get("/institucional/login");denied.post("/institucional/login",denied.form("usuario",cr.getUsuario(),"password",newPassword));
    for(String page:Arrays.asList("configuracion","matriculas","asignaciones"))ok(denied.get("/institucional/academico/"+page).status==403,"Rol no Director rechazado "+page);
    try{svc.consultar(cr.getId());throw new AssertionError("Servicio debe rechazar rol");}catch(SecurityException expected){checks++;}
   }
   CoreIntegrationTest.Browser visitor=new CoreIntegrationTest.Browser();ok(visitor.get("/institucional/login?utm_source=chatgpt.com").status==302,"QA001 sanea seguimiento");ok(visitor.get("/institucional/login").status==200,"QA001 ruta limpia");ok(visitor.get("/institucional/login?id=1").status==400,"Queries no autorizadas rechazadas");ok(visitor.get("/institucional/academico/matriculas").status==302,"Anónimo no accede a matrículas");
   for(String page:Arrays.asList("inicio","estudiantes","docentes","matriculas","cursos","calificaciones","asistencia","horarios","solicitudes","anuncios","reportes"))ok(visitor.get("/demo/"+page).status==200,"Demo "+page);
   ok(count("SELECT COUNT(*) n FROM matriculas WHERE id=?",enrollment)==1,"Persistencia mediante nueva conexión JDBC");
   int secondary=svc.ejecutar(actor,"apoderado",person("GS",true));op("vincular","id_estudiante",s(ids.get(0)),"id_apoderado",s(secondary),"parentesco","Representante secundario");
   op("principal","id_matricula",s(enrollment),"id_apoderado",s(secondary),"motivo","Cambio principal TEST justificado");
   ok(count("SELECT COUNT(*) n FROM matriculas WHERE id=? AND id_apoderado_principal=?",enrollment,secondary)==1,"Exactamente un principal actualizado");
   op("retirar","id_matricula",s(enrollment),"motivo","Retiro TEST conservando historial");
   ok(count("SELECT COUNT(*) n FROM historial_secciones WHERE id_matricula=? AND fin IS NULL",enrollment)==0,"Retiro finaliza adscripción sin borrarla");
   ok(count("SELECT COUNT(*) n FROM matriculas WHERE id=? AND estado='RETIRADA'",enrollment)==1,"Estado retirado persistente");
   String preview=browser.get("/institucional/academico/matriculas").body.replaceAll("name=\"csrf\" value=\"[^\"]*\"","name=\"csrf\" value=\"\"").replace("/WebEducativaTest/assets/","http://127.0.0.1:8080/WebEducativaTest/assets/");
   java.nio.file.Files.write(java.nio.file.Paths.get("/private/tmp/edugestion-fase01-preview.html"),preview.getBytes(java.nio.charset.StandardCharsets.UTF_8));
   java.util.Properties marker=new java.util.Properties();marker.setProperty("matricula",s(enrollment));
   try(java.io.OutputStream out=java.nio.file.Files.newOutputStream(java.nio.file.Paths.get(System.getProperty("java.io.tmpdir"),"edugestion-academico-test.properties"))){marker.store(out,"IDs sintéticos; sin secretos");}
   System.out.println("OK académico: "+checks+" comprobaciones de configuración, matrícula, historial, cupos, concurrencia, asignaciones, rollback, HTTP, permisos y demo. Datos exclusivamente en educagestion_test.");
  }finally{
   try(Connection c=Database.open()){for(int id:users)dao.update(c,"UPDATE usuarios SET activo=0,auth_version=auth_version+1 WHERE id=?",id);}
  }
 }
}
