package Institucional;
import java.util.*;import java.time.*;

/** Modelo común de pantalla/CSV/PDF/impresión; no contiene credenciales. */
public final class Reporte{
 private final String codigo,titulo;private final List<String> columnas;private final List<List<Object>> filas=new ArrayList<>();private final Map<String,String> filtros;private final Map<String,Object> institucion;private final String generado;private boolean provisional;
 public Reporte(String codigo,String titulo,List<String> columnas,Map<String,String> filtros,Map<String,Object> institucion){this.codigo=codigo;this.titulo=titulo;this.columnas=new ArrayList<>(columnas);this.filtros=filtros;this.institucion=institucion;generado=ZonedDateTime.now(ZoneId.of("America/Lima")).toLocalDateTime().withNano(0).toString().replace('T',' ');}
 public void fila(Object... values){List<Object> row=new ArrayList<>();for(Object value:values)row.add(value instanceof Boolean?((Boolean)value?"Sí":"No"):value);filas.add(row);}public void provisional(boolean p){provisional=p;}
 public String getCodigo(){return codigo;}public String getTitulo(){return titulo;}public List<String> getColumnas(){return columnas;}public List<List<Object>> getFilas(){return filas;}public Map<String,String> getFiltros(){return filtros;}public Map<String,Object> getInstitucion(){return institucion;}public String getGenerado(){return generado;}public int getTotal(){return filas.size();}public boolean isProvisional(){return provisional;}
}
