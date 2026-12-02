package Institucional;

/** Datos de sesión sin factor secreto; el pendiente nunca es una identidad autorizada. */
final class MfaSession {
 static final String PENDING="mfaPending",UNTIL="mfaUntil",STAMP="mfaStamp";
 static boolean pendingValid(Cuenta pending,Cuenta live,Long until,long now){return pending!=null&&live!=null&&until!=null&&until>now&&pending.getId()==live.getId()&&pending.getVersion()==live.getVersion()&&"IT".equals(live.getRol());}
 static boolean verified(String origin,Cuenta live,String stored,String actual){return !OrigenSolicitud.PUBLICO.equals(origin)||!"IT".equals(live.getRol())||(stored!=null&&Totp.equal(stored,actual));}
}
