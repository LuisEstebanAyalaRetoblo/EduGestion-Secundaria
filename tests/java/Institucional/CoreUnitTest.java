package Institucional;

import java.util.*;

/** Pruebas de derivación y validación, sin servicios ni credenciales fijas. */
public final class CoreUnitTest {
    private CoreUnitTest(){ }
    public static void main(String[] args){
        String password=Passwords.temporal();String a=Passwords.hash(password.toCharArray()),b=Passwords.hash(password.toCharArray());
        check(!a.equals(b),"Sal distinta para la misma contraseña");
        check(Passwords.verify(password.toCharArray(),a),"Verificación correcta");
        check(!Passwords.verify(Passwords.temporal().toCharArray(),a),"Contraseña incorrecta rechazada");
        check(!a.contains(password),"Hash sin secreto en claro");
        check(!Passwords.verify(password.toCharArray(),"sha256$no-admitido"),"Algoritmo legado no admitido");
        Map<String,String> m=persona();PersonaInput input=new PersonaInput(m,false);
        check("00000001".equals(input.numero),"DNI conserva ceros iniciales");
        m.put("numero","123");reject(()->new PersonaInput(m,false));
        m.put("numero","00000001");m.put("correo","invalido");reject(()->new PersonaInput(m,false));
        m.put("correo","");m.put("nacimiento","2999-01-01");reject(()->new PersonaInput(m,false));
        reject(()->Passwords.validate("corta"));
        Map<String,String> passport=persona();passport.put("tipo","PASAPORTE");passport.put("numero","PRUEBA123");passport.put("pais","ZZ");new PersonaInput(passport,false);
        PrivilegiosSetup expanded=new PrivilegiosSetup();
        expanded.add("GRANT SELECT, INSERT, UPDATE, CREATE, REFERENCES, CREATE USER ON *.* TO `test`@`localhost` WITH GRANT OPTION");
        check(expanded.has("CREATE USER",null) && expanded.has("CREATE",null) && expanded.canGrant("UPDATE","usuarios"),"Permisos enumerados de MySQL 8 reconocidos");
        PrivilegiosSetup restricted=new PrivilegiosSetup();
        restricted.add("GRANT SELECT, INSERT, UPDATE, CREATE ON `educagestion`.* TO `test`@`localhost`");
        check(restricted.has("CREATE",null) && !restricted.has("CREATE USER",null) && !restricted.canGrant("SELECT","roles"),"CREATE de base no implica CREATE USER ni GRANT OPTION");
        restricted.add("REVOKE SELECT ON `educagestion`.* FROM `test`@`localhost`");
        check(restricted.requiresReview,"Revocación parcial requiere revisión conservadora");
        System.out.println("OK: PBKDF2, sal aleatoria, verificación, formatos, ceros iniciales y validaciones negativas.");
    }
    static Map<String,String> persona(){Map<String,String> m=new HashMap<>();m.put("nombres","Prueba ficticia");m.put("apellidos","Integración");m.put("tipo","DNI");m.put("numero","00000001");m.put("nacimiento","2012-01-01");return m;}
    private static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    private static void reject(Runnable action){try{action.run();throw new AssertionError("Se esperaba rechazo");}catch(IllegalArgumentException expected){ }}
}
