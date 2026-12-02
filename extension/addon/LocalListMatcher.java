package app.morphe.extension.newx.addon;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
public final class LocalListMatcher {
    public enum Tier { EXPLICIT, SUGGESTIVE }
    public static final class Entry { public final Tier tier;public final String lang;public final String category;public final String raw;public final String norm;
        public Entry(Tier t,String l,String c,String r){tier=t;lang=l;category=c;raw=r;norm=TextNormalizer.normalize(r);} }
    public static final class Result {
        public boolean explicitHit; public int suggestiveDistinct; public boolean allowTermHit; public boolean allowPhraseHit; public String matchedEntry;
        public boolean hide(){return (explicitHit&&!allowPhraseHit)||(suggestiveDistinct>=2&&!allowTermHit&&!allowPhraseHit);}
        public double pYes(){return hide()?1.0:0.0;}
    }
    private final List<Entry> entries;
    private final AhoCorasick boundaryAc; private final List<Entry> boundaryEntries=new ArrayList<>();
    private final AhoCorasick cjkAc; private final List<Entry> cjkEntries=new ArrayList<>();
    private final AhoCorasick allowTermAc; private final AhoCorasick allowPhraseAc;
    public LocalListMatcher(List<Entry> entries,List<String> allowTerms,List<String> allowPhrases){
        this.entries=entries;
        List<String> bp=new ArrayList<>(), cp=new ArrayList<>();
        for(Entry e:entries){if(e.norm.length()<2)continue;
            if(hasCjk(e.norm)){cp.add(e.norm);cjkEntries.add(e);} else {bp.add(" "+e.norm+" ");boundaryEntries.add(e);}}
        boundaryAc=new AhoCorasick(bp); cjkAc=new AhoCorasick(cp);
        List<String> at=new ArrayList<>(),ap=new ArrayList<>();
        for(String t:allowTerms){String n=TextNormalizer.normalize(t);if(n.length()>=2)at.add(" "+n+" ");}
        for(String p:allowPhrases){String n=TextNormalizer.normalize(p);if(n.length()>=2)ap.add(" "+n+" ");}
        allowTermAc=new AhoCorasick(at); allowPhraseAc=new AhoCorasick(ap);
    }
    private static boolean hasCjk(String s){for(int i=0;i<s.length();i++){char c=s.charAt(i);
        if((c>=0x3040&&c<=0x30FF)||(c>=0x4E00&&c<=0x9FFF)||(c>=0xAC00&&c<=0xD7AF))return true;}return false;}
    public Result match(String text){
        Result r=new Result(); String norm=TextNormalizer.normalize(text); if(norm.isEmpty())return r;
        String padded=" "+norm+" ";
        r.allowTermHit=!allowTermAc.search(padded).isEmpty();
        r.allowPhraseHit=!allowPhraseAc.search(padded).isEmpty();
        Set<String> sug=new HashSet<>();
        for(int idx:boundaryAc.search(padded)){Entry e=boundaryEntries.get(idx);
            if(e.tier==Tier.EXPLICIT){r.explicitHit=true;r.matchedEntry=e.norm;} else sug.add(e.norm);}
        for(int idx:cjkAc.search(norm)){Entry e=cjkEntries.get(idx);
            if(e.tier==Tier.EXPLICIT){r.explicitHit=true;r.matchedEntry=e.norm;} else sug.add(e.norm);}
        r.suggestiveDistinct=sug.size(); return r;
    }
    public int entryCount(){return entries.size();}
}
