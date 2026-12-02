package app.morphe.extension.newx.addon;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
public final class KeywordList {
    private KeywordList() {}
    public static List<LocalListMatcher.Entry> loadEntries(InputStream in) throws Exception {
        List<LocalListMatcher.Entry> out=new ArrayList<>();
        BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8));
        String line;
        while((line=r.readLine())!=null){
            if(line.isEmpty())continue;
            String[] p=line.split("\t");
            if(p.length<4)continue;
            LocalListMatcher.Tier t=p[0].equals("EXPLICIT")?LocalListMatcher.Tier.EXPLICIT:LocalListMatcher.Tier.SUGGESTIVE;
            out.add(new LocalListMatcher.Entry(t,p[1],p[2],p[3]));
        }
        return out;
    }
    public static List<String> loadLines(InputStream in) throws Exception {
        List<String> out=new ArrayList<>(); BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8));
        String line; while((line=r.readLine())!=null){if(!line.trim().isEmpty())out.add(line.trim());} return out;
    }
    public static LocalListMatcher buildMatcher(InputStream keywords,InputStream terms,InputStream phrases) throws Exception {
        return new LocalListMatcher(loadEntries(keywords),loadLines(terms),loadLines(phrases));
    }
}
