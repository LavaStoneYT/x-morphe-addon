package app.morphe.extension.newx.addon;
public final class ScanCache {
    public interface Prefs { String get(String key,String def); void put(String key,String value); }
    private final Prefs prefs;
    public ScanCache(Prefs prefs){this.prefs=prefs;}
    public static String postKey(String postId,String component){return "scan."+postId+"."+component;}
    public static String videoKey(String mediaId,int section,String question){return "scan."+mediaId+":"+section+":"+question;}
    public Double get(String key){String v=prefs.get(key,null); if(v==null)return null; try{return Double.parseDouble(v);}catch(NumberFormatException e){return null;}}
    public void put(String key,double p){prefs.put(key,Double.toString(p));}
    public boolean has(String key){return prefs.get(key,null)!=null;}
}
