package Institucional;

import java.sql.*;
import java.util.*;

/** SQL académico parametrizado; todas las transacciones pertenecen al servicio. */
public final class AcademicoDao {
    public List<Map<String,Object>> rows(Connection c,String sql,Object... args)throws SQLException{
        try(PreparedStatement p=prepare(c,sql,args);ResultSet r=p.executeQuery()){
            List<Map<String,Object>> list=new ArrayList<>();ResultSetMetaData md=r.getMetaData();
            while(r.next()){Map<String,Object> m=new LinkedHashMap<>();for(int i=1;i<=md.getColumnCount();i++)m.put(md.getColumnLabel(i),r.getObject(i));list.add(m);}return list;
        }
    }
    public Map<String,Object> one(Connection c,String sql,Object... args)throws SQLException{
        List<Map<String,Object>> r=rows(c,sql,args);if(r.size()!=1)throw new IllegalArgumentException("Registro no disponible o fuera del alcance seleccionado.");return r.get(0);
    }
    public int update(Connection c,String sql,Object... args)throws SQLException{try(PreparedStatement p=prepare(c,sql,args)){return p.executeUpdate();}}
    public int insert(Connection c,String sql,Object... args)throws SQLException{
        try(PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){bind(p,args);p.executeUpdate();try(ResultSet r=p.getGeneratedKeys()){if(!r.next())throw new SQLException("No se generó identificador.","45000");return r.getInt(1);}}
    }
    private PreparedStatement prepare(Connection c,String sql,Object[] args)throws SQLException{PreparedStatement p=c.prepareStatement(sql);bind(p,args);return p;}
    private void bind(PreparedStatement p,Object[] args)throws SQLException{for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);}
    public Map<String,Object> catalogos(Connection c)throws SQLException{
        Map<String,Object> d=new LinkedHashMap<>();
        d.put("anios",rows(c,"SELECT * FROM anios_escolares ORDER BY anio DESC"));
        d.put("trimestres",rows(c,"SELECT t.*,a.anio FROM trimestres t JOIN anios_escolares a ON a.id=t.id_anio ORDER BY a.anio DESC,t.numero"));
        d.put("grados",rows(c,"SELECT * FROM grados ORDER BY id"));d.put("aulas",rows(c,"SELECT * FROM aulas ORDER BY codigo"));
        List<Map<String,Object>> sections=rows(c,"SELECT s.*,a.anio,g.nombre grado,au.codigo aula,au.capacidad capacidad_aula,(SELECT COUNT(*) FROM historial_secciones h JOIN matriculas m ON m.id=h.id_matricula WHERE h.id_seccion=s.id AND h.fin IS NULL AND m.estado='ACTIVA') ocupados FROM secciones s JOIN anios_escolares a ON a.id=s.id_anio JOIN grados g ON g.id=s.id_grado JOIN aulas au ON au.id=s.id_aula ORDER BY a.anio DESC,s.id_grado,s.nombre");d.put("secciones",sections);
        for(Map<String,Object> row:sections){int cap=((Number)row.get("capacidad")).intValue(),occupied=((Number)row.get("ocupados")).intValue();row.put("vacantes",Math.max(0,cap-occupied));row.put("sobrecupo",Math.max(0,occupied-cap));}
        d.put("cursos",rows(c,"SELECT * FROM cursos ORDER BY nombre"));
        d.put("ofertas",rows(c,"SELECT o.*,c.nombre curso,s.nombre seccion,s.id_grado,a.anio FROM ofertas_academicas o JOIN cursos c ON c.id=o.id_curso JOIN secciones s ON s.id=o.id_seccion JOIN anios_escolares a ON a.id=s.id_anio ORDER BY a.anio DESC,c.nombre"));
        d.put("estudiantes",rows(c,"SELECT e.id,e.id_usuario,e.codigo,p.nombres,p.apellidos,u.activo,EXISTS(SELECT 1 FROM matriculas m WHERE m.id_estudiante=e.id AND m.estado='ACTIVA') matriculado,p.nombres LIKE 'TEST %' marca_test FROM estudiantes e JOIN personas p ON p.id=e.id_persona JOIN usuarios u ON u.id=e.id_usuario ORDER BY p.apellidos"));
        d.put("docentes",rows(c,"SELECT d.id,d.id_usuario,d.codigo,d.especialidad,p.nombres,p.apellidos,u.activo,p.nombres LIKE 'TEST %' marca_test,COALESCE((SELECT SUM(o.horas_semanales) FROM asignaciones_docentes ad JOIN ofertas_academicas o ON o.id=ad.id_oferta WHERE ad.id_docente=d.id AND ad.fin IS NULL),0) carga FROM docentes d JOIN personas p ON p.id=d.id_persona JOIN usuarios u ON u.id=d.id_usuario ORDER BY p.apellidos"));
        d.put("apoderados",rows(c,"SELECT a.id,p.nombres,p.apellidos,p.telefono FROM apoderados a JOIN personas p ON p.id=a.id_persona ORDER BY p.apellidos"));
        d.put("vinculos",rows(c,"SELECT ea.*,e.codigo estudiante,p.nombres,p.apellidos FROM estudiante_apoderado ea JOIN estudiantes e ON e.id=ea.id_estudiante JOIN apoderados a ON a.id=ea.id_apoderado JOIN personas p ON p.id=a.id_persona ORDER BY e.codigo"));
        d.put("matriculas",rows(c,"SELECT m.*,a.anio,e.codigo,p.nombres,p.apellidos,s.nombre seccion,s.id_grado,h.id_seccion FROM matriculas m JOIN estudiantes e ON e.id=m.id_estudiante JOIN personas p ON p.id=e.id_persona JOIN anios_escolares a ON a.id=m.id_anio LEFT JOIN historial_secciones h ON h.id_matricula=m.id AND h.fin IS NULL LEFT JOIN secciones s ON s.id=h.id_seccion ORDER BY m.fecha DESC"));
        d.put("historial",rows(c,"SELECT h.*,e.codigo,s.nombre seccion,s.id_grado,a.anio FROM historial_secciones h JOIN matriculas m ON m.id=h.id_matricula JOIN estudiantes e ON e.id=m.id_estudiante JOIN secciones s ON s.id=h.id_seccion JOIN anios_escolares a ON a.id=h.id_anio ORDER BY h.id DESC"));
        d.put("asignaciones",rows(c,"SELECT ad.*,p.nombres,p.apellidos,c.nombre curso,s.nombre seccion,s.id_grado,a.anio,o.horas_semanales FROM asignaciones_docentes ad JOIN docentes d ON d.id=ad.id_docente JOIN personas p ON p.id=d.id_persona JOIN ofertas_academicas o ON o.id=ad.id_oferta JOIN cursos c ON c.id=o.id_curso JOIN secciones s ON s.id=o.id_seccion JOIN anios_escolares a ON a.id=s.id_anio ORDER BY ad.id DESC"));
        d.put("tutorias",rows(c,"SELECT t.*,p.nombres,p.apellidos,s.nombre seccion,s.id_grado,a.anio FROM tutorias t JOIN docentes d ON d.id=t.id_docente JOIN personas p ON p.id=d.id_persona JOIN secciones s ON s.id=t.id_seccion JOIN anios_escolares a ON a.id=s.id_anio ORDER BY t.id DESC"));return d;
    }
}
