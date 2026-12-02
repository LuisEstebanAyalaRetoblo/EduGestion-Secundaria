package Institucional;
import java.util.*;import java.text.Collator;
/** Catálogo ISO del JDK; los tres tipos corresponden al CHECK existente. */
public final class Documentos {
 private Documentos(){}
 private static final Map<String,String> PAISES;
 static{Locale es=new Locale("es","PE");List<String> codes=new ArrayList<>(Arrays.asList(Locale.getISOCountries()));Collator collator=Collator.getInstance(es);codes.sort((a,b)->collator.compare(new Locale("",a).getDisplayCountry(es),new Locale("",b).getDisplayCountry(es)));Map<String,String> out=new LinkedHashMap<>();for(String c:codes)out.put(c,new Locale("",c).getDisplayCountry(es));PAISES=Collections.unmodifiableMap(out);}
 public static Map<String,String> paises(){return PAISES;}
 static String pais(String tipo,String value){String p=value==null?"":value.trim().toUpperCase(Locale.ROOT);if("DNI".equals(tipo))return "PE";if(!PAISES.containsKey(p))throw new ValidacionCampo("pais","Selecciona un país emisor válido.");if("CE".equals(tipo)&&!"PE".equals(p))throw new ValidacionCampo("pais","El carné de extranjería admitido por el sistema es emitido en Perú.");return p;}
}
