package app.moderateqi.updates;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import org.frknkrc44.hma_oss.R;

public final class MQCenter extends Activity {
    private static final String PROJECT="hma-oss-uid", BASE="https://moderate-qi.github.io/updates/";
    private final ExecutorService executor=Executors.newSingleThreadExecutor();
    private LinearLayout body;
    private int foreground,accent;
    private volatile HttpURLConnection active;
    public static void open(Context context, boolean tip) {
        open(context,tip,-1);
    }
    public static void open(Context context, boolean tip,int api) {
        context.startActivity(new Intent(context,MQCenter.class).putExtra("tip",tip).putExtra("api",api));
    }
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private TextView label(String value,int size,int color){
        TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);
        v.setPadding(0,dp(9),0,dp(9));v.setLineSpacing(0,1.2f);body.addView(v);
        return v;
    }
    private void action(String value,View.OnClickListener cb){
        Button b=new Button(this);b.setText(value);b.setAllCaps(false);b.setTextSize(15);
        b.setTextColor(accent);b.setBackgroundColor((accent&0xffffff)|0x16000000);
        b.setOnClickListener(cb);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.topMargin=dp(12);body.addView(b,p);
    }
    private void visit(String title,String link){
        if (!link.startsWith("https://"))return;
        action(title,v->{
            try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(link)));}
            catch(android.content.ActivityNotFoundException e){label(link,14,foreground).setTextIsSelectable(true);}
        });
    }
    private String fetch(String path)throws Exception{
        if (!path.startsWith(BASE+PROJECT+"/"))throw new IOException();
        HttpURLConnection c=(HttpURLConnection)new URL(path).openConnection();
        active=c; c.setConnectTimeout(8500);c.setReadTimeout(10500);c.setUseCaches(false);
        try{
            if(c.getResponseCode()!=200)throw new IOException();
            try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"))){
                StringBuilder buf=new StringBuilder();String line;
                while((line=r.readLine())!=null)buf.append(line).append('\n');
                return buf.toString();
            }
        }finally{c.disconnect();active=null;}
    }
    private void check(TextView status,long installed){
        executor.execute(()->{
            try{
                JSONObject feed=new JSONObject(fetch(BASE+PROJECT+"/latest.json"));
                if(!PROJECT.equals(feed.getString("project")))throw new IOException();
                boolean published=feed.getBoolean("available");
                long code=published?feed.getLong("versionCode"):0;
                String version=feed.optString("version");
                JSONArray links=feed.optJSONArray("downloads");
                boolean newer=published&&code>installed;
                boolean blocked=getIntent().getIntExtra("api",-1)>=0&&getIntent().getIntExtra("api",-1)<feed.optInt("minApiVersion",0);
                String log="";
                if(published){
                    try{log=fetch(feed.getString("changelog")).replaceAll("(?m)^#+ ","").replace("**","").replace("\n- ","\n• ").trim();}
                    catch(Exception ex){log=getString(R.string.mq_no_log);}
                }
                final String notes=log;
                runOnUiThread(()->{
                    if(isFinishing()||isDestroyed())return;
                    status.setText(!published?getString(R.string.mq_none):newer&&blocked?getString(R.string.mq_blocked):
                        getString(newer?R.string.mq_new:R.string.mq_current,version));
                    if(!notes.isEmpty())label(notes,15,foreground).setTextIsSelectable(true);
                    if(newer&&!blocked&&links!=null)for(int i=0;i<links.length();i++){
                        JSONObject dl=links.optJSONObject(i);if(dl==null)continue;
                        String codeText=dl.optString("code");
                        visit(dl.optString("name"),dl.optString("url"));
                        if(!codeText.isEmpty())label(getString(R.string.mq_code,codeText),15,foreground).setTextIsSelectable(true);
                    }
                    visit(getString(R.string.mq_site),BASE+"apps/"+PROJECT+"/");
                });
            }catch(Exception ex){runOnUiThread(()->{
                if(isFinishing()||isDestroyed())return;
                status.setText(R.string.mq_error);
                visit(getString(R.string.mq_site),BASE+"apps/"+PROJECT+"/");
            });}
        });
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        boolean tip=getIntent().getBooleanExtra("tip",false);
        boolean night=(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
        foreground=night?0xffeff2ff:0xff172437;accent=night?0xffa4c5ff:0xff175fc4;
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(night?0xff17181e:0xfff6f8fc);
        scroll.setFitsSystemWindows(true);
        body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(24),dp(38),dp(24),dp(44));
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        scroll.addView(body,new ScrollView.LayoutParams(-1,-2));setContentView(scroll);
        label("frknkrc44 & Moderate-Qi",14,accent);
        label(getString(tip?R.string.mq_tip:R.string.mq_check),26,foreground).setTypeface(null,1);
        if(tip){
            label(getString(R.string.mq_voluntary),16,foreground);
            ImageView qr=new ImageView(this);qr.setAdjustViewBounds(true);qr.setScaleType(ImageView.ScaleType.FIT_CENTER);
            qr.setContentDescription(getString(R.string.mq_tip));qr.setImageResource(R.drawable.mq_tea);
            qr.setMaxHeight(dp(455));qr.setMaxWidth(dp(333));body.addView(qr,new LinearLayout.LayoutParams(-2,-2));
        }else{
            label(getString(R.string.mq_local,"UID 7.3"),16,foreground);
            check(label(getString(R.string.mq_loading),16,accent),7304679L);
        }
        action(getString(R.string.mq_back),v->finish());
    }
    @Override protected void onDestroy(){
        executor.shutdownNow();HttpURLConnection c=active;if(c!=null)c.disconnect();super.onDestroy();
    }
}

