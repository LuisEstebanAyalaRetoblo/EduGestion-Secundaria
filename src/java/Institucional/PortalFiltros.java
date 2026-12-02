package Institucional;
import java.util.*;import java.time.*;

/** Filtros tipados de POST, nunca concatenados como SQL o publicados en URL. */
public final class PortalFiltros{
 private final Map<String,Integer> ids=new LinkedHashMap<>();public final LocalDate desde,hasta;
 public PortalFiltros(Map<String,String> values){
  for(String k:Arrays.asList("anio","trimestre","grado","seccion","curso","docente","estudiante")){
   String v=values.get(k);int id=0;try{if(v!=null&&!v.isEmpty())id=Integer.parseInt(v);}catch(Exception e){throw new IllegalArgumentException("Filtro no válido: "+k);}
   if(id<0||("grado".equals(k)&&id>5))throw new IllegalArgumentException("Filtro no válido: "+k);ids.put(k,id);
  }desde=parse(values.get("desde"));hasta=parse(values.get("hasta"));if(desde!=null&&hasta!=null&&desde.isAfter(hasta))throw new IllegalArgumentException("El rango de fechas está invertido.");
 }
 private LocalDate parse(String s){try{return s==null||s.isEmpty()?null:LocalDate.parse(s);}catch(Exception e){throw new IllegalArgumentException("Fecha de filtro no válida.");}}
 public int id(String key){return ids.get(key);}
 public boolean acepta(Map<String,Object> row){
  for(Map.Entry<String,Integer> f:ids.entrySet())if(f.getValue()>0){Object actual=row.get("id_"+f.getKey());if(!(actual instanceof Number)||((Number)actual).intValue()!=f.getValue())return false;}
  Object raw=row.get("fecha");if(desde!=null||hasta!=null){if(raw==null)return false;LocalDate date;try{date=LocalDate.parse(raw.toString().substring(0,10));}catch(Exception e){return false;}if(desde!=null&&date.isBefore(desde)||hasta!=null&&date.isAfter(hasta))return false;}
  return true;
 }
 /** Solo se aplican filtros pertinentes declarados por el reporte. */
 public PortalFiltros pertinentes(String allowed){Map<String,String> subset=new HashMap<>();List<String> names=Arrays.asList(allowed.split(","));for(Map.Entry<String,Integer> f:ids.entrySet())if(names.contains(f.getKey()))subset.put(f.getKey(),String.valueOf(f.getValue()));if(names.contains("fechas")){subset.put("desde",desde==null?"":desde.toString());subset.put("hasta",hasta==null?"":hasta.toString());}return new PortalFiltros(subset);}
 public Map<String,String> descripcion(){Map<String,String> r=new LinkedHashMap<>();for(Map.Entry<String,Integer> e:ids.entrySet())if(e.getValue()>0)r.put(e.getKey(),"ID "+e.getValue());if(desde!=null)r.put("desde",desde.toString());if(hasta!=null)r.put("hasta",hasta.toString());if(r.isEmpty())r.put("alcance","Todos los registros autorizados");return r;}
}
