package Institucional;
/** Mensaje seguro asociado a un campo; nunca contiene su valor. */
public class ValidacionCampo extends IllegalArgumentException {
 private final String campo;
 public ValidacionCampo(String campo,String mensaje){super(mensaje);this.campo=campo;}
 public String getCampo(){return campo;}
}
