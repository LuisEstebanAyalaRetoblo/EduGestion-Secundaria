package Institucional;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;

/** Datos normalizados del formulario; no incluye credenciales de acceso. */
public final class PersonaInput {
    final String nombres,apellidos,tipo,numero,pais,correo,telefono,direccion,especialidad;
    final LocalDate nacimiento;
    /** Valida formatos estructurales; no consulta padrones ni acredita identidad documental. */
    public PersonaInput(Map<String,String> m,boolean docente) { this(m,docente,!docente); }
    /** Variante para apoderados: nacimiento opcional, sin cambiar validación de estudiantes. */
    public PersonaInput(Map<String,String> m,boolean docente,boolean nacimientoObligatorio) {
        nombres=text(m,"nombres",100,true);apellidos=text(m,"apellidos",100,true);
        tipo=text(m,"tipo",12,true);numero=text(m,"numero",30,true).toUpperCase(Locale.ROOT);
        pais="PASAPORTE".equals(tipo)?text(m,"pais",2,true).toUpperCase(Locale.ROOT):"PE";
        if(!pais.matches("[A-Z]{2}")) throw new IllegalArgumentException("Indica el país emisor con dos letras.");
        if("DNI".equals(tipo)) { if(!numero.matches("[0-9]{8}")) throw new IllegalArgumentException("El DNI debe conservar ocho dígitos."); }
        else if("CE".equals(tipo)) { if(!numero.matches("[A-Z0-9]{6,12}")) throw new IllegalArgumentException("El carné debe tener entre 6 y 12 caracteres alfanuméricos."); }
        else if("PASAPORTE".equals(tipo)) { if(!numero.matches("[A-Z0-9]{6,20}")) throw new IllegalArgumentException("El pasaporte debe tener entre 6 y 20 caracteres alfanuméricos."); }
        else throw new IllegalArgumentException("Tipo de documento no permitido.");
        correo=text(m,"correo",254,docente);telefono=text(m,"telefono",25,docente);
        if(!correo.isEmpty() && !correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException("El correo no tiene un formato válido.");
        if(!telefono.isEmpty() && !telefono.matches("[+0-9() .-]{6,25}")) throw new IllegalArgumentException("El teléfono no tiene un formato válido.");
        direccion=text(m,"direccion",255,false);especialidad=text(m,"especialidad",150,docente);
        String fecha=text(m,"nacimiento",10,nacimientoObligatorio);
        try { nacimiento=fecha.isEmpty()?null:LocalDate.parse(fecha); }
        catch(java.time.DateTimeException e) { throw new IllegalArgumentException("La fecha de nacimiento no es válida."); }
        if(nacimiento!=null && (nacimiento.isAfter(LocalDate.now()) || nacimiento.isBefore(LocalDate.of(1900,1,1)))) throw new IllegalArgumentException("Revisa la fecha de nacimiento.");
    }
    private String text(Map<String,String> m,String name,int max,boolean required) {
        String v=m.get(name);v=v==null?"":v.trim();
        if(v.length()>max || (required && v.isEmpty()) || v.chars().anyMatch(c->Character.isISOControl(c))) throw new IllegalArgumentException("Revisa el campo "+name+".");
        return v;
    }
}
