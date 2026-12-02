package Institucional;

import java.util.*;
import java.util.regex.*;

/** Análisis conservador de permisos directos; nunca imprime destinatarios de GRANT. */
final class PrivilegiosSetup {
    private final Map<String,Set<String>> privileges=new HashMap<>();
    private final Set<String> grantScopes=new HashSet<>();
    boolean requiresReview;
    void add(String row){
        if(row.startsWith("GRANT PROXY "))return;
        Matcher m=Pattern.compile("^GRANT (.+) ON (.+) TO .+$").matcher(row);
        if(!m.matches()){requiresReview=true;return;}
        String scope=m.group(2).replace("`","");
        if(!scope.equals("*.*") && !scope.equals("educagestion.*") && !scope.startsWith("educagestion."))return;
        Set<String> p=privileges.get(scope);
        if(p==null){p=new HashSet<>();privileges.put(scope,p);}
        p.addAll(Arrays.asList(m.group(1).split(", ")));
        if(row.endsWith(" WITH GRANT OPTION"))grantScopes.add(scope);
    }
    boolean has(String privilege,String table){
        return contains("*.*",privilege) || (!privilege.equals("CREATE USER") &&
            (contains("educagestion.*",privilege) || (table!=null && contains("educagestion."+table,privilege))));
    }
    private boolean contains(String scope,String privilege){
        Set<String> p=privileges.get(scope);return p!=null && (p.contains(privilege)||p.contains("ALL PRIVILEGES"));
    }
    boolean canGrant(String privilege,String table){
        return has(privilege,table) && (grantScopes.contains("*.*") || grantScopes.contains("educagestion.*") || grantScopes.contains("educagestion."+table));
    }
}
