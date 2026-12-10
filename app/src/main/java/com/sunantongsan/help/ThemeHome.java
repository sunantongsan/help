package com.sunantongsan.help;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.*;
import android.provider.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class ThemeHome extends Activity {
    private FrameLayout stage;
    private View scene;
    private HomeAtlas art;
    private int pack;
    private boolean preview;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable tick=new Runnable(){public void run(){scene.invalidate();handler.postDelayed(this,60000-System.currentTimeMillis()%60000);}};
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        preview=this instanceof Preview;
        FrameLayout root=new FrameLayout(this);root.setBackgroundColor(0xff18232a);setContentView(root);
        if(Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,in)->{
            android.graphics.Insets b=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            v.setPadding(b.left,b.top,b.right,b.bottom);return in;
        });
        stage=new FrameLayout(this){
            @Override protected void onMeasure(int widthSpec,int heightSpec){
                super.onMeasure(widthSpec,heightSpec);
                // Button centres its text using measured dimensions, including on compact phones.
                int w=getMeasuredWidth(),h=getMeasuredHeight();
                if(getChildCount()>9)getChildAt(9).measure(
                    MeasureSpec.makeMeasureSpec(2*w/3-w/3,MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(h*713/1024-h*639/1024,MeasureSpec.EXACTLY));
            }
            @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
                super.onLayout(changed,l,t,r,b);int w=getWidth(),h=getHeight();
                for(int i=1;i<=8;i++){
                    View v=getChildAt(i);int s=i-1;
                    v.layout(w*(s%4)/4,h*(s<4?718:880)/1024,w*(s%4+1)/4,h*(s<4?871:1000)/1024);
                }
                getChildAt(9).layout(w/3,h*639/1024,2*w/3,h*713/1024);
                if(pack==0)getChildAt(10).layout(0,h*30/100,w*58/100,h*44/100);
                else getChildAt(10).layout(0,0,w*55/100,h*24/100);
                getChildAt(11).layout(w*65/100,0,w,h*20/100);
            }
        };root.addView(stage);
        scene=new View(this){@Override protected void onDraw(Canvas c){art.scene(c,getWidth(),getHeight());}};
        stage.addView(scene);
        for(int i=0;i<8;i++){
            final int slot=i;Button b=hit();stage.addView(b);b.setOnClickListener(v->openSlot(slot));
            b.setOnLongClickListener(v->{apps(slot);return true;});
        }
        Button drawer=new Button(this);drawer.setAllCaps(false);drawer.setText("แอปทั้งหมด");drawer.setTextSize(13);
        drawer.setTextColor(0xff20232a);drawer.setOnClickListener(v->apps(-1));stage.addView(drawer);
        Button clock=hit(),date=hit();stage.addView(clock);stage.addView(date);
        clock.setContentDescription("เปิดนาฬิกา");clock.setOnClickListener(v->launchOrApps(new Intent(AlarmClock.ACTION_SHOW_ALARMS)));
        date.setContentDescription("เปิดปฏิทิน");date.setOnClickListener(v->launchOrApps(new Intent(Intent.ACTION_VIEW,ContentUris.withAppendedId(CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build(),System.currentTimeMillis()))));
        if(preview)drawer.setOnLongClickListener(v->{finish();return true;});
        refresh();
    }
    public static class Preview extends ThemeHome {}
    private Button hit(){Button b=new Button(this);b.setBackgroundColor(0x00000000);b.setMinimumHeight(0);b.setMinimumWidth(0);return b;}
    private void refresh(){
        pack=preview?getIntent().getIntExtra("preview",3):getSharedPreferences("studio",0).getInt("active",3);
        pack=Math.max(0,Math.min(5,pack));art=new HomeAtlas(this,pack);
        for(int s=0;s<8;s++)stage.getChildAt(s+1).setContentDescription(PackArt.LABELS[art.glyph(s)]);
        Button drawer=(Button)stage.getChildAt(9);
        android.graphics.drawable.GradientDrawable pill=new android.graphics.drawable.GradientDrawable();
        pill.setCornerRadius(40*getResources().getDisplayMetrics().density);
        pill.setColor(HomeAtlas.DARK[pack]);pill.setAlpha(235);
        pill.setStroke(Math.max(1,Math.round(getResources().getDisplayMetrics().density)),HomeAtlas.LIGHT[pack]);
        drawer.setBackground(pill);drawer.setTextColor(HomeAtlas.LIGHT[pack]);drawer.setPadding(0,0,0,0);
        stage.requestLayout();scene.invalidate();
    }
    @Override protected void onResume(){super.onResume();refresh();tick.run();ThemeUpdates.check(this,()->runOnUiThread(()->{if(!isDestroyed())refresh();}));}
    @Override protected void onPause(){handler.removeCallbacks(tick);super.onPause();}
    @Override public void onBackPressed(){if(preview)super.onBackPressed();}
    private List<ResolveInfo> available(){
        List<ResolveInfo> list=new ArrayList<>(getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0));
        list.sort(new ResolveInfo.DisplayNameComparator(getPackageManager()));return list;
    }
    private void apps(int slot){
        List<ResolveInfo> list=available();List<String> labels=new ArrayList<>();
        for(ResolveInfo r:list)labels.add(r.loadLabel(getPackageManager()).toString());
        if(slot<0)labels.add(0,"เลือกธีม · บ้านธีม");
        new AlertDialog.Builder(this).setTitle(slot<0?"แอปทั้งหมด":"เลือกแอปสำหรับไอคอนนี้")
            .setItems(labels.toArray(new String[0]),(d,i)->{
                if(slot<0&&i==0){startActivity(new Intent(this,PackStudio.class));return;}
                ResolveInfo r=list.get(slot<0?i-1:i);
                ComponentName app=new ComponentName(r.activityInfo.packageName,r.activityInfo.name);
                if(slot>=0)getSharedPreferences("home-apps",0).edit().putString("slot"+art.glyph(slot),app.flattenToString()).apply();
                launchOrApps(Intent.makeMainActivity(app));
            }).setNegativeButton("ปิด",null).show();
    }
    private boolean launch(Intent intent){
        try{startActivity(intent);return true;}catch(ActivityNotFoundException|SecurityException e){return false;}
    }
    private void launchOrApps(Intent intent){if(!launch(intent))Toast.makeText(this,"ยังไม่มีแอปที่เปิดรายการนี้ได้",Toast.LENGTH_SHORT).show();}
    private void openSlot(int slot){
        int g=art.glyph(slot);
        String saved=getSharedPreferences("home-apps",0).getString("slot"+g,null);
        if(saved!=null){ComponentName component=ComponentName.unflattenFromString(saved);if(component!=null&&launch(Intent.makeMainActivity(component)))return;}
        Intent i;
        switch(g){
            case 0:i=new Intent(Intent.ACTION_DIAL);break;
            case 1:i=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING);break;
            case 2:i=new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA);break;
            case 3:i=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER);break;
            case 4:i=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_GALLERY);break;
            default:i=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC);
        }
        if(!launch(i))apps(slot);
    }
}
