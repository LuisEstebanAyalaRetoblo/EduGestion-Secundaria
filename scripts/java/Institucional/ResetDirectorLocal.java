package Institucional;

import java.io.Console;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;
import java.util.*;

/** Recuperación local del Director. No es Servlet ni se incorpora al WAR. */
public final class ResetDirectorLocal {
    private ResetDirectorLocal(){ }
    public static void main(String[] args){
        if(args.length!=1 || !"--apply".equals(args[0])){
            System.err.println("Requiere autorización previa y --apply desde una terminal local.");return;
        }
        Console console=System.console();
        if(console==null){System.err.println("Se requiere terminal interactiva con entrada oculta.");return;}
        char[] password=null,confirmation=null;
        try(Connection c=Database.open()){
            try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT @@global.general_log,@@global.log_raw")){
                r.next();if(r.getBoolean(1)||r.getBoolean(2))throw new IllegalStateException("Registro SQL general/raw activo: solicita revisión.");
            }
            int id,version;
            try(PreparedStatement p=c.prepareStatement("SELECT u.id,u.auth_version,u.activo,r.codigo FROM usuarios u JOIN roles r ON r.id=u.id_rol WHERE u.usuario=?")){
                p.setString(1,"director1");try(ResultSet r=p.executeQuery()){
                    if(!r.next() || !r.getBoolean(3) || !"DIRECTOR".equals(r.getString(4)))throw new IllegalStateException("Director activo no localizado: no se modifica nada.");
                    id=r.getInt(1);version=r.getInt(2);
                }
            }
            console.printf("Cuenta verificada: director1, DIRECTOR, activa. Solo se cambia su credencial, indicador y versión de sesiones; se añade auditoría.%n");
            password=console.readPassword("Nueva contraseña (12–128 caracteres; oculta): ");
            confirmation=console.readPassword("Confirma la nueva contraseña (oculta): ");
            if(password==null||confirmation==null)throw new IllegalStateException("Cancelado sin cambios.");
            Passwords.validate(new String(password));
            if(!Arrays.equals(password,confirmation))throw new IllegalArgumentException("La confirmación no coincide: no se modificó nada.");
            String hash=Passwords.hash(password);
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);c.setAutoCommit(false);
            try{
                Cuenta account=new IdentityDao().cuenta(c,id,true);
                if(account==null || !"director1".equals(account.getUsuario()) || !"DIRECTOR".equals(account.getRol()) || account.getVersion()!=version)
                    throw new IllegalStateException("Cuenta modificada concurrentemente: se cancela.");
                Map<String,byte[]> before=snapshot(c,id);
                new IdentityDao().cambiarHash(c,id,hash,true);
                new AuditDao().registrar(c,null,"RESET_DIRECTOR_LOCAL","usuarios",Integer.toString(id),
                    "{\"cambio_obligatorio\":true,\"sesiones_revocadas\":true,\"origen\":\"CLI_LOCAL\",\"auth_version_anterior\":"+version+",\"auth_version_nueva\":"+(version+1)+"}",
                    "Recuperación administrativa local autorizada por el propietario; actor externo a sesión web");
                Cuenta updated=new IdentityDao().cuenta(c,id,true);
                if(updated==null || !updated.isCambio() || updated.getVersion()!=version+1 || !"DIRECTOR".equals(updated.getRol()) || !Passwords.verify(password,new IdentityDao().hash(c,id)))
                    throw new IllegalStateException("Verificación de credencial fallida: rollback.");
                Map<String,byte[]> after=snapshot(c,id);
                for(String table:before.keySet())if(!MessageDigest.isEqual(before.get(table),after.get(table)))
                    throw new IllegalStateException("Otros registros cambiaron durante la operación: se revierte el restablecimiento y se solicita revisión.");
                c.commit();
                console.printf("Restablecimiento completado: activa, PBKDF2 verificado, cambio obligatorio y versión de sesiones incrementada. Auditoría confirmada en la misma transacción. Demás registros legibles sin diferencias.%n");
            }catch(Exception e){c.rollback();throw e;}
        }catch(SQLException e){console.printf("Operación no confirmada: SQLState=%s, código=%d. No reintentar sin revisión. Mensaje SQL omitido para proteger secretos.%n",e.getSQLState(),e.getErrorCode());}
        catch(IllegalArgumentException|IllegalStateException e){console.printf("%s%n",e.getMessage());}
        catch(Exception e){console.printf("Operación no confirmada; solicita revisión. No se muestran detalles internos.%n");}
        finally{if(password!=null)Arrays.fill(password,'\0');if(confirmation!=null)Arrays.fill(confirmation,'\0');}
    }
    /** Comparación en memoria; nunca se imprimen ni guardan datos, hashes o huellas. */
    private static Map<String,byte[]> snapshot(Connection c,int excluded)throws Exception{
        Map<String,byte[]> result=new LinkedHashMap<>();
        for(String table:Arrays.asList("roles","personas","usuarios","estudiantes","docentes","auth_intentos")){
            MessageDigest digest=MessageDigest.getInstance("SHA-256");
            String sql="SELECT * FROM "+table+("usuarios".equals(table)?" WHERE id<>?":"")+" ORDER BY "+("auth_intentos".equals(table)?"clave":"id");
            try(PreparedStatement p=c.prepareStatement(sql)){
                if("usuarios".equals(table))p.setInt(1,excluded);
                try(ResultSet r=p.executeQuery()){
                    int columns=r.getMetaData().getColumnCount();
                    while(r.next())for(int i=1;i<=columns;i++){
                        String value=r.getString(i);byte[] bytes=value==null?new byte[0]:value.getBytes(StandardCharsets.UTF_8);
                        digest.update((byte)(value==null?0:1));
                        int n=bytes.length;digest.update(new byte[]{(byte)(n>>>24),(byte)(n>>>16),(byte)(n>>>8),(byte)n});digest.update(bytes);
                    }
                }
            }result.put(table,digest.digest());
        }return result;
    }
}
