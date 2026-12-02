package Institucional;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Conexión institucional independiente de la demo y del JDBC legado. */
public final class Database {
    private Database() { }
    private static volatile boolean testContext;
    static void contexto(String path){testContext="/WebEducativaTest".equals(path);}
    /** @return ruta privada; puede elegirse con -Dedugestion.config o EDUGESTION_CONFIG. */
    public static Path configPath() {
        String configured=System.getProperty("edugestion.config",System.getenv("EDUGESTION_CONFIG"));
        if(testContext)return Paths.get(System.getProperty("user.home"),".config","edugestion","database-test.properties");
        return configured==null ? Paths.get(System.getProperty("user.home"),".config","edugestion","database.properties") : Paths.get(configured);
    }
    /** Abre una conexión TLS validando la CA local; no usa root ni variables con contraseñas. */
    public static Connection open() throws SQLException {
        Properties p=new Properties();
        try(InputStream in=Files.newInputStream(configPath())) { p.load(in); }
        catch(IOException e) { throw new SQLException("Configuración institucional no disponible.","08001"); }
        if(!"edugestion_app".equals(p.getProperty("user"))) throw new SQLException("Cuenta operativa no válida.","08001");
        String url=p.getProperty("url"); p.remove("url");
        if(url==null || !url.matches("jdbc:mysql://127\\.0\\.0\\.1:[0-9]+/educagestion(?:_test)?")) throw new SQLException("Origen JDBC no permitido.","08001");
        if(!"VERIFY_CA".equals(p.getProperty("sslMode"))) throw new SQLException("Se requiere TLS con CA validada.","08001");
        // GlassFish define su propio keystore de servidor; JDBC no necesita certificado cliente.
        p.setProperty("fallbackToSystemKeyStore","false");
        // Fechas académicas peruanas; TIMESTAMP continúa almacenándose en UTC por MySQL.
        p.setProperty("connectionTimeZone","-05:00");p.setProperty("forceConnectionTimeZoneToSession","true");
        try { Class.forName("com.mysql.cj.jdbc.Driver"); } catch(ClassNotFoundException e) { throw new SQLException("Controlador JDBC no disponible.","08001"); }
        return DriverManager.getConnection(url,p);
    }
}
