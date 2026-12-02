package app.morphe.extension.newx.addon;
import java.io.FileInputStream;
import java.util.*;
public class AddonTests {
    static int pass=0,fail=0; static List<String> fails=new ArrayList<>();
    static void check(boolean c,String n){if(c)pass++;else{fail++;fails.add(n);}}
    static class MapPrefs implements QuotaStore.Prefs,ScanCache.Prefs{Map<String,String> m=new HashMap<>();
        public String get(String k,String d){return m.getOrDefault(k,d);} public void put(String k,String v){m.put(k,v);}}
    static class SetCount implements QuotaLogic.CountedSet{Set<String> s=new HashSet<>();public boolean contains(String i){return s.contains(i);}public void add(String i){s.add(i);}}
    static class Anim implements QuotaLogic.AnimationPrefs{Map<String,String> m=new HashMap<>();public String getLastAnimated(String s){return m.get(s);}public void setLastAnimated(String s,String d){m.put(s,d);}}
    public static void main(String[] a) throws Exception {
        String dir=a.length>0?a[0]:"/work";
        LocalListMatcher m=KeywordList.buildMatcher(new FileInputStream(dir+"/keywords_full.tsv"),new FileInputStream(dir+"/allow_terms.txt"),new FileInputStream(dir+"/allow_phrases.txt"));
        List<LocalListMatcher.Entry> entries=KeywordList.loadEntries(new FileInputStream(dir+"/keywords_full.tsv"));
        check(entries.size()>=3000,"list>=3000 ("+entries.size()+")");
        int sf=0,dropped=0; String first=null;
        for(LocalListMatcher.Entry e:entries){ if(e.norm.length()<2){dropped++;continue;}
            LocalListMatcher.Result r=m.match(e.raw);
            boolean det=e.tier==LocalListMatcher.Tier.EXPLICIT?r.explicitHit:r.suggestiveDistinct>=1;
            if(!det){sf++;if(first==null)first=e.raw+" => "+e.norm;}}
        check(sf==0,"self-match all (fail="+sf+" first="+first+" dropped="+dropped+")");
        String[][] obf={{"p0rn","porn"},{"PORN","porn"},{"\uFF50\uFF4F\uFF52\uFF4E","porn"},{"p o r n","porn"},{"porrrn","porn"},{"f u c k","fuck"},{"F*U*C*K","fuck"},{"p.o.r.n","porn"}};
        for(String[] o:obf){check(m.match(o[0]).explicitHit,"obf explicit "+o[0]);}
        check(m.match("s3xy").suggestiveDistinct>=1,"obf suggestive s3xy");
        check(m.match("sexxxy").suggestiveDistinct>=1,"obf sexxxy->sexy");
        String[] benign={"Essex","cockpit","breast cancer screening","Scunthorpe","chicken breast recipe","swimming pool","I went to Bath","the cockpit of the plane","breaststroke technique","Sussex county","middlesex","I love cooking chicken thigh","the news report about the court trial","yoga fitness workout","marathon running training","Essex is a county in England","penistone town","cockermouth castle","a documentary about wildlife","she studies anatomy at university"};
        for(String b:benign){check(!m.match(b).hide(),"benign not hide: "+b);}
        check(VideoRouter.route("m",30).size()==1,"30s->1");
        check(VideoRouter.route("m",60).size()==1,"60s->1");
        List<VideoRouter.Section> s90=VideoRouter.route("m",90);
        check(s90.size()==2,"90s->2");
        check(s90.stream().allMatch(x->x.question.equals(VideoRouter.Q_MAIN)),"90s no start q");
        check(s90.get(0).startSec==0&&s90.get(0).endSec==60&&s90.get(1).startSec==60&&s90.get(1).endSec==90,"90s split");
        List<VideoRouter.Section> s120=VideoRouter.route("m",120);
        check(s120.size()==4,"120s->4");
        check(s120.stream().filter(x->x.question.equals(VideoRouter.Q_START)).count()==2,"120s 2 start q");
        check(VideoRouter.route("m",121).size()==1,"121s->1");
        check(VideoRouter.route("m",200).size()==1,"200s->1");
        check(VideoRouter.route("m",200).get(0).endSec==60,"200s trimmed 60");
        check(VideoRouter.roundSeconds(89.6)==90,"round 89.6");
        check(VideoRouter.roundSeconds(119.5)==120,"round 119.5");
        check(!ScanCache.videoKey("m",0,VideoRouter.Q_MAIN).equals(ScanCache.videoKey("m",1,VideoRouter.Q_MAIN)),"cache section differs");
        check(!ScanCache.videoKey("m",0,VideoRouter.Q_MAIN).equals(ScanCache.videoKey("m",0,VideoRouter.Q_START)),"cache question differs");
        check(s120.get(0).cacheKey("m").equals("m:0:"+VideoRouter.Q_MAIN),"section cacheKey format");
        MapPrefs cp=new MapPrefs(); ScanCache cache=new ScanCache(cp); cache.put("k",0.42);
        check(cache.get("k")==0.42,"cache roundtrip"); check(cache.has("k"),"cache has"); check(cache.get("nope")==null,"cache miss");
        MapPrefs qp=new MapPrefs(); QuotaStore store=new QuotaStore(qp); SetCount cnt=new SetCount(); Anim anim=new Anim();
        QuotaLogic.Result off=QuotaLogic.apply(Arrays.asList("a","b","c"),QuotaStore.Scope.HOME,0,"d1",store,cnt,anim);
        check(off.keptIds.size()==3&&!off.showEndCard,"quota0 off");
        QuotaLogic.Result r3=QuotaLogic.apply(Arrays.asList("a","b","c","d","e"),QuotaStore.Scope.HOME,3,"d1",store,cnt,anim);
        check(r3.keptIds.equals(Arrays.asList("a","b","c")),"quota3 keeps3");
        check(r3.showEndCard&&r3.endCardIndex==3,"endcard index3");
        check(r3.animate,"home animates day1");
        check(store.count(QuotaStore.Scope.HOME,"d1")==3,"count3");
        QuotaLogic.Result refresh=QuotaLogic.apply(Arrays.asList("f","g"),QuotaStore.Scope.HOME,3,"d1",store,cnt,anim);
        check(refresh.keptIds.isEmpty()&&refresh.showEndCard,"refresh no bypass");
        check(!refresh.animate,"no re-anim same day");
        QuotaLogic.Result nd=QuotaLogic.apply(Arrays.asList("x","y","z"),QuotaStore.Scope.HOME,3,"d2",store,cnt,anim);
        check(store.count(QuotaStore.Scope.HOME,"d2")==3,"new day reset");
        check(nd.animate,"home animates new day");
        MapPrefs sp=new MapPrefs(); QuotaStore ss=new QuotaStore(sp); SetCount sc=new SetCount(); Anim sa=new Anim();
        QuotaLogic.Result sr=QuotaLogic.apply(Arrays.asList("a","b","c"),QuotaStore.Scope.SEARCH,2,"d1",ss,sc,sa);
        check(sr.keptIds.size()==2&&sr.showEndCard&&!sr.animate,"search text-only");
        check(ss.count(QuotaStore.Scope.SEARCH,"d1")==2,"search own counter");
        MapPrefs up=new MapPrefs(); QuotaStore us=new QuotaStore(up); SetCount uc=new SetCount(); Anim ua=new Anim();
        QuotaLogic.apply(Arrays.asList("a","a","b"),QuotaStore.Scope.HOME,5,"d1",us,uc,ua);
        check(us.count(QuotaStore.Scope.HOME,"d1")==2,"unique once");
        PostComponents p=new PostComponents(); p.postId="P"; p.text="main";
        PostComponents q=new PostComponents(); q.postId="Q"; q.text="quoted";
        PostComponents par=new PostComponents(); par.postId="R"; par.text="parent";
        p.quoted=q; p.parent=par;
        check(p.allText().equals(Arrays.asList("main","quoted","parent")),"allText quoted+parent");
        check(p.allPostIds().equals(Arrays.asList("P","Q","R")),"allPostIds quoted+parent");
        PostComponents shared=new PostComponents(); shared.postId="Q"; shared.text="quoted"; p.quoted=shared;
        check(p.allPostIds().equals(Arrays.asList("P","Q","R")),"shared dedup");
        check(m.match("porn").hide(),"explicit single hides");
        check(m.match("watch porn now").hide(),"explicit sentence hides");
        check(!m.match("sexy").hide(),"single suggestive no hide");
        check(m.match("sexy and naughty").hide(),"two suggestive hide");
        check(!m.match("breast cancer screening").hide(),"allowlist medical");
        check(!m.match("chicken breast recipe").hide(),"allowlist cooking");
        PornTriggerFilter ptf=new PornTriggerFilter(m);
        PostComponents clean=new PostComponents(); clean.postId="C"; clean.text="hello world";
        Map<String,Double> fc=new HashMap<>(); fc.put(ScanCache.postKey("C","text"),0.01);
        check(ptf.evaluate(clean,0.10,fc::get)==PornTriggerFilter.Decision.SHOW,"clean SHOW");
        Map<String,Double> fc2=new HashMap<>(); fc2.put(ScanCache.postKey("C","text"),0.5);
        check(ptf.evaluate(clean,0.10,fc2::get)==PornTriggerFilter.Decision.HIDE,"text>=thr HIDE");
        check(ptf.evaluate(clean,0.10,k->null)==PornTriggerFilter.Decision.PENDING,"missing PENDING");
        PostComponents lp=new PostComponents(); lp.postId="L"; lp.text="watch porn now";
        check(ptf.evaluate(lp,0.10,k->null)==PornTriggerFilter.Decision.HIDE,"local hit HIDE");
        PostComponents vid=new PostComponents(); vid.postId="V"; vid.text="ok"; vid.videos.add(new PostComponents.Video("m90","u",90,false));
        Map<String,Double> vc=new HashMap<>(); vc.put(ScanCache.postKey("V","text"),0.01); vc.put("m90:0:"+VideoRouter.Q_MAIN,0.01);
        check(ptf.evaluate(vid,0.10,vc::get)==PornTriggerFilter.Decision.PENDING,"90s needs both");
        vc.put("m90:1:"+VideoRouter.Q_MAIN,0.01);
        check(ptf.evaluate(vid,0.10,vc::get)==PornTriggerFilter.Decision.SHOW,"90s both SHOW");
        PostComponents v120=new PostComponents(); v120.postId="W"; v120.text="ok"; v120.videos.add(new PostComponents.Video("m120","u",120,false));
        Map<String,Double> wc=new HashMap<>(); wc.put(ScanCache.postKey("W","text"),0.01);
        wc.put("m120:0:"+VideoRouter.Q_MAIN,0.01); wc.put("m120:1:"+VideoRouter.Q_MAIN,0.01);
        check(ptf.evaluate(v120,0.10,wc::get)==PornTriggerFilter.Decision.PENDING,"120s needs start");
        wc.put("m120:0:"+VideoRouter.Q_START,0.01); wc.put("m120:1:"+VideoRouter.Q_START,0.9);
        check(ptf.evaluate(v120,0.10,wc::get)==PornTriggerFilter.Decision.HIDE,"120s start HIDE");
        PostComponents outer=new PostComponents(); outer.postId="O"; outer.text="look";
        PostComponents inner=new PostComponents(); inner.postId="I"; inner.text="porn"; outer.quoted=inner;
        check(ptf.evaluate(outer,0.10,k->null)==PornTriggerFilter.Decision.HIDE,"flagged quoted hides");
        System.out.println("PASS="+pass+" FAIL="+fail);
        for(String f:fails)System.out.println("  FAIL "+f);
        if(fail>0)System.exit(1);
    }
}
