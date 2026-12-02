package Institucional;

import java.sql.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;

/** Reglas académicas y concurrencia. No elimina registros ni confirma desde DAO. */
public final class AcademicoService {
    private final AcademicoDao dao=new AcademicoDao();private final AuditDao audit;
    public AcademicoService(){this(new AuditDao());}public AcademicoService(AuditDao audit){this.audit=audit;}
    private void director(Connection c,int actor)throws SQLException{Cuenta a=new IdentityDao().cuenta(c,actor,false);if(a==null||a.isCambio()||!"DIRECTOR".equals(a.getRol()))throw new SecurityException();}
    public Map<String,Object> consultar(int actor)throws SQLException{try(Connection c=Database.open()){director(c,actor);return dao.catalogos(c);}}
    public Map<String,Object> ficha(int actor,String rol,int id)throws SQLException{
        if(!Arrays.asList("ESTUDIANTE","DOCENTE").contains(rol))throw new IllegalArgumentException("Perfil no válido.");
        try(Connection c=Database.open()){director(c,actor);String table="DOCENTE".equals(rol)?"docentes":"estudiantes";
            return dao.one(c,"SELECT p.*,x.id perfil_id,u.activo,u.usuario,x.codigo"+("DOCENTE".equals(rol)?",x.especialidad":"")+" FROM "+table+" x JOIN personas p ON p.id=x.id_persona JOIN usuarios u ON u.id=x.id_usuario WHERE x.id=?",id);}
    }
    /** Devuelve el identificador confirmado; la auditoría se confirma en la misma transacción. */
    public int ejecutar(int actor,String op,Map<String,String> v)throws SQLException{
        if(op==null)throw new IllegalArgumentException("Falta la operación académica.");
        v=new HashMap<>(v);
        try(Connection c=Database.open()){c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);c.setAutoCommit(false);try{
            director(c,actor);if(operaciones(c))dao.one(c,"SELECT id FROM configuracion_operativa WHERE id=1 FOR UPDATE");int id;EstabilizacionService.validarEscritura(c,op,v);
            switch(op){
            case "anio":id=anio(c,v);break;
            case "aula":id=aula(c,v);break;
            case "grado":id=id(v,"id");if(id>5)throw new IllegalArgumentException("Solo primero a quinto de secundaria.");if(!yes(v,"activo")&&count(c,"SELECT COUNT(*) n FROM secciones WHERE id_grado=? AND activo=1",id)>0)throw new IllegalArgumentException("El grado tiene secciones activas.");dao.update(c,"UPDATE grados SET activo=? WHERE id=?",yes(v,"activo"),id);break;
            case "seccion":id=seccion(c,v);break;
            case "curso":id=curso(c,v);break;
            case "oferta":id=oferta(c,v);break;
            case "apoderado":id=apoderado(c,v);break;
            case "vincular":id=vincular(c,v);break;
            case "matricular":id=matricular(c,actor,v);break;
            case "trasladar":id=trasladar(c,actor,v);break;
            case "reingresar":id=reingresar(c,actor,v);break;
            case "retirar":id=retirar(c,v);break;
            case "principal":id=principal(c,v);break;
            case "asignar":id=asignar(c,v,false);break;
            case "tutoria":id=asignar(c,v,true);break;
            case "finalizar_asignacion":id=finalizar(c,v,false);break;
            case "finalizar_tutoria":id=finalizar(c,v,true);break;
            case "editar_persona":id=editar(c,v);break;
            case "estado_persona":id=estado(c,v);break;
            default:throw new IllegalArgumentException("Operación académica no disponible.");
            }
            audit.registrar(c,actor,"ACADEMICO_"+op.toUpperCase(Locale.ROOT),"academico",Integer.toString(id),cambios(op,v),v.getOrDefault("motivo","Gestión académica institucional"));
            c.commit();return id;
        }catch(SQLException|RuntimeException e){c.rollback();if(e instanceof SQLException && "23000".equals(((SQLException)e).getSQLState()))throw new IllegalArgumentException("Registro duplicado o relación no válida. No se guardaron cambios.");throw e;}}
    }
    private int anio(Connection c,Map<String,String> v)throws SQLException{
        int year=num(v,"anio",2000,2200);LocalDate inicio=date(v,"inicio"),fin=date(v,"fin");if(inicio.isAfter(fin)||inicio.getYear()!=year||fin.getYear()!=year)throw new IllegalArgumentException("Las fechas deben pertenecer al año escolar.");
        LocalDate[] starts=new LocalDate[3],ends=new LocalDate[3];
        for(int i=0;i<3;i++){starts[i]=date(v,"t"+(i+1)+"_inicio");ends[i]=date(v,"t"+(i+1)+"_fin");if(starts[i].isBefore(inicio)||ends[i].isAfter(fin)||starts[i].isAfter(ends[i])||(i>0&&!starts[i].isAfter(ends[i-1])))throw new IllegalArgumentException("Configura tres trimestres ordenados, dentro del año y sin superposiciones.");}
        int id=optional(v,"id");String state=text(v,"estado",15);if(!Arrays.asList("ABIERTO","PLANIFICADO").contains(state))throw new IllegalArgumentException("Estado de año no válido.");
        if(id==0)id=dao.insert(c,"INSERT INTO anios_escolares(anio,inicio,fin,estado) VALUES(?,?,?,?)",year,inicio.toString(),fin.toString(),state);
        else{dao.one(c,"SELECT id FROM anios_escolares WHERE id=? FOR UPDATE",id);if(count(c,"SELECT COUNT(*) n FROM matriculas WHERE id_anio=?",id)>0)throw new IllegalArgumentException("El año tiene matrículas: las fechas y su estado se conservan.");dao.update(c,"UPDATE anios_escolares SET anio=?,inicio=?,fin=?,estado=? WHERE id=?",year,inicio.toString(),fin.toString(),state,id);dao.update(c,"UPDATE trimestres SET numero=numero WHERE id_anio=?",id);}
        for(int i=0;i<3;i++)dao.update(c,"INSERT INTO trimestres(id_anio,numero,inicio,fin) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE inicio=VALUES(inicio),fin=VALUES(fin)",id,i+1,starts[i].toString(),ends[i].toString());return id;
    }
    private int aula(Connection c,Map<String,String> v)throws SQLException{
        int id=optional(v,"id"),cap=num(v,"capacidad",1,200);String codigo=text(v,"codigo",20),nombre=text(v,"nombre",80);boolean active=yes(v,"activo");
        if(id==0)return dao.insert(c,"INSERT INTO aulas(codigo,nombre,capacidad,activo) VALUES(?,?,?,?)",codigo,nombre,cap,active);
        dao.one(c,"SELECT id FROM aulas WHERE id=? FOR UPDATE",id);
        if(count(c,"SELECT COUNT(*) n FROM secciones WHERE id_aula=? AND (capacidad>? OR activo=1 AND ?=0)",id,cap,active?1:0)>0)throw new IllegalArgumentException("El aula tiene secciones incompatibles con el cambio.");
        for(Map<String,Object> s:dao.rows(c,"SELECT id FROM secciones WHERE id_aula=? ORDER BY id FOR UPDATE",id))if(ocupados(c,n(s,"id"))>cap)throw new IllegalArgumentException("La ocupación supera la nueva capacidad del aula.");
        dao.update(c,"UPDATE aulas SET codigo=?,nombre=?,capacidad=?,activo=? WHERE id=?",codigo,nombre,cap,active,id);return id;
    }
    private int seccion(Connection c,Map<String,String> v)throws SQLException{
        int id=optional(v,"id"),year=id(v,"id_anio"),grado=num(v,"id_grado",1,5),aula=id(v,"id_aula"),cap=num(v,"capacidad",1,200);String nombre=text(v,"nombre",10).toUpperCase(Locale.ROOT);if(!nombre.matches("[A-Z0-9-]{1,10}"))throw new IllegalArgumentException("Nombre de sección no válido.");
        dao.one(c,"SELECT id FROM anios_escolares WHERE id=? FOR UPDATE",year);dao.one(c,"SELECT id FROM grados WHERE id=? AND activo=1",grado);
        Map<String,Object> room=dao.one(c,"SELECT * FROM aulas WHERE id=? AND activo=1 FOR UPDATE",aula);if(cap>n(room,"capacidad"))throw new IllegalArgumentException("La capacidad de sección no puede superar la del aula.");
        if(id==0)return dao.insert(c,"INSERT INTO secciones(id_anio,id_grado,id_aula,nombre,capacidad,activo) VALUES(?,?,?,?,?,?)",year,grado,aula,nombre,cap,yes(v,"activo"));
        Map<String,Object> old=dao.one(c,"SELECT * FROM secciones WHERE id=? FOR UPDATE",id);
        if(n(old,"id_anio")!=year||n(old,"id_grado")!=grado)throw new IllegalArgumentException("El año y grado de una sección existente no se cambian.");
        if((cap<n(old,"capacidad") && ocupados(c,id)>cap)||ocupados(c,id)>n(room,"capacidad"))throw new IllegalArgumentException("La capacidad nueva es inferior a la ocupación.");
        if(!yes(v,"activo")&&(ocupados(c,id)>0||count(c,"SELECT COUNT(*) n FROM ofertas_academicas WHERE id_seccion=? AND activo=1",id)>0))throw new IllegalArgumentException("La sección tiene ocupación u oferta activa.");
        dao.update(c,"UPDATE secciones SET id_aula=?,nombre=?,capacidad=?,activo=? WHERE id=?",aula,nombre,cap,yes(v,"activo"),id);return id;
    }
    private int curso(Connection c,Map<String,String> v)throws SQLException{
        int id=optional(v,"id");String codigo=text(v,"codigo",20),nombre=text(v,"nombre",100);BigDecimal horas=hours(v);
        if(id==0)return dao.insert(c,"INSERT INTO cursos(codigo,nombre,horas_semanales,activo) VALUES(?,?,?,?)",codigo,nombre,horas,yes(v,"activo"));
        dao.one(c,"SELECT id FROM cursos WHERE id=? FOR UPDATE",id);if(!yes(v,"activo")&&count(c,"SELECT COUNT(*) n FROM ofertas_academicas WHERE id_curso=? AND activo=1",id)>0)throw new IllegalArgumentException("El curso tiene oferta activa.");
        dao.update(c,"UPDATE cursos SET codigo=?,nombre=?,horas_semanales=?,activo=? WHERE id=?",codigo,nombre,horas,yes(v,"activo"),id);return id;
    }
    private int oferta(Connection c,Map<String,String> v)throws SQLException{
        int id=optional(v,"id"),section=id(v,"id_seccion"),course=id(v,"id_curso");section(c,section);dao.one(c,"SELECT id FROM cursos WHERE id=? AND activo=1",course);BigDecimal h=hours(v);
        if(id==0)return dao.insert(c,"INSERT INTO ofertas_academicas(id_seccion,id_curso,horas_semanales,activo) VALUES(?,?,?,?)",section,course,h,yes(v,"activo"));
        Map<String,Object> old=dao.one(c,"SELECT * FROM ofertas_academicas WHERE id=? FOR UPDATE",id);if(n(old,"id_seccion")!=section||n(old,"id_curso")!=course)throw new IllegalArgumentException("Sección y curso de una oferta no se cambian.");
        if(count(c,"SELECT COUNT(*) n FROM asignaciones_docentes WHERE id_oferta=? AND fin IS NULL",id)>0)throw new IllegalArgumentException("Finaliza la asignación antes de cambiar la oferta.");
        dao.update(c,"UPDATE ofertas_academicas SET horas_semanales=?,activo=? WHERE id=?",h,yes(v,"activo"),id);return id;
    }
    private int apoderado(Connection c,Map<String,String> v)throws SQLException{
        PersonaInput p=new PersonaInput(v,false,false);if(p.telefono.isEmpty())throw new IllegalArgumentException("Registra un teléfono de contacto del apoderado.");
        List<Map<String,Object>> matches=dao.rows(c,"SELECT id FROM personas WHERE tipo_documento=? AND pais_emisor=? AND numero_documento=? FOR UPDATE",p.tipo,p.pais,p.numero);
        int persona;
        if(matches.isEmpty())persona=new IdentityDao().persona(c,p);
        else{persona=n(matches.get(0),"id");if(!yes(v,"vincular_persona_existente"))throw new IllegalArgumentException("Documento existente: confirma expresamente vincular esa persona como apoderado; no se sobrescriben sus datos.");}
        List<Map<String,Object>> existing=dao.rows(c,"SELECT id FROM apoderados WHERE id_persona=?",persona);return existing.isEmpty()?dao.insert(c,"INSERT INTO apoderados(id_persona) VALUES(?)",persona):n(existing.get(0),"id");
    }
    private int vincular(Connection c,Map<String,String> v)throws SQLException{
        int student=id(v,"id_estudiante"),guardian=id(v,"id_apoderado");student(c,student);dao.one(c,"SELECT id FROM apoderados WHERE id=?",guardian);
        dao.update(c,"INSERT INTO estudiante_apoderado(id_estudiante,id_apoderado,parentesco) VALUES(?,?,?) ON DUPLICATE KEY UPDATE parentesco=VALUES(parentesco),activo=1",student,guardian,text(v,"parentesco",40));return student;
    }
    private int matricular(Connection c,int actor,Map<String,String> v)throws SQLException{
        int student=id(v,"id_estudiante"),sec=id(v,"id_seccion"),guardian=id(v,"id_apoderado");student(c,student);Map<String,Object> s=section(c,sec);int year=n(s,"id_anio");congelada(c,sec);
        if(optional(v,"id_anio")!=0 && id(v,"id_anio")!=year || optional(v,"id_grado")!=0 && id(v,"id_grado")!=n(s,"id_grado"))throw new IllegalArgumentException("La sección debe corresponder al año y grado seleccionados.");
        dao.one(c,"SELECT id FROM anios_escolares WHERE id=? AND estado='ABIERTO'",year);guardian(c,student,guardian);
        if(count(c,"SELECT COUNT(*) n FROM matriculas WHERE id_estudiante=? AND id_anio=?",student,year)>0)throw new IllegalArgumentException("Ya existe una matrícula anual para el estudiante. Usa traslado o consulta su historial.");
        Integer authorization=cupo(c,actor,student,s,v);
        int id=dao.insert(c,"INSERT INTO matriculas(id_estudiante,id_anio,id_apoderado_principal) VALUES(?,?,?)",student,year,guardian);
        dao.insert(c,"INSERT INTO historial_secciones(id_matricula,id_anio,id_seccion,motivo,id_actor,id_autorizacion_cupo) VALUES(?,?,?,?,?,?)",id,year,sec,"Matrícula anual",actor,authorization);return id;
    }
    private int trasladar(Connection c,int actor,Map<String,String> v)throws SQLException{
        int id=id(v,"id_matricula"),dest=id(v,"id_seccion");String reason=motivo(v);Map<String,Object> m=dao.one(c,"SELECT * FROM matriculas WHERE id=? AND estado='ACTIVA' FOR UPDATE",id);
        Map<String,Object> old=dao.one(c,"SELECT * FROM historial_secciones WHERE id_matricula=? AND fin IS NULL FOR UPDATE",id);int source=n(old,"id_seccion");if(source==dest)throw new IllegalArgumentException("Selecciona otra sección.");
        for(int sec:new TreeSet<>(Arrays.asList(source,dest))){section(c,sec);congelada(c,sec);}Map<String,Object> s=section(c,dest);
        if(n(m,"id_anio")!=n(s,"id_anio"))throw new IllegalArgumentException("El traslado conserva el año escolar.");
        Map<String,Object> sourceSection=section(c,source);if(n(sourceSection,"id_grado")!=n(s,"id_grado"))throw new IllegalArgumentException("Un traslado de sección conserva el grado.");
        Integer authorization=cupo(c,actor,n(m,"id_estudiante"),s,v);
        dao.update(c,"UPDATE historial_secciones SET fin=CURRENT_TIMESTAMP(6) WHERE id=? AND fin IS NULL",n(old,"id"));
        dao.insert(c,"INSERT INTO historial_secciones(id_matricula,id_anio,id_seccion,motivo,id_actor,id_autorizacion_cupo) VALUES(?,?,?,?,?,?)",id,n(m,"id_anio"),dest,reason,actor,authorization);return id;
    }
    private int reingresar(Connection c,int actor,Map<String,String> v)throws SQLException{
        int id=id(v,"id_matricula"),sec=id(v,"id_seccion"),guardian=id(v,"id_apoderado");String reason=motivo(v);Map<String,Object> m=dao.one(c,"SELECT * FROM matriculas WHERE id=? AND estado='RETIRADA' FOR UPDATE",id);Map<String,Object> section=section(c,sec);if(n(m,"id_anio")!=n(section,"id_anio"))throw new IllegalArgumentException("El reingreso debe conservar el mismo año escolar.");congelada(c,sec);student(c,n(m,"id_estudiante"));guardian(c,n(m,"id_estudiante"),guardian);Integer authorization=cupo(c,actor,n(m,"id_estudiante"),section,v);dao.update(c,"UPDATE matriculas SET estado='ACTIVA',motivo_estado=?,id_apoderado_principal=? WHERE id=?",reason,guardian,id);dao.insert(c,"INSERT INTO historial_secciones(id_matricula,id_anio,id_seccion,motivo,id_actor,id_autorizacion_cupo) VALUES(?,?,?,?,?,?)",id,n(m,"id_anio"),sec,reason,actor,authorization);dao.insert(c,"INSERT INTO eventos_academicos(id_anio,id_matricula,accion,id_actor,motivo) VALUES(?,?,'REINGRESAR',?,?)",n(m,"id_anio"),id,actor,reason);return id;
    }
    private int retirar(Connection c,Map<String,String> v)throws SQLException{
        int id=id(v,"id_matricula");dao.one(c,"SELECT id FROM matriculas WHERE id=? AND estado='ACTIVA' FOR UPDATE",id);for(Map<String,Object> h:dao.rows(c,"SELECT id_seccion FROM historial_secciones WHERE id_matricula=? AND fin IS NULL",id))congelada(c,n(h,"id_seccion"));
        dao.update(c,"UPDATE matriculas SET estado='RETIRADA',motivo_estado=? WHERE id=?",motivo(v),id);dao.update(c,"UPDATE historial_secciones SET fin=CURRENT_TIMESTAMP(6) WHERE id_matricula=? AND fin IS NULL",id);return id;
    }
    private int principal(Connection c,Map<String,String> v)throws SQLException{
        int id=id(v,"id_matricula"),guardian=id(v,"id_apoderado");Map<String,Object> m=dao.one(c,"SELECT * FROM matriculas WHERE id=? AND estado='ACTIVA' FOR UPDATE",id);guardian(c,n(m,"id_estudiante"),guardian);motivo(v);v.put("principal_anterior",String.valueOf(m.get("id_apoderado_principal")));
        dao.update(c,"UPDATE matriculas SET id_apoderado_principal=? WHERE id=?",guardian,id);return id;
    }
    private int asignar(Connection c,Map<String,String> v,boolean tutor)throws SQLException{
        int target=id(v,tutor?"id_seccion":"id_oferta"),doc=id(v,"id_docente");String reason=motivo(v);
        if(tutor)section(c,target);else{Map<String,Object> o=dao.one(c,"SELECT * FROM ofertas_academicas WHERE id=? AND activo=1 FOR UPDATE",target);section(c,n(o,"id_seccion"));}
        dao.one(c,"SELECT d.id FROM docentes d JOIN usuarios u ON u.id=d.id_usuario WHERE d.id=? AND u.activo=1 FOR UPDATE OF d",doc);
        String table=tutor?"tutorias":"asignaciones_docentes",column=tutor?"id_seccion":"id_oferta";
        List<Map<String,Object>> old=dao.rows(c,"SELECT id,id_docente FROM "+table+" WHERE "+column+"=? AND fin IS NULL FOR UPDATE",target);
        if(!old.isEmpty()){
            if(!tutor && operaciones(c) && count(c,"SELECT COUNT(*) n FROM horarios_clase WHERE id_asignacion=? AND activo=1",n(old.get(0),"id"))>0)throw new IllegalArgumentException("Desactiva primero los horarios del responsable anterior; se conserva el historial.");
            if(n(old.get(0),"id_docente")==doc)throw new IllegalArgumentException("El docente ya es responsable activo.");
            if(!yes(v,"reemplazar"))throw new IllegalArgumentException("Ya hay responsable activo. Confirma el reemplazo justificado.");
            dao.update(c,"UPDATE "+table+" SET fin=CURRENT_TIMESTAMP(6) WHERE id=?",n(old.get(0),"id"));
        }
        return dao.insert(c,"INSERT INTO "+table+"("+column+",id_docente,motivo) VALUES(?,?,?)",target,doc,reason);
    }
    private int finalizar(Connection c,Map<String,String> v,boolean tutor)throws SQLException{
        int id=id(v,"id");motivo(v);String table=tutor?"tutorias":"asignaciones_docentes";
        if(!tutor && operaciones(c) && count(c,"SELECT COUNT(*) n FROM horarios_clase WHERE id_asignacion=? AND activo=1",id)>0)throw new IllegalArgumentException("Desactiva primero los horarios vigentes.");
        if(dao.update(c,"UPDATE "+table+" SET fin=CURRENT_TIMESTAMP(6) WHERE id=? AND fin IS NULL",id)!=1)throw new IllegalArgumentException("Asignación no vigente.");return id;
    }
    private int editar(Connection c,Map<String,String> v)throws SQLException{
        String rol=text(v,"rol",15);boolean teacher="DOCENTE".equals(rol);if(!teacher&&!"ESTUDIANTE".equals(rol))throw new IllegalArgumentException("Perfil no válido.");int id=id(v,"id");
        String table=teacher?"docentes":"estudiantes";Map<String,Object> profile=dao.one(c,"SELECT id_persona FROM "+table+" WHERE id=? FOR UPDATE",id);PersonaInput p=new PersonaInput(v,teacher);
        dao.update(c,"UPDATE personas SET nombres=?,apellidos=?,tipo_documento=?,numero_documento=?,pais_emisor=?,fecha_nacimiento=?,correo=?,telefono=?,direccion=? WHERE id=?",p.nombres,p.apellidos,p.tipo,p.numero,p.pais,p.nacimiento==null?null:p.nacimiento.toString(),p.correo,p.telefono,p.direccion,n(profile,"id_persona"));
        if(teacher)dao.update(c,"UPDATE docentes SET especialidad=? WHERE id=?",p.especialidad,id);return id;
    }
    private int estado(Connection c,Map<String,String> v)throws SQLException{
        String rol=text(v,"rol",15),table="DOCENTE".equals(rol)?"docentes":"estudiantes";if(!Arrays.asList("DOCENTE","ESTUDIANTE").contains(rol))throw new IllegalArgumentException("Perfil no válido.");
        int id=id(v,"id");motivo(v);Map<String,Object> p=dao.one(c,"SELECT id_usuario FROM "+table+" WHERE id=? FOR UPDATE",id);boolean active=yes(v,"activo");
        if(!active){
            if("ESTUDIANTE".equals(rol)&&count(c,"SELECT COUNT(*) n FROM matriculas WHERE id_estudiante=? AND estado='ACTIVA'",id)>0)throw new IllegalArgumentException("Retira primero las matrículas activas.");
            if("DOCENTE".equals(rol)&&(count(c,"SELECT COUNT(*) n FROM asignaciones_docentes WHERE id_docente=? AND fin IS NULL",id)+count(c,"SELECT COUNT(*) n FROM tutorias WHERE id_docente=? AND fin IS NULL",id)>0))throw new IllegalArgumentException("Finaliza primero las asignaciones y tutorías.");
        }
        dao.update(c,"UPDATE usuarios SET activo=?,auth_version=auth_version+1 WHERE id=?",active,n(p,"id_usuario"));return id;
    }
    private void student(Connection c,int id)throws SQLException{dao.one(c,"SELECT e.id FROM estudiantes e JOIN usuarios u ON u.id=e.id_usuario WHERE e.id=? AND u.activo=1 FOR UPDATE OF e",id);}
    private Map<String,Object> section(Connection c,int id)throws SQLException{return dao.one(c,"SELECT s.*,a.capacidad capacidad_aula FROM secciones s JOIN aulas a ON a.id=s.id_aula JOIN grados g ON g.id=s.id_grado WHERE s.id=? AND s.activo=1 AND a.activo=1 AND g.activo=1 FOR UPDATE OF s",id);}
    private void guardian(Connection c,int student,int guardian)throws SQLException{dao.one(c,"SELECT id_apoderado FROM estudiante_apoderado WHERE id_estudiante=? AND id_apoderado=? AND activo=1",student,guardian);}
    private int ocupados(Connection c,int sec)throws SQLException{return count(c,"SELECT COUNT(*) n FROM historial_secciones h JOIN matriculas m ON m.id=h.id_matricula WHERE h.id_seccion=? AND h.fin IS NULL AND m.estado='ACTIVA'",sec);}
    private Integer cupo(Connection c,int actor,int student,Map<String,Object> s,Map<String,String> v)throws SQLException{
        int used=ocupados(c,n(s,"id"));int physical=n(s,"capacidad_aula");if(operaciones(c)){Map<String,Object> r=dao.one(c,"SELECT MIN(a.capacidad) limite FROM horarios_clase h JOIN aulas a ON a.id=h.id_aula JOIN asignaciones_docentes ad ON ad.id=h.id_asignacion JOIN ofertas_academicas o ON o.id=ad.id_oferta WHERE o.id_seccion=? AND h.activo=1",n(s,"id"));if(r.get("limite")!=null)physical=Math.min(physical,n(r,"limite"));}if(used>=physical)throw new IllegalArgumentException("No hay capacidad física en el aula: no se autoriza excederla.");
        if(used<n(s,"capacidad"))return null;
        if(!yes(v,"autorizar_sobrecupo"))throw new IllegalArgumentException("Sin vacantes. Se necesita autorización expresa y motivo del Director.");
        return dao.insert(c,"INSERT INTO autorizaciones_cupo(id_estudiante,id_seccion,id_director,motivo) VALUES(?,?,?,?)",student,n(s,"id"),actor,motivo(v));
    }
    private void congelada(Connection c,int section)throws SQLException{
        if(operaciones(c)&&count(c,"SELECT COUNT(*) n FROM actas ac JOIN ofertas_academicas o ON o.id=ac.id_oferta JOIN trimestres t ON t.id=ac.id_trimestre WHERE o.id_seccion=? AND (ac.estado='SOLICITADO' OR ac.estado='CERRADO' AND t.fin>=CURRENT_DATE)",section)>0)throw new IllegalArgumentException("La sección tiene cierres pendientes o resultados cerrados del periodo vigente. Resuelve o retira la solicitud antes de cambiar su matrícula.");
    }
    private boolean operaciones(Connection c)throws SQLException{return count(c,"SELECT COUNT(*) n FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name='configuracion_operativa'")>0;}
    private String cambios(String op,Map<String,String> v){
        StringBuilder json=new StringBuilder("{\"operacion\":\"").append(op).append("\"");
        for(String key:Arrays.asList("id","id_anio","id_grado","id_aula","id_estudiante","id_apoderado","id_seccion","id_matricula","id_curso","id_docente","id_oferta","principal_anterior","capacidad","activo","autorizar_sobrecupo","reemplazar")){
            String value=v.get(key);if(value!=null && value.matches("[0-9]{1,10}"))json.append(",\"").append(key).append("\":").append(value);
        }return json.append('}').toString();
    }
    private int count(Connection c,String sql,Object... args)throws SQLException{return ((Number)dao.one(c,sql,args).get("n")).intValue();}
    private int n(Map<String,Object> m,String key){return ((Number)m.get(key)).intValue();}
    private int id(Map<String,String> v,String k){return num(v,k,1,Integer.MAX_VALUE);}
    private int optional(Map<String,String> v,String k){String s=v.get(k);return s==null||s.trim().isEmpty()?0:num(v,k,1,Integer.MAX_VALUE);}
    private int num(Map<String,String> v,String k,int min,int max){try{int n=Integer.parseInt(v.get(k));if(n>=min&&n<=max)return n;}catch(Exception e){ }throw new IllegalArgumentException("Revisa el campo "+k+".");}
    private String text(Map<String,String> v,String k,int max){String s=v.getOrDefault(k,"").trim();if(s.isEmpty()||s.length()>max||s.chars().anyMatch(Character::isISOControl))throw new IllegalArgumentException("Revisa el campo "+k+".");return s;}
    private boolean yes(Map<String,String> v,String k){return "1".equals(v.get(k))||"on".equals(v.get(k));}
    private LocalDate date(Map<String,String> v,String k){try{return LocalDate.parse(v.get(k));}catch(Exception e){throw new IllegalArgumentException("Revisa la fecha "+k+".");}}
    private String motivo(Map<String,String> v){String s=text(v,"motivo",500);if(s.length()<10)throw new IllegalArgumentException("Explica el motivo con al menos 10 caracteres.");return s;}
    private BigDecimal hours(Map<String,String> v){try{BigDecimal h=new BigDecimal(v.get("horas_semanales"));if(h.scale()<=1&&h.signum()>0&&h.compareTo(new BigDecimal("40"))<=0)return h;}catch(Exception e){ }throw new IllegalArgumentException("Horas semanales: mayor que cero, hasta 40 y un decimal.");}
}
