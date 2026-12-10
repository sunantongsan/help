package com.sunantongsan.help;

import android.content.Context;
import android.graphics.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class PackArt {
    static final String[] NAMES={"อดีต","อนาคต","การ์ตูน","เป็ดเป็ด","วิว","ดอกไม้"};
    static final int[] INK={0xff4b3326,0xff25264c,0xff2d375f,0xff263f38,0xff174b53,0xff682f45};
    static final int[] PAPER={0xffffe6b7,0xffd9f8ff,0xffffed9c,0xffffe3a1,0xffe1f1da,0xffffefe7};
    static final int[] ACCENT={0xffad633c,0xff7862bc,0xffd76062,0xffbd8634,0xff498987,0xffb85e72};
    static final int[] LIGHT={0xffddb785,0xffa9dbf3,0xffaee7de,0xffa7bf9e,0xffacd2bf,0xffffb6b8};
    static final Locale TH=new Locale("th","TH");
    final int k;
    final Context ctx;
    PackArt(Context ctx,int k){this.ctx=ctx;this.k=Math.max(0,Math.min(NAMES.length-1,k));}
    private Paint brush(int color){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(color);return p;}
    private void round(Canvas c,float x,float y,float w,float h,float r,int color){
        c.drawRoundRect(x,y,x+w,y+h,r,r,brush(color));
    }
    void wallpaper(Canvas c,int w,int h){new HomeAtlas(ctx,k).paint(c,HomeAtlas.WALL,0,0,w,h);}
    Bitmap wallBitmap(int w,int h){
        Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);wallpaper(new Canvas(b),w,h);return b;
    }
    void icon(Canvas c,int g,float x,float y,float size){
        HomeAtlas atlas=new HomeAtlas(ctx,k);
        for(int s=0;s<8;s++)if(atlas.glyph(s)==g){atlas.icon(c,s,x,y,size);return;}
        int sourceSize=g<8?64:96;
        int left=g<8?g*64:320+(g-8)%2*96;
        int top=g<8?1472:1024+(g-8)/2*96;
        atlas.paint(c,new Rect(left,top,left+sourceSize,top+sourceSize),x,y,size,size);
    }
    Bitmap iconBitmap(int glyph){Bitmap b=Bitmap.createBitmap(192,192,Bitmap.Config.ARGB_8888);icon(new Canvas(b),glyph,0,0,192);return b;}
    private void plate(Canvas c,int w,int h,boolean dark){
        int tint=dark?LIGHT[k]:ACCENT[k];
        round(c,0,0,w,h,Math.min(w,h)*.15f,dark?INK[k]:PAPER[k]);
        Paint p=brush(dark?LIGHT[k]:ACCENT[k]);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.2f);
        c.drawRoundRect(5,5,w-5,h-5,Math.min(w,h)*.13f,Math.min(w,h)*.13f,p);
        if(k==0){
            for(int x=18;x<w-17;x+=14)c.drawLine(x,h-14,x+6,h-14,brush(tint));
        }else if(k==1){
            c.drawLine(w*.72f,12,w-20,12,p);c.drawCircle(w-17,h-15,3,brush(tint));
        }else if(k==4){
            Path line=new Path();line.moveTo(w*.74f,h-12);line.lineTo(w*.82f,h-25);line.lineTo(w*.86f,h-16);line.lineTo(w*.90f,h-23);line.lineTo(w-14,h-13);c.drawPath(line,p);
        }else if(k==2||k==5){
            for(int x=18;x<w-17;x+=15)c.drawCircle(x,h-9,2,brush(tint));
        }else{
            p.setPathEffect(new DashPathEffect(new float[]{5,4},0));c.drawRoundRect(10,10,w-10,h-10,Math.min(w,h)*.1f,Math.min(w,h)*.1f,p);
        }
    }
    private void illustration(Canvas c,RectF bounds,float radius){
        c.save();Path clip=new Path();clip.addRoundRect(bounds,radius,radius,Path.Direction.CW);c.clipPath(clip);
        c.translate(bounds.left,bounds.top);wallpaper(c,Math.round(bounds.width()),Math.round(bounds.height()));c.restore();
    }
    Bitmap clockPlate(){
        Bitmap b=Bitmap.createBitmap(320,192,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(b);HomeAtlas atlas=new HomeAtlas(ctx,k);
        if(k==0){
            // The cinema's illuminated sign is blank, ready for the live clock.
            atlas.paint(c,new Rect(68,322,245,424),0,0,320,192);
        }else if(k==1){
            // Centre the display on the split-flap panels and keep the instrument housing.
            atlas.paint(c,new Rect(0,1024,236,1216),0,0,320,192);
        }else{
            atlas.paint(c,new Rect(0,1024,320,1216),0,0,320,192);
        }
        return b;
    }
    int clockInk(){return k==4?HomeAtlas.LIGHT[k]:HomeAtlas.DARK[k];}
    void text(Canvas c,String value,float x,float y,float size,int color,boolean bold,boolean center){
        Paint p=brush(color);p.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));p.setTextSize(size);
        if(center)p.setTextAlign(Paint.Align.CENTER);c.drawText(value,x,y,p);
    }
    Bitmap month(LocalDate today){
        Bitmap b=Bitmap.createBitmap(320,240,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);plate(c,320,240,false);
        text(c,today.format(DateTimeFormatter.ofPattern("MMMM yyyy",TH)),18,40,25,INK[k],true,false);
        illustration(c,new RectF(250,10,303,53),10);
        String[] week={"อา","จ","อ","พ","พฤ","ศ","ส"};for(int i=0;i<7;i++)text(c,week[i],29+i*43,71,15,INK[k],true,true);
        int first=today.withDayOfMonth(1).getDayOfWeek().getValue()%7;
        for(int day=1;day<=today.lengthOfMonth();day++){int at=first+day-1;int x=29+(at%7)*43,y=97+(at/7)*25;
            boolean now=day==today.getDayOfMonth();if(now)c.drawCircle(x,y-6,12,brush(INK[k]));
            text(c,String.valueOf(day),x,y,17,now?PAPER[k]:INK[k],now,true);}
        return b;
    }
    private PackArt(){throw new AssertionError();}
}
