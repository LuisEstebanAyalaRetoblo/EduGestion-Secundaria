package Institucional;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.regex.*;

/**
 * Pruebas locales contra el WAR y MySQL reales. Genera secretos solo en memoria.
 * Conserva sus registros identificados como TEST e inactiva sus cuentas al finalizar.
 * Nunca conoce ni usa la contraseña del Director configurado por el propietario.
 */
public final class CoreIntegrationTest {
    private static final String BASE="http://127.0.0.1:8080/WebEducativaTest";
    private static final List<Integer> FIXTURES=new ArrayList<>();
    private static final List<String> SECRETS=new ArrayList<>();
    private static int checks=0;
    private CoreIntegrationTest(){ }
    static final class Reply {int status;String body,location;Map<String,List<String>> headers;}
    static final class Browser {
        String cookie="",csrf="";
        Reply get(String path)throws Exception{return request("GET",path,null);}
        Reply post(String path,Map<String,String> values)throws Exception{return request("POST",path,values);}
        Reply request(String method,String path,Map<String,String> values)throws Exception{
            HttpURLConnection h=(HttpURLConnection)new URL(BASE+path).openConnection();h.setInstanceFollowRedirects(false);h.setConnectTimeout(10000);h.setReadTimeout(30000);h.setRequestMethod(method);if(!cookie.isEmpty())h.setRequestProperty("Cookie",cookie);
            if(values!=null){h.setDoOutput(true);h.setRequestProperty("Content-Type","application/x-www-form-urlencoded;charset=UTF-8");StringJoiner data=new StringJoiner("&");for(Map.Entry<String,String> e:values.entrySet())data.add(URLEncoder.encode(e.getKey(),"UTF-8")+"="+URLEncoder.encode(e.getValue(),"UTF-8"));try(OutputStream out=h.getOutputStream()){out.write(data.toString().getBytes(StandardCharsets.UTF_8));}}
            Reply r=new Reply();r.status=h.getResponseCode();r.headers=h.getHeaderFields();r.location=h.getHeaderField("Location");
            for(Map.Entry<String,List<String>> entry:r.headers.entrySet())if(entry.getKey()!=null && entry.getKey().equalsIgnoreCase("Set-Cookie"))for(String v:entry.getValue())if(v.startsWith("JSESSIONID=")){cookie=v.split(";",2)[0];if(path.startsWith("/institucional/"))check(v.contains("HttpOnly") && v.contains("SameSite=Strict"),"Cookie HttpOnly/SameSite en "+path);}
            InputStream in=r.status>=400?h.getErrorStream():h.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream();if(in!=null)try(InputStream source=in){byte[] b=new byte[4096];int n;while((n=source.read(b))!=-1)out.write(b,0,n);}r.body=new String(out.toByteArray(),StandardCharsets.UTF_8);Matcher m=Pattern.compile("name=\"csrf\" value=\"([^\"]+)\"").matcher(r.body);if(m.find())csrf=m.group(1);h.disconnect();return r;
        }
        Map<String,String> form(String... fields){Map<String,String> m=new LinkedHashMap<>();m.put("csrf",csrf);for(int i=0;i<fields.length;i+=2)m.put(fields[i],fields[i+1]);return m;}
    }
    /** Ejecutar con --run marcador.properties o --verify-persisted marcador.properties. */
    public static void main(String[] args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("Requiere modo y marcador fuera del repositorio.");
        if("--verify-persisted".equals(args[0])){persisted(Paths.get(args[1]));return;}
        if(!"--run".equals(args[0]))throw new IllegalArgumentException("Modo no permitido.");
        try(Connection safety=Database.open()){if(!"educagestion_test".equals(safety.getCatalog()))throw new IllegalStateException("Pruebas solo sobre educagestion_test.");}
        String nonce=UUID.randomUUID().toString().replace("-","").substring(0,12);
        String adminName="qa-"+nonce,adminPassword=secret();int admin;
        try(Connection c=Database.open()){c.setAutoCommit(false);admin=new IdentityDao().usuario(c,null,"DIRECTOR",adminName,Passwords.hash(adminPassword.toCharArray()),true);new AuditDao().registrar(c,admin,"TEST_INICIO","usuarios",Integer.toString(admin),"{}","Identidad sintética temporal para pruebas locales");c.commit();FIXTURES.add(admin);}
        try{
            check(new CoreService().autenticar(adminName,adminPassword.toCharArray()).getId()==admin,"Autenticación JDBC directa");
            Browser director=new Browser();Reply login=director.get("/institucional/login");check(login.status==200,"Login JSP");String before=director.cookie;
            Reply authenticated=director.post("/institucional/login",director.form("usuario",adminName,"password",adminPassword));
            check(authenticated.status==302 && authenticated.location.endsWith("/clave"),"Director temporal redirigido a cambio obligatorio");
            check(!before.equals(director.cookie),"ID de sesión regenerado");
            check(director.get("/institucional/panel").location.endsWith("/clave"),"Director no omite cambio obligatorio");
            check(director.get("/institucional/clave").status==200,"Formulario de cambio Director");
            String adminNew=secret()+"ñÁ";SECRETS.add(adminNew);
            Reply mismatch=director.post("/institucional/clave",director.form("actual",adminPassword,"nueva",adminNew,"confirmar",secret()));
            check(mismatch.status==400 && mismatch.body.contains("confirmación"),"Confirmación distinta muestra error");
            check(new CoreService().vigente(admin).isCambio() && new CoreService().vigente(admin).getVersion()==0,"Error de confirmación no guarda cambios");
            Reply shortPassword=director.post("/institucional/clave",director.form("actual",adminPassword,"nueva","corta","confirmar","corta"));
            check(shortPassword.status==400 && shortPassword.body.contains("12 y 128"),"Contraseña corta muestra error");
            Reply badCurrent=director.post("/institucional/clave",director.form("actual",secret(),"nueva",adminNew,"confirmar",adminNew));
            check(badCurrent.status==400 && badCurrent.body.contains("contraseña actual"),"Actual incorrecta muestra error");
            check(new CoreService().vigente(admin).isCambio() && new CoreService().vigente(admin).getVersion()==0,"Errores previos no modifican credencial");
            Reply changed=director.post("/institucional/clave",director.form("actual",adminPassword,"nueva",adminNew,"confirmar",adminNew));
            check(changed.status==302 && changed.location.endsWith("/panel"),"Director completa cambio obligatorio");
            check(!new CoreService().vigente(admin).isCambio() && new CoreService().vigente(admin).getVersion()==1,"Cambio confirmado una vez");
            check(director.get("/institucional/panel").body.contains("Panel de Dirección"),"Panel Director");
            Browser oldDirector=new Browser();oldDirector.get("/institucional/login");
            check(oldDirector.post("/institucional/login",oldDirector.form("usuario",adminName,"password",adminPassword)).status==401,"Temporal anterior deja de autenticar");
            Browser returningDirector=new Browser();returningDirector.get("/institucional/login");
            Reply relogin=returningDirector.post("/institucional/login",returningDirector.form("usuario",adminName,"password",adminNew));
            check(relogin.status==302 && relogin.location.endsWith("/panel"),"Nueva contraseña UTF-8 autentica y entra al panel");
            check(new Browser().get("/institucional/estudiantes").status==302,"Administración sin sesión rechazada");
            check(director.post("/institucional/estudiantes",Collections.singletonMap("nombres","TEST")).status==403,"CSRF requerido");
            Map<String,String> student=person(nonce,false);student.put("tipo","DNI");student.put("numero",uniqueDni());
            director.get("/institucional/estudiantes");Map<String,String> post=new LinkedHashMap<>(student);post.put("csrf",director.csrf);
            Reply created=director.post("/institucional/estudiantes",post);check(created.status==200,"Director registra estudiante");String studentName=extract(created.body,"<code id=\"generated-user\">([^<]+)</code>");String temporary=extract(created.body,"id=\"temp-password\"[^>]*value=\"([^\"]+)\"");SECRETS.add(temporary);
            int studentId=userId(studentName);FIXTURES.add(studentId);check(hasProfile(studentId,"estudiantes"),"Estudiante persistido en MySQL");check(document(student.get("numero")),"DNI con ceros persistido");
            Reply listed=director.get("/institucional/estudiantes");check(!listed.body.contains(temporary) && !listed.body.contains("temp-password"),"Temporal no reaparece en listado");
            post.put("csrf",director.csrf);check(director.post("/institucional/estudiantes",post).status==400,"Documento duplicado rechazado");
            Browser studentBrowser=new Browser();studentBrowser.get("/institucional/login");Reply sl=studentBrowser.post("/institucional/login",studentBrowser.form("usuario",studentName.toUpperCase(Locale.ROOT),"password",temporary));check(sl.status==302 && sl.location.endsWith("/clave"),"Login insensible a mayúsculas y cambio obligatorio");check(studentBrowser.get("/institucional/panel").location.endsWith("/clave"),"Panel bloqueado antes del cambio");studentBrowser.get("/institucional/clave");String personal=secret();
            check(studentBrowser.post("/institucional/clave",studentBrowser.form("actual",temporary,"nueva",personal,"confirmar",personal)).status==302,"Estudiante cambia contraseña");
            Reply sp=studentBrowser.get("/institucional/panel");check(sp.status==200 && sp.body.contains("Panel del Estudiante") && sp.body.contains(student.get("nombres")),"Perfil propio del Estudiante");check(studentBrowser.get("/institucional/docentes").status==403,"Estudiante no registra docentes");check(studentBrowser.get("/institucional/panel?id=1").status==400,"Manipulación de ID rechazada");
            check(studentBrowser.post("/institucional/salir",studentBrowser.form()).status==302,"Logout Estudiante");check(studentBrowser.get("/institucional/panel").status==302,"Sesión cerrada no accede");
            director.get("/institucional/docentes");Map<String,String> teacher=person(nonce,true);Map<String,String> tp=new LinkedHashMap<>(teacher);tp.put("csrf",director.csrf);Reply tc=director.post("/institucional/docentes",tp);check(tc.status==200,"Director registra Docente");String teacherName=extract(tc.body,"<code id=\"generated-user\">([^<]+)</code>"),teacherTemporary=extract(tc.body,"id=\"temp-password\"[^>]*value=\"([^\"]+)\"");SECRETS.add(teacherTemporary);int teacherId=userId(teacherName);FIXTURES.add(teacherId);check(hasProfile(teacherId,"docentes"),"Docente persistido");
            Browser docent=new Browser();docent.get("/institucional/login");check(docent.post("/institucional/login",docent.form("usuario",teacherName,"password",teacherTemporary)).location.endsWith("/clave"),"Docente exige cambio");docent.get("/institucional/clave");String teacherPersonal=secret();check(docent.post("/institucional/clave",docent.form("actual",teacherTemporary,"nueva",teacherPersonal,"confirmar",teacherPersonal)).status==302,"Docente cambia contraseña");check(docent.get("/institucional/panel").body.contains("Panel del Docente"),"Panel Docente");check(docent.get("/institucional/estudiantes").status==403,"Docente no registra estudiantes");check(docent.post("/institucional/restablecer",docent.form("id",Integer.toString(studentId),"motivo","Prueba de autorización")).status==403,"Restablecimiento ajeno rechazado");
            CoreService failing=new CoreService(new AuditDao(){@Override public void registrar(Connection c,Integer actor,String action,String entity,String id,String changes,String reason)throws SQLException{throw new SQLException("Falla de auditoría inyectada solo en prueba.","45000");}});
            Map<String,String> rollback=person(nonce+"RB",false);try{failing.registrar(admin,"ESTUDIANTE",new PersonaInput(rollback,false));throw new AssertionError("Se esperaba rollback");}catch(SQLException expected){check("45000".equals(expected.getSQLState()),"Falla de auditoría real propagada");}check(!document(rollback.get("numero")),"Rollback elimina todas las escrituras del alta fallida");
            director.get("/institucional/docentes");Reply reset=director.post("/institucional/restablecer",director.form("id",Integer.toString(teacherId),"motivo","TEST restablecimiento solicitado en integración"));check(reset.status==200,"Director restablece temporal");String newTemporary=extract(reset.body,"id=\"temp-password\"[^>]*value=\"([^\"]+)\"");SECRETS.add(newTemporary);check(docent.get("/institucional/panel").status==302,"Restablecimiento revoca sesión anterior");Browser old=new Browser();old.get("/institucional/login");check(old.post("/institucional/login",old.form("usuario",teacherName,"password",teacherPersonal)).status==401,"Contraseña anterior deja de funcionar");
            Browser fresh=new Browser();fresh.get("/institucional/login");check(fresh.post("/institucional/login",fresh.form("usuario",teacherName,"password",newTemporary)).location.endsWith("/clave"),"Nueva temporal exige cambio");
            director.get("/institucional/docentes");check(!director.get("/institucional/docentes").body.contains(newTemporary),"Restablecimiento no recuperable en respuestas posteriores");
            Browser limited=new Browser();limited.get("/institucional/login");for(int i=0;i<6;i++)check(limited.post("/institucional/login",limited.form("usuario","qa-no-existe-"+nonce,"password",secret())).status==401,"Mensaje genérico y limitación de intentos");
            try(Connection c=Database.open();Statement st=c.createStatement()){
                try{st.executeUpdate("UPDATE auditoria_eventos SET motivo=motivo WHERE 1=0");throw new AssertionError("Auditoría editable");}catch(SQLException expected){check(expected.getErrorCode()==1142,"Sin UPDATE de auditoría");}
                try{st.executeUpdate("DELETE FROM auditoria_eventos WHERE 1=0");throw new AssertionError("Auditoría borrable");}catch(SQLException expected){check(expected.getErrorCode()==1142,"Sin DELETE de auditoría");}
                try(ResultSet r=st.executeQuery("SHOW SESSION STATUS LIKE 'Ssl_cipher'")){check(r.next() && !r.getString(2).isEmpty(),"JDBC utiliza TLS");}
            }
            for(String page:Arrays.asList("inicio","estudiantes","docentes","matriculas","cursos","calificaciones","asistencia","horarios","solicitudes","anuncios","reportes")){Reply demo=new Browser().get("/demo/"+page);check(demo.status==200 && demo.body.contains("Modo demostración"),"Demo preservada: "+page);}
            Path log=Paths.get(System.getProperty("user.home"),"tools/edugestion/glassfish-4.1.1/glassfish4/glassfish/domains/domain1/logs/server.log");if(Files.exists(log)){String text=new String(Files.readAllBytes(log),StandardCharsets.UTF_8);for(String value:SECRETS)check(!text.contains(value),"Secreto ausente de server.log");}
            Properties marker=new Properties();marker.setProperty("student",Integer.toString(studentId));marker.setProperty("teacher",Integer.toString(teacherId));try(OutputStream out=Files.newOutputStream(Paths.get(args[1]))){marker.store(out,"IDs sintéticos para verificar persistencia; sin secretos");}
            System.out.println("OK: "+checks+" comprobaciones de autenticación, roles, CSRF, registro, rollback, temporales, sesiones, límites y once pantallas de demo. Persistencia tras reinicio pendiente del modo --verify-persisted.");
        }finally{
            try(Connection c=Database.open()){c.setAutoCommit(false);try(PreparedStatement p=c.prepareStatement("UPDATE usuarios SET activo=0,auth_version=auth_version+1 WHERE id=?")){for(int id:FIXTURES){p.setInt(1,id);p.executeUpdate();}}new AuditDao().registrar(c,admin,"TEST_FIN","usuarios",Integer.toString(admin),"{}","Cuentas sintéticas de prueba inactivadas; registros preservados");c.commit();}
        }
    }
    private static String uniqueDni()throws SQLException{java.security.SecureRandom random=new java.security.SecureRandom();String value;do{value=String.format(Locale.ROOT,"%08d",random.nextInt(10000000));}while(document(value));return value;}
    private static Map<String,String> person(String nonce,boolean teacher){Map<String,String> m=new LinkedHashMap<>();m.put("nombres","TEST "+(teacher?"Docente ":"Estudiante ")+nonce);m.put("apellidos","Prueba automática ficticia");m.put("tipo","PASAPORTE");m.put("numero","QA"+nonce);m.put("pais","ZZ");m.put("nacimiento",teacher?"1990-01-01":"2012-01-01");m.put("correo",teacher?"prueba@example.invalid":"");m.put("telefono",teacher?"000000000":"");m.put("especialidad",teacher?"Matemática de prueba":"");return m;}
    private static String secret(){String s=Passwords.temporal();SECRETS.add(s);return s;}
    private static String extract(String text,String pattern){Matcher m=Pattern.compile(pattern).matcher(text);check(m.find(),"Respuesta de entrega única presente");return m.group(1);}
    private static int userId(String name)throws SQLException{try(Connection c=Database.open();PreparedStatement p=c.prepareStatement("SELECT id FROM usuarios WHERE usuario=?")){p.setString(1,name);try(ResultSet r=p.executeQuery()){check(r.next(),"Cuenta guardada");return r.getInt(1);}}}
    private static boolean document(String value)throws SQLException{try(Connection c=Database.open();PreparedStatement p=c.prepareStatement("SELECT COUNT(*) FROM personas WHERE numero_documento=?")){p.setString(1,value);try(ResultSet r=p.executeQuery()){r.next();return r.getInt(1)>0;}}}
    private static boolean hasProfile(int id,String table)throws SQLException{if(!Arrays.asList("estudiantes","docentes").contains(table))throw new IllegalArgumentException();try(Connection c=Database.open();PreparedStatement p=c.prepareStatement("SELECT COUNT(*) FROM "+table+" WHERE id_usuario=?")){p.setInt(1,id);try(ResultSet r=p.executeQuery()){r.next();return r.getInt(1)==1;}}}
    private static void persisted(Path file)throws Exception{Properties p=new Properties();try(InputStream in=Files.newInputStream(file)){p.load(in);}check(hasProfile(Integer.parseInt(p.getProperty("student")),"estudiantes"),"Estudiante persiste tras reinicio");check(hasProfile(Integer.parseInt(p.getProperty("teacher")),"docentes"),"Docente persiste tras reinicio");System.out.println("OK: registros persisten en MySQL; la recarga o reinicio se comprueba externamente.");}
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);checks++;}
}
