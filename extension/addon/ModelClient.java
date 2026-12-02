package app.morphe.extension.newx.addon;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Client for the verified decision models. P(yes) is the native noul probability. */
public final class ModelClient {
    public static final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/decisions";
    public static final String CF_BASE = "https://api.cloudflare.com/client/v4/accounts/";
    public static final int TIMEOUT_MS = 8000;
    public static final class ModelException extends Exception { public final int code; public ModelException(int c,String m){super(m);code=c;} }

    public static double gemini(String apiKey, String inputJson, String questionKey, String instructions) throws Exception {
        JSONObject q=new JSONObject(); q.put("type","noul"); q.put("instructions",instructions);
        JSONObject questions=new JSONObject(); questions.put(questionKey,q);
        JSONObject body=new JSONObject(); body.put("model","gemini-decision-1");
        body.put("input",new org.json.JSONTokener(inputJson).nextValue()); body.put("questions",questions);
        HttpURLConnection c=open(GEMINI_URL); c.setRequestProperty("x-goog-api-key",apiKey);
        JSONObject resp=send(c,body.toString());
        return resp.getJSONObject("answers").getJSONObject(questionKey).getDouble("noul");
    }
    public static double clef(String token, String account, boolean omni, String state, String questionKey, String instructions, String mediaField, String mediaJson) throws Exception {
        String model=omni?"clef-omni":"clef";
        JSONObject q=new JSONObject(); q.put("type","noul"); q.put("instructions",instructions);
        JSONObject questions=new JSONObject(); questions.put(questionKey,q);
        JSONObject body=new JSONObject(); body.put("model",model); body.put("state",state); body.put("questions",questions);
        if(mediaJson!=null && mediaField!=null) body.put(mediaField,new org.json.JSONTokener(mediaJson).nextValue());
        HttpURLConnection c=open(CF_BASE+account+"/ai/run/@cf/cloudflare/"+model);
        c.setRequestProperty("Authorization","Bearer "+token);
        JSONObject resp=send(c,body.toString());
        return resp.getJSONObject("result").getJSONObject("answers").getJSONObject(questionKey).getDouble("noul");
    }
    public static double extractPYes(JSONObject answer) throws Exception {
        if(answer.has("noul")) return answer.getDouble("noul");
        if(answer.has("logprobs")){
            JSONObject lp=answer.getJSONObject("logprobs");
            double yes=Math.exp(lp.optDouble("yes",-100)), no=Math.exp(lp.optDouble("no",-100));
            if(yes+no>0) return yes/(yes+no);
        }
        if(answer.has("p_yes")) return answer.getDouble("p_yes");
        throw new ModelException(0,"no probability in answer");
    }
    private static HttpURLConnection open(String url) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
        c.setConnectTimeout(TIMEOUT_MS); c.setReadTimeout(TIMEOUT_MS);
        c.setRequestMethod("POST"); c.setDoOutput(true); c.setRequestProperty("Content-Type","application/json");
        return c;
    }
    private static JSONObject send(HttpURLConnection c,String body) throws Exception {
        try(OutputStream os=c.getOutputStream()){os.write(body.getBytes(StandardCharsets.UTF_8));}
        int code=c.getResponseCode();
        BufferedReader r=new BufferedReader(new InputStreamReader(code>=400?c.getErrorStream():c.getInputStream(),StandardCharsets.UTF_8));
        StringBuilder sb=new StringBuilder(); String line; while((line=r.readLine())!=null)sb.append(line);
        if(code>=400) throw new ModelException(code,sb.toString());
        return new JSONObject(sb.toString());
    }
    private ModelClient(){}
}
