package Institucional;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.*;
import java.security.cert.CertificateFactory;
import java.sql.*;
import java.util.*;

/**
 * Inicialización administrativa local, nunca expuesta como Servlet.
 * Reintentos conservadores: inspecciona antes de escribir y conserva las cuentas existentes.
 * Los secretos humanos se solicitan con Console.readPassword, fuera de argumentos.
 */
public final class SetupLocal {
    private SetupLocal(){ }
    /**
     * @param args ruta de V001__identidad.sql y del certificado CA de MySQL
     * @throws Exception ante configuración insegura o inicialización incompleta; no elimina datos
     */
    public static void main(String[] args)throws Exception {
        Console console=System.console();
        boolean inspect=args.length==3 && "--inspect".equals(args[2]);
        boolean approved=args.length==3 && "--initialize-approved".equals(args[2]);
        if(console==null || (args.length!=2 && !inspect && !approved))throw new IllegalStateException("Ejecutar desde una terminal local: SetupLocal migracion.sql ca.pem");
        Path config=Database.configPath().toAbsolutePath();Path folder=config.getParent();
        boolean configured=Files.exists(config);
        Files.createDirectories(folder);permissions(folder,"rwx------");
        Path trust=folder.resolve("mysql-trust-"+UUID.randomUUID()+".jks");
        if(Files.exists(trust))throw new IllegalStateException("Ya existe un almacén de confianza. Revisar antes de continuar.");
        String trustPassword=Passwords.temporal();
        KeyStore ks=KeyStore.getInstance("JKS");ks.load(null,trustPassword.toCharArray());
        try(InputStream in=Files.newInputStream(Paths.get(args[1]))){ks.setCertificateEntry("mysql-local-ca",CertificateFactory.getInstance("X.509").generateCertificate(in));}
        byte[] trustBytes;try(ByteArrayOutputStream out=new ByteArrayOutputStream()){ks.store(out,trustPassword.toCharArray());trustBytes=out.toByteArray();}
        // Se crea solo un archivo nuevo, protegido antes de escribir su contenido.
        privateFile(trust,trustBytes);
        Properties tls=new Properties();tls.setProperty("sslMode","VERIFY_CA");tls.setProperty("trustCertificateKeyStoreUrl",trust.toUri().toString());tls.setProperty("trustCertificateKeyStoreType","JKS");tls.setProperty("trustCertificateKeyStorePassword",trustPassword);tls.setProperty("fallbackToSystemTrustStore","false");tls.setProperty("connectionTimeZone","UTC");tls.setProperty("forceConnectionTimeZoneToSession","true");tls.setProperty("characterEncoding","UTF-8");
        char[] root=console.readPassword("Contraseña actual de root de MySQL (no se muestra): ");
        if(root==null)throw new IllegalStateException("Operación cancelada.");
        Properties admin=new Properties();admin.putAll(tls);admin.setProperty("user","root");admin.setProperty("password",new String(root));Arrays.fill(root,'\0');
        Class.forName("com.mysql.cj.jdbc.Driver");
        try(Connection c=DriverManager.getConnection("jdbc:mysql://127.0.0.1:3306/",admin)) {
            admin.remove("password");
            try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT @@global.general_log,@@global.log_raw")){r.next();if(r.getBoolean(1)||r.getBoolean(2))throw new IllegalStateException("Desactiva el registro SQL general/raw antes de configurar secretos, con autorización del administrador.");}
            try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT GET_LOCK('edugestion_setup_identity',5)")){r.next();if(r.getInt(1)!=1)throw new IllegalStateException("Inicialización ocupada.");}
            Set<String> tables=new TreeSet<>();
            try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT table_name FROM information_schema.tables WHERE table_schema='educagestion'")){while(r.next())tables.add(r.getString(1));}
            boolean schema;
            try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name='educagestion'")){r.next();schema=r.getInt(1)>0;}
            int app;
            try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COUNT(*) FROM mysql.user WHERE User='edugestion_app'")){r.next();app=r.getInt(1);}
            int directors=-1;
            if(tables.containsAll(Arrays.asList("usuarios","roles")))try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COUNT(*) FROM educagestion.usuarios u JOIN educagestion.roles r ON r.id=u.id_rol WHERE r.codigo='DIRECTOR'")){r.next();directors=r.getInt(1);}
            console.printf("Inspección: base educagestion=%s; tablas=%s; cuentas MySQL edugestion_app=%d; cuentas DIRECTOR=%s; configuración privada=%s.%n",schema,tables,app,directors<0?"no verificable":Integer.toString(directors),configured);
            // Reproduce únicamente la consulta de metadatos que falló; nunca contiene secretos.
            try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT @@bind_address,@@mysqlx_port,@@require_secure_transport")){
                r.next();console.printf("Consulta anterior: correcta en este servidor.%n");
            }catch(SQLException metadataError){
                console.printf("Diagnóstico consulta anterior: código=%d; SQLState=%s; mensaje=%s%n",metadataError.getErrorCode(),metadataError.getSQLState(),safeMetadataMessage(metadataError));
                if(metadataError.getErrorCode()!=1193)throw metadataError;
            }
            // SHOW devuelve cero filas si una variable del plugin deshabilitado no existe.
            try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SHOW GLOBAL VARIABLES WHERE Variable_name IN ('bind_address','require_secure_transport','mysqlx_port','version','version_compile_machine','default_storage_engine','character_set_server','collation_server')")){
                while(r.next())console.printf("Servidor: %s=%s%n",r.getString(1),r.getString(2));
            }
            try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SHOW SESSION STATUS LIKE 'Ssl_cipher'")){
                if(!r.next() || r.getString(2).isEmpty())throw new IllegalStateException("Conexión sin cifrado: se cancela.");
                console.printf("TLS negociado, CA validada: %s%n",r.getString(2));
            }
            try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COUNT(*) FROM information_schema.plugins WHERE plugin_name='mysqlx' AND plugin_status='ACTIVE'")){
                r.next();if(r.getInt(1)!=0)throw new IllegalStateException("X Plugin activo: solicita revisión.");console.printf("X Plugin: inactivo.%n");
            }
            PrivilegiosSetup grants=new PrivilegiosSetup();
            try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SHOW GRANTS FOR CURRENT_USER")){
                while(r.next())grants.add(r.getString(1));
            }
            String[] requiredTables={"schema_migrations","roles","personas","usuarios","estudiantes","docentes","auditoria_eventos","auth_intentos"};
            boolean createDatabase=grants.has("CREATE",null),createTables=true,references=true;
            for(String table:requiredTables)createTables &= grants.has("CREATE",table);
            for(String table:Arrays.asList("roles","personas","usuarios"))references &= grants.has("REFERENCES",table);
            boolean seed=true;
            for(String table:Arrays.asList("schema_migrations","roles","usuarios","auditoria_eventos"))seed &= grants.has("INSERT",table);
            seed &= grants.has("SELECT","roles");
            boolean delegation=true;
            for(String table:Arrays.asList("personas","usuarios","estudiantes","docentes","auth_intentos"))
                for(String privilege:Arrays.asList("SELECT","INSERT","UPDATE"))delegation &= grants.canGrant(privilege,table);
            delegation &= grants.canGrant("SELECT","roles") && grants.canGrant("INSERT","auditoria_eventos");
            boolean createUser=grants.has("CREATE USER",null);
            boolean adminPrivileges=createDatabase && createTables && references && seed && createUser && delegation && !grants.requiresReview;
            console.printf("Permisos SHOW GRANTS: CREATE DATABASE=%s; CREATE TABLE (8)=%s; REFERENCES=%s; INSERT/SELECT iniciales=%s; CREATE USER=%s; GRANT privilegios operativos=%s; roles/revocaciones requieren revisión=%s.%n",createDatabase,createTables,references,seed,createUser,delegation,grants.requiresReview);
            try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT @@global.read_only,@@global.super_read_only")){
                r.next();if(r.getBoolean(1)||r.getBoolean(2)){adminPrivileges=false;console.printf("Servidor en modo de solo lectura: requiere revisión antes de inicializar.%n");}
            }
            console.printf("Permisos suficientes para el plan completo: %s.%n",adminPrivileges);
            if(inspect){console.printf("Inspección finalizada; no se modificó la base de datos.%n");return;}
            if(!approved)throw new IllegalStateException("Modo de diagnóstico: falta autorización explícita para cambios persistentes (--initialize-approved). No se modificó MySQL.");
            if(!adminPrivileges)throw new IllegalStateException("Privilegios administrativos insuficientes; no se modificó MySQL.");
            if(configured){console.printf("Configuración ya existente: no se sobrescribe. Utiliza las pruebas de conexión para validarla.%n");return;}
            if(!tables.isEmpty() || app>0){
                throw new IllegalStateException("Estado existente preservado. No se recrean tablas, cuentas ni credenciales. Revisa el resumen de inspección antes de autorizar una recuperación específica.");
            }
            String username=console.readLine("Usuario inicial del Director (3–40 letras, dígitos, punto, guion): ");
            while(username!=null && !username.matches("[A-Za-z0-9][A-Za-z0-9._-]{2,39}")){console.printf("Nombre no válido; vuelve a intentarlo.%n");username=console.readLine("Usuario inicial del Director: ");}
            if(username==null)throw new IllegalStateException("Cancelado.");
            char[] first,second;
            while(true){
                first=console.readPassword("Contraseña inicial del Director (12–128 caracteres): ");
                second=console.readPassword("Confirma la contraseña inicial del Director: ");
                if(first==null || second==null)throw new IllegalStateException("Cancelado.");
                try{Passwords.validate(new String(first));if(!Arrays.equals(first,second))throw new IllegalArgumentException();break;}
                catch(IllegalArgumentException invalid){Arrays.fill(first,'\0');Arrays.fill(second,'\0');console.printf("Contraseña no válida o confirmación diferente. Reintenta; no se ha escrito en MySQL.%n");}
            }
            try {
                Passwords.validate(new String(first));if(!Arrays.equals(first,second))throw new IllegalArgumentException("Las contraseñas no coinciden.");
                String hash=Passwords.hash(first);
                try(Statement s=c.createStatement()) {s.executeUpdate("CREATE DATABASE IF NOT EXISTS educagestion CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci");s.execute("USE educagestion");}
                byte[] migration=Files.readAllBytes(Paths.get(args[0]));String sql=new String(migration,StandardCharsets.UTF_8).replaceAll("(?m)^--.*$","");
                for(String statement:sql.split(";")){if(!statement.trim().isEmpty())try(Statement s=c.createStatement()){s.execute(statement.trim());}}
                StringBuilder sum=new StringBuilder();for(byte b:MessageDigest.getInstance("SHA-256").digest(migration))sum.append(String.format("%02x",b));
                try(PreparedStatement p=c.prepareStatement("INSERT INTO schema_migrations(version,checksum) VALUES(1,?)")){p.setString(1,sum.toString());p.executeUpdate();}
                c.setAutoCommit(false);
                try {
                    int director=new IdentityDao().usuario(c,null,"DIRECTOR",username.toLowerCase(Locale.ROOT),hash,true);
                    new AuditDao().registrar(c,director,"INICIALIZAR_DIRECTOR","usuarios",Integer.toString(director),"{\"cambio_obligatorio\":true}","Inicialización local verificada");c.commit();
                }catch(Exception e){c.rollback();throw e;}finally{c.setAutoCommit(true);}
                String dbPassword=Passwords.temporal();
                // El secreto aleatorio solo contiene alfabeto URL-safe, no caracteres SQL.
                try(Statement s=c.createStatement()){
                    s.execute("CREATE USER 'edugestion_app'@'127.0.0.1' IDENTIFIED WITH caching_sha2_password BY '"+dbPassword+"' REQUIRE SSL");
                    for(String table:Arrays.asList("personas","usuarios","estudiantes","docentes","auth_intentos"))s.execute("GRANT SELECT,INSERT,UPDATE ON educagestion."+table+" TO 'edugestion_app'@'127.0.0.1'");
                    s.execute("GRANT SELECT ON educagestion.roles TO 'edugestion_app'@'127.0.0.1'");
                    s.execute("GRANT INSERT ON educagestion.auditoria_eventos TO 'edugestion_app'@'127.0.0.1'");
                }
                Properties runtime=new Properties();runtime.putAll(tls);runtime.setProperty("url","jdbc:mysql://127.0.0.1:3306/educagestion");runtime.setProperty("user","edugestion_app");runtime.setProperty("password",dbPassword);
                ByteArrayOutputStream out=new ByteArrayOutputStream();runtime.store(out,"Configuración operativa privada. No copiar al repositorio.");privateFile(config,out.toByteArray());
                console.printf("Núcleo creado. Director configurado con cambio obligatorio. No se muestran secretos. Configuración privada: %s%n",config);
            } finally {Arrays.fill(first,'\0');Arrays.fill(second,'\0');}
        } catch(SQLException e) {throw new IllegalStateException("No se completó la inicialización (código "+e.getErrorCode()+", SQLState "+e.getSQLState()+"). Mensaje SQL omitido fuera de consultas de metadatos para proteger secretos. No se eliminaron datos.");}
    }
    /** Solo permite el mensaje exacto de variable desconocida para una consulta sin secretos. */
    private static String safeMetadataMessage(SQLException e){
        String message=e.getMessage();
        if(e.getErrorCode()==1193 && message!=null && message.matches("Unknown system variable '[A-Za-z0-9_]+'"))return message;
        return "Mensaje omitido: requiere diagnóstico específico sin secretos.";
    }
    private static void privateFile(Path p,byte[] bytes)throws IOException{
        try{Files.createFile(p,PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));}
        catch(UnsupportedOperationException e){Files.createFile(p);}
        Files.write(p,bytes,StandardOpenOption.WRITE);
    }
    private static void permissions(Path p,String mode)throws IOException{try{Files.setPosixFilePermissions(p,PosixFilePermissions.fromString(mode));}catch(UnsupportedOperationException e){/* En Windows se restringen las ACL antes de ejecutar; ver documentación. */}}
}
