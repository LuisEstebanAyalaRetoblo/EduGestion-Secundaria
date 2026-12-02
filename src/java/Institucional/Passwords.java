package Institucional;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Derivación PBKDF2-HMAC-SHA256 con sal independiente, sin registrar secretos. */
public final class Passwords {
    public static final int ITERATIONS = 600000;
    private static final SecureRandom RANDOM = new SecureRandom();
    private Passwords() { }
    /** @return secreto aleatorio de 192 bits; debe mostrarse solo una vez. */
    public static String temporal() { byte[] b=new byte[24]; RANDOM.nextBytes(b); return Base64.getUrlEncoder().withoutPadding().encodeToString(b); }
    /** @param secret contraseña en memoria; @return representación autocontenida, nunca texto plano. */
    public static String hash(char[] secret) {
        byte[] salt=new byte[16]; RANDOM.nextBytes(salt);
        byte[] key=derive(secret,salt,ITERATIONS);
        return "pbkdf2_sha256$"+ITERATIONS+"$"+Base64.getEncoder().encodeToString(salt)+"$"+Base64.getEncoder().encodeToString(key);
    }
    /** Verifica el hash con comparación de tiempo constante y parámetros acotados. */
    public static boolean verify(char[] secret,String encoded) {
        try {
            String[] p=encoded.split("\\$"); if(p.length!=4 || !"pbkdf2_sha256".equals(p[0])) return false;
            int cost=Integer.parseInt(p[1]); if(cost<ITERATIONS || cost>2000000) return false;
            byte[] salt=Base64.getDecoder().decode(p[2]), expected=Base64.getDecoder().decode(p[3]);
            if(salt.length!=16 || expected.length!=32) return false;
            return MessageDigest.isEqual(expected,derive(secret,salt,cost));
        } catch(IllegalArgumentException e) { return false; }
    }
    private static byte[] derive(char[] value,byte[] salt,int cost) {
        PBEKeySpec spec=new PBEKeySpec(value,salt,cost,256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch(GeneralSecurityException e) { throw new IllegalStateException("PBKDF2 no disponible en este JDK.",e); }
        finally { spec.clearPassword(); }
    }
    /** Exige una frase de 12 a 128 caracteres, sin truncamiento silencioso. */
    public static void validate(String password) {
        if(password==null || password.length()<12 || password.length()>128 || password.trim().length()<12)
            throw new IllegalArgumentException("La nueva contraseña debe tener entre 12 y 128 caracteres.");
    }
}
