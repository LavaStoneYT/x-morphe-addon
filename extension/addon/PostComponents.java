package app.morphe.extension.newx.addon;
import java.util.ArrayList;
import java.util.List;
public final class PostComponents {
    public String postId; public String text;
    public final List<String> imageUrls=new ArrayList<>();
    public final List<Video> videos=new ArrayList<>();
    public PostComponents quoted; public PostComponents parent;
    public static final class Video { public String mediaId; public String url; public double durationSec; public boolean isGif;
        public Video(String m,String u,double d,boolean g){mediaId=m;url=u;durationSec=d;isGif=g;} }
    public List<String> allText(){List<String> t=new ArrayList<>(); if(text!=null)t.add(text); if(quoted!=null)t.addAll(quoted.allText()); if(parent!=null)t.addAll(parent.allText()); return t;}
    public List<String> allPostIds(){List<String> ids=new ArrayList<>(); if(postId!=null)ids.add(postId);
        if(quoted!=null)for(String id:quoted.allPostIds())if(!ids.contains(id))ids.add(id);
        if(parent!=null)for(String id:parent.allPostIds())if(!ids.contains(id))ids.add(id); return ids;}
}
