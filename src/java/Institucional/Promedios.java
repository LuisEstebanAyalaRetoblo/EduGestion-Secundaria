package Institucional;

import java.math.*;import java.util.*;

/** Motor compartido por cálculo oficial y simulador; nunca utiliza double. */
public final class Promedios{
    public static final BigDecimal MINIMA=new BigDecimal("12");
    private Promedios(){ }
    public static BigDecimal visible(BigDecimal n){return n.setScale(2,RoundingMode.HALF_UP);}
    public static int oficial(BigDecimal n){return visible(n).setScale(0,RoundingMode.HALF_UP).intValueExact();}
    public static final class Item{
        public final String categoria;public final BigDecimal nota;
        public Item(String categoria,BigDecimal nota){this.categoria=categoria;this.nota=nota;}
    }
    public static BigDecimal calcular(Map<String,BigDecimal> pesos,List<Item> items){
        BigDecimal total=BigDecimal.ZERO;
        for(Map.Entry<String,BigDecimal> w:pesos.entrySet()){
            int count=0;BigDecimal sum=BigDecimal.ZERO;
            for(Item i:items)if(w.getKey().equals(i.categoria)){count++;if(i.nota!=null)sum=sum.add(i.nota);}
            if(count>0)total=total.add(sum.divide(BigDecimal.valueOf(count),18,RoundingMode.HALF_UP).multiply(w.getValue()).movePointLeft(2));
        }return total.setScale(16,RoundingMode.HALF_UP);
    }
    public static BigDecimal porcentajeAsistencia(int presentes,int tardanzas,int ausentes){int denominator=presentes+tardanzas+ausentes;return denominator==0?null:BigDecimal.valueOf((presentes+tardanzas)*100L).divide(BigDecimal.valueOf(denominator),2,RoundingMode.HALF_UP);}
    public static BigDecimal anual(List<Integer> notas){return anual(notas,Arrays.asList(BigDecimal.ONE,BigDecimal.ONE,BigDecimal.ONE));}
    /** Punto de extensión para ponderaciones trimestrales futuras; no existe configuración pública en esta fase. */
    public static BigDecimal anual(List<Integer> notas,List<BigDecimal> pesos){
        if(notas.size()!=3||pesos.size()!=3)throw new IllegalArgumentException("Se requieren tres cierres oficiales.");BigDecimal sum=BigDecimal.ZERO,total=BigDecimal.ZERO;
        for(int i=0;i<3;i++){if(pesos.get(i).signum()<0)throw new IllegalArgumentException("Ponderación no válida.");sum=sum.add(BigDecimal.valueOf(notas.get(i)).multiply(pesos.get(i)));total=total.add(pesos.get(i));}
        if(total.signum()==0)throw new IllegalArgumentException("Ponderaciones no válidas.");return visible(sum.divide(total,18,RoundingMode.HALF_UP));
    }
    public static int recuperar(String policy,int original,BigDecimal nota){
        if("A".equals(policy))return oficial(nota);
        if("B".equals(policy))return oficial(BigDecimal.valueOf(original).add(nota).divide(new BigDecimal("2")));
        if("C".equals(policy))return oficial(nota)>=12?12:original;
        throw new IllegalArgumentException("Configura una política institucional.");
    }
    public static Map<String,Object> simulacion(Map<String,BigDecimal> pesos,List<Item> actual,List<Item> hipotetica){
        BigDecimal max=BigDecimal.ZERO,known=calcular(pesos,actual),coefficient=BigDecimal.ZERO;
        List<Item> maximum=new ArrayList<>();
        for(Item i:actual){maximum.add(new Item(i.categoria,i.nota==null?new BigDecimal("20"):i.nota));if(i.nota==null){long count=actual.stream().filter(x->x.categoria.equals(i.categoria)).count();coefficient=coefficient.add(pesos.get(i.categoria).divide(BigDecimal.valueOf(count*100),18,RoundingMode.HALF_UP));}}
        max=calcular(pesos,maximum);Map<String,Object> r=new LinkedHashMap<>();r.put("actual",visible(known));r.put("simulado",visible(calcular(pesos,hipotetica)));r.put("maximo",visible(max));r.put("posible",oficial(max)>=12);
        // 11.495 es el umbral exacto derivado del doble HALF_UP exigido (2 decimales -> entero).
        BigDecimal target=MINIMA.subtract(new BigDecimal("0.505"));
        if(coefficient.signum()==0)r.put("necesaria",oficial(known)>=12?"Ya alcanza la aprobación":"No hay pendientes simulables");
        else{BigDecimal needed=target.subtract(known).max(BigDecimal.ZERO).divide(coefficient,18,RoundingMode.HALF_UP);BigDecimal candidate=visible(needed);if(known.add(candidate.multiply(coefficient)).compareTo(target)<0)candidate=candidate.add(new BigDecimal("0.01"));r.put("necesaria",candidate);}
        return r;
    }
}
