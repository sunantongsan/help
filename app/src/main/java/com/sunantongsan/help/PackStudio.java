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
    private int pack, glyph, tab;
    private boolean detail;
    private PackArt art;
    private LinearLayout page;
    private ScrollView scroll;
    private boolean applying;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        int saved=getSharedPreferences("studio",0).getInt("pack",3);
        pack=Math.max(0,Math.min(PackArt.NAMES.length-1,getIntent().getIntExtra("pack",saved)));
        detail=state!=null?state.getBoolean("detail"):getIntent().hasExtra("pack");
        if(state!=null){pack=state.getInt("pack",pack);tab=state.getInt("tab");}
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
        if(detail)showDetail();else showCatalog();
    }
    @Override public void onSaveInstanceState(Bundle state){
        super.onSaveInstanceState(state);state.putBoolean("detail",detail);state.putInt("pack",pack);state.putInt("tab",tab);
    }
    @Override public void onBackPressed(){if(detail){detail=false;render();}else super.onBackPressed();}
    private void openPack(int which){
        pack=which;tab=0;detail=true;getSharedPreferences("studio",0).edit().putInt("pack",pack).apply();render();
    }
    private LinearLayout column(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.VERTICAL);return v;}
    private TextView link(String text,Runnable action){
        TextView v=label(text,14,FG,true);v.setGravity(Gravity.CENTER);v.setMinHeight(dp(48));
        v.setPadding(dp(7),0,dp(7),0);v.setOnClickListener(view->action.run());return v;
    }
    @Override protected void onResume(){
        super.onResume();
        ThemeUpdates.check(this,()->runOnUiThread(()->{if(!isDestroyed())render();}));
    }
    private void useHome(){
        getSharedPreferences("studio",0).edit().putInt("active",pack).apply();
        Intent home=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        ResolveInfo current=getPackageManager().resolveActivity(home,PackageManager.MATCH_DEFAULT_ONLY);
        if(current!=null && getPackageName().equals(current.activityInfo.packageName)){startActivity(home);return;}
        if(Build.VERSION.SDK_INT>=29){
            android.app.role.RoleManager role=getSystemService(android.app.role.RoleManager.class);
            if(role!=null && role.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME)){
                try{startActivityForResult(role.createRequestRoleIntent(android.app.role.RoleManager.ROLE_HOME),601);return;}
                catch(ActivityNotFoundException|SecurityException ignored){}
            }
        }
        restoreHome();
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==601 && result==RESULT_OK)startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME));
    }
    private void showCatalog(){
        LinearLayout head=row();page.addView(head);
        ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.studio_mark);head.addView(logo,new LinearLayout.LayoutParams(dp(34),dp(34)));
        TextView brand=label("บ้านธีม",21,FG,true);brand.setPadding(dp(8),0,0,0);
        head.addView(brand,new LinearLayout.LayoutParams(0,-2,1));head.addView(link("คืนหน้าหลักเดิม",this::restoreHome));
        gap(page,5);page.addView(label("คอลเลกชันธีม",27,FG,true));gap(page,5);
        int[] order={0,1,3,4,5,2};
        for(int n=0;n<order.length;n+=2){
            LinearLayout line=row();line.setGravity(Gravity.TOP);page.addView(line);
            equal(line,collectionCard(order[n]),0);equal(line,collectionCard(order[n+1]),10);gap(page,12);
        }
        page.addView(link("คลังภาพเดิมและตัวช่วย",()->startActivity(new Intent(this,Home.class))));
    }
    private LinearLayout collectionCard(int which){
        LinearLayout card=column();card.setBackground(bg(0xfffffdf7,16,0xffdddcd0));card.setClipToOutline(true);
        card.setContentDescription("เปิดชุด"+PackArt.NAMES[which]);card.setOnClickListener(v->openPack(which));
        int widthDp=Math.round(getResources().getDisplayMetrics().widthPixels/getResources().getDisplayMetrics().density);
        int height=Math.min(200,Math.max(110,(widthDp-42)*4/9));
        card.addView(new Cover(which,false),new LinearLayout.LayoutParams(-1,dp(height)));
        LinearLayout caption=row();caption.setPadding(dp(9),dp(6),dp(7),dp(8));card.addView(caption);
        LinearLayout names=column();names.addView(label(PackArt.NAMES[which],17,FG,true));names.addView(label(PackArt.TITLES[which],12,0xff555d57,false));
        caption.addView(names,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=label("›",24,PackArt.INK[which],true);caption.addView(arrow);
        return card;
    }
    private void showDetail(){
        LinearLayout head=row();page.addView(head);head.addView(link("‹  คอลเลกชัน",()->{detail=false;render();}),
            new LinearLayout.LayoutParams(0,-2,1));head.addView(link("คืนหน้าหลักเดิม",this::restoreHome));
        page.addView(label(PackArt.NAMES[pack]+" · "+PackArt.TITLES[pack],24,PackArt.INK[pack],true));gap(page,6);
        Cover cover=new Cover(pack,true);cover.setBackground(bg(PackArt.PAPER[pack],18,0));cover.setClipToOutline(true);
        page.addView(cover,new LinearLayout.LayoutParams(-1,dp(164)));
        LinearLayout activate=row();page.addView(activate);
        equal(activate,button("ดูเต็มจอ",false,()->startActivity(new Intent(this,ThemeHome.Preview.class).putExtra("preview",pack))),0);
        equal(activate,button("ใช้ธีมทั้งหน้าหลัก",true,this::useHome),8);gap(page,6);
        String[] sections={"วิดเจ็ต","ไอคอน","พื้นหลัง"};LinearLayout tabs=row();tabs.setBackground(bg(0xffeae9de,16,0));
        tabs.setPadding(dp(3),dp(3),dp(3),dp(3));page.addView(tabs);
        for(int i=0;i<sections.length;i++){
            final int index=i;TextView item=button(sections[i],i==tab,()->{tab=index;render();});
            if(i!=tab)item.setBackgroundColor(0x00000000);item.setSelected(i==tab);equal(tabs,item,0);
        }
        gap(page,12);
        if(tab==1){showIcons();return;}
        if(tab==2){
            ImageView wall=new ImageView(this);wall.setImageBitmap(art.wallBitmap(270,480));wall.setScaleType(ImageView.ScaleType.CENTER_CROP);
            wall.setContentDescription("วอลเปเปอร์"+PackArt.NAMES[pack]);wall.setBackground(bg(PackArt.PAPER[pack],16,0));wall.setClipToOutline(true);
            page.addView(wall,new LinearLayout.LayoutParams(-1,dp(182)));gap(page,8);page.addView(button("ตั้งวอลเปเปอร์ชุดนี้",true,this::confirmWallpaper));return;
        }
        LinearLayout widgets=row();widgets.setGravity(Gravity.TOP);page.addView(widgets);
        for(int i=0;i<2;i++){
            final int kind=i;LinearLayout card=column();ImageView sample=new ImageView(this);
            sample.setImageBitmap(i==0?clockSample(art):art.month(LocalDate.now()));sample.setScaleType(ImageView.ScaleType.FIT_CENTER);
            sample.setContentDescription(i==0?"ตัวอย่างนาฬิกา":"ตัวอย่างปฏิทิน");
            card.addView(sample,new LinearLayout.LayoutParams(-1,dp(104)));gap(card,5);
            card.addView(button(i==0?"เพิ่มนาฬิกา":"เพิ่มปฏิทิน",true,()->pinWidget(kind)));equal(widgets,card,i==0?0:8);
        }
    }
    private void showIcons(){
        page.addView(label("เลือกลาย แล้วเลือกแอปที่จะเปิด",15,FG,false));
        for(int start=0;start<PackArt.GLYPHS.length;start+=4){
            LinearLayout icons=row();page.addView(icons);
            for(int i=start;i<Math.min(start+4,PackArt.GLYPHS.length);i++){
                final int g=i;LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER);
                cell.setPadding(0,dp(8),0,dp(4));ImageView img=new ImageView(this);img.setImageBitmap(art.iconBitmap(g));
                cell.addView(img,new LinearLayout.LayoutParams(dp(51),dp(51)));cell.addView(label(PackArt.LABELS[g],13,FG,false));
                cell.setContentDescription("เลือกไอคอน"+PackArt.LABELS[g]);cell.setOnClickListener(v->{glyph=g;pickApp();});equal(icons,cell,0);
            }
        }
    }
    private Bitmap clockSample(PackArt drawing){
        Bitmap b=drawing.clockPlate();Canvas c=new Canvas(b);int ink=PackArt.PAPER[drawing.k];
        drawing.text(c,PackArt.NAMES[drawing.k],25,51,23,ink,true,false);
        drawing.text(c,LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),22,133,77,ink,true,false);
        drawing.text(c,LocalDate.now().format(DateTimeFormatter.ofPattern("EEE d MMM",PackArt.TH)),26,177,25,ink,false,false);return b;
    }
    private class Cover extends View {
        final PackArt drawing;final boolean wide;
        Cover(int which,boolean wide){
            super(PackStudio.this);drawing=new PackArt(PackStudio.this,which);this.wide=wide;
        }
        @Override protected void onDraw(Canvas c){
            int w=getWidth(),h=getHeight();
            HomeAtlas atlas=new HomeAtlas(PackStudio.this,drawing.k);
            if(wide){
                c.drawColor(HomeAtlas.DARK[drawing.k]);
                float aspect=h/1024f;int width=Math.round(512*aspect);c.save();c.translate((w-width)/2f,0);
                atlas.scene(c,width,h);c.restore();
            }else{
                atlas.paint(c,new Rect(0,250,512,825),0,0,w,h);
                float size=Math.min(w*.15f,h*.28f);
                for(int n=0;n<4;n++)atlas.icon(c,n,6+n*(size+3),h-size-4,size);
            }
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
        new AlertDialog.Builder(this).setMessage("กดพื้นที่ว่างบนหน้าหลักค้าง เลือก วิดเจ็ต → บ้านธีม แกลเลอรี → "+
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
