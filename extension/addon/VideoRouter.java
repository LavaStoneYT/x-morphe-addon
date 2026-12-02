package app.morphe.extension.newx.addon;
import java.util.ArrayList;
import java.util.List;
public final class VideoRouter {
    public static final int MODEL_LIMIT_SECONDS = 60;
    public static final String Q_MAIN = "porn_trigger";
    public static final String Q_START = "start_of_porn";
    public static final class Section {
        public final int index; public final double startSec; public final double endSec; public final String question;
        public Section(int index,double startSec,double endSec,String question){this.index=index;this.startSec=startSec;this.endSec=endSec;this.question=question;}
        public String cacheKey(String mediaId){return mediaId+":"+index+":"+question;}
    }
    private VideoRouter() {}
    public static int roundSeconds(double d){return (int)Math.round(d);}
    public static List<Section> route(String mediaId,double durationSec){
        List<Section> s=new ArrayList<>(); int r=roundSeconds(durationSec);
        if(r<=MODEL_LIMIT_SECONDS){s.add(new Section(0,0,durationSec,Q_MAIN));}
        else if(r<=2*MODEL_LIMIT_SECONDS){s.add(new Section(0,0,MODEL_LIMIT_SECONDS,Q_MAIN));s.add(new Section(1,MODEL_LIMIT_SECONDS,durationSec,Q_MAIN));
            if(r==2*MODEL_LIMIT_SECONDS){s.add(new Section(0,0,MODEL_LIMIT_SECONDS,Q_START));s.add(new Section(1,MODEL_LIMIT_SECONDS,durationSec,Q_START));}}
        else {s.add(new Section(0,0,MODEL_LIMIT_SECONDS,Q_MAIN));}
        return s;
    }
}
