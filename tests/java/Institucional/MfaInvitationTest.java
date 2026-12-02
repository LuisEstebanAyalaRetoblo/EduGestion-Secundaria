package Institucional;
import java.nio.file.*;import java.util.*;import java.util.concurrent.*;
/** Autorizaciones ficticias en almacén temporal, sin cuentas/SQL reales. */
public class MfaInvitationTest {
 static int n;static void ok(boolean b){n++;if(!b)throw new AssertionError("Autorización "+n);}
 static void deny(Callable<?> call)throws Exception{try{call.call();throw new AssertionError();}catch(IllegalArgumentException|SecurityException expected){n++;}}
 public static void main(String[] args)throws Exception{
  Path base=Files.createTempDirectory("edugestion-invite-test-");MfaStore s=new MfaStore(base.resolve("mfa"));long now=1800000000000L;MfaStore.Audit audit=a->{};String secret="GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ";
  try{
   String token=s.invite(1,4,now,audit);ok(s.claim(1,5,token,now,audit)==null);ok(s.claim(2,4,token,now,audit)==null);ok(s.claim(1,4,token,now+900000,audit)==null);
   token=s.invite(1,4,now,audit);String claim=s.claim(1,4,token,now,audit);ok(claim!=null);ok(s.claim(1,4,token,now,audit)==null);ok(s.claimValid(1,claim,4,now));ok(!s.claimValid(1,claim,5,now));ok(!s.claimValid(1,claim,4,now+300000));
   s.advanceClaim(1,claim,4,5,now+1000,audit);ok(!s.claimValid(1,claim,4,now));ok(s.claimValid(1,claim,5,now));
   deny(()->{s.enrollRemote(1,claim,4,secret,"public-test-recovery",Totp.code(secret,now/30000),now,audit);return null;});
   s.enrollRemote(1,claim,5,secret,"public-test-recovery",Totp.code(secret,now/30000),now,audit);ok(s.stamp(1)!=null);ok(!s.claimValid(1,claim,5,now));
   deny(()->s.invite(1,5,now,audit));deny(()->{s.enrollRemote(1,claim,5,secret,"test",Totp.code(secret,now/30000),now,audit);return null;});
   s.recover(1,"public-test-recovery",now,audit);deny(()->s.invite(1,5,now,audit));
   String old=s.invite(3,1,now,audit),fresh=s.invite(3,1,now,audit);ok(s.claim(3,1,old,now,audit)==null);ok(s.claim(3,1,fresh,now,audit)!=null);
   String t=s.invite(4,0,now,audit);ExecutorService pool=Executors.newFixedThreadPool(2);try{int accepted=0;for(Future<String> f:pool.invokeAll(Arrays.<Callable<String>>asList(()->s.claim(4,0,t,now,audit),()->s.claim(4,0,t,now,audit))))if(f.get()!=null)accepted++;ok(accepted==1);}finally{pool.shutdownNow();}
   String locked=s.claim(5,0,s.invite(5,0,now,audit),now,audit);for(int i=0;i<5;i++)deny(()->{s.enrollRemote(5,locked,0,secret,"test","wrong",now,audit);return null;});deny(()->{s.enrollRemote(5,locked,0,secret,"test",Totp.code(secret,now/30000),now,audit);return null;});
   String revoke=s.claim(6,0,s.invite(6,0,now,audit),now,audit);s.invite(6,0,now,audit);ok(!s.claimValid(6,revoke,0,now));
  }finally{try(java.util.stream.Stream<Path> paths=Files.walk(base)){for(Path p:(Iterable<Path>)paths.sorted(Comparator.reverseOrder())::iterator)Files.delete(p);}}
  System.out.println("OK: "+n+" comprobaciones de autorización individual, caducidad, versión, consumo concurrente, recuperación y límite de intentos. Sin MySQL.");
 }
}
