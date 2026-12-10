package com.sunantongsan.help;

import android.Manifest;
import android.app.*;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.provider.ContactsContract;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.webkit.*;
import android.widget.*;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Locale;

public class Home extends Activity {
    private WebView web;
    private static java.lang.ref.WeakReference<Home> foreground=new java.lang.ref.WeakReference<>(null);
    private AlertDialog wallpaperReceipt;
    private TextToSpeech speech;
    private boolean thaiReady, pageReady;
    private String voiceMode="command";
    private static final int PICK=1, VOICE=2, ALERTS=3, LIVE_WALL=4;
    private final Locale thai=new Locale("th","TH");
    private String pendingNotice;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        if(state!=null)voiceMode=state.getString("voiceMode","command");
        FrameLayout frame=new FrameLayout(this);
        frame.setBackgroundColor(Color.rgb(248,244,234));
        if(Build.VERSION.SDK_INT>=35){
            frame.setOnApplyWindowInsetsListener((v,insets)->{
                android.graphics.Insets edges=insets.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());
                v.setPadding(edges.left,edges.top,edges.right,edges.bottom);return insets;
            });
        }
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        getWindow().setStatusBarColor(Color.rgb(248,244,234));getWindow().setNavigationBarColor(Color.rgb(248,244,234));
        web=new WebView(this);frame.addView(web);setContentView(frame);
        WebSettings settings=web.getSettings();
        settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);settings.setBlockNetworkLoads(true);
        web.setWebViewClient(new WebViewClient(){
            @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest req){
                Uri uri=req.getUrl();
                if(!"https".equals(uri.getScheme())||!"theme-assets.invalid".equals(uri.getHost()))return null;
                java.util.List<String> parts=uri.getPathSegments();
                try{
                    if(parts.size()==2){
                        java.io.File f=ThemeUpdates.image(Home.this,Integer.parseInt(parts.get(0)),parts.get(1));
                        if(f!=null)return new WebResourceResponse("image/webp",null,new java.io.FileInputStream(f));
                    }
                }catch(java.io.IOException|NumberFormatException ignored){}
                return new WebResourceResponse("image/webp",null,null);
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){return true;}
            @Override public void onPageFinished(WebView v,String url){
                if(!"file:///android_asset/index.html".equals(url))return;
                pageReady=true;
                handleShortcut();
                showWallpaperReceipt();
                if(pendingNotice!=null){notice(pendingNotice);pendingNotice=null;}
            }
        });
        web.addJavascriptInterface(new Bridge(),"House");
        speech=new TextToSpeech(this,status->{if(status==TextToSpeech.SUCCESS&&speech!=null)thaiReady=speech.setLanguage(thai)>=0;});
        web.loadUrl("file:///android_asset/index.html");
    }
    private void js(String code){runOnUiThread(()->{if(!isDestroyed())web.evaluateJavascript(code,null);});}
    private void notice(String msg){if(!pageReady){pendingNotice=msg;return;}js("window.notice("+JSONObject.quote(msg)+")");}
    private void launch(Intent intent,String failure){try{startActivity(intent);}catch(ActivityNotFoundException|SecurityException e){notice(failure);}}
    private void launchApp(String kind){
        String pkg;
        switch(kind){case "line":pkg="jp.naver.line.android";break;case "youtube":pkg="com.google.android.youtube";break;case "gemini":pkg="com.google.android.apps.bard";break;default:return;}
        Intent i=getPackageManager().getLaunchIntentForPackage(pkg);
        if(i==null){if(kind.equals("gemini"))js("window.installOffer()");else notice("เครื่องนี้ยังไม่มีแอปที่เลือก");return;}
        if(speech!=null)speech.stop();launch(i,"เปิดแอปนี้ไม่ได้");
    }
    @Override public void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);if(pageReady)handleShortcut();}
    private void handleShortcut(){
        String key=getIntent().getStringExtra("themeAction");getIntent().removeExtra("themeAction");
        if("dial".equals(key))launch(new Intent(Intent.ACTION_DIAL),"ไม่พบแอปโทรศัพท์");
        else if("appointments".equals(key))js("showPage('tools');tool(6)");
        else if("family".equals(key))js("showPage('tools');tool(7)");
    }
    @Override public void onResume(){super.onResume();
        foreground=new java.lang.ref.WeakReference<>(this);
        if(pageReady)showWallpaperReceipt();
        final Context app=getApplicationContext();
        ThemeUpdates.check(app,()->{
            HouseWidget.refresh(app);
            runOnUiThread(()->{if(!isDestroyed()&&pageReady)js("window.themeContentChanged()");});
        });
        SharedPreferences prefs=getSharedPreferences("house",0);
        if(prefs.getBoolean("installPending",false)){
            prefs.edit().remove("installPending").apply();
            if(getPackageManager().getLaunchIntentForPackage("com.google.android.apps.bard")!=null)launchApp("gemini");
        }
    }
    @Override public void onPause(){if(foreground.get()==this)foreground.clear();super.onPause();}
    @Override public void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putString("voiceMode",voiceMode);}
    @Override public void onBackPressed(){web.evaluateJavascript("window.nativeBack && window.nativeBack()",v->{if(!"true".equals(v))finish();});}
    @Override public void onDestroy(){if(speech!=null){speech.stop();speech.shutdown();}web.removeJavascriptInterface("House");web.destroy();super.onDestroy();}
    private boolean settingPicture;
    private void saveWidgetChoice(int scene,int pet){
        getSharedPreferences("house",0).edit().putInt("scene",scene).putInt("pet",pet).apply();
        HouseWidget.refresh(this);
    }
    private void selectWallpaper(int scene,int pet,String kind){
        if(settingPicture)return;
        WallpaperManager manager=WallpaperManager.getInstance(this);
        if(!manager.isWallpaperSupported()||!manager.isSetWallpaperAllowed()){
            new AlertDialog.Builder(this).setMessage("การตั้งค่าของเครื่องนี้จำกัดการเปลี่ยนวอลเปเปอร์")
                .setPositiveButton("ตกลง",null).show();return;
        }
        if("paint".equals(kind)){chooseDestination(scene,pet);return;}
        boolean world="3d".equals(kind);
        if(!world&&!"panorama".equals(kind))return;
        SharedPreferences p=getSharedPreferences("house",0);
        p.edit().putInt("previewScene",scene).putInt("previewPet",pet).putString("previewKind",kind).apply();
        ComponentName service=new ComponentName(this,world?VillageWallpaper.class:HouseWallpaper.class);
        Intent picker=new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
            .putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,service);
        try{startActivityForResult(picker,LIVE_WALL);}
        catch(ActivityNotFoundException|SecurityException e){
            clearPreview();
            new AlertDialog.Builder(this).setMessage("เครื่องนี้เปิดหน้าตั้งภาพเคลื่อนไหวไม่ได้ ต้องการใช้ภาพนิ่งของฉากนี้ไหม")
                .setNegativeButton("ยกเลิก",null).setPositiveButton("เลือกภาพนิ่ง",(d,w)->chooseDestination(scene,pet)).show();
        }
    }
    private void clearPreview(){
        getSharedPreferences("house",0).edit().remove("previewScene").remove("previewPet").remove("previewKind").apply();
    }
    private final String[] destinations={"หน้าจอหลัก","หน้าจอล็อก","ทั้งสองหน้าจอ"};
    private void chooseDestination(int scene,int pet){
        new AlertDialog.Builder(this).setTitle("ตั้งวอลเปเปอร์ที่ไหน")
            .setItems(destinations,(d,i)->setPicture(scene,pet,i)).setNegativeButton("ยกเลิก",null).show();
    }
    private void setPicture(int scene,int pet,int destination){
        if(settingPicture)return;
        settingPicture=true;
        int[] targets={WallpaperManager.FLAG_SYSTEM,WallpaperManager.FLAG_LOCK,
            WallpaperManager.FLAG_SYSTEM|WallpaperManager.FLAG_LOCK};
        android.util.DisplayMetrics metrics=getResources().getDisplayMetrics();
        float scale=Math.min(1f,2048f/Math.max(metrics.widthPixels,metrics.heightPixels));
        int w=Math.max(1,Math.round(metrics.widthPixels*scale)),h=Math.max(1,Math.round(metrics.heightPixels*scale));
        new Thread(()->{
            try{
                Bitmap bitmap=HouseWidget.paint(this,w,h,scene,pet);
                int id;
                try{id=WallpaperManager.getInstance(this).setBitmap(bitmap,null,true,targets[destination]);}
                finally{bitmap.recycle();}
                if(id<=0)throw new java.io.IOException("Wallpaper not accepted");
                runOnUiThread(()->{
                    settingPicture=false;
                    saveWidgetChoice(scene,pet);
                    wallpaperDone(scene,pet,"paint","ตั้งวอลเปเปอร์"+destinations[destination]+"แล้ว");
                });
            }catch(Exception e){
                android.util.Log.w("BaanWallpaper","Setting picture failed",e);
                runOnUiThread(()->{settingPicture=false;if(!isFinishing()&&!isDestroyed())
                    new AlertDialog.Builder(this).setMessage("เครื่องตั้งภาพบน"+destinations[destination]+"ไม่สำเร็จ")
                    .setNegativeButton("ปิด",null).setPositiveButton("เลือกหน้าจออีกครั้ง",(d,i)->chooseDestination(scene,pet)).show();});
            }
        },"apply-wallpaper").start();
    }
    private void wallpaperDone(int scene,int pet,String kind,String message){
        getSharedPreferences("wall-receipt",0).edit().putInt("scene",scene).putInt("pet",pet)
            .putString("kind",kind).putString("message",message).apply();
        Home active=foreground.get();
        if(active!=null)active.showWallpaperReceipt();
    }
    private void showWallpaperReceipt(){
        if(!pageReady||foreground.get()!=this||isFinishing()||isDestroyed()||
            (wallpaperReceipt!=null&&wallpaperReceipt.isShowing()))return;
        SharedPreferences p=getSharedPreferences("wall-receipt",0);
        String message=p.getString("message",null);
        if(message==null)return;
        js("window.wallpaperApplied("+p.getInt("scene",6)+","+p.getInt("pet",0)+","+JSONObject.quote(p.getString("kind","paint"))+")");
        wallpaperReceipt=new AlertDialog.Builder(this).setMessage(message)
            .setNegativeButton("เลือกธีมต่อ",(d,i)->p.edit().clear().apply())
            .setPositiveButton("ดูหน้าจอหลัก",(d,i)->{
                p.edit().clear().apply();
                launch(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),"เปิดหน้าจอหลักไม่ได้");
            }).setOnCancelListener(d->p.edit().clear().apply()).create();
        wallpaperReceipt.show();
    }
    private int lastSkin=-1;
    private class Bridge {
        @JavascriptInterface public void openStudio(int scene){
            if(scene<0||scene>=15)return;
            runOnUiThread(()->startActivity(new Intent(Home.this,PackStudio.class).putExtra("pack",scene<9?0:scene<11?1:scene<13?2:3)));
        }
        @JavascriptInterface public void interfaceSkin(int skin){
            if(skin<0||skin>3)return;
            runOnUiThread(()->{
                if(lastSkin==skin||isDestroyed())return;
                lastSkin=skin;
                int[] colors={0xfff7efdc,0xff0c162c,0xfffff0e7,0xff192e28};
                boolean light=skin==0||skin==2;
                getWindow().getDecorView().setSystemUiVisibility(light?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);
                getWindow().setStatusBarColor(colors[skin]);getWindow().setNavigationBarColor(colors[skin]);
                ((View)web.getParent()).setBackgroundColor(colors[skin]);
            });
        }
        @JavascriptInterface public String themeContent(){return ThemeUpdates.config(Home.this);}
        @JavascriptInterface public String mesh(String key){
            try{return android.util.Base64.encodeToString(VillageAssets.mesh(Home.this,key),android.util.Base64.NO_WRAP);}
            catch(java.io.IOException e){return "";}
        }
        @JavascriptInterface public String shader(String ext){
            try{return VillageAssets.shader(Home.this,ext);}catch(java.io.IOException e){return "";}
        }
        @JavascriptInterface public void setSelectedWallpaper(int scene,int pet,String kind){
            if(scene<0||scene>=15||pet<0||pet>=6)return;
            runOnUiThread(()->selectWallpaper(scene,pet,kind));
        }
        @JavascriptInterface public void chooseTheme(int pet,int scene,String mode){
            if(scene>=0&&scene<15&&pet>=0&&pet<6)saveWidgetChoice(scene,pet);
        }
        @JavascriptInterface public void say(String t){runOnUiThread(()->{
            if(thaiReady&&t.length()<=1000)speech.speak(t,TextToSpeech.QUEUE_FLUSH,null,"house");
            else notice("เสียงไทยยังไม่พร้อม ข้อความอยู่บนหน้าจอค่ะ");
        });}
        @JavascriptInterface public void stopSpeech(){runOnUiThread(()->{if(speech!=null)speech.stop();});}
        @JavascriptInterface public void listen(String mode){runOnUiThread(()->{
            voiceMode=mode;
            Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE,"th-TH").putExtra(RecognizerIntent.EXTRA_PROMPT,"น้องกำลังฟังค่ะ");
            try{startActivityForResult(i,VOICE);}catch(ActivityNotFoundException e){notice("เครื่องนี้ยังไม่มีบริการฟังเสียง เลือกประโยคตัวอย่างได้");}
        });}
        @JavascriptInterface public void widget(){runOnUiThread(()->{
            AppWidgetManager m=AppWidgetManager.getInstance(Home.this);
            if(!m.isRequestPinAppWidgetSupported()||!m.requestPinAppWidget(new ComponentName(Home.this,HouseWidget.class),null,null))
                notice("กดหน้าจอหลักค้าง เลือกวิดเจ็ต แล้วเลือกบ้านธีม");
        });}
        @JavascriptInterface public void pinIcon(int action,int family){runOnUiThread(()->{
            if(!ThemeShortcut.pin(Home.this,action,family))notice("หน้าจอหลักของเครื่องนี้ยังเพิ่มไอคอนทางลัดไม่ได้");
        });}
        @JavascriptInterface public void pick(){runOnUiThread(()->{
            Intent i=new Intent(Intent.ACTION_PICK,ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
            try{startActivityForResult(i,PICK);}catch(ActivityNotFoundException e){notice("ไม่พบแอปรายชื่อ");}
        });}
        @JavascriptInterface public void insert(String name,String phone){runOnUiThread(()->{
            if(name.trim().isEmpty()||!phone.matches("[+0-9 ()-]{5,20}"))return;
            launch(new Intent(Intent.ACTION_INSERT,ContactsContract.Contacts.CONTENT_URI).putExtra(ContactsContract.Intents.Insert.NAME,name)
                .putExtra(ContactsContract.Intents.Insert.PHONE,phone),"ไม่พบแอปบันทึกรายชื่อ");
        });}
        @JavascriptInterface public void dial(String phone){runOnUiThread(()->{
            if(!phone.matches("[+0-9 ()-]{3,35}")){notice("หมายเลขไม่ถูกต้อง");return;}
            launch(new Intent(Intent.ACTION_DIAL,Uri.fromParts("tel",phone,null)),"ไม่พบแอปโทรศัพท์");
        });}
        @JavascriptInterface public void openApp(String kind){runOnUiThread(()->launchApp(kind));}
        @JavascriptInterface public void installGemini(){runOnUiThread(()->{
            getSharedPreferences("house",0).edit().putBoolean("installPending",true).apply();
            launch(new Intent(Intent.ACTION_VIEW,Uri.parse("market://details?id=com.google.android.apps.bard")).setPackage("com.android.vending"),"เปิด Play Store ไม่ได้");
        });}
        @JavascriptInterface public void remind(String id,String subject,double millis){runOnUiThread(()->{
            Appointment.channel(Home.this);
            getSystemService(AlarmManager.class).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,(long)millis,Appointment.event(Home.this,id,subject));
            if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},ALERTS);
        });}
        @JavascriptInterface public void cancelReminder(String id){getSystemService(AlarmManager.class).cancel(Appointment.event(Home.this,id,""));}
    }
    @Override public void onRequestPermissionsResult(int code,String[] perm,int[] grants){
        super.onRequestPermissionsResult(code,perm,grants);
        if(code==ALERTS&&(grants.length==0||grants[0]!=PackageManager.PERMISSION_GRANTED))notice("เก็บนัดแล้ว แต่เครื่องยังไม่ได้อนุญาตให้แจ้งเตือน");
    }
    @Override public void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        if(code==LIVE_WALL){
            SharedPreferences p=getSharedPreferences("house",0);
            int scene=p.getInt("previewScene",-1),pet=p.getInt("previewPet",0);
            String kind=p.getString("previewKind","");
            if(result==RESULT_OK&&scene>=0){
                boolean world="3d".equals(kind);
                p.edit().putInt(world?"worldScene":"panScene",scene).putInt(world?"worldPet":"panPet",pet).apply();
                saveWidgetChoice(scene,pet);
                wallpaperDone(scene,pet,kind,"ตั้งวอลเปเปอร์เคลื่อนไหวแล้ว");
            }
            clearPreview();return;
        }
        if(result!=RESULT_OK||data==null)return;
        if(code==VOICE){
            ArrayList<String> list=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if(list!=null&&!list.isEmpty())js("window.heard("+JSONObject.quote(voiceMode)+","+JSONObject.quote(list.get(0))+")");
        }else if(code==PICK&&data.getData()!=null){
            String[] fields={ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,ContactsContract.CommonDataKinds.Phone.NUMBER};
            try(Cursor cursor=getContentResolver().query(data.getData(),fields,null,null,null)){
                if(cursor!=null&&cursor.moveToFirst()&&cursor.getString(1)!=null)
                    js("window.picked("+JSONObject.quote(cursor.getString(0)==null?"คนในบ้าน":cursor.getString(0))+","+JSONObject.quote(cursor.getString(1))+")");
            }catch(RuntimeException e){notice("อ่านหมายเลขที่เลือกไม่ได้");}
        }
    }
}
