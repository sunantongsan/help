package com.sunantongsan.help;

import android.app.*;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.content.pm.*;
import android.graphics.Bitmap;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.io.*;
import java.util.*;

public class PackStudio extends Activity {
    private static final String HOST="gallery.baantheme.invalid", START="https://"+HOST+"/";
    private WebView gallery;
    private int pack,glyph;
    private boolean applying;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(0xfff7f3ed);getWindow().setNavigationBarColor(0xfff7f3ed);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        FrameLayout root=new FrameLayout(this);setContentView(root);
        if(Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,in)->{
            android.graphics.Insets b=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            v.setPadding(b.left,b.top,b.right,b.bottom);return in;
        });
        gallery=new WebView(this);root.addView(gallery);
        WebSettings settings=gallery.getSettings();settings.setJavaScriptEnabled(true);
        settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);
        gallery.setWebViewClient(new WebViewClient(){
            @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
                Uri uri=r.getUrl();
                if("https".equals(uri.getScheme()) && HOST.equals(uri.getHost())){
                    try{
                        String path=uri.getPath();
                        if("/".equals(path))return response("text/html",getAssets().open("studio/gallery.html"));
                        if("/thai.ttf".equals(path))return response("font/ttf",getAssets().open("fonts/NotoSansThai-Regular.ttf"));
                        if(path!=null && path.matches("/pack/[0-5]\\.webp")){
                            String key="home"+path.charAt(6);
                            InputStream image=ThemeUpdates.revision(PackStudio.this)>=5?ThemeUpdates.openArt(PackStudio.this,key):null;
                            if(image==null)image=getAssets().open("frozen-theme/"+key+".webp");
                            return response("image/webp",image);
                        }
                    }catch(IOException ignored){}
                }
                return new WebResourceResponse("text/plain","utf-8",404,"Not found",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
                Uri uri=r.getUrl();
                if(r.isForMainFrame() && r.hasGesture() && "baantheme".equals(uri.getScheme()) && "apply".equals(uri.getHost()))
                    handleAction(uri.getPathSegments());
                return !("https".equals(uri.getScheme()) && HOST.equals(uri.getHost()) && "/".equals(uri.getPath()));
            }
        });
        String route=state==null?null:state.getString("url");
        if(route==null || !route.startsWith(START))route=START+(getIntent().hasExtra("pack")?"#detail/"+Math.max(0,Math.min(5,getIntent().getIntExtra("pack",3))):"");
        gallery.loadUrl(route);
    }
    private WebResourceResponse response(String type,InputStream stream){
        return new WebResourceResponse(type,type.startsWith("text/")?"utf-8":null,200,"OK",Collections.singletonMap("Cache-Control","no-store"),stream);
    }
    private void handleAction(List<String> args){
        if(args.size()<2 || !args.get(0).matches("[0-5]"))return;
        pack=Integer.parseInt(args.get(0));
        switch(args.get(1)){
            case "wall":confirmWallpaper();break;
            case "clock":pinWidget(0);break;
            case "calendar":pinWidget(1);break;
            case "legacy":startActivity(new Intent(this,Home.class));break;
            case "shortcut":
                if(args.size()==3 && args.get(2).matches("[0-9]|1[01]")){
                    glyph=Integer.parseInt(args.get(2));pickApp();
                }
                break;
        }
    }
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putString("url",gallery.getUrl());}
    @Override protected void onResume(){
        super.onResume();
        ThemeUpdates.check(this,()->runOnUiThread(()->{if(!isDestroyed())gallery.evaluateJavascript("window.refreshArtwork && refreshArtwork()",null);}));
    }
    @Override public void onBackPressed(){if(gallery.canGoBack())gallery.goBack();else super.onBackPressed();}
    @Override protected void onDestroy(){gallery.stopLoading();gallery.destroy();super.onDestroy();}
    private void msg(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
    private void pinWidget(int type){
        AppWidgetManager m=getSystemService(AppWidgetManager.class);
        try{if(m!=null&&m.isRequestPinAppWidgetSupported()&&m.requestPinAppWidget(new ComponentName(this,PackWidget.PROVIDERS[pack][type]),null,null))return;}
        catch(IllegalStateException|SecurityException ignored){}
        new AlertDialog.Builder(this).setMessage("กดพื้นที่ว่างบนหน้าหลักค้าง เลือก วิดเจ็ต → บ้านธีม แต่งหน้าจอ → "+
            (type==0?"นาฬิกา":"ปฏิทิน")+" · "+PackArt.NAMES[pack]).setPositiveButton("ตกลง",null).show();
    }
    private void confirmWallpaper(){
        new AlertDialog.Builder(this).setTitle("ตั้งวอลเปเปอร์หน้าจอหลัก")
            .setMessage("ใช้ลาย"+PackArt.NAMES[pack]+" เป็นพื้นหลังของหน้าจอหลัก?")
            .setNegativeButton("ยกเลิก",null).setPositiveButton("ตั้งพื้นหลัง",(d,i)->applyWallpaper()).show();
    }
    private void applyWallpaper(){
        if(applying)return;applying=true;final PackArt selected=new PackArt(this,pack);
        android.util.DisplayMetrics metrics=getResources().getDisplayMetrics();
        final int w=metrics.widthPixels,h=metrics.heightPixels;
        new Thread(()->{boolean ok=false;Bitmap b=null;
            try{float scale=Math.min(1f,2048f/Math.max(w,h));b=selected.wallBitmap(Math.max(1,(int)(w*scale)),Math.max(1,(int)(h*scale)));
                ok=WallpaperManager.getInstance(this).setBitmap(b,null,true,WallpaperManager.FLAG_SYSTEM)>0;
            }catch(java.io.IOException|RuntimeException ignored){}finally{if(b!=null)b.recycle();}
            final boolean done=ok;runOnUiThread(()->{applying=false;if(!isDestroyed())msg(done?"ตั้งวอลเปเปอร์หน้าจอหลักแล้ว":"เครื่องนี้ยังตั้งวอลเปเปอร์ไม่ได้");});
        },"pack-wallpaper").start();
    }
    private void pickApp(){
        PackageManager pm=getPackageManager();List<ResolveInfo> apps=new ArrayList<>(pm.queryIntentActivities(
            new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0));
        apps.removeIf(a->a.activityInfo.packageName.equals(getPackageName()));apps.sort(new ResolveInfo.DisplayNameComparator(pm));
        if(apps.isEmpty()){msg("ยังไม่พบแอปที่เปิดได้");return;}
        String[] names=new String[apps.size()];for(int i=0;i<names.length;i++)names[i]=apps.get(i).loadLabel(pm).toString();
        new AlertDialog.Builder(this).setTitle("ใช้ไอคอนนี้เปิดแอปใด").setItems(names,(d,i)->pinApp(apps.get(i),names[i])).setNegativeButton("ยกเลิก",null).show();
    }
    private void pinApp(ResolveInfo app,String name){
        ShortcutManager m=getSystemService(ShortcutManager.class);
        ComponentName component=new ComponentName(app.activityInfo.packageName,app.activityInfo.name);
        try{
            if(m!=null&&m.isRequestPinShortcutSupported()){
                ShortcutInfo shortcut=new ShortcutInfo.Builder(this,"kit."+pack+"."+glyph+"."+component.flattenToString())
                    .setShortLabel(name).setIntent(Intent.makeMainActivity(component)).setIcon(Icon.createWithBitmap(new PackArt(this,pack).iconBitmap(glyph))).build();
                if(m.requestPinShortcut(shortcut,null))return;
            }
        }catch(IllegalArgumentException|IllegalStateException|SecurityException ignored){}
        msg("หน้าหลักของเครื่องนี้ยังเพิ่มไอคอนทางลัดไม่ได้");
    }
}
