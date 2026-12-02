package Institucional;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.security.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;

/** Factores cifrados fuera del WAR. Mutex de proceso y bloqueo de archivo: evita replay concurrente. */
final class MfaStore {
 private static final Object MUTEX=new Object();
 private final Path root;
 MfaStore(){this(Paths.get(System.getProperty("user.home"),".config","edugestion","mfa"));}
 MfaStore(Path root){this.root=root;}
 interface Audit {void record(String action)throws Exception;}
 private interface Work<T>{T run(Properties p)throws Exception;}
 private static final Set<PosixFilePermission> DIR=PosixFilePermissions.fromString("rwx------"),FILE=PosixFilePermissions.fromString("rw-------");
 private void secure(Path p,Set<PosixFilePermission> mode)throws IOException{if(Files.isSymbolicLink(p)||!Files.getPosixFilePermissions(p,LinkOption.NOFOLLOW_LINKS).equals(mode)||!Files.getOwner(p,LinkOption.NOFOLLOW_LINKS).getName().equals(System.getProperty("user.name")))throw new IOException("Almacén MFA no disponible.");}
 private byte[] key()throws IOException{Path p=root.resolve("master.key");if(!Files.exists(p,LinkOption.NOFOLLOW_LINKS)){try(DirectoryStream<Path> factors=Files.newDirectoryStream(root,"*.enc")){if(factors.iterator().hasNext())throw new IOException("Falta la clave MFA; no se genera otra sobre factores existentes.");}byte[] k=new byte[16];new SecureRandom().nextBytes(k);Files.createFile(p,PosixFilePermissions.asFileAttribute(FILE));Files.write(p,k);}secure(p,FILE);byte[] k=Files.readAllBytes(p);if(k.length!=16)throw new IOException("Almacén MFA no disponible.");return k;}
 private Path factor(int id){if(id<=0)throw new IllegalArgumentException();return root.resolve(id+".enc");}
 private Properties read(int id)throws Exception{Properties p=new Properties();Path f=factor(id);if(!Files.exists(f,LinkOption.NOFOLLOW_LINKS))return p;secure(f,FILE);byte[] raw=Files.readAllBytes(f);if(raw.length<29||raw.length>8192)throw new IOException("Almacén MFA no disponible.");Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,new SecretKeySpec(key(),"AES"),new GCMParameterSpec(128,Arrays.copyOf(raw,12)));c.updateAAD(Integer.toString(id).getBytes(java.nio.charset.StandardCharsets.US_ASCII));p.load(new ByteArrayInputStream(c.doFinal(Arrays.copyOfRange(raw,12,raw.length))));return p;}
 private void write(int id,Properties p)throws Exception{byte[] nonce=new byte[12];new SecureRandom().nextBytes(nonce);Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(key(),"AES"),new GCMParameterSpec(128,nonce));c.updateAAD(Integer.toString(id).getBytes(java.nio.charset.StandardCharsets.US_ASCII));ByteArrayOutputStream out=new ByteArrayOutputStream();p.store(out,null);byte[] body=c.doFinal(out.toByteArray());Path temp=Files.createTempFile(root,"factor-",".tmp",PosixFilePermissions.asFileAttribute(FILE));try{Files.write(temp,ByteBuffer.allocate(nonce.length+body.length).put(nonce).put(body).array());try(FileChannel fc=FileChannel.open(temp,StandardOpenOption.WRITE)){fc.force(true);}Files.move(temp,factor(id),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(temp);}}
 private <T>T locked(int id,Work<T> work)throws Exception{synchronized(MUTEX){if(!Files.exists(root,LinkOption.NOFOLLOW_LINKS))Files.createDirectory(root,PosixFilePermissions.asFileAttribute(DIR));secure(root,DIR);Path lock=root.resolve("store.lock");if(!Files.exists(lock,LinkOption.NOFOLLOW_LINKS))Files.createFile(lock,PosixFilePermissions.asFileAttribute(FILE));secure(lock,FILE);try(FileChannel channel=FileChannel.open(lock,StandardOpenOption.WRITE);FileLock held=channel.lock()){return work.run(read(id));}}}
 String stamp(int id)throws Exception{return locked(id,p->p.getProperty("secret")==null?null:p.getProperty("revision"));}
 void enroll(int id,String secret,String recovery,String code,long now,Audit audit)throws Exception{locked(id,p->{if(p.getProperty("secret")!=null)throw new IllegalArgumentException("El factor ya está configurado. Usa recuperación local para sustituirlo.");long step=Totp.match(secret,code,now,-1);if(step<0)throw new IllegalArgumentException("Código no válido o vencido.");p.clear();p.setProperty("secret",secret);p.setProperty("recovery",Totp.digest(recovery));p.setProperty("revision",UUID.randomUUID().toString());p.setProperty("last",Long.toString(step));audit.record("MFA_ENROLAMIENTO");write(id,p);return null;});}
 String verify(int id,String code,long now,Audit audit)throws Exception{return locked(id,p->{if(p.getProperty("secret")==null)throw new IllegalArgumentException("Configura el factor desde el acceso local.");boolean blocked=Long.parseLong(p.getProperty("blocked","0"))>now;long step=blocked?-1:Totp.match(p.getProperty("secret"),code,now,Long.parseLong(p.getProperty("last","-1")));if(step<0){failure(id,p,now,blocked,audit);return null;}p.setProperty("last",Long.toString(step));p.setProperty("failures","0");p.setProperty("blocked","0");audit.record("MFA_VERIFICADO");write(id,p);return p.getProperty("revision");});}
 void recover(int id,String recovery,long now,Audit audit)throws Exception{Boolean ok=locked(id,p->{boolean blocked=Long.parseLong(p.getProperty("blocked","0"))>now;if(blocked||recovery==null||!Totp.equal(p.getProperty("recovery"),Totp.digest(recovery))){failure(id,p,now,blocked,audit);return false;}p.clear();p.setProperty("revision",UUID.randomUUID().toString());audit.record("MFA_RECUPERACION_LOCAL");write(id,p);return true;});if(!ok)throw new IllegalArgumentException("Recuperación no válida o temporalmente bloqueada.");}
 private void failure(int id,Properties p,long now,boolean blocked,Audit audit)throws Exception{if(!blocked){int n=Long.parseLong(p.getProperty("blocked","0"))>0?1:Integer.parseInt(p.getProperty("failures","0"))+1;p.setProperty("failures",Integer.toString(n));p.setProperty("blocked",n>=5?Long.toString(now+900000):"0");}audit.record("MFA_RECHAZADO");write(id,p);}
}
