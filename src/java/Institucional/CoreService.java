package Institucional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.util.*;

/** Unidad de negocio: autorización, escrituras y auditoría se confirman juntas. */
public final class CoreService {
    private final IdentityDao dao=new IdentityDao();
    private final AuditDao audit;
    interface Conexiones{Connection abrir()throws SQLException;}
    private final Conexiones conexiones;
    private static final String DUMMY=Passwords.hash(Passwords.temporal().toCharArray());
    public CoreService(){this(new AuditDao());}
    /** Inyección explícita para verificar rollback ante fallas de auditoría, sin flags remotos. */
    public CoreService(AuditDao audit){this(audit,Database::open);}
    CoreService(AuditDao audit,Conexiones conexiones){this.audit=Objects.requireNonNull(audit);this.conexiones=conexiones;}
    /** Credenciales efímeras: no se almacenan en sesión ni en auditoría. */
    public static final class Credenciales {
        private final String usuario,temporal;
        private final int id;
        Credenciales(int id,String usuario,String temporal){this.id=id;this.usuario=usuario;this.temporal=temporal;}
        public int getId(){return id;}
        public String getUsuario(){return usuario;}
        public String getTemporal(){return temporal;}
    }
    /** Error uniforme de autenticación, independiente de la existencia de la cuenta. */
    public static final class AccesoDenegado extends RuntimeException {
        public AccesoDenegado(){super("No fue posible iniciar sesión. Revisa los datos o inténtalo más tarde.");}
    }
    /** Autentica con límite persistido de cinco fallos por nombre normalizado en 15 minutos. */
    public Cuenta autenticar(String nombre,char[] password)throws SQLException {return autenticar(nombre,password,false);}
    /** Política de canal validada por el filtro; rechazo antes de éxito o sesión. */
    public Cuenta autenticar(String nombre,char[] password,boolean publico)throws SQLException {
        String normal=nombre==null?"":nombre.trim().toLowerCase(Locale.ROOT);
        if(normal.length()>40 || password.length>128)throw new AccesoDenegado();
        String clave=digest(normal);
        try(Connection c=conexiones.abrir()) {
            c.setAutoCommit(false);
            try {
                try(PreparedStatement p=c.prepareStatement("INSERT INTO auth_intentos(clave) VALUES(?) ON DUPLICATE KEY UPDATE clave=clave")){p.setString(1,clave);p.executeUpdate();}
                int fallos;boolean bloqueado,expirado;
                try(PreparedStatement p=c.prepareStatement("SELECT fallos,COALESCE(bloqueado_hasta>CURRENT_TIMESTAMP,FALSE),ventana<DATE_SUB(CURRENT_TIMESTAMP,INTERVAL 15 MINUTE) FROM auth_intentos WHERE clave=? FOR UPDATE")){p.setString(1,clave);try(ResultSet r=p.executeQuery()){r.next();fallos=r.getInt(1);bloqueado=r.getBoolean(2);expirado=r.getBoolean(3);}}
                if(bloqueado){c.rollback();throw new AccesoDenegado();}
                if(expirado)fallos=0;
                int id=dao.buscarUsuario(c,normal);Cuenta cuenta=id==0?null:dao.cuenta(c,id,true);
                boolean valida=Passwords.verify(password,cuenta==null?DUMMY:dao.hash(c,id));
                if(!valida || cuenta==null || !OrigenSolicitud.rolPermitido(cuenta.getRol(),publico)){
                    try(PreparedStatement p=c.prepareStatement("UPDATE auth_intentos SET fallos=?,ventana=IF(?,CURRENT_TIMESTAMP,ventana),bloqueado_hasta=IF(?>=5,DATE_ADD(CURRENT_TIMESTAMP,INTERVAL 15 MINUTE),NULL) WHERE clave=?")){p.setInt(1,fallos+1);p.setBoolean(2,expirado);p.setInt(3,fallos+1);p.setString(4,clave);p.executeUpdate();}
                    audit.registrar(c,null,"LOGIN_RECHAZADO","autenticacion",clave,"{}","Credenciales no válidas");c.commit();throw new AccesoDenegado();
                }
                try(PreparedStatement p=c.prepareStatement("UPDATE auth_intentos SET fallos=0,ventana=CURRENT_TIMESTAMP,bloqueado_hasta=NULL WHERE clave=?")){p.setString(1,clave);p.executeUpdate();}
                audit.registrar(c,id,publico&&"IT".equals(cuenta.getRol())?"LOGIN_PASSWORD_IT_PENDIENTE_MFA":"LOGIN_CORRECTO","usuarios",Integer.toString(id),"{}","Autenticación institucional");c.commit();return cuenta;
            } catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }
    /** Revalida la cuenta en cada solicitud para invalidar sesiones tras un restablecimiento. */
    public Cuenta vigente(int id)throws SQLException{try(Connection c=Database.open()){return dao.cuenta(c,id,false);}}
    /** Registra persona, cuenta, perfil y evento; no crea matrícula ni asignación docente. */
    public Credenciales registrar(int actor,String rol,PersonaInput input)throws SQLException {
        if(!Arrays.asList("DOCENTE","ESTUDIANTE").contains(rol))throw new SecurityException("Rol no permitido.");
        try(Connection c=Database.open()){
            c.setAutoCommit(false);
            try {
                Credenciales created=registrarEnConexion(c,actor,rol,input);
                c.commit();return created;
            }catch(SQLException|RuntimeException e){c.rollback();if(e instanceof SQLException && "23000".equals(((SQLException)e).getSQLState()))throw new IllegalArgumentException("El documento o la cuenta ya están registrados. No se modificaron datos existentes.");throw e;}
        }
    }
    /** Alta compartida, participa en la transacción del llamador. */
    Credenciales registrarEnConexion(Connection c,int actor,String rol,PersonaInput input)throws SQLException{
        if(!Arrays.asList("DOCENTE","ESTUDIANTE").contains(rol))throw new SecurityException();
                director(c,actor);int persona=dao.persona(c,input);String temporal=Passwords.temporal();
                String usuario=null;int id=0;String hash=Passwords.hash(temporal.toCharArray());
                for(int intento=0;intento<5;intento++){
                    usuario=("DOCENTE".equals(rol)?"doc-":"est-")+UUID.randomUUID().toString().replace("-","").substring(0,16);
                    try{id=dao.usuario(c,persona,rol,usuario,hash,true);break;}catch(SQLException e){if(e.getErrorCode()!=1062 || intento==4)throw e;}
                }
                dao.perfil(c,persona,id,rol,input.especialidad);
                audit.registrar(c,actor,"REGISTRAR_"+rol,"usuarios",Integer.toString(id),"{\"persona_id\":"+persona+",\"rol\":\""+rol+"\",\"cambio_obligatorio\":true}","Alta institucional sin matrícula ni asignación");
        return new Credenciales(id,usuario,temporal);
    }
    /** Director: emite un secreto nuevo una vez y revoca las sesiones anteriores. */
    public Credenciales restablecer(int actor,int objetivo,String motivo)throws SQLException {
        if(motivo==null || motivo.trim().length()<5 || motivo.length()>500)throw new IllegalArgumentException("Indica un motivo de 5 a 500 caracteres, sin contraseñas.");
        try(Connection c=Database.open()){
            c.setAutoCommit(false);
            try{
                director(c,actor);Cuenta cuenta=dao.cuenta(c,objetivo,true);
                if(cuenta==null || !Arrays.asList("DOCENTE","ESTUDIANTE").contains(cuenta.getRol()))throw new SecurityException("Cuenta fuera del ámbito autorizado.");
                String nueva=Passwords.temporal();dao.cambiarHash(c,objetivo,Passwords.hash(nueva.toCharArray()),true);
                audit.registrar(c,actor,"RESTABLECER_CLAVE","usuarios",Integer.toString(objetivo),"{\"cambio_obligatorio\":true,\"sesiones_revocadas\":true}",motivo.trim());
                c.commit();return new Credenciales(objetivo,cuenta.getUsuario(),nueva);
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }
    /** Cambia el secreto verificando el actual; nunca devuelve la contraseña anterior. */
    public Cuenta cambiarClave(int actor,char[] actual,String nueva)throws SQLException {
        Passwords.validate(nueva);
        try(Connection c=Database.open()){
            c.setAutoCommit(false);
            try{
                Cuenta cuenta=dao.cuenta(c,actor,true);
                if(cuenta==null || !Passwords.verify(actual,dao.hash(c,actor)))throw new IllegalArgumentException("No se pudo validar la contraseña actual.");
                if(Passwords.verify(nueva.toCharArray(),dao.hash(c,actor)))throw new IllegalArgumentException("La contraseña nueva debe ser diferente de la temporal o actual.");
                dao.cambiarHash(c,actor,Passwords.hash(nueva.toCharArray()),false);
                audit.registrar(c,actor,"CAMBIAR_CLAVE","usuarios",Integer.toString(actor),"{\"cambio_obligatorio\":false,\"sesiones_revocadas\":true}","Cambio verificado por el titular");
                Cuenta updated=dao.cuenta(c,actor,false);c.commit();return updated;
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }
    /** Listado administrativo limitado a los perfiles implementados. */
    public List<Map<String,Object>> listar(int actor,String rol)throws SQLException{
        if(!Arrays.asList("DOCENTE","ESTUDIANTE").contains(rol))throw new SecurityException();
        try(Connection c=Database.open()){director(c,actor);return dao.listar(c,rol);}
    }
    /** Perfil personal: se identifica por la sesión, nunca por parámetros de otro usuario. */
    public Map<String,Object> perfil(int actor)throws SQLException{try(Connection c=Database.open()){if(dao.cuenta(c,actor,false)==null)throw new SecurityException();return dao.propio(c,actor);}}
    /** Registra cierre de sesión sin impedir que se invalide si falla la base. */
    public void salir(int actor)throws SQLException{try(Connection c=Database.open()){audit.registrar(c,actor,"LOGOUT","usuarios",Integer.toString(actor),"{}","Cierre solicitado por el titular");}}
    private void director(Connection c,int actor)throws SQLException{Cuenta a=dao.cuenta(c,actor,true);if(a==null || !Arrays.asList("DIRECTOR","IT").contains(a.getRol()) || a.isCambio())throw new SecurityException("Operación reservada a Dirección.");}
    static String digest(String s){try{byte[] b=MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));StringBuilder out=new StringBuilder();for(byte x:b)out.append(String.format("%02x",x));return out.toString();}catch(java.security.NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
}
