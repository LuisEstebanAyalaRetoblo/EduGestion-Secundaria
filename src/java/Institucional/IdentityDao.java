package Institucional;

import java.sql.*;
import java.util.*;

/** Consultas parametrizadas: recibe conexiones del servicio y nunca confirma transacciones. */
public final class IdentityDao {
    /** Recupera una cuenta activa, opcionalmente bloqueada para una operación atómica. */
    public Cuenta cuenta(Connection c,int id,boolean lock) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("SELECT u.id,u.usuario,r.codigo,u.debe_cambiar_clave,u.auth_version FROM usuarios u JOIN roles r ON r.id=u.id_rol WHERE u.id=? AND u.activo=1"+(lock?" FOR UPDATE OF u":""))) {
            p.setInt(1,id);try(ResultSet r=p.executeQuery()){return r.next()?new Cuenta(r.getInt(1),r.getString(2),r.getString(3),r.getBoolean(4),r.getInt(5)):null;}
        }
    }
    /** @return hash solo para verificación interna; jamás se agrega a una vista. */
    String hash(Connection c,int id) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("SELECT credencial_hash FROM usuarios WHERE id=?")){p.setInt(1,id);try(ResultSet r=p.executeQuery()){return r.next()?r.getString(1):null;}}
    }
    int buscarUsuario(Connection c,String usuario) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("SELECT id FROM usuarios WHERE usuario=? AND activo=1")){p.setString(1,usuario);try(ResultSet r=p.executeQuery()){return r.next()?r.getInt(1):0;}}
    }
    int persona(Connection c,PersonaInput v) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("INSERT INTO personas(nombres,apellidos,tipo_documento,numero_documento,pais_emisor,fecha_nacimiento,correo,telefono,direccion) VALUES(?,?,?,?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1,v.nombres);p.setString(2,v.apellidos);p.setString(3,v.tipo);p.setString(4,v.numero);p.setString(5,v.pais);
            p.setDate(6,v.nacimiento==null?null:java.sql.Date.valueOf(v.nacimiento));p.setString(7,nullable(v.correo));p.setString(8,nullable(v.telefono));p.setString(9,nullable(v.direccion));p.executeUpdate();return key(p);
        }
    }
    /** Inserta la cuenta con un nombre no derivado del documento. */
    public int usuario(Connection c,Integer persona,String rol,String nombre,String hash,boolean cambio) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("INSERT INTO usuarios(id_persona,id_rol,usuario,credencial_hash,debe_cambiar_clave) VALUES(?,(SELECT id FROM roles WHERE codigo=?),?,?,?)",Statement.RETURN_GENERATED_KEYS)) {
            if(persona==null)p.setNull(1,Types.INTEGER);else p.setInt(1,persona);
            p.setString(2,rol);p.setString(3,nombre);p.setString(4,hash);p.setBoolean(5,cambio);p.executeUpdate();return key(p);
        }
    }
    void perfil(Connection c,int persona,int usuario,String rol,String especialidad) throws SQLException {
        String codigo=("DOCENTE".equals(rol)?"DOC-":"EST-")+String.format(Locale.ROOT,"%06d",persona);
        String sql="DOCENTE".equals(rol)?"INSERT INTO docentes(id_persona,id_usuario,codigo,especialidad) VALUES(?,?,?,?)":"INSERT INTO estudiantes(id_persona,id_usuario,codigo) VALUES(?,?,?)";
        try(PreparedStatement p=c.prepareStatement(sql)){p.setInt(1,persona);p.setInt(2,usuario);p.setString(3,codigo);if("DOCENTE".equals(rol))p.setString(4,especialidad);p.executeUpdate();}
    }
    void cambiarHash(Connection c,int usuario,String hash,boolean obligatorio) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("UPDATE usuarios SET credencial_hash=?,debe_cambiar_clave=?,auth_version=auth_version+1 WHERE id=? AND activo=1")){p.setString(1,hash);p.setBoolean(2,obligatorio);p.setInt(3,usuario);if(p.executeUpdate()!=1)throw new SQLException("Cuenta no disponible.","40001");}
    }
    /** Listados tipados para presentación: excluyen documento completo y credenciales. */
    public List<Map<String,Object>> listar(Connection c,String rol) throws SQLException {
        String tabla="DOCENTE".equals(rol)?"docentes":"estudiantes";
        String especialidad="DOCENTE".equals(rol)?"t.especialidad":"NULL";
        List<Map<String,Object>> rows=new ArrayList<>();
        try(PreparedStatement p=c.prepareStatement("SELECT u.id,t.codigo,p.nombres,p.apellidos,u.usuario,u.debe_cambiar_clave,u.activo,"+especialidad+" especialidad FROM "+tabla+" t JOIN personas p ON p.id=t.id_persona JOIN usuarios u ON u.id=t.id_usuario ORDER BY t.id DESC");ResultSet r=p.executeQuery()){
            while(r.next()){Map<String,Object> row=new LinkedHashMap<>();row.put("id",r.getInt(1));row.put("codigo",r.getString(2));row.put("nombres",r.getString(3));row.put("apellidos",r.getString(4));row.put("usuario",r.getString(5));row.put("cambio",r.getBoolean(6));row.put("activo",r.getBoolean(7));row.put("especialidad",r.getString(8));rows.add(row);}
        }return rows;
    }
    /** Consulta exclusivamente el perfil del usuario autenticado, no un ID del navegador. */
    public Map<String,Object> propio(Connection c,int usuario) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("SELECT p.nombres,p.apellidos,p.correo,p.telefono,p.direccion,p.fecha_nacimiento,COALESCE(d.codigo,e.codigo),d.especialidad FROM usuarios u JOIN personas p ON p.id=u.id_persona LEFT JOIN docentes d ON d.id_usuario=u.id LEFT JOIN estudiantes e ON e.id_usuario=u.id WHERE u.id=?")){
            p.setInt(1,usuario);try(ResultSet r=p.executeQuery()){Map<String,Object> m=new LinkedHashMap<>();if(r.next()){m.put("nombres",r.getString(1));m.put("apellidos",r.getString(2));m.put("correo",r.getString(3));m.put("telefono",r.getString(4));m.put("direccion",r.getString(5));m.put("nacimiento",r.getDate(6));m.put("codigo",r.getString(7));m.put("especialidad",r.getString(8));}return m;}
        }
    }
    private int key(PreparedStatement p)throws SQLException{try(ResultSet r=p.getGeneratedKeys()){if(!r.next())throw new SQLException("No se generó identificador.");return r.getInt(1);}}
    private String nullable(String s){return s.isEmpty()?null:s;}
}
