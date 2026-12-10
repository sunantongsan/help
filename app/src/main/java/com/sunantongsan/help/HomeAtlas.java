package com.sunantongsan.help;

import android.content.Context;
import android.graphics.*;
import android.util.LruCache;
import org.json.JSONObject;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Artwork contains only scenery, the clock surround, and independently clickable icon sprites. */
final class HomeAtlas {
    static final String[] TITLES={"โรงหนังริมน้ำ","สถานีจันทรา","ร้านขนมบนจันทร์เสี้ยว","ผู้พันออกเรือ","ขุนเขาไม้แกะ","กล้วยไม้ลายคราม"};
    static final int[] DARK={0xff51251b,0xff152436,0xff29223e,0xff173e4a,0xff243b30,0xff732538};
    static final int[] LIGHT={0xfff8dfab,0xffdce3e6,0xfff9e3bf,0xfff6e6bf,0xffe5c899,0xfff6e9df};
    static final int[][] DOCK={{0,1,2,5},{0,1,2,5},{0,1,3,2},{0,1,4,5},{0,1,3,2},{0,1,3,2}};
    static final int[] ROW={2,4,5,3};
    static final Rect WALL=new Rect(0,0,512,1024);
    private static final Rect FRAME=new Rect(0,1024,320,1216);
    private static final LruCache<String,Bitmap> cache=new LruCache<>(6);
    private static JSONObject bundled;
    final Bitmap image;
    final int theme;
    static synchronized boolean isBundled(Context c,String key,String hash){
        try{
            if(bundled==null)try(InputStream in=c.getAssets().open("frozen-theme/manifest.json");
                BufferedReader r=new BufferedReader(new InputStreamReader(in,"UTF-8"))){
                StringBuilder b=new StringBuilder();String line;while((line=r.readLine())!=null)b.append(line);
                bundled=new JSONObject(b.toString()).getJSONObject("homeArt");
            }
            return hash.equals(bundled.getJSONObject(key).getString("sha256"));
        }catch(Exception ignored){return false;}
    }
    HomeAtlas(Context c,int k){
        theme=k;
        String key="home"+k;
        String versionKey=ThemeUpdates.revision(c)+"/"+key;
        Bitmap b=cache.get(versionKey);
        if(b==null){
            try(InputStream in=ThemeUpdates.openArt(c,key)){if(in!=null)b=BitmapFactory.decodeStream(in);}
            catch(IOException ignored){}
            if(b==null)try(InputStream in=c.getAssets().open("frozen-theme/"+key+".webp")){b=BitmapFactory.decodeStream(in);}
            catch(IOException ex){throw new IllegalStateException(key,ex);}
            if(b==null)throw new IllegalStateException(key);
            cache.put(versionKey,b);
        }
        image=b;
    }
    void paint(Canvas c,Rect source,float x,float y,float w,float h){
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);c.drawBitmap(image,source,new RectF(x,y,x+w,y+h),p);
    }
    void icon(Canvas c,int slot,float x,float y,float size){
        int left=slot%4*128,top=1216+slot/4*128;
        paint(c,new Rect(left,top,left+128,top+128),x,y,size,size);
    }
    int glyph(int slot){return slot<4?ROW[slot]:DOCK[theme][slot-4];}
    static void text(Canvas c,String value,float x,float baseline,float size,int color,String face,boolean shadow){
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(color);p.setTypeface(Typeface.create(face,Typeface.BOLD));p.setTextSize(size);
        p.setTextAlign(Paint.Align.CENTER);if(shadow)p.setShadowLayer(4,0,1,0xff192229);c.drawText(value,x,baseline,p);
    }
    void clock(Canvas c,LocalTime now){
        String time=now.format(DateTimeFormatter.ofPattern("HH:mm",Locale.ROOT));
        if(theme==0){
            c.save();c.rotate(10,164,385);text(c,time,163,402,52,0xff8b2819,"serif",false);c.restore();return;
        }
        float width=theme==1?350:275;
        float height=theme==1?210:225;
        float x=theme==1?3:-7, y=theme==1?28:18;
        paint(c,FRAME,x,y,width,height);
        // Text is positioned within the source plate's fitted clock face.
        if(theme==1){
            text(c,time.substring(0,2),88,149,48,0xff262927,"sans-serif-condensed",false);
            text(c,time.substring(3),184,149,48,0xff262927,"sans-serif-condensed",false);
        }else{
            float bx=theme==5?145:theme==2?132:theme==3?122:131;
            text(c,time,bx,theme==2?176:theme==5?158:theme==3?153:156,
                theme==4?41:theme==3?36:44,theme==4?LIGHT[theme]:DARK[theme],theme==5?"serif":"sans-serif-condensed",false);
        }
    }
    void scene(Canvas c,int w,int h){
        c.save();c.scale(w/512f,h/1024f);
        paint(c,WALL,0,0,512,1024);clock(c,LocalTime.now());
        float left=theme==1?351:296;int color=LIGHT[theme];
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(DARK[theme]);p.setAlpha(223);
        c.drawRoundRect(left,58,499,151,16,16,p);
        LocalDate today=LocalDate.now();
        text(c,today.format(DateTimeFormatter.ofPattern("EEEE",PackArt.TH)),(left+499)/2,96,22,color,"sans-serif",false);
        text(c,today.format(DateTimeFormatter.ofPattern("d MMM",PackArt.TH)),(left+499)/2,131,30,color,"serif",false);
        p.setShader(new LinearGradient(0,675,0,1024,0x00151a20,0xcf151a20,Shader.TileMode.CLAMP));p.setAlpha(255);
        c.drawRect(0,675,512,1024,p);p.setShader(null);
        p.setColor(DARK[theme]);p.setAlpha(210);c.drawRoundRect(10,883,502,995,21,21,p);
        for(int slot=0;slot<8;slot++){
            boolean dock=slot>=4;float x=slot%4*128+(dock?10:2);
            icon(c,slot,x,dock?879:724,dock?108:124);
            if(!dock)text(c,PackArt.LABELS[glyph(slot)],x+62,860,20,0xffffffff,"sans-serif",true);
        }
        c.restore();
    }
}
