package app.morphe.extension.newx.addon;
import java.util.ArrayList;
import java.util.List;
public final class QuotaLogic {
    public interface CountedSet { boolean contains(String id); void add(String id); }
    public interface AnimationPrefs { String getLastAnimated(String scope); void setLastAnimated(String scope,String date); }
    public static final class Result {
        public final List<String> keptIds; public final boolean showEndCard; public final boolean animate; public final int endCardIndex;
        Result(List<String> k,boolean e,boolean a,int i){keptIds=k;showEndCard=e;animate=a;endCardIndex=i;}
    }
    private QuotaLogic() {}
    public static Result apply(List<String> incomingIds,QuotaStore.Scope scope,int quota,String today,QuotaStore store,CountedSet counted,AnimationPrefs anim){
        List<String> kept=new ArrayList<>();
        if(quota<=0) return new Result(new ArrayList<>(incomingIds),false,false,-1);
        int current=store.count(scope,today); boolean reached=current>=quota;
        for(String id:incomingIds){
            if(reached) break;
            if(counted.contains(id)){kept.add(id);continue;}
            counted.add(id); current=store.increment(scope,today); kept.add(id);
            if(current>=quota) reached=true;
        }
        boolean showEndCard=reached; boolean animate=false;
        if(showEndCard && scope==QuotaStore.Scope.HOME){String last=anim.getLastAnimated(scope.name()); if(!today.equals(last)){animate=true;anim.setLastAnimated(scope.name(),today);}}
        return new Result(kept,showEndCard,animate,showEndCard?kept.size():-1);
    }
}
