package Institucional;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

/** RFC público y almacén temporal: ninguna cuenta, contraseña o base real se modifica. */
public class MfaTest {
 private static int checks;
 private static void ok(boolean value){checks++;if(!value)throw new AssertionError("Comprobación MFA "+checks);}
 public static void main(String[] args)throws Exception{
  String rfc="GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ";
  long[] times={59,1111111109,1111111111,1234567890,2000000000,20000000000L};String[] expected={"287082","081804","050471","005924","279037","353130"};
  for(int i=0;i<times.length;i++)ok(Totp.code(rfc,times[i]/30).equals(expected[i]));
  long now=1800000000000L,step=now/30000;
  ok(Totp.match(rfc,Totp.code(rfc,step),now,-1)==step);
  ok(Totp.match(rfc,Totp.code(rfc,step-1),now,-1)==step-1);
  ok(Totp.match(rfc,Totp.code(rfc,step+1),now,-1)==step+1);
  ok(Totp.match(rfc,Totp.code(rfc,step-2),now,-1)<0);
  ok(Totp.match(rfc,Totp.code(rfc,step),now,step)<0);
  ok(Totp.match(rfc,"12345",now,-1)<0);
  Path base=Files.createTempDirectory("edugestion-mfa-test-");Path root=base.resolve("private");MfaStore store=new MfaStore(root);List<String> audit=new ArrayList<>();MfaStore.Audit record=audit::add;
  try{
   ok(store.stamp(1)==null);
   store.enroll(1,rfc,"recovery-public-test",Totp.code(rfc,step),now,record);String stamp=store.stamp(1);ok(stamp!=null);
   byte[] encrypted=Files.readAllBytes(root.resolve("1.enc"));ok(!new String(encrypted,java.nio.charset.StandardCharsets.ISO_8859_1).contains(rfc));
   ok(Files.getPosixFilePermissions(root.resolve("master.key")).equals(java.nio.file.attribute.PosixFilePermissions.fromString("rw-------")));
   ok(store.verify(1,Totp.code(rfc,step),now,record)==null);
   ok(stamp.equals(store.verify(1,Totp.code(rfc,step+1),now+30000,record)));
   ExecutorService pool=Executors.newFixedThreadPool(2);try{List<Callable<String>> jobs=Arrays.asList(()->store.verify(1,Totp.code(rfc,step+2),now+60000,a->{}),()->store.verify(1,Totp.code(rfc,step+2),now+60000,a->{}));int accepted=0;for(Future<String> f:pool.invokeAll(jobs))if(f.get()!=null)accepted++;ok(accepted==1);}finally{pool.shutdownNow();}
   for(int i=0;i<5;i++)ok(store.verify(1,"invalid",now+90000,record)==null);
   ok(store.verify(1,Totp.code(rfc,step+3),now+90000,record)==null);
   ok(stamp.equals(store.verify(1,Totp.code(rfc,(now+1000000)/30000),now+1000000,record)));
   store.recover(1,"recovery-public-test",now+1030000,record);ok(store.stamp(1)==null);
   try{store.recover(1,"recovery-public-test",now+1060000,record);throw new AssertionError();}catch(IllegalArgumentException good){checks++;}
   store.enroll(1,rfc,"new-recovery-public-test",Totp.code(rfc,(now+1090000)/30000),now+1090000,record);ok(!stamp.equals(store.stamp(1)));
   try{store.enroll(1,rfc,"another",Totp.code(rfc,step),now,record);throw new AssertionError();}catch(IllegalArgumentException good){checks++;}
   try{store.enroll(2,rfc,"test",Totp.code(rfc,step),now,a->{throw new java.io.IOException();});throw new AssertionError();}catch(java.io.IOException good){ok(store.stamp(2)==null);}
   // GCM enlaza el archivo al id: copiarlo a otra cuenta no transfiere el factor.
   Files.copy(root.resolve("1.enc"),root.resolve("3.enc"));try{store.stamp(3);throw new AssertionError();}catch(javax.crypto.AEADBadTagException good){checks++;}Files.delete(root.resolve("3.enc"));
   Cuenta pending=new Cuenta(1,"admin01","IT",false,4),revoked=new Cuenta(1,"admin01","IT",false,5),other=new Cuenta(2,"admin02","IT",false,4);
   ok(MfaSession.pendingValid(pending,pending,now+1,now));ok(!MfaSession.pendingValid(pending,pending,now,now));ok(!MfaSession.pendingValid(pending,revoked,now+1,now));ok(!MfaSession.pendingValid(pending,other,now+1,now));ok(!MfaSession.pendingValid(pending,null,now+1,now));
   ok(!MfaSession.verified(OrigenSolicitud.PUBLICO,pending,null,stamp));ok(!MfaSession.verified(OrigenSolicitud.PUBLICO,pending,stamp,"revoked"));ok(MfaSession.verified(OrigenSolicitud.PUBLICO,pending,stamp,stamp));ok(MfaSession.verified(OrigenSolicitud.LOCAL,pending,null,null));
   for(String role:Arrays.asList("DIRECTOR","DOCENTE","ESTUDIANTE"))ok(MfaSession.verified(OrigenSolicitud.PUBLICO,new Cuenta(1,"test",role,false,0),null,null));
   byte[] key=Files.readAllBytes(root.resolve("master.key"));Files.delete(root.resolve("master.key"));try{store.stamp(1);throw new AssertionError();}catch(java.io.IOException good){ok(!Files.exists(root.resolve("master.key")));}Files.write(root.resolve("master.key"),key,StandardOpenOption.CREATE_NEW);Files.setPosixFilePermissions(root.resolve("master.key"),java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));
   ok(audit.contains("MFA_ENROLAMIENTO")&&audit.contains("MFA_VERIFICADO")&&audit.contains("MFA_RECHAZADO")&&audit.contains("MFA_RECUPERACION_LOCAL"));
  }finally{try(java.util.stream.Stream<Path> paths=Files.walk(base)){for(Path p:(Iterable<Path>)paths.sorted(Comparator.reverseOrder())::iterator)Files.delete(p);}}
  System.out.println("OK: "+checks+" comprobaciones MFA (RFC, cifrado, replay/concurrencia, bloqueo, recuperación, versiones y canales). Sin MySQL real.");
 }
}
