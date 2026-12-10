package com.sunantongsan.help;

import android.graphics.*;
import android.os.*;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import java.io.IOException;

/** Slow panoramic motion keeps the characters at both ends of a wide scene visible over time. */
public class HouseWallpaper extends WallpaperService {
    @Override public Engine onCreateEngine(){return new Panorama();}
    private final class Panorama extends Engine {
        private final Handler clock=new Handler(Looper.getMainLooper());
        private final Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        private final Runnable tick=this::draw;
        private final long started=SystemClock.elapsedRealtime();
        private Bitmap scene,pet;
        private boolean visible;
        private int sceneId=-1,petId=-1,revision=-1;
        private void refresh() throws IOException {
            int s=HouseWidget.number(HouseWallpaper.this,"panScene",6),p=HouseWidget.number(HouseWallpaper.this,"panPet",0);
            if(isPreview()){s=HouseWidget.number(HouseWallpaper.this,"previewScene",s);p=HouseWidget.number(HouseWallpaper.this,"previewPet",p);}
            int next=ThemeUpdates.revision(HouseWallpaper.this);
            if(next!=revision){sceneId=-1;petId=-1;revision=next;}
            if(s!=sceneId||scene==null){if(scene!=null)scene.recycle();scene=HouseWidget.asset(HouseWallpaper.this,s>=6?"portrait":"scenes",s);sceneId=s;}
            if(p!=petId||pet==null){if(pet!=null)pet.recycle();pet=HouseWidget.asset(HouseWallpaper.this,"pets",p);petId=p;}
        }
        @Override public void onVisibilityChanged(boolean shown){visible=shown;clock.removeCallbacks(tick);if(shown)draw();}
        @Override public void onSurfaceChanged(SurfaceHolder h,int f,int w,int height){super.onSurfaceChanged(h,f,w,height);if(visible)draw();}
        @Override public void onSurfaceDestroyed(SurfaceHolder h){visible=false;clock.removeCallbacks(tick);super.onSurfaceDestroyed(h);}
        @Override public void onDestroy(){visible=false;clock.removeCallbacks(tick);if(scene!=null)scene.recycle();if(pet!=null)pet.recycle();super.onDestroy();}
        private void draw(){
            clock.removeCallbacks(tick);SurfaceHolder h=getSurfaceHolder();Canvas c=null;
            try{
                refresh();c=h.lockCanvas();if(c==null)return;
                int w=c.getWidth(),height=c.getHeight();
                double t=(SystemClock.elapsedRealtime()-started)/1000d;
                float scale=Math.max(w/(float)scene.getWidth(),height/(float)scene.getHeight());
                float sw=scene.getWidth()*scale,sh=scene.getHeight()*scale;
                float x=(w-sw)*(.5f+.42f*(float)Math.sin(t/28)),y=(height-sh)/2;
                brush.setColor(Color.WHITE);c.drawBitmap(scene,null,new RectF(x,y,x+sw,y+sh),brush);
                if(sceneId==6){
                    for(int i=0;i<12;i++){
                        float phase=(float)((t*.14+i*.083)%1),dx=w*(.54f+.5f*phase),dy=height*(.57f+.035f*(float)Math.sin(i)-.06f*phase);
                        brush.setColor(Color.argb((int)(24*Math.sin(Math.PI*phase)),232,191,126));
                        c.drawCircle(dx,dy,w*(.025f+.05f*phase),brush);
                    }
                }
                float ps=Math.min(w*.43f/pet.getWidth(),height*.31f/pet.getHeight());
                float ph=ps*pet.getHeight()*(1+.014f*(float)Math.sin(t*1.3)),right=w*.94f,bottom=height*.83f;
                brush.setColor(Color.WHITE);c.drawBitmap(pet,null,new RectF(right-ps*pet.getWidth(),bottom-ph,right,bottom),brush);
            }catch(IOException|IllegalStateException ignored){}finally{if(c!=null)h.unlockCanvasAndPost(c);if(visible)clock.postDelayed(tick,150);}
        }
    }
}
