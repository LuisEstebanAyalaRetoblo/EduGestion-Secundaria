package Institucional;

import java.sql.*;

/** Auditoría de campos expresamente permitidos; sin hashes, documentos ni contraseñas. */
public class AuditDao {
    /** Participa en la misma conexión/transacción de la operación. Fallar impide su commit. */
    public void registrar(Connection c,Integer actor,String accion,String entidad,String id,String cambios,String motivo) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("INSERT INTO auditoria_eventos(id_actor,accion,entidad,entidad_id,cambios,motivo) VALUES(?,?,?,?,CAST(? AS JSON),?)")){
            if(actor==null)p.setNull(1,Types.INTEGER);else p.setInt(1,actor);
            p.setString(2,accion);p.setString(3,entidad);p.setString(4,id);p.setString(5,cambios);p.setString(6,motivo);p.executeUpdate();
        }
    }
}
