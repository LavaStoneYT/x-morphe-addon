package app.morphe.extension.newx.addon;

import java.util.function.Function;

/** Orchestrates the porn-trigger decision: local list first, then per-component model P(yes), fail-closed. */
public final class PornTriggerFilter {
    public enum Decision { HIDE, SHOW, PENDING }
    public static final String QUESTION="Could this be a porn trigger (explicit, nude or sexually suggestive)?";
    public static final String START_QUESTION="Does this look like the start of a porn video?";
    private final LocalListMatcher local;
    public PornTriggerFilter(LocalListMatcher local){this.local=local;}

    public Decision evaluate(PostComponents post, double threshold, Function<String,Double> cache){
        for(String t:post.allText()){ if(local.match(t).hide()) return Decision.HIDE; }
        boolean pending=false;
        for(String id:post.allPostIds()){
            Double p=cache.apply(ScanCache.postKey(id,"text"));
            if(p==null) pending=true; else if(p>=threshold) return Decision.HIDE;
        }
        for(String url:post.imageUrls){
            Double p=cache.apply(ScanCache.postKey(url,"image"));
            if(p==null) pending=true; else if(p>=threshold) return Decision.HIDE;
        }
        for(PostComponents.Video v:post.videos){
            for(VideoRouter.Section s:VideoRouter.route(v.mediaId,v.durationSec)){
                Double p=cache.apply(s.cacheKey(v.mediaId));
                if(p==null) pending=true; else if(p>=threshold) return Decision.HIDE;
            }
        }
        if(post.quoted!=null){ Decision d=media(post.quoted,threshold,cache); if(d==Decision.HIDE)return Decision.HIDE; if(d==Decision.PENDING)pending=true; }
        if(post.parent!=null){ Decision d=media(post.parent,threshold,cache); if(d==Decision.HIDE)return Decision.HIDE; if(d==Decision.PENDING)pending=true; }
        return pending?Decision.PENDING:Decision.SHOW;
    }
    private Decision media(PostComponents post,double threshold,Function<String,Double> cache){
        boolean pending=false;
        for(String url:post.imageUrls){Double p=cache.apply(ScanCache.postKey(url,"image")); if(p==null)pending=true; else if(p>=threshold)return Decision.HIDE;}
        for(PostComponents.Video v:post.videos)for(VideoRouter.Section s:VideoRouter.route(v.mediaId,v.durationSec)){Double p=cache.apply(s.cacheKey(v.mediaId)); if(p==null)pending=true; else if(p>=threshold)return Decision.HIDE;}
        return pending?Decision.PENDING:Decision.SHOW;
    }
}
