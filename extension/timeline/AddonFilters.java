package app.morphe.extension.newx.timeline;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.addon.KeywordList;
import app.morphe.extension.newx.addon.LocalListMatcher;
import app.morphe.extension.newx.addon.QuotaLogic;
import app.morphe.extension.newx.addon.QuotaState;
import app.morphe.extension.newx.addon.QuotaStore;

/** Thin addon entry invoked from the shared timeline filter. Logic lives in the addon package. */
public final class AddonFilters {
    private static volatile LocalListMatcher MATCHER;
    private AddonFilters() {}
    private static boolean bool(String k, boolean d){
        if(!SettingsRegistry.isRegistered(k)) return d;
        try { return SettingsRegistry.getBooleanOrDefault(k,d); } catch(RuntimeException e){ return d; }
    }
    private static String str(String k, String d){
        if(!SettingsRegistry.isRegistered(k)) return d;
        try { return SettingsRegistry.getStringOrDefault(k,d); } catch(RuntimeException e){ return d; }
    }
    private static int integer(String k, int d){ try { return Integer.parseInt(str(k,Integer.toString(d)).trim()); } catch(Exception e){ return d; } }
    private static LocalListMatcher matcher(){
        if(MATCHER!=null) return MATCHER;
        synchronized(AddonFilters.class){
            if(MATCHER==null){
                try(InputStream kw=AddonFilters.class.getResourceAsStream("/addon/keywords_full.tsv");
                    InputStream at=AddonFilters.class.getResourceAsStream("/addon/allow_terms.txt");
                    InputStream ap=AddonFilters.class.getResourceAsStream("/addon/allow_phrases.txt")){
                    MATCHER=KeywordList.buildMatcher(kw,at,ap);
                } catch(Exception e){ MATCHER=new LocalListMatcher(new ArrayList<>(),new ArrayList<>(),new ArrayList<>()); }
            }
        }
        return MATCHER;
    }
    private static Context context(){
        try { Class<?> at=Class.forName("android.app.ActivityThread"); return (Context)at.getMethod("currentApplication").invoke(null); }
        catch(Exception e){ return null; }
    }
    private static SharedPreferences prefs(){ Context c=context(); return c==null?null:c.getSharedPreferences("piko_addon_quota",Context.MODE_PRIVATE); }
    private static final class SpPrefs implements QuotaStore.Prefs {
        final SharedPreferences sp; SpPrefs(SharedPreferences sp){this.sp=sp;}
        public String get(String k,String d){ return sp==null?d:sp.getString(k,d); }
        public void put(String k,String v){ if(sp!=null) sp.edit().putString(k,v).apply(); }
    }
    public static Object apply(Object items, TimelineModelAccess access){
        if(!(items instanceof List)) return items;
        boolean porn=bool("newx.content.porn_trigger_filter",false);
        int qHome=integer("newx.content.daily_quota_home",0);
        if(!porn && qHome<=0) return items;
        List<?> list=(List<?>)items;
        LocalListMatcher m=porn?matcher():null;
        List<Object> out=new ArrayList<>();
        for(Object it:list){
            if(porn && access.isPost(it)){
                String text=access.getPostText(it);
                if(text!=null && m.match(text).hide()) continue;
            }
            out.add(it);
        }
        if(qHome>0){
            SharedPreferences sp=prefs();
            if(sp!=null){
                String today=LocalDate.now().toString();
                QuotaStore store=new QuotaStore(new SpPrefs(sp));
                final String dayKey="quota.HOME.ids."+today;
                final Set<String> ids=new HashSet<>(sp.getStringSet(dayKey,new HashSet<>()));
                QuotaLogic.CountedSet counted=new QuotaLogic.CountedSet(){
                    public boolean contains(String id){return ids.contains(id);}
                    public void add(String id){ids.add(id); sp.edit().putStringSet(dayKey,ids).apply();}
                };
                QuotaLogic.AnimationPrefs anim=new QuotaLogic.AnimationPrefs(){
                    public String getLastAnimated(String s){return sp.getString("quota.anim."+s,"");}
                    public void setLastAnimated(String s,String d){sp.edit().putString("quota.anim."+s,d).apply();}
                };
                List<String> incoming=new ArrayList<>();
                for(Object it:out){ if(access.isPost(it)){ String id=access.getPostEntryId(it); incoming.add(id==null?("obj"+System.identityHashCode(it)):id); } }
                QuotaLogic.Result r=QuotaLogic.apply(incoming,QuotaStore.Scope.HOME,qHome,today,store,counted,anim);
                QuotaState.showEndCard=r.showEndCard; QuotaState.animate=r.animate; QuotaState.scope="HOME"; QuotaState.date=today;
                if(r.showEndCard){
                    List<Object> trunc=new ArrayList<>(); int postsSeen=0; boolean stop=false;
                    for(Object it:out){
                        if(stop) break;
                        if(access.isPost(it)){ trunc.add(it); postsSeen++; if(postsSeen>=r.keptIds.size()) stop=true; }
                        else trunc.add(it);
                    }
                    return trunc;
                }
            }
        }
        return out;
    }
}
