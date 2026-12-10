package com.sunantongsan.help;

import android.content.Context;
import android.graphics.*;
import android.util.LruCache;
import org.json.JSONObject;
import java.io.*;

/** Artwork contains only scenery, the clock surround, and independently clickable icon sprites. */
final class HomeAtlas {
    static final int[] DARK={0xff51251b,0xff152436,0xff29223e,0xff173e4a,0xff243b30,0xff732538};
    static final int[] LIGHT={0xfff8dfab,0xffdce3e6,0xfff9e3bf,0xfff6e6bf,0xffe5c899,0xfff6e9df};
    static final int[][] DOCK={{0,1,2,5},{0,1,2,5},{0,1,3,2},{0,1,4,5},{0,1,3,2},{0,1,3,2}};
    static final int[] ROW={2,4,5,3};
    static final Rect WALL=new Rect(0,0,512,1024);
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
            try(InputStream in=ThemeUpdates.revision(c)>=5?ThemeUpdates.openArt(c,key):null){if(in!=null)b=BitmapFactory.decodeStream(in);}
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
}
