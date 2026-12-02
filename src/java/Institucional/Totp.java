package Institucional;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** RFC 6238: secreto de 160 bits, SHA-1, seis dígitos y paso de 30 segundos. */
final class Totp {
 private static final String ALPHABET="ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
 static String secret(){byte[] bytes=new byte[20];new SecureRandom().nextBytes(bytes);StringBuilder out=new StringBuilder();int buffer=0,bits=0;for(byte b:bytes){buffer=(buffer<<8)|(b&255);bits+=8;while(bits>=5){bits-=5;out.append(ALPHABET.charAt((buffer>>bits)&31));}}return out.toString();}
 static byte[] decode(String s){if(s==null||!s.matches("[A-Z2-7]{32}"))throw new IllegalArgumentException("Factor no válido.");byte[] out=new byte[20];int buffer=0,bits=0,index=0;for(char c:s.toCharArray()){buffer=(buffer<<5)|ALPHABET.indexOf(c);bits+=5;if(bits>=8){bits-=8;out[index++]=(byte)(buffer>>bits);}}return out;}
 static String code(String secret,long step){try{Mac mac=Mac.getInstance("HmacSHA1");mac.init(new SecretKeySpec(decode(secret),"HmacSHA1"));byte[] h=mac.doFinal(ByteBuffer.allocate(8).putLong(step).array());int offset=h[h.length-1]&15;int n=((h[offset]&127)<<24)|((h[offset+1]&255)<<16)|((h[offset+2]&255)<<8)|(h[offset+3]&255);return String.format(java.util.Locale.ROOT,"%06d",n%1000000);}catch(GeneralSecurityException e){throw new IllegalStateException("Factor no disponible.");}}
 static long match(String secret,String code,long now,long last){if(code==null||!code.matches("[0-9]{6}"))return -1;long current=now/30000;for(long step=current-1;step<=current+1;step++)if(step>last&&MessageDigest.isEqual(code(secret,step).getBytes(StandardCharsets.US_ASCII),code.getBytes(StandardCharsets.US_ASCII)))return step;return -1;}
 static String digest(String code){try{byte[] h=MessageDigest.getInstance("SHA-256").digest(code.getBytes(StandardCharsets.UTF_8));StringBuilder s=new StringBuilder();for(byte b:h)s.append(String.format("%02x",b&255));return s.toString();}catch(GeneralSecurityException e){throw new IllegalStateException();}}
 static boolean equal(String a,String b){return a!=null&&b!=null&&MessageDigest.isEqual(a.getBytes(StandardCharsets.US_ASCII),b.getBytes(StandardCharsets.US_ASCII));}
}
