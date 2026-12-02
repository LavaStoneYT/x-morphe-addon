package app.morphe.extension.newx.addon;
public final class QuotaStore {
    public enum Scope { HOME, SEARCH }
    public interface Prefs { String get(String key,String def); void put(String key,String value); }
    private final Prefs prefs;
    public QuotaStore(Prefs prefs){this.prefs=prefs;}
    private static String kCount(Scope s){return "quota."+s.name()+".count";}
    private static String kDate(Scope s){return "quota."+s.name()+".date";}
    public int count(Scope scope,String today){
        String stored=prefs.get(kDate(scope),"");
        if(!today.equals(stored)){prefs.put(kDate(scope),today);prefs.put(kCount(scope),"0");return 0;}
        try{return Integer.parseInt(prefs.get(kCount(scope),"0"));}catch(NumberFormatException e){return 0;}
    }
    public int increment(Scope scope,String today){int c=count(scope,today)+1;prefs.put(kCount(scope),Integer.toString(c));return c;}
    public void reset(Scope scope,String today){prefs.put(kDate(scope),today);prefs.put(kCount(scope),"0");}
}
