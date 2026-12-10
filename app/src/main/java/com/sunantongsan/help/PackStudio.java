package com.sunantongsan.help;

import android.app.*;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class PackStudio extends Activity {
    private static final int BG=0xfffaf7f0, FG=0xff26362e;
    private int pack, glyph;
    private PackArt art;
    private LinearLayout page,choices;
    private ScrollView scroll;
    private boolean applying;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        int saved=getSharedPreferences("studio",0).getInt("pack",3);
        pack=Math.max(0,Math.min(3,getIntent().getIntExtra("pack",saved)));
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        render();
    }
    private int dp(float v){return Math.round(getResources().getDisplayMetrics().density*v);}
    private GradientDrawable bg(int fill,int radius,int outline){
        GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(radius));
        if(outline!=0)d.setStroke(dp(1),outline);return d;
    }
    private TextView label(String s,int sp,int color,boolean bold){
        TextView v=new TextView(this);v.setText(s);v.setTextSize(sp);v.setTextColor(color);
        if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return v;
    }
    private void gap(LinearLayout v,int h){v.addView(new View(this),new LinearLayout.LayoutParams(1,dp(h)));}
    private LinearLayout row(){LinearLayout v=new LinearLayout(this);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
    private TextView button(String s,boolean primary,Runnable fn){
        TextView b=label(s,15,primary?PackArt.PAPER[pack]:FG,true);
        b.setGravity(Gravity.CENTER);b.setPadding(dp(8),dp(6),dp(8),dp(6));b.setMinHeight(dp(46));
        b.setBackground(bg(primary?PackArt.INK[pack]:0xfffffcf6,14,primary?0:0xffd3d4c8));
        b.setOnClickListener(v->fn.run());return b;
    }
    private void equal(LinearLayout line,View child,int margin){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.leftMargin=dp(margin);line.addView(child,lp);
    }
    private void render(){
        art=new PackArt(this,pack);
        FrameLayout frame=new FrameLayout(this);frame.setBackgroundColor(BG);setContentView(frame);
        if(Build.VERSION.SDK_INT>=35)frame.setOnApplyWindowInsetsListener((v,i)->{
            android.graphics.Insets e=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            v.setPadding(e.left,e.top,e.right,e.bottom);return i;});
        scroll=new ScrollView(this);frame.addView(scroll);page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16),dp(12),dp(16),dp(24));scroll.addView(page);
        LinearLayout top=row();page.addView(top);top.addView(label("บ้านธีม",27,FG,true),new LinearLayout.LayoutParams(0,-2,1));
        top.addView(button("คืนหน้าหลักเดิม",false,this::restoreHome));
        gap(page,12);choices=row();page.addView(choices);
        for(int i=0;i<4;i++){final int n=i;
            TextView choice=button(PackArt.NAMES[i],i==pack,()->{pack=n;getSharedPreferences("studio",0).edit().putInt("pack",n).apply();render();});
            choice.setTextSize(13);choice.setPadding(dp(2),0,dp(2),0);choice.setSelected(i==pack);equal(choices,choice,i==0?0:4);}
        gap(page,12);
        Preview preview=new Preview();
        preview.setContentDescription("ตัวอย่างชุด"+PackArt.NAMES[pack]+" พร้อมนาฬิกา ปฏิทิน และไอคอน");
        int box=Math.min(380,Math.round(getResources().getDisplayMetrics().widthPixels/getResources().getDisplayMetrics().density));
        page.addView(preview,new LinearLayout.LayoutParams(-1,dp(box*.77f)));
        gap(page,10);page.addView(label("แต่งหน้าจอด้วยชุด"+PackArt.NAMES[pack],20,FG,true));
        gap(page,6);LinearLayout line=row();page.addView(line);
        equal(line,button("เพิ่มนาฬิกา",true,()->pinWidget(0)),0);equal(line,button("เพิ่มปฏิทิน",true,()->pinWidget(1)),8);
        gap(page,7);page.addView(button("ตั้งวอลเปเปอร์ชุดนี้",false,this::confirmWallpaper));
        gap(page,14);page.addView(label("ไอคอนสำหรับแอปของคุณ",19,FG,true));
        page.addView(label("แตะลายที่ชอบ แล้วเลือกแอปที่จะเปิด",14,0xff58665d,false));
        for(int start=0;start<PackArt.GLYPHS.length;start+=4){
            LinearLayout icons=row();page.addView(icons);
            for(int i=start;i<Math.min(start+4,PackArt.GLYPHS.length);i++){
                final int g=i;LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER);
                cell.setPadding(0,dp(8),0,dp(4));ImageView img=new ImageView(this);img.setImageBitmap(art.iconBitmap(g));
                cell.addView(img,new LinearLayout.LayoutParams(dp(51),dp(51)));cell.addView(label(PackArt.LABELS[g],13,FG,false));
                cell.setContentDescription("เลือกไอคอน"+PackArt.LABELS[g]);cell.setOnClickListener(v->{glyph=g;pickApp();});equal(icons,cell,0);
            }
        }
        gap(page,18);page.addView(button("คลังภาพเดิมและตัวช่วย",false,()->startActivity(new Intent(this,Home.class))));
    }
    private class Preview extends View {
        private final Bitmap clock=art.clockPlate(),month=art.month(LocalDate.now());
        private final Paint filter=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        Preview(){super(PackStudio.this);setBackground(bg(PackArt.PAPER[pack],20,0));setClipToOutline(true);}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);int w=getWidth(),h=getHeight();art.wallpaper(c,w,h);c.save();c.scale(w/360f,h/280f);
            c.drawBitmap(clock,null,new RectF(16,18,185,125),filter);c.drawBitmap(month,null,new RectF(197,18,343,127),filter);
            art.text(c,PackArt.NAMES[pack],30,46,12,PackArt.PAPER[pack],true,false);
            art.text(c,LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),29,83,35,PackArt.PAPER[pack],true,false);
            art.text(c,LocalDate.now().format(DateTimeFormatter.ofPattern("EEE d MMM",PackArt.TH)),30,105,13,PackArt.PAPER[pack],false,false);
            for(int i=0;i<8;i++)art.icon(c,i,25+(i%4)*85,140+(i/4)*66,54);
            c.restore();
        }
    }
    private void msg(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
    private void restoreHome(){
        for(String action:new String[]{Settings.ACTION_HOME_SETTINGS,Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,Settings.ACTION_SETTINGS}){
            try{startActivity(new Intent(action));return;}catch(ActivityNotFoundException|SecurityException ignored){}
        }
        msg("เปิดการตั้งค่าเครื่อง แล้วค้นหา แอปหน้าจอหลัก");
    }
    private void pinWidget(int type){
        AppWidgetManager m=getSystemService(AppWidgetManager.class);
        try{if(m!=null&&m.isRequestPinAppWidgetSupported()&&m.requestPinAppWidget(new ComponentName(this,PackWidget.PROVIDERS[pack][type]),null,null))return;}
        catch(IllegalStateException|SecurityException ignored){}
        new AlertDialog.Builder(this).setMessage("กดพื้นที่ว่างบนหน้าหลักค้าง เลือก วิดเจ็ต → บ้านธีม สตูดิโอ → "+
            (type==0?"นาฬิกา":"ปฏิทิน")+" · "+PackArt.NAMES[pack]).setPositiveButton("ตกลง",null).show();
    }
    private void confirmWallpaper(){
        new AlertDialog.Builder(this).setTitle("ตั้งวอลเปเปอร์หน้าจอหลัก")
            .setMessage("ใช้ลาย"+PackArt.NAMES[pack]+" เป็นพื้นหลังของหน้าจอหลัก?")
            .setNegativeButton("ยกเลิก",null).setPositiveButton("ตั้งพื้นหลัง",(d,i)->applyWallpaper()).show();
    }
    private void applyWallpaper(){
        if(applying)return;applying=true;final PackArt selected=art;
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
                    .setShortLabel(name).setIntent(Intent.makeMainActivity(component)).setIcon(Icon.createWithBitmap(art.iconBitmap(glyph))).build();
                if(m.requestPinShortcut(shortcut,null))return;
            }
        }catch(IllegalArgumentException|IllegalStateException|SecurityException ignored){}
        msg("หน้าหลักของเครื่องนี้ยังเพิ่มไอคอนทางลัดไม่ได้");
    }
}
