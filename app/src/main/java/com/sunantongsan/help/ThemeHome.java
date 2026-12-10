package com.sunantongsan.help;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import java.util.*;

public class ThemeHome extends Activity {
    static final String STORE="launcher-v1";
    private static final String[] NAMES={"เรือนวันวาน","สถานีอรุณ","สวนขนม","กองบัญชาการเป็ด"};
    private static final int[] BASE={0xff493023,0xff101e36,0xff61334b,0xff1a3029};
    private static final int[] ACCENT={0xfff7da99,0xff9de8ef,0xffffd8e2,0xfff6d27b};
    private static final int[] CORNER={8,3,27,9};
    private static final String[] FONTS={"serif","sans-serif-condensed","sans-serif-rounded","sans-serif-condensed"};
    private static final int[] MARKS={R.drawable.mark_bus,R.drawable.mark_orbit,R.drawable.mark_berry,R.drawable.mark_duck};
    private static final int[] ICONS={R.drawable.launch_phone,R.drawable.launch_mail,R.drawable.launch_camera,R.drawable.launch_grid};
    private static final String[] LABELS={"โทรศัพท์","ข้อความ","กล้อง","ทุกแอป"};
    int scene,skin;
    private int painted=-1;
    private ImageView art;
    private FrameLayout root;
    private LinearLayout content, favorites;
    private TextView favTitle;
    private List<ResolveInfo> apps=Collections.emptyList();
    private final java.util.concurrent.ExecutorService worker=java.util.concurrent.Executors.newSingleThreadExecutor();
    private int generation;
    private AlertDialog drawer;

