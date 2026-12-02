package Institucional;
import java.math.*;import java.util.*;
public final class PromediosTest{
 static void eq(Object a,Object b){if(!a.equals(b))throw new AssertionError("Resultado numérico distinto");}
 public static void main(String[] args){
  String[] inputs={"11.494","11.495","11.49","11.50","15.49","15.50"};int[] expected={11,12,11,12,15,16};for(int i=0;i<inputs.length;i++)eq(Promedios.oficial(new BigDecimal(inputs[i])),expected[i]);
  Map<String,BigDecimal> weights=new LinkedHashMap<>();weights.put("TAREAS",new BigDecimal("30"));weights.put("PRACTICAS",new BigDecimal("30"));weights.put("EXAMENES",new BigDecimal("40"));
  List<Promedios.Item> list=Arrays.asList(new Promedios.Item("TAREAS",new BigDecimal("20")),new Promedios.Item("TAREAS",null),new Promedios.Item("PRACTICAS",BigDecimal.ZERO),new Promedios.Item("EXAMENES",new BigDecimal("20")));
  eq(Promedios.visible(Promedios.calcular(weights,list)),new BigDecimal("11.00"));
  eq(Promedios.anual(Arrays.asList(11,12,12)),new BigDecimal("11.67"));
  eq(Promedios.recuperar("A",10,new BigDecimal("14")),14);eq(Promedios.recuperar("B",10,new BigDecimal("14")),12);eq(Promedios.recuperar("C",10,new BigDecimal("14")),12);eq(Promedios.recuperar("C",10,new BigDecimal("9")),10);
  System.out.println("OK: redondeo doble HALF_UP, pesos, pendiente distinto de cero, anual y tres políticas de recuperación.");
 }
}
