package app.morphe.extension.newx.addon;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
public final class AhoCorasick {
    private final char[][] symbols; private final int[][] targets; private final int[] fail; private final int[][] out;
    public AhoCorasick(List<String> patterns){
        List<Map<Character,Integer>> next=new ArrayList<>(); List<List<Integer>> output=new ArrayList<>();
        next.add(new HashMap<>()); output.add(new ArrayList<>());
        for(int p=0;p<patterns.size();p++){String w=patterns.get(p); int st=0;
            for(int i=0;i<w.length();i++){char c=w.charAt(i); Integer t=next.get(st).get(c);
                if(t==null){t=next.size();next.get(st).put(c,t);next.add(new HashMap<>());output.add(new ArrayList<>());}
                st=t;}
            output.get(st).add(p);}
        int[] f=new int[next.size()]; Queue<Integer> q=new ArrayDeque<>();
        for(int t:next.get(0).values()){f[t]=0;q.add(t);}
        while(!q.isEmpty()){int s=q.remove();
            for(Map.Entry<Character,Integer> e:next.get(s).entrySet()){char c=e.getKey();int t=e.getValue();int fb=f[s];
                while(fb!=0&&!next.get(fb).containsKey(c))fb=f[fb];
                f[t]=next.get(fb).getOrDefault(c,0);
                output.get(t).addAll(output.get(f[t])); q.add(t);}}
        symbols=new char[next.size()][];targets=new int[next.size()][];fail=f;out=new int[next.size()][];
        for(int s=0;s<next.size();s++){Map<Character,Integer> ed=next.get(s);symbols[s]=new char[ed.size()];targets[s]=new int[ed.size()];int i=0;
            for(Map.Entry<Character,Integer> e:ed.entrySet()){symbols[s][i]=e.getKey();targets[s][i]=e.getValue();i++;}
            List<Integer> o=output.get(s);out[s]=new int[o.size()];for(int k=0;k<o.size();k++)out[s][k]=o.get(k);}
    }
    public Set<Integer> search(CharSequence text){
        Set<Integer> hit=new HashSet<>(); int st=0;
        for(int i=0;i<text.length();i++){char c=text.charAt(i); st=step(st,c); for(int p:out[st])hit.add(p);}
        return hit;
    }
    private int step(int st,char c){
        while(true){for(int i=0;i<symbols[st].length;i++)if(symbols[st][i]==c)return targets[st][i];
            if(st==0)return 0; st=fail[st];}
    }
}