    int selection(){return getSharedPreferences(STORE,0).getInt("scene",6);}
    boolean preview(){return false;}
    void addControls(LinearLayout parent){
        TextView edit=pill("เลือกธีม",()->startActivity(new Intent(this,Home.class)));
        parent.addView(edit);
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
        getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        if(Build.VERSION.SDK_INT>=29)getWindow().setNavigationBarContrastEnforced(false);
    }
    @Override public void onResume(){
        super.onResume();
        int selected=selection();
        if(selected!=painted){
            scene=selected;skin=scene<9?0:scene<11?1:scene<13?2:3;
            build();painted=selected;
        }
        loadApps();
    }
    @Override public void onNewIntent(Intent intent){
        super.onNewIntent(intent);setIntent(intent);
        if(drawer!=null)drawer.dismiss();
    }
    @Override public void onBackPressed(){if(preview())super.onBackPressed();}
    @Override public void onDestroy(){generation++;worker.shutdownNow();super.onDestroy();}
    int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private LinearLayout column(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.VERTICAL);return v;}
    private LinearLayout row(){LinearLayout v=new LinearLayout(this);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
    private TextView text(String value,int sp,int color){
        TextView v=new TextView(this);v.setText(value);v.setTextSize(sp);v.setTextColor(color);return v;
    }
    private GradientDrawable shape(int fill,int radius,int stroke){
        GradientDrawable g=new GradientDrawable();g.setCornerRadius(dp(radius));g.setColor(fill);
        if(stroke!=0)g.setStroke(dp(1),stroke);return g;
    }
    TextView pill(String title,Runnable action){
        TextView v=text(title,16,BASE[skin]);v.setGravity(Gravity.CENTER);v.setMinHeight(dp(48));
        v.setPadding(dp(16),0,dp(16),0);v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        v.setBackground(shape(ACCENT[skin],CORNER[skin]+4,0));v.setOnClickListener(x->action.run());return v;
    }
    private void build(){
        root=new FrameLayout(this);root.setBackgroundColor(BASE[skin]);setContentView(root);
        art=new ImageView(this);art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(art,new FrameLayout.LayoutParams(-1,-1));
        final int current=scene;
        worker.execute(()->{
            try{
                Bitmap b=HouseWidget.asset(this,current>=6?"portrait":"scenes",current);
                runOnUiThread(()->{if(!isDestroyed()&&scene==current)art.setImageBitmap(b);});
            }catch(java.io.IOException ignored){}
        });
        View shade=new View(this);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0xaf101719,0x15132220,0x18090e0c,0xe4101918,BASE[skin]}));
        root.addView(shade,new FrameLayout.LayoutParams(-1,-1));
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);
        root.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
        scroll.setOnApplyWindowInsetsListener((v,insets)->{
            int l=insets.getSystemWindowInsetLeft(),t=insets.getSystemWindowInsetTop(),r=insets.getSystemWindowInsetRight(),b=insets.getSystemWindowInsetBottom();
            v.setPadding(l,t,r,b);return insets;
        });
        content=column();content.setPadding(dp(20),dp(16),dp(20),dp(14));scroll.addView(content);
        LinearLayout top=row();content.addView(top);
        TextView name=text(NAMES[skin],17,ACCENT[skin]);name.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        name.setShadowLayer(dp(3),0,1,0xff141812);
        Drawable emblem=getDrawable(MARKS[skin]).mutate();emblem.setTint(ACCENT[skin]);
        emblem.setBounds(0,0,dp(24),dp(24));name.setCompoundDrawablePadding(dp(8));
        name.setCompoundDrawables(emblem,null,null,null);
        top.addView(name,new LinearLayout.LayoutParams(0,-2,1));addControls(top);
        TextClock time=new TextClock(this);time.setFormat12Hour("HH:mm");time.setFormat24Hour("HH:mm");
        time.setTextSize(62);time.setTextColor(0xfffff9ef);time.setIncludeFontPadding(false);
        time.setShadowLayer(dp(6),0,dp(1),0xa0131816);time.setTypeface(Typeface.create(FONTS[skin],skin==3?Typeface.BOLD:Typeface.NORMAL));
        content.addView(time);
        TextClock day=new TextClock(this);day.setFormat12Hour("EEEE d MMMM");day.setFormat24Hour("EEEE d MMMM");
        day.setTextSize(18);day.setTextColor(-1);day.setShadowLayer(dp(4),0,1,0xff111a18);content.addView(day);
        View space=new View(this);content.addView(space,new LinearLayout.LayoutParams(1,dp(64),1));
        favTitle=text("แอปบนหน้าหลัก",16,-1);favTitle.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        favTitle.setShadowLayer(dp(2),0,1,0xff111a18);content.addView(favTitle);
        favorites=row();content.addView(favorites);
        LinearLayout dock=row();dock.setPadding(dp(3),dp(4),dp(3),dp(4));
        dock.setBackground(shape(BASE[skin],CORNER[skin]+8,(ACCENT[skin]&0xffffff)|0x77000000));
        LinearLayout.LayoutParams dockParams=new LinearLayout.LayoutParams(-1,-2);dockParams.topMargin=dp(10);content.addView(dock,dockParams);
        for(int i=0;i<4;i++){
            final int item=i;
            Drawable symbol=getDrawable(ICONS[i]).mutate();symbol.setTint(ACCENT[skin]);
            dock.addView(tile(LABELS[i],symbol,false,()->dockAction(item)),new LinearLayout.LayoutParams(0,-2,1));
        }
        root.requestApplyInsets();
    }
    private LinearLayout tile(String label,Drawable icon,boolean framed,Runnable action){
        LinearLayout tile=column();tile.setGravity(Gravity.CENTER);tile.setPadding(dp(1),dp(5),dp(1),dp(4));
        ImageView image=new ImageView(this);image.setScaleType(ImageView.ScaleType.FIT_CENTER);image.setImageDrawable(icon);
        if(framed){
            image.setPadding(dp(6),dp(6),dp(6),dp(6));image.setBackground(shape(ACCENT[skin],CORNER[skin],0));
            image.setClipToOutline(true);
        }
        int size=dp(framed?48:28);tile.addView(image,new LinearLayout.LayoutParams(size,size));
        TextView title=text(label,14,-1);title.setSingleLine(true);title.setGravity(Gravity.CENTER);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);title.setShadowLayer(dp(2),0,1,0xff141714);
        tile.addView(title,new LinearLayout.LayoutParams(-1,-2));tile.setContentDescription(label);
        tile.setOnClickListener(v->action.run());return tile;
    }
    private void loadApps(){
        final int ticket=++generation;
        worker.execute(()->{
            PackageManager pm=getPackageManager();
            List<ResolveInfo> found=new ArrayList<>(pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER),0));
            found.removeIf(a->getPackageName().equals(a.activityInfo.packageName));
            found.sort(new ResolveInfo.DisplayNameComparator(pm));
            runOnUiThread(()->{if(ticket==generation&&!isDestroyed()){apps=found;showFavorites();}});
        });
    }
    private String id(ResolveInfo app){return new ComponentName(app.activityInfo.packageName,app.activityInfo.name).flattenToString();}
    private void showFavorites(){
        favorites.removeAllViews();
        List<ResolveInfo> shown=new ArrayList<>();
        SharedPreferences prefs=getSharedPreferences(STORE,0);
        for(int i=0;i<4;i++){
            String choice=prefs.getString("slot"+i,"");
            for(ResolveInfo item:apps)if(id(item).equals(choice)&&!shown.contains(item)){shown.add(item);break;}
        }
        for(boolean system:new boolean[]{false,true}){
            for(ResolveInfo item:apps){
                if(shown.size()==4)break;
                if(((item.activityInfo.applicationInfo.flags&ApplicationInfo.FLAG_SYSTEM)!=0)==system&&!shown.contains(item))shown.add(item);
            }
        }
        favTitle.setVisibility(shown.isEmpty()?View.GONE:View.VISIBLE);
        for(int i=0;i<shown.size();i++){
            ResolveInfo app=shown.get(i);final int slot=i;
            LinearLayout tile=tile(app.loadLabel(getPackageManager()).toString(),app.loadIcon(getPackageManager()),true,()->launchApp(app));
            tile.setOnLongClickListener(v->{pickApp(slot,shown);return true;});
            favorites.addView(tile,new LinearLayout.LayoutParams(0,-2,1));
        }
    }
    private void launchApp(ResolveInfo app){
        open(Intent.makeMainActivity(new ComponentName(app.activityInfo.packageName,app.activityInfo.name)));
    }
    private void open(Intent intent){
        try{startActivity(intent);}catch(ActivityNotFoundException|SecurityException e){
            Toast.makeText(this,"เครื่องนี้เปิดแอปที่เลือกไม่ได้",Toast.LENGTH_SHORT).show();
        }
    }
    private void dockAction(int item){
        if(item==0)open(new Intent(Intent.ACTION_DIAL));
        else if(item==1)open(new Intent(Intent.ACTION_SENDTO,android.net.Uri.parse("smsto:")));
        else if(item==2)open(new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA));
        else pickApp(-1,Collections.emptyList());
    }
    private void pickApp(int slot,List<ResolveInfo> shown){
        PackageManager pm=getPackageManager();List<ResolveInfo> choices=new ArrayList<>(apps);
        if(choices.isEmpty()){Toast.makeText(this,"ยังไม่พบแอปที่เปิดได้",Toast.LENGTH_SHORT).show();return;}
        ListView list=new ListView(this);list.setBackgroundColor(BASE[skin]);list.setDividerHeight(0);
        list.setAdapter(new BaseAdapter(){
            public int getCount(){return choices.size();}
            public ResolveInfo getItem(int i){return choices.get(i);}
            public long getItemId(int i){return i;}
            public View getView(int i,View old,android.view.ViewGroup parent){
                ResolveInfo app=getItem(i);
                TextView t=old instanceof TextView?(TextView)old:text("",18,-1);
                t.setText(app.loadLabel(pm));t.setGravity(Gravity.CENTER_VERTICAL);
                t.setPadding(dp(16),dp(8),dp(12),dp(8));t.setMinHeight(dp(56));t.setCompoundDrawablePadding(dp(14));
                Drawable icon=app.loadIcon(pm);icon.setBounds(0,0,dp(36),dp(36));t.setCompoundDrawables(icon,null,null,null);return t;
            }
        });
        drawer=new AlertDialog.Builder(this).setTitle(slot<0?"ทุกแอป":"เลือกแอปบนหน้าหลัก").setView(list)
            .setNegativeButton("ปิด",null).create();
        list.setOnItemClickListener((parent,view,pos,rowId)->{
            ResolveInfo selected=choices.get(pos);drawer.dismiss();
            if(slot<0){launchApp(selected);return;}
            SharedPreferences.Editor edit=getSharedPreferences(STORE,0).edit();
            for(int i=0;i<shown.size();i++){
                ResolveInfo item=shown.get(i);
                edit.putString("slot"+i,i==slot?id(selected):id(item).equals(id(selected))?id(shown.get(slot)):id(item));
            }
            edit.apply();showFavorites();
        });
        drawer.show();
    }
}
