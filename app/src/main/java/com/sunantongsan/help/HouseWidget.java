package com.sunantongsan.help;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.widget.RemoteViews;
import java.io.*;

public class HouseWidget extends AppWidgetProvider {
    static final String[] PETS={"น้องหมา","น้องแมว","เจ้าทุย","น้องเป็ด","น้องกระต่าย","น้องนก"};
    static int number(Context c,String k,int fallback){return c.getSharedPreferences("house",0).getInt(k,fallback);}
    static Bitmap asset(Context c,String name,int i) throws IOException {
        try(InputStream patch=ThemeUpdates.openArt(c,name+i)){
            if(patch!=null){
                Bitmap image=BitmapFactory.decodeStream(patch);
                if(image!=null)return image;
            }
        }
        try(InputStream stream=c.getAssets().open("art/"+name+i+".webp")){return BitmapFactory.decodeStream(stream);}
    }
    static Bitmap paint(Context c,int w,int h) throws IOException {
        return paint(c,w,h,number(c,"scene",6),number(c,"pet",0));
    }
    static Bitmap paint(Context c,int w,int h,int scene,int friend) throws IOException {
        Bitmap bg=asset(c,scene>=9||(h>w&&scene>=6)?"portrait":"scenes",scene),pet=asset(c,"pets",friend);
        Bitmap result=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(result); Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        float ratio=Math.max(w/(float)bg.getWidth(),h/(float)bg.getHeight());
        float dw=bg.getWidth()*ratio,dh=bg.getHeight()*ratio,x=(w-dw)/2,y=(h-dh)/2;
        canvas.drawBitmap(bg,null,new RectF(x,y,x+dw,y+dh),brush);
        float scale=Math.min(w*.38f/pet.getWidth(),h*.56f/pet.getHeight());
        float right=w*.96f,bottom=h*.91f;
        canvas.drawBitmap(pet,null,new RectF(right-pet.getWidth()*scale,bottom-pet.getHeight()*scale,right,bottom),brush);
        bg.recycle();pet.recycle();return result;
    }
    static void refresh(Context c){
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        int[] ids=m.getAppWidgetIds(new ComponentName(c,HouseWidget.class));
        if(ids.length>0)new HouseWidget().onUpdate(c,m,ids);
    }
    public void onUpdate(Context c,AppWidgetManager manager,int[] ids){
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
        try{v.setImageViewBitmap(R.id.picture,paint(c,480,240));}catch(IOException ignored){}
        String[] scenes={"เช้าที่ชานบ้าน","ตลาดริมน้ำ","ร้านชำปากซอย","เย็นที่ปลายนา","วันฝนพรำ","สวนพระจันทร์","รถเมล์หน้ายาว","ลงแขกดำนา","ลานเล่นของเด็ก","มหานครยามเย็น","สถานีบนดวงจันทร์","ร้านขนมสตรอว์เบอร์รี","บ้านต้นไม้เหนือเมฆ","ผู้พันเป็ดออกตรวจ","ป้อมช่างเป็ด"};
        String[] colors={"#E034563F","#E0345B59","#E0785338","#E04D6640","#E04D5B65","#E038485A","#E0834B36","#E0496B53","#E071603C","#EE202945","#EE202945","#EE733E52","#EE733E52","#EE28382F","#EE28382F"};
        int scene=number(c,"scene",6);
        v.setInt(R.id.clockPlate,"setBackgroundColor",Color.parseColor(colors[scene]));
        v.setInt(R.id.caption,"setBackgroundColor",Color.parseColor(colors[scene]));
        v.setTextViewText(R.id.caption,PETS[number(c,"pet",0)]+" · "+scenes[scene]);
        v.setOnClickPendingIntent(R.id.widget,PendingIntent.getActivity(c,0,new Intent(c,Home.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
        manager.updateAppWidget(ids,v);
    }
}
