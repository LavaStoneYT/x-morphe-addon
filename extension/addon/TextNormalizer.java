package app.morphe.extension.newx.addon;
import java.text.Normalizer;
import java.util.Locale;
public final class TextNormalizer {
    private TextNormalizer() {}
    public static String normalize(String input) {
        if (input == null || input.isEmpty()) return "";
        String s = Normalizer.normalize(input, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        s = stripDiacritics(s); s = mapLeet(s);
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetterOrDigit(c)) out.append(c);
            else if (Character.isWhitespace(c) || c=='_'||c=='-'||c=='.'||c=='\''||c=='\u2019') { if (out.length()>0 && out.charAt(out.length()-1)!=' ') out.append(' '); }
        }
        return collapseRuns(collapseSingleLetterRuns(out.toString().trim()));
    }
    private static String collapseRuns(String s){
        StringBuilder b=new StringBuilder(); int i=0;
        while(i<s.length()){char c=s.charAt(i); int j=i; while(j<s.length()&&s.charAt(j)==c)j++; int n=j-i;
            if(c==' '){b.append(' ');} else if(n==2){b.append(c).append(c);} else {b.append(c);} i=j;}
        return b.toString();
    }
    private static String collapseSingleLetterRuns(String s){
        String[] tok = s.split(" "); StringBuilder b=new StringBuilder(); int i=0;
        while(i<tok.length){
            if(tok[i].length()==1){int j=i; StringBuilder run=new StringBuilder();
                while(j<tok.length && tok[j].length()==1){run.append(tok[j]);j++;}
                if(j-i>=2){if(b.length()>0)b.append(' ');b.append(run);i=j;continue;}}
            if(b.length()>0)b.append(' ');b.append(tok[i]);i++;
        }
        return b.toString();
    }
    private static String stripDiacritics(String s) {
        String d = Normalizer.normalize(s, Normalizer.Form.NFD); StringBuilder b = new StringBuilder(d.length());
        for (int i=0;i<d.length();i++){char c=d.charAt(i); if(Character.getType(c)!=Character.NON_SPACING_MARK) b.append(c);} return b.toString();
    }
    private static String mapLeet(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i=0;i<s.length();i++){char c=s.charAt(i);
            switch(c){case '0':b.append('o');break;case '1':case '!':case '|':b.append('i');break;case '3':b.append('e');break;
            case '4':case '@':b.append('a');break;case '5':b.append('s');break;case '7':b.append('t');break;case '8':b.append('b');break;
            case '9':b.append('g');break;case '$':b.append('s');break;case '+':b.append('t');break;
            case '\u0430':b.append('a');break;case '\u0435':b.append('e');break;case '\u043E':b.append('o');break;case '\u0440':b.append('p');break;
            case '\u0441':b.append('c');break;case '\u0445':b.append('x');break;case '\u0443':b.append('y');break;
            case '\u03BF':b.append('o');break;case '\u03B1':b.append('a');break;case '\u03B5':b.append('e');break;default:b.append(c);}
        } return b.toString();
    }
}
